package gui.pages;

import Service.AuthService;
import Service.FoundReportRequest;
import Service.FoundReportService;
import Service.TransactionManager;

import dao.CategoryDAO;
import dao.LocationDAO;
import dao.ItemDAO;

import gui.components.Sidebar;
import gui.components.UIStyles;

import model.Category;
import model.Location;
import model.Item;
import model.FoundReport;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class FoundReportPage {
    private final Stage stage;
    private final AuthService.AuthResult user;
    private final FoundReportService foundReportService;
    private final TransactionManager transactionManager;
    private final CategoryDAO categoryDAO;
    private final LocationDAO locationDAO;
    private final ItemDAO itemDAO = new ItemDAO();
    private final FoundReport reportToEdit;

    private final Runnable dashboardAction, lostAction, foundAction, browseAction,
            smartMatchingAction, reportsAction, claimsAction, notificationsAction,
            profileAction, logoutAction;

    public FoundReportPage(Stage stage, AuthService.AuthResult user,
                           FoundReportService foundReportService, TransactionManager transactionManager,
                           CategoryDAO categoryDAO, LocationDAO locationDAO,
                           Runnable dashboardAction, Runnable lostAction, Runnable foundAction,
                           Runnable browseAction, Runnable smartMatchingAction, Runnable reportsAction,
                           Runnable claimsAction, Runnable notificationsAction, Runnable profileAction,
                           Runnable logoutAction) {
        this(stage, user, foundReportService, transactionManager, categoryDAO, locationDAO,
                dashboardAction, lostAction, foundAction, browseAction, smartMatchingAction,
                reportsAction, claimsAction, notificationsAction, profileAction, logoutAction, null);
    }

    // Edit-mode constructor. Existing create-report constructor remains compatible.
    public FoundReportPage(Stage stage, AuthService.AuthResult user,
                           FoundReportService foundReportService, TransactionManager transactionManager,
                           CategoryDAO categoryDAO, LocationDAO locationDAO,
                           Runnable dashboardAction, Runnable lostAction, Runnable foundAction,
                           Runnable browseAction, Runnable smartMatchingAction, Runnable reportsAction,
                           Runnable claimsAction, Runnable notificationsAction, Runnable profileAction,
                           Runnable logoutAction, FoundReport reportToEdit) {
        this.stage = stage;
        this.user = user;
        this.foundReportService = foundReportService;
        this.transactionManager = transactionManager;
        this.categoryDAO = categoryDAO;
        this.locationDAO = locationDAO;
        this.dashboardAction = dashboardAction;
        this.lostAction = lostAction;
        this.foundAction = foundAction;
        this.browseAction = browseAction;
        this.smartMatchingAction = smartMatchingAction;
        this.reportsAction = reportsAction;
        this.claimsAction = claimsAction;
        this.notificationsAction = notificationsAction;
        this.profileAction = profileAction;
        this.logoutAction = logoutAction;
        this.reportToEdit = reportToEdit;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + UIStyles.BACKGROUND_COLOR + ";");
        root.setLeft(Sidebar.create(dashboardAction, lostAction, foundAction, browseAction,
                smartMatchingAction, reportsAction, claimsAction, notificationsAction,
                profileAction, logoutAction));
        root.setCenter(createForm());
        stage.setScene(new Scene(root, 1200, 750));
        stage.setTitle(reportToEdit == null ? "Report Found Item" : "Edit Found Report");
        stage.show();
    }

    private VBox createForm() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        boolean editing = reportToEdit != null;

        Label title = new Label(editing ? "Edit Found Report" : "Report a Found Item");
        title.setStyle("-fx-font-size: 28px;-fx-font-weight: bold;-fx-text-fill: #0F172A;");
        Label subtitle = new Label(editing
                ? "Update the information about the item you found."
                : "Provide information about the item you found.");
        subtitle.setStyle("-fx-font-size: 14px;-fx-text-fill: #64748B;");

        TextField name = field("Item Name");
        TextField color = field("Color");
        TextField brand = field("Brand");
        TextArea description = new TextArea();
        description.setPromptText("Describe the item...");
        description.setPrefRowCount(3);
        description.setWrapText(true);
        UIStyles.styleTextArea(description);

        ComboBox<Category> categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Select Category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        ComboBox<Location> locationBox = new ComboBox<>();
        locationBox.setPromptText("Select Found Location");
        locationBox.setMaxWidth(Double.MAX_VALUE);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        CheckBox handedToAdmin = new CheckBox("I have handed this item to the administration");
        handedToAdmin.setStyle("-fx-font-size: 13px;-fx-text-fill: #334155;");

        try {
            List<Category> categories = transactionManager.execute(c -> categoryDAO.findAll(c));
            categoryBox.setItems(FXCollections.observableArrayList(categories));
            categoryBox.setConverter(new javafx.util.StringConverter<>() {
                public String toString(Category c) { return c == null ? "" : c.getCategoryName(); }
                public Category fromString(String s) { return null; }
            });
            List<Location> locations = transactionManager.execute(c -> locationDAO.findAll(c));
            locationBox.setItems(FXCollections.observableArrayList(locations));
            locationBox.setConverter(new javafx.util.StringConverter<>() {
                public String toString(Location l) { return l == null ? "" : l.getLocationName(); }
                public Location fromString(String s) { return null; }
            });
        } catch (Exception e) {
            showError("Could not load categories or locations", e);
        }

        if (editing) {
            try {
                Item item = transactionManager.execute(c -> itemDAO.findById(c, reportToEdit.getItemID()).orElse(null));
                if (item != null) {
                    name.setText(value(item.getItemName()));
                    color.setText(value(item.getColor()));
                    brand.setText(value(item.getBrand()));
                    description.setText(value(item.getDescription()));
                    for (Category c : categoryBox.getItems())
                        if (c.getCategoryID() == item.getCategoryID()) categoryBox.setValue(c);
                }
                for (Location l : locationBox.getItems())
                    if (l.getLocationID() == reportToEdit.getFoundLocationID()) locationBox.setValue(l);
                datePicker.setValue(reportToEdit.getFoundDate());
                handedToAdmin.setSelected(reportToEdit.isHandedToAdmin());
                // Current FoundReportService.updateReport preserves HandedToAdmin; checkbox is shown for reference.
                handedToAdmin.setDisable(true);
            } catch (Exception e) {
                showError("Could not load report details", e);
            }
        }

        Label message = new Label();
        message.setWrapText(true);
        Button save = new Button(editing ? "Update Found Report" : "Submit Found Report");
        UIStyles.styleButton(save);

        save.setOnAction(event -> {
            String itemName = name.getText().trim();
            Category category = categoryBox.getValue();
            Location location = locationBox.getValue();
            LocalDate foundDate = datePicker.getValue();
            if (itemName.isEmpty()) { message.setText("Please enter the item name."); return; }
            if (category == null) { message.setText("Please select a category."); return; }
            if (location == null) { message.setText("Please select where you found the item."); return; }
            if (foundDate == null || foundDate.isAfter(LocalDate.now())) {
                message.setText("Please select a valid found date."); return;
            }

            FoundReportRequest request = new FoundReportRequest();
            request.userId = user.getUserID();
            request.categoryId = category.getCategoryID();
            request.itemName = itemName;
            request.color = color.getText().trim();
            request.brand = brand.getText().trim();
            request.itemDescription = description.getText().trim();
            request.foundLocationId = location.getLocationID();
            request.foundDate = foundDate;
            request.handedToAdmin = handedToAdmin.isSelected();

            save.setDisable(true);
            message.setText(editing ? "Updating report..." : "Submitting report...");
            try {
                if (editing) foundReportService.updateReport(reportToEdit.getFoundReportID(), request);
                else {
                    FoundReport created = foundReportService.createReport(request);
                    if (handedToAdmin.isSelected()) {
                        foundReportService.markHandedToAdmin(created.getFoundReportID(), user.getUserID());
                    }
                }
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(editing ? "Report Updated" : "Report Submitted");
                alert.setContentText(editing
                        ? "Your found report has been updated successfully."
                        : "Your found item report has been submitted successfully.");
                alert.showAndWait();
                reportsAction.run();
            } catch (Exception e) {
                e.printStackTrace();
                message.setStyle("-fx-text-fill: #DC2626;");
                message.setText(errorMessage(e));
            } finally { save.setDisable(false); }
        });

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(15);
        form.add(createField("Item Name", name), 0, 0);
        form.add(createField("Category", categoryBox), 1, 0);
        form.add(createField("Color", color), 0, 1);
        form.add(createField("Brand", brand), 1, 1);
        form.add(createField("Description", description), 0, 2, 2, 1);
        form.add(createField("Found Location", locationBox), 0, 3);
        form.add(createField("Found Date", datePicker), 1, 3);
        form.add(handedToAdmin, 0, 4, 2, 1);
        form.add(save, 0, 5);
        form.add(message, 1, 5);
        content.getChildren().addAll(title, subtitle, form);
        return content;
    }

    private TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        UIStyles.styleField(f);
        return f;
    }

    private VBox createField(String title, Node node) {
        Label label = new Label(title);
        label.setStyle("-fx-font-size: 13px;-fx-font-weight: bold;-fx-text-fill: #334155;");
        VBox box = new VBox(7, label, node);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private String value(String s) { return s == null ? "" : s; }

    private String errorMessage(Exception e) {
        Throwable cause = e;
        while (cause.getCause() != null) cause = cause.getCause();
        String m = cause.getMessage();
        if (m == null || m.isBlank()) m = e.getMessage();
        return m == null || m.isBlank() ? "An unexpected error occurred." : m;
    }

    private void showError(String title, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(errorMessage(e));
        alert.showAndWait();
    }
}
