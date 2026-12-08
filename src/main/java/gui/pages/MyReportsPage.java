package gui.pages;

import Service.AuthService;
import Service.TransactionManager;
import Service.LostReportService;
import Service.FoundReportService;

import dao.ItemDAO;
import dao.CategoryDAO;
import dao.LocationDAO;

import model.Item;
import model.Category;
import model.Location;
import model.LostReport;
import model.FoundReport;

import gui.components.Sidebar;
import gui.components.UIStyles;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MyReportsPage {
    private final Stage stage;
    private final AuthService.AuthResult user;
    private final TransactionManager tx;
    private final LostReportService lostReportService;
    private final FoundReportService foundReportService;
    private final ItemDAO itemDAO = new ItemDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();

    private final Runnable dashboardAction, lostAction, foundAction, browseAction,
            smartMatchingAction, reportsAction, claimsAction, notificationsAction,
            profileAction, logoutAction;
    private final Consumer<LostReport> editLostAction;
    private final Consumer<FoundReport> editFoundAction;

    private VBox reportsContainer;
    private ComboBox<String> filterBox;
    private Label countLabel;
    private Label totalValue, lostValue, foundValue;

    public MyReportsPage(Stage stage, AuthService.AuthResult user,
                         TransactionManager tx, LostReportService lostReportService,
                         FoundReportService foundReportService, Runnable dashboardAction,
                         Runnable lostAction, Runnable foundAction, Runnable browseAction,
                         Runnable smartMatchingAction, Runnable reportsAction, Runnable claimsAction,
                         Runnable notificationsAction, Runnable profileAction, Runnable logoutAction,
                         Consumer<LostReport> editLostAction, Consumer<FoundReport> editFoundAction) {
        this.stage = stage;
        this.user = user;
        this.tx = tx;
        this.lostReportService = lostReportService;
        this.foundReportService = foundReportService;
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
        this.editLostAction = editLostAction;
        this.editFoundAction = editFoundAction;
    }

    public Parent createPage() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + UIStyles.BACKGROUND_COLOR + ";");
        root.setLeft(createSidebar());

        VBox content = new VBox(22);
        content.setPadding(new Insets(30));
        Label title = new Label("My Reports");
        title.setStyle("-fx-font-size: 28px;-fx-font-weight: bold;-fx-text-fill: #0F172A;");
        Label subtitle = new Label("Manage and track all your lost and found reports.");
        subtitle.setStyle("-fx-font-size: 14px;-fx-text-fill: #64748B;");
        HBox statistics = createStatistics();
        HBox filters = createFilters();
        countLabel = new Label("Showing 0 reports");
        countLabel.setStyle("-fx-font-size: 12px;-fx-text-fill: #64748B;");
        reportsContainer = new VBox(15);
        ScrollPane scrollPane = new ScrollPane(reportsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent;-fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        content.getChildren().addAll(title, subtitle, statistics, filters, countLabel, scrollPane);
        root.setCenter(content);
        loadReports();
        return root;
    }

    private VBox createSidebar() {
        return Sidebar.create(dashboardAction, lostAction, foundAction, browseAction,
                smartMatchingAction, reportsAction, claimsAction, notificationsAction,
                profileAction, logoutAction);
    }

    private HBox createStatistics() {
        VBox total = createStatCard("Total Reports", "#2563EB");
        VBox lost = createStatCard("Lost Reports", "#DC2626");
        VBox found = createStatCard("Found Reports", "#16A34A");
        totalValue = (Label) total.getUserData();
        lostValue = (Label) lost.getUserData();
        foundValue = (Label) found.getUserData();
        HBox cards = new HBox(15, total, lost, found);
        cards.setAlignment(Pos.CENTER_LEFT);
        return cards;
    }

    private VBox createStatCard(String title, String color) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 13px;-fx-text-fill: #64748B;");
        Label valueLabel = new Label("0");
        valueLabel.setStyle("-fx-font-size: 25px;-fx-font-weight: bold;-fx-text-fill: " + color + ";");
        VBox card = new VBox(10, titleLabel, valueLabel);
        card.setPadding(new Insets(20));
        card.setPrefWidth(240);
        card.setStyle("-fx-background-color: white;-fx-background-radius: 12;-fx-border-color: #E2E8F0;-fx-border-radius: 12;");
        card.setUserData(valueLabel);
        return card;
    }

    private HBox createFilters() {
        Label label = new Label("Filter:");
        label.setStyle("-fx-font-weight: bold;-fx-font-size: 14px;");
        filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All Reports", "Lost Reports", "Found Reports");
        filterBox.setValue("All Reports");
        filterBox.setPrefWidth(180);
        filterBox.setOnAction(e -> loadReports());
        Button refresh = new Button("Refresh");
        UIStyles.styleButton(refresh);
        refresh.setOnAction(e -> loadReports());
        HBox row = new HBox(12, label, filterBox, refresh);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void loadReports() {
        if (reportsContainer == null) return;
        reportsContainer.getChildren().clear();
        try {
            List<LostReport> lost = new ArrayList<>();
            List<FoundReport> found = new ArrayList<>();
            String filter = filterBox.getValue();
            if ("All Reports".equals(filter) || "Lost Reports".equals(filter))
                lost = lostReportService.getMyReports(user.getUserID());
            if ("All Reports".equals(filter) || "Found Reports".equals(filter))
                found = foundReportService.getMyReports(user.getUserID());

            totalValue.setText(String.valueOf(lost.size() + found.size()));
            lostValue.setText(String.valueOf(lost.size()));
            foundValue.setText(String.valueOf(found.size()));

            int displayed = 0;
            for (LostReport report : lost) {
                Item item = getItem(report.getItemID());
                if (item != null) { reportsContainer.getChildren().add(createLostCard(report, item)); displayed++; }
            }
            for (FoundReport report : found) {
                Item item = getItem(report.getItemID());
                if (item != null) { reportsContainer.getChildren().add(createFoundCard(report, item)); displayed++; }
            }
            countLabel.setText("Showing " + displayed + " reports");
            if (displayed == 0) showEmptyState();
        } catch (Exception e) {
            showError("Could not load reports", e);
        }
    }

    private VBox createLostCard(LostReport report, Item item) {
        VBox card = createBaseCard();
        HBox top = new HBox(createBadge("LOST REPORT", "#FEE2E2", "#B91C1C"),
                new Region(), createStatusBadge(item.getCurrentStatus()));
        HBox.setHgrow(top.getChildren().get(1), Priority.ALWAYS);
        Label name = createItemTitle(item.getItemName());
        GridPane details = createDetailsGrid();
        addDetail(details, 0, "Category", categoryName(item.getCategoryID()));
        addDetail(details, 1, "Color", safe(item.getColor()));
        addDetail(details, 2, "Brand", safe(item.getBrand()));
        addDetail(details, 3, "Last Seen", locationName(report.getLastSeenLocationID()));
        addDetail(details, 4, "Lost Date", formatDate(report.getLostDate()));
        addDetail(details, 5, "Report ID", String.valueOf(report.getLostReportID()));
        Label desc = createDescription(report.getAdditionalDetails());
        Button edit = new Button("Edit Report");
        UIStyles.styleButton(edit);
        edit.setOnAction(e -> {
            if (editLostAction != null) editLostAction.accept(report);
            else showInformation("Edit Report", "Edit page callback is not connected in MainApp.");
        });
        HBox actions = new HBox(edit); actions.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(top, name, details, desc, actions);
        return card;
    }

    private VBox createFoundCard(FoundReport report, Item item) {
        VBox card = createBaseCard();
        HBox top = new HBox(createBadge("FOUND REPORT", "#DCFCE7", "#15803D"),
                new Region(), createStatusBadge(item.getCurrentStatus()));
        HBox.setHgrow(top.getChildren().get(1), Priority.ALWAYS);
        Label name = createItemTitle(item.getItemName());
        GridPane details = createDetailsGrid();
        addDetail(details, 0, "Category", categoryName(item.getCategoryID()));
        addDetail(details, 1, "Color", safe(item.getColor()));
        addDetail(details, 2, "Brand", safe(item.getBrand()));
        addDetail(details, 3, "Found At", locationName(report.getFoundLocationID()));
        addDetail(details, 4, "Found Date", formatDate(report.getFoundDate()));
        addDetail(details, 5, "Report ID", String.valueOf(report.getFoundReportID()));
        addDetail(details, 6, "Handed To Admin", report.isHandedToAdmin() ? "Yes" : "No");
        Button edit = new Button("Edit Report");
        UIStyles.styleButton(edit);
        edit.setOnAction(e -> {
            if (editFoundAction != null) editFoundAction.accept(report);
            else showInformation("Edit Report", "Edit page callback is not connected in MainApp.");
        });
        HBox actions = new HBox(edit); actions.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(top, name, details, actions);
        return card;
    }

    private VBox createBaseCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white;-fx-background-radius: 14;-fx-border-color: #E2E8F0;-fx-border-radius: 14;");
        return card;
    }

    private Label createItemTitle(String text) {
        Label l = new Label(safe(text));
        l.setStyle("-fx-font-size: 19px;-fx-font-weight: bold;-fx-text-fill: #0F172A;");
        return l;
    }

    private Label createBadge(String text, String bg, String fg) {
        Label l = new Label(text);
        l.setPadding(new Insets(6, 10, 6, 10));
        l.setStyle("-fx-background-color: " + bg + ";-fx-text-fill: " + fg + ";-fx-font-weight: bold;-fx-font-size: 11px;-fx-background-radius: 20;");
        return l;
    }

    private Label createStatusBadge(String status) {
        String bg = "#E2E8F0", fg = "#334155";
        if ("Lost".equalsIgnoreCase(status)) { bg = "#FEE2E2"; fg = "#B91C1C"; }
        else if ("Found".equalsIgnoreCase(status)) { bg = "#DCFCE7"; fg = "#15803D"; }
        else if ("Claimed".equalsIgnoreCase(status)) { bg = "#FEF3C7"; fg = "#B45309"; }
        else if ("Returned".equalsIgnoreCase(status)) { bg = "#DBEAFE"; fg = "#1D4ED8"; }
        return createBadge(safe(status), bg, fg);
    }

    private GridPane createDetailsGrid() {
        GridPane g = new GridPane(); g.setHgap(35); g.setVgap(12); g.setPadding(new Insets(5, 0, 5, 0)); return g;
    }

    private void addDetail(GridPane grid, int index, String title, String value) {
        VBox box = new VBox(4);
        Label t = new Label(title); t.setStyle("-fx-font-size: 11px;-fx-text-fill: #94A3B8;");
        Label v = new Label(safe(value)); v.setStyle("-fx-font-size: 13px;-fx-font-weight: bold;-fx-text-fill: #334155;");
        box.getChildren().addAll(t, v); grid.add(box, index % 2, index / 2);
    }

    private Label createDescription(String text) {
        Label l = new Label("Details: " + safe(text)); l.setWrapText(true);
        l.setStyle("-fx-font-size: 12px;-fx-text-fill: #64748B;"); return l;
    }

    private Item getItem(int id) {
        return tx.execute(c -> itemDAO.findById(c, id).orElse(null));
    }
    private String categoryName(int id) {
        return tx.execute(c -> categoryDAO.findById(c, id).map(Category::getCategoryName).orElse("Unknown Category"));
    }
    private String locationName(int id) {
        return tx.execute(c -> locationDAO.findById(c, id).map(Location::getLocationName).orElse("Unknown Location"));
    }

    private void showEmptyState() {
        Label icon = new Label("📭"); icon.setStyle("-fx-font-size: 45px;");
        Label title = new Label("No Reports Found"); title.setStyle("-fx-font-size: 20px;-fx-font-weight: bold;-fx-text-fill: #334155;");
        Label msg = new Label("You haven't submitted any reports yet."); msg.setStyle("-fx-text-fill: #64748B;-fx-font-size: 13px;");
        VBox empty = new VBox(12, icon, title, msg); empty.setAlignment(Pos.CENTER); empty.setPadding(new Insets(60));
        reportsContainer.getChildren().add(empty);
    }

    private String safe(String s) { return s == null || s.isBlank() ? "Not specified" : s; }
    private String formatDate(LocalDate d) { return d == null ? "Not specified" : d.toString(); }

    private void showInformation(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(title); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }
    private void showError(String title, Exception e) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle(title); a.setHeaderText(title);
        a.setContentText(e.getMessage() == null ? "An unexpected error occurred." : e.getMessage()); a.showAndWait();
    }
}
