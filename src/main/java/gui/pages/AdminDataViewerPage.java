package gui.pages;

import Service.AdminService;
import Service.AuthService;

import dao.AdminDAO;

import gui.components.AdminSidebar;
import gui.components.UIStyles;

import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;

import javafx.scene.Scene;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

public class AdminDataViewerPage {

    private final Stage stage;

    private final AuthService.AuthResult admin;

    private final AdminService adminService;

    private final Runnable dashboardAction;

    // Kept to maintain compatibility with the current MainApp constructor call.
    private final Runnable lostAction;
    private final Runnable foundAction;
    private final Runnable browseAction;
    private final Runnable smartMatchingAction;
    private final Runnable reportsAction;
    private final Runnable claimsAction;
    private final Runnable notificationsAction;
    private final Runnable profileAction;

    private final Runnable logoutAction;

    private ComboBox<String> tableComboBox;

    private TableView<Map<String, Object>> tableView;

    private Label statusLabel;

    public AdminDataViewerPage(
            Stage stage,
            AuthService.AuthResult admin,
            AdminService adminService,
            Runnable dashboardAction,
            Runnable lostAction,
            Runnable foundAction,
            Runnable browseAction,
            Runnable smartMatchingAction,
            Runnable reportsAction,
            Runnable claimsAction,
            Runnable notificationsAction,
            Runnable profileAction,
            Runnable logoutAction
    ) {

        this.stage = stage;

        this.admin = admin;

        this.adminService = adminService;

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
    }

    // =========================================
    // SHOW PAGE
    // =========================================

    public void show() {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: " +
                        UIStyles.BACKGROUND_COLOR + ";"
        );

        root.setLeft(createSidebar());

        root.setCenter(createContent());

        Scene scene = new Scene(
                root,
                1250,
                750
        );

        stage.setScene(scene);

        stage.setTitle("Admin Data Viewer");

        stage.show();

        loadAllowedTables();
    }

    // =========================================
    // ADMIN SIDEBAR
    // =========================================

    private VBox createSidebar() {

        return AdminSidebar.create(

                dashboardAction,

                this::refreshCurrentTable,

                logoutAction
        );
    }

    // =========================================
    // CONTENT
    // =========================================

    private VBox createContent() {

        VBox content = new VBox(20);

        content.setPadding(
                new Insets(30)
        );

        // PAGE TITLE

        Label title =
                new Label("Admin Data Viewer");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        UIStyles.DARK_COLOR + ";"
        );

        // DESCRIPTION

        Label description =
                new Label(
                        "View database records and table information."
                );

        description.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748B;"
        );

        // TABLE COMBO BOX

        tableComboBox = new ComboBox<>();

        tableComboBox.setPrefWidth(250);

        tableComboBox.setPromptText(
                "Select Database Table"
        );

        // VIEW DATA BUTTON

        Button loadButton =
                new Button("View Data");

        UIStyles.styleButton(loadButton);

        loadButton.setOnAction(
                event -> loadSelectedTable()
        );

        // REFRESH BUTTON

        Button refreshButton =
                new Button("Refresh");

        UIStyles.styleSecondaryButton(refreshButton);

        refreshButton.setOnAction(
                event -> refreshCurrentTable()
        );

        HBox controls = new HBox(
                15,
                tableComboBox,
                loadButton,
                refreshButton
        );

        // TABLE VIEW

        tableView = new TableView<>();

        tableView.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        tableView.setPlaceholder(
                new Label("Select a table to view its data.")
        );

        // STATUS LABEL

        statusLabel =
                new Label("Ready");

        statusLabel.setStyle(
                "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 12px;"
        );

        content.getChildren().addAll(
                title,
                description,
                controls,
                tableView,
                statusLabel
        );

        VBox.setVgrow(
                tableView,
                javafx.scene.layout.Priority.ALWAYS
        );

        return content;
    }

    // =========================================
    // LOAD ALLOWED TABLES
    // =========================================

    private void loadAllowedTables() {

        try {

            List<String> tables =
                    adminService.getAllowedTables(
                            admin.getUserID()
                    );

            tableComboBox.setItems(
                    FXCollections.observableArrayList(
                            tables
                    )
            );

            statusLabel.setText(
                    "Available tables: " + tables.size()
            );

        } catch (Exception e) {

            showError(
                    "Authorization Error",
                    getErrorMessage(e)
            );
        }
    }

    // =========================================
    // LOAD SELECTED TABLE
    // =========================================

    private void loadSelectedTable() {

        String tableName =
                tableComboBox.getValue();

        if (tableName == null ||
                tableName.isBlank()) {

            showInformation(
                    "Select Table",
                    "Please select a database table first."
            );

            return;
        }

        try {

            AdminDAO.TableData data =
                    adminService.getTableData(
                            admin.getUserID(),
                            tableName
                    );

            displayTableData(data);

            statusLabel.setText(
                    "Table: " + data.getTableName() +
                            " | Rows: " + data.getRows().size()
            );

        } catch (Exception e) {

            showError(
                    "Data Viewer Error",
                    getErrorMessage(e)
            );
        }
    }

    // =========================================
    // REFRESH CURRENT TABLE
    // =========================================

    private void refreshCurrentTable() {

        String selectedTable = tableComboBox.getValue();

        if (selectedTable == null ||
                selectedTable.isBlank()) {

            loadAllowedTables();

            return;
        }

        loadSelectedTable();
    }

    // =========================================
    // DISPLAY TABLE DATA
    // =========================================

    private void displayTableData(
            AdminDAO.TableData data
    ) {

        tableView.getColumns().clear();

        tableView.getItems().clear();

        for (String columnName : data.getColumns()) {

            TableColumn<Map<String, Object>, String> column =
                    new TableColumn<>(columnName);

            column.setCellValueFactory(
                    cellData -> {

                        Object value =
                                cellData.getValue().get(
                                        columnName
                                );

                        String text =
                                value == null
                                        ? ""
                                        : value.toString();

                        return new ReadOnlyStringWrapper(
                                text
                        );
                    }
            );

            column.setMinWidth(120);

            tableView.getColumns().add(column);
        }

        ObservableList<Map<String, Object>> rows =
                FXCollections.observableArrayList(
                        data.getRows()
                );

        tableView.setItems(rows);
    }

    // =========================================
    // INFORMATION ALERT
    // =========================================

    private void showInformation(
            String title,
            String message
    ) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }

    // =========================================
    // ERROR ALERT
    // =========================================

    private void showError(
            String title,
            String message
    ) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }

    // =========================================
    // ERROR MESSAGE
    // =========================================

    private String getErrorMessage(Throwable e) {

        Throwable cause = e;

        while (cause.getCause() != null) {

            cause = cause.getCause();
        }

        return cause.getMessage() == null
                ? "An unexpected error occurred."
                : cause.getMessage();
    }
}