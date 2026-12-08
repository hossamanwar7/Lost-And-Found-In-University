package gui.pages;

import Service.AuthService;
import Service.LostReportRequest;
import Service.LostReportService;
import Service.TransactionManager;

import dao.CategoryDAO;
import dao.LocationDAO;
import dao.ItemDAO;

import gui.components.Sidebar;
import gui.components.UIStyles;

import model.Category;
import model.Location;
import model.Item;
import model.LostReport;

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

public class LostReportPage {
    private final Stage stage;
    private final AuthService.AuthResult user;
    private final LostReportService lostReportService;
    private final TransactionManager transactionManager;
    private final CategoryDAO categoryDAO;
    private final LocationDAO locationDAO;
    private final ItemDAO itemDAO = new ItemDAO();
    private final LostReport reportToEdit;

    private final Runnable dashboardAction, lostAction, foundAction, browseAction,
            smartMatchingAction, reportsAction, claimsAction, notificationsAction,
            profileAction, logoutAction;

    public LostReportPage(Stage stage, AuthService.AuthResult user,
                          LostReportService lostReportService, TransactionManager transactionManager,
                          CategoryDAO categoryDAO, LocationDAO locationDAO,
                          Runnable dashboardAction, Runnable lostAction, Runnable foundAction,
                          Runnable browseAction, Runnable smartMatchingAction, Runnable reportsAction,
                          Runnable claimsAction, Runnable notificationsAction, Runnable profileAction,
                          Runnable logoutAction) {
        this(stage, user, lostReportService, transactionManager, categoryDAO, locationDAO,
                dashboardAction, lostAction, foundAction, browseAction, smartMatchingAction,
                reportsAction, claimsAction, notificationsAction, profileAction, logoutAction, null);
    }

    // Edit-mode constructor. Existing create-report constructor remains compatible.
    public LostReportPage(Stage stage, AuthService.AuthResult user,
                          LostReportService lostReportService, TransactionManager transactionManager,
                          CategoryDAO categoryDAO, LocationDAO locationDAO,
                          Runnable dashboardAction, Runnable lostAction, Runnable foundAction,
                          Runnable browseAction, Runnable smartMatchingAction, Runnable reportsAction,
                          Runnable claimsAction, Runnable notificationsAction, Runnable profileAction,
                          Runnable logoutAction, LostReport reportToEdit) {
        this.stage = stage;
        this.user = user;
        this.lostReportService = lostReportService;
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
        stage.setTitle(reportToEdit == null ? "Report Lost Item" : "Edit Lost Report");
        stage.show();
    }

    private VBox createForm() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        boolean editing = reportToEdit != null;
        Label title = new Label(editing ? "Edit Lost Report" : "Report a Lost Item");
        title.setStyle("-fx-font-size: 28px;-fx-font-weight: bold;-fx-text-fill: #0F172A;");
        Label subtitle = new Label(editing
                ? "Update the information about your lost item."
                : "Provide information about the item you lost.");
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
        locationBox.setPromptText("Select Last Seen Location");
        locationBox.setMaxWidth(Double.MAX_VALUE);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        TextArea additional = new TextArea();
        additional.setPromptText("Any additional information...");
        additional.setPrefRowCount(3);
        additional.setWrapText(true);
        UIStyles.styleTextArea(additional);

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
                    if (l.getLocationID() == reportToEdit.getLastSeenLocationID()) locationBox.setValue(l);
                datePicker.setValue(reportToEdit.getLostDate());
                additional.setText(value(reportToEdit.getAdditionalDetails()));
            } catch (Exception e) {
                showError("Could not load report details", e);
            }
        }

        Label message = new Label();
        message.setWrapText(true);
        Button save = new Button(editing ? "Update Lost Report" : "Submit Lost Report");
        UIStyles.styleButton(save);

        save.setOnAction(event -> {
            String itemName = name.getText().trim();
            Category category = categoryBox.getValue();
            Location location = locationBox.getValue();
            LocalDate lostDate = datePicker.getValue();
            if (itemName.isEmpty()) { message.setText("Please enter the item name."); return; }
            if (category == null) { message.setText("Please select a category."); return; }
            if (location == null) { message.setText("Please select the last seen location."); return; }
            if (lostDate == null || lostDate.isAfter(LocalDate.now())) {
                message.setText("Please select a valid lost date."); return;
            }

            LostReportRequest request = new LostReportRequest();
            request.userId = user.getUserID();
            request.categoryId = category.getCategoryID();
            request.itemName = itemName;
            request.color = color.getText().trim();
            request.brand = brand.getText().trim();
            request.itemDescription = description.getText().trim();
            request.lastSeenLocationId = location.getLocationID();
            request.additionalDetails = additional.getText().trim();
            request.lostDate = lostDate;

            save.setDisable(true);
            message.setText(editing ? "Updating report..." : "Submitting report...");
            try {
                if (editing) lostReportService.updateReport(reportToEdit.getLostReportID(), request);
                else lostReportService.createReport(request);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(editing ? "Report Updated" : "Report Submitted");
                alert.setContentText(editing
                        ? "Your lost report has been updated successfully."
                        : "Your lost item report has been submitted successfully.");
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
        form.add(createField("Last Seen Location", locationBox), 0, 3);
        form.add(createField("Lost Date", datePicker), 1, 3);
        form.add(createField("Additional Details", additional), 0, 4, 2, 1);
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
