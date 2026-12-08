         package gui.pages;

import Controller.ReportController;
import model.LostReport;
import model.FoundReport;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class AdminReportsPage {

    private final Stage stage;
    private final ReportController reportController;

    private final Runnable dashboardAction;
    private final Runnable usersAction;
    private final Runnable claimsAction;
    private final Runnable dataViewerAction;
    private final Runnable logoutAction;

    private final BorderPane root = new BorderPane();

    private final TabPane tabPane = new TabPane();

    private final TableView<LostReport> lostTable = new TableView<>();
    private final TableView<FoundReport> foundTable = new TableView<>();

    private final ObservableList<LostReport> lostData =
            FXCollections.observableArrayList();

    private final ObservableList<FoundReport> foundData =
            FXCollections.observableArrayList();

    private final TextField searchField = new TextField();

    private Label totalLostLabel;
    private Label totalFoundLabel;

    public AdminReportsPage(
            Stage stage,
            ReportController reportController,
            Runnable dashboardAction,
            Runnable usersAction,
            Runnable claimsAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        this.stage = stage;
        this.reportController = reportController;

        this.dashboardAction = dashboardAction;
        this.usersAction = usersAction;
        this.claimsAction = claimsAction;
        this.dataViewerAction = dataViewerAction;
        this.logoutAction = logoutAction;

        buildUI();
        loadReports();
    }

    // =====================================================
    // UI
    // =====================================================

    private void buildUI() {

        root.setStyle("-fx-background-color: #F5F3FF;");

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label title = new Label("Reports Management");
        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #312E81;"
        );

        Label subtitle = new Label(
                "Manage and monitor all lost and found reports."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #71717A;"
        );

        HBox statistics = createStatistics();

        HBox searchBar = createSearchBar();

        createLostTable();
        createFoundTable();

        Tab allTab = new Tab("All Reports");
        allTab.setClosable(false);
        allTab.setContent(createAllReportsView());

        Tab lostTab = new Tab("Lost Reports");
        lostTab.setClosable(false);
        lostTab.setContent(lostTable);

        Tab foundTab = new Tab("Found Reports");
        foundTab.setClosable(false);
        foundTab.setContent(foundTable);

        tabPane.getTabs().addAll(
                allTab,
                lostTab,
                foundTab
        );

        tabPane.setStyle(
                "-fx-background-color: white;"
        );

        content.getChildren().addAll(
                title,
                subtitle,
                statistics,
                searchBar,
                tabPane
        );

        root.setCenter(content);
        root.setLeft(createSidebar());
    }

    // =====================================================
    // SHOW PAGE
    // =====================================================

    public void show() {

        Scene scene = new Scene(root, 1200, 750);

        stage.setTitle("Admin - Reports Management");

        stage.setScene(scene);

        stage.show();
    }

    // =====================================================
    // SIDEBAR
    // =====================================================

    private VBox createSidebar() {

        VBox sidebar = new VBox(15);

        sidebar.setPrefWidth(230);
        sidebar.setPadding(new Insets(25));

        sidebar.setStyle(
                "-fx-background-color: #1E1B4B;"
        );

        Label logo = new Label("Lost & Found");
        logo.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;"
        );

        Label adminLabel = new Label("ADMIN PANEL");
        adminLabel.setStyle(
                "-fx-text-fill: #A5B4FC;" +
                        "-fx-font-size: 12px;"
        );

        Button dashboardButton =
                createSidebarButton("Dashboard");

        Button usersButton =
                createSidebarButton("Manage Users");

        Button claimsButton =
                createSidebarButton("Claims Management");

        Button dataButton =
                createSidebarButton("Manage Data");

        Button reportsButton =
                createSidebarButton("Reports Management");

        Button logoutButton =
                createSidebarButton("Logout");

        dashboardButton.setOnAction(e -> dashboardAction.run());

        usersButton.setOnAction(e -> usersAction.run());

        claimsButton.setOnAction(e -> claimsAction.run());

        dataButton.setOnAction(e -> dataViewerAction.run());

        reportsButton.setDisable(true);

        Region spacer = new Region();

        VBox.setVgrow(spacer, Priority.ALWAYS);

        logoutButton.setOnAction(e -> logoutAction.run());

        sidebar.getChildren().addAll(
                logo,
                adminLabel,
                new Separator(),
                dashboardButton,
                usersButton,
                claimsButton,
                dataButton,
                reportsButton,
                spacer,
                logoutButton
        );

        return sidebar;
    }

    private Button createSidebarButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(Pos.CENTER_LEFT);

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 12px;"
        );

        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color: #3730A3;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14px;" +
                                "-fx-padding: 12px;"
                )
        );

        button.setOnMouseExited(e -> {

            if (!button.isDisabled()) {

                button.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14px;" +
                                "-fx-padding: 12px;"
                );
            }
        });

        return button;
    }

    // =====================================================
    // STATISTICS
    // =====================================================

    private HBox createStatistics() {

        totalLostLabel = new Label("0");
        totalFoundLabel = new Label("0");

        VBox lostCard = createStatCard(
                "Total Lost Reports",
                totalLostLabel
        );

        VBox foundCard = createStatCard(
                "Total Found Reports",
                totalFoundLabel
        );

        HBox box = new HBox(20);

        box.getChildren().addAll(
                lostCard,
                foundCard
        );

        return box;
    }

    private VBox createStatCard(
            String title,
            Label value
    ) {

        Label cardTitle = new Label(title);

        cardTitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #71717A;"
        );

        value.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #6366F1;"
        );

        VBox card = new VBox(10);

        card.setPadding(new Insets(20));

        card.setPrefWidth(250);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E4E4E7;" +
                        "-fx-border-radius: 12;"
        );

        card.getChildren().addAll(
                cardTitle,
                value
        );

        return card;
    }

    // =====================================================
    // SEARCH
    // =====================================================

    private HBox createSearchBar() {

        searchField.setPromptText(
                "Search by Report ID, Item ID or User ID..."
        );

        searchField.setPrefWidth(400);

        Button searchButton =
                new Button("Search");

        Button refreshButton =
                new Button("Refresh");

        Button detailsButton =
                new Button("View Details");

        searchButton.setOnAction(e -> filterReports());

        refreshButton.setOnAction(e -> loadReports());

        detailsButton.setOnAction(e -> showSelectedDetails());

        HBox bar = new HBox(
                10,
                searchField,
                searchButton,
                refreshButton,
                detailsButton
        );

        bar.setAlignment(Pos.CENTER_LEFT);

        return bar;
    }

    // =====================================================
    // LOST TABLE
    // =====================================================

    private void createLostTable() {

        TableColumn<LostReport, Integer> idColumn =
                new TableColumn<>("Report ID");

        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getLostReportID()
                )
        );

        TableColumn<LostReport, Integer> itemColumn =
                new TableColumn<>("Item ID");

        itemColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getItemID()
                )
        );

        TableColumn<LostReport, Integer> userColumn =
                new TableColumn<>("User ID");

        userColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getUserID()
                )
        );

        TableColumn<LostReport, Integer> locationColumn =
                new TableColumn<>("Last Seen Location");

        locationColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getLastSeenLocationID()
                )
        );

        TableColumn<LostReport, LocalDate> dateColumn =
                new TableColumn<>("Lost Date");

        dateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getLostDate()
                )
        );

        TableColumn<LostReport, String> detailsColumn =
                new TableColumn<>("Additional Details");

        detailsColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getAdditionalDetails()
                )
        );

        lostTable.getColumns().addAll(
                idColumn,
                itemColumn,
                userColumn,
                locationColumn,
                dateColumn,
                detailsColumn
        );

        lostTable.setItems(lostData);

        lostTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    // =====================================================
    // FOUND TABLE
    // =====================================================

    private void createFoundTable() {

        TableColumn<FoundReport, Integer> idColumn =
                new TableColumn<>("Report ID");

        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getFoundReportID()
                )
        );

        TableColumn<FoundReport, Integer> itemColumn =
                new TableColumn<>("Item ID");

        itemColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getItemID()
                )
        );

        TableColumn<FoundReport, Integer> userColumn =
                new TableColumn<>("User ID");

        userColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getUserID()
                )
        );

        TableColumn<FoundReport, Integer> locationColumn =
                new TableColumn<>("Found Location");

        locationColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getFoundLocationID()
                )
        );

        TableColumn<FoundReport, LocalDate> dateColumn =
                new TableColumn<>("Found Date");

        dateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().getFoundDate()
                )
        );

        TableColumn<FoundReport, Boolean> handedColumn =
                new TableColumn<>("Handed To Admin");

        handedColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        data.getValue().isHandedToAdmin()
                )
        );

        foundTable.getColumns().addAll(
                idColumn,
                itemColumn,
                userColumn,
                locationColumn,
                dateColumn,
                handedColumn
        );

        foundTable.setItems(foundData);

        foundTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    // =====================================================
    // ALL REPORTS VIEW
    // =====================================================

    private VBox createAllReportsView() {

        VBox box = new VBox(15);

        Label info = new Label(
                "Select Lost Reports or Found Reports tabs to view their data."
        );

        Button lostButton =
                new Button("View Lost Reports");

        Button foundButton =
                new Button("View Found Reports");

        lostButton.setOnAction(e ->
                tabPane.getSelectionModel().select(1)
        );

        foundButton.setOnAction(e ->
                tabPane.getSelectionModel().select(2)
        );

        box.setPadding(new Insets(25));

        box.getChildren().addAll(
                info,
                lostButton,
                foundButton
        );

        return box;
    }

    // =====================================================
    // LOAD REPORTS
    // =====================================================

    private void loadReports() {

        try {

            List<LostReport> lostReports =
                    reportController.getAllLostReports();

            List<FoundReport> foundReports =
                    reportController.getAllFoundReports();

            lostData.setAll(lostReports);

            foundData.setAll(foundReports);

            totalLostLabel.setText(
                    String.valueOf(lostReports.size())
            );

            totalFoundLabel.setText(
                    String.valueOf(foundReports.size())
            );

            searchField.clear();

        } catch (Exception ex) {

            showError(
                    "Failed to Load Reports",
                    ex.getMessage()
            );
        }
    }

    // =====================================================
    // FILTER
    // =====================================================

    private void filterReports() {

        String search =
                searchField.getText()
                        .trim()
                        .toLowerCase();

        if (search.isEmpty()) {

            loadReports();

            return;
        }

        List<LostReport> allLost =
                reportController.getAllLostReports();

        List<FoundReport> allFound =
                reportController.getAllFoundReports();

        lostData.setAll(
                allLost.stream()
                        .filter(report ->
                                String.valueOf(
                                        report.getLostReportID()
                                ).contains(search)
                                        ||
                                        String.valueOf(
                                                report.getItemID()
                                        ).contains(search)
                                        ||
                                        String.valueOf(
                                                report.getUserID()
                                        ).contains(search)
                        )
                        .toList()
        );

        foundData.setAll(
                allFound.stream()
                        .filter(report ->
                                String.valueOf(
                                        report.getFoundReportID()
                                ).contains(search)
                                        ||
                                        String.valueOf(
                                                report.getItemID()
                                        ).contains(search)
                                        ||
                                        String.valueOf(
                                                report.getUserID()
                                        ).contains(search)
                        )
                        .toList()
        );
    }

    // =====================================================
    // DETAILS
    // =====================================================

    private void showSelectedDetails() {

        int selectedTab =
                tabPane.getSelectionModel().getSelectedIndex();

        if (selectedTab == 1) {

            LostReport report =
                    lostTable.getSelectionModel()
                            .getSelectedItem();

            if (report == null) {

                showError(
                        "No Report Selected",
                        "Please select a Lost Report first."
                );

                return;
            }

            showLostDetails(report);

        } else if (selectedTab == 2) {

            FoundReport report =
                    foundTable.getSelectionModel()
                            .getSelectedItem();

            if (report == null) {

                showError(
                        "No Report Selected",
                        "Please select a Found Report first."
                );

                return;
            }

            showFoundDetails(report);

        } else {

            showError(
                    "Select Report",
                    "Open Lost Reports or Found Reports tab first."
            );
        }
    }

    private void showLostDetails(LostReport report) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Lost Report Details");

        alert.setHeaderText(
                "Lost Report #" + report.getLostReportID()
        );

        alert.setContentText(
                "Item ID: " + report.getItemID() +
                        "\nUser ID: " + report.getUserID() +
                        "\nLast Seen Location ID: " +
                        report.getLastSeenLocationID() +
                        "\nLost Date: " + report.getLostDate() +
                        "\nCreated At: " + report.getCreatedAt() +
                        "\nAdditional Details: " +
                        report.getAdditionalDetails()
        );

        alert.showAndWait();
    }

    private void showFoundDetails(FoundReport report) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Found Report Details");

        alert.setHeaderText(
                "Found Report #" + report.getFoundReportID()
        );

        alert.setContentText(
                "Item ID: " + report.getItemID() +
                        "\nUser ID: " + report.getUserID() +
                        "\nFound Location ID: " +
                        report.getFoundLocationID() +
                        "\nFound Date: " + report.getFoundDate() +
                        "\nCreated At: " + report.getCreatedAt() +
                        "\nHanded To Admin: " +
                        report.isHandedToAdmin()
        );

        alert.showAndWait();
    }

    // =====================================================
    // ALERTS
    // =====================================================

    private void showError(
            String title,
            String message
    ) {

        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
