         package gui.pages;

import Service.AdminService;
import Service.AuthService;
import Service.AdminService.UserSummary;

import gui.components.AdminSidebar;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminUsersPage {

    private final Stage stage;
    private final AuthService.AuthResult admin;
    private final AdminService adminService;

    private final Runnable dashboardAction;
    private final Runnable dataViewerAction;
    private final Runnable logoutAction;

    private TableView<UserSummary> usersTable;
    private Label statusLabel;

    private final ObservableList<UserSummary> users =
            FXCollections.observableArrayList();

    public AdminUsersPage(
            Stage stage,
            AuthService.AuthResult admin,
            AdminService adminService,
            Runnable dashboardAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        this.stage = stage;
        this.admin = admin;
        this.adminService = adminService;
        this.dashboardAction = dashboardAction;
        this.dataViewerAction = dataViewerAction;
        this.logoutAction = logoutAction;
    }

    public void show() {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: #F8FAFC;"
        );

        root.setLeft(
                AdminSidebar.create(
                        dashboardAction,
                        null,
                        dataViewerAction,
                        logoutAction
                )
        );

        VBox content = new VBox(20);

        content.setPadding(new Insets(30));

        Label title = new Label("Manage Users");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1E293B;"
        );

        Label subtitle = new Label(
                "View, activate and deactivate university accounts."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748B;"
        );

        VBox header = new VBox(
                8,
                title,
                subtitle
        );

        Button refreshButton = new Button("Refresh");
        Button activateButton = new Button("Activate User");
        Button deactivateButton = new Button("Deactivate User");

        refreshButton.setStyle(buttonStyle("#2563EB"));
        activateButton.setStyle(buttonStyle("#16A34A"));
        deactivateButton.setStyle(buttonStyle("#DC2626"));

        refreshButton.setOnAction(e -> loadUsers());

        activateButton.setOnAction(e -> activateSelectedUser());

        deactivateButton.setOnAction(e -> deactivateSelectedUser());

        HBox actions = new HBox(
                12,
                refreshButton,
                activateButton,
                deactivateButton
        );

        actions.setAlignment(Pos.CENTER_LEFT);

        createUsersTable();

        statusLabel = new Label("Ready");

        statusLabel.setStyle(
                "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 13px;"
        );

        VBox tableContainer = new VBox(12, usersTable);

        tableContainer.setPadding(new Insets(15));

        tableContainer.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 10;"
        );

        VBox.setVgrow(tableContainer, Priority.ALWAYS);
        VBox.setVgrow(usersTable, Priority.ALWAYS);

        content.getChildren().addAll(
                header,
                actions,
                tableContainer,
                statusLabel
        );

        root.setCenter(content);

        stage.setScene(new Scene(root, 1200, 750));

        stage.setTitle("Admin - Manage Users");

        stage.show();

        loadUsers();
    }

    private void createUsersTable() {

        usersTable = new TableView<>();

        usersTable.setItems(users);

        TableColumn<UserSummary, Number> idColumn =
                new TableColumn<>("User ID");

        idColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getUserID()
                )
        );

        TableColumn<UserSummary, String> nameColumn =
                new TableColumn<>("Full Name");

        nameColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getFullName()
                )
        );

        TableColumn<UserSummary, String> emailColumn =
                new TableColumn<>("Email");

        emailColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getEmail()
                )
        );

        TableColumn<UserSummary, String> phoneColumn =
                new TableColumn<>("Phone");

        phoneColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPhone() == null
                                ? "-"
                                : data.getValue().getPhone()
                )
        );

        TableColumn<UserSummary, Number> roleColumn =
                new TableColumn<>("Role ID");

        roleColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getRoleID()
                )
        );

        TableColumn<UserSummary, String> statusColumn =
                new TableColumn<>("Account Status");

        statusColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().isActive()
                                ? "Active"
                                : "Inactive"
                )
        );

        TableColumn<UserSummary, String> dateColumn =
                new TableColumn<>("Created At");

        dateColumn.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getCreatedAt())
                )
        );

        usersTable.getColumns().addAll(
                idColumn,
                nameColumn,
                emailColumn,
                phoneColumn,
                roleColumn,
                statusColumn,
                dateColumn
        );

        usersTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        usersTable.setPlaceholder(
                new Label("No users found.")
        );
    }

    private void loadUsers() {

        try {

            users.clear();

            users.addAll(
                    adminService.getAllUsers(
                            admin.getUserID()
                    )
            );

            statusLabel.setText(
                    "Total Users: " + users.size()
            );

        } catch (Exception e) {

            showError(
                    "Failed to load users",
                    getErrorMessage(e)
            );
        }
    }

    private void activateSelectedUser() {

        UserSummary selectedUser =
                usersTable.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {
            showWarning("Please select a user first.");
            return;
        }

        if (selectedUser.isActive()) {
            showWarning("This account is already active.");
            return;
        }

        try {

            adminService.activateUser(
                    admin.getUserID(),
                    selectedUser.getUserID()
            );

            statusLabel.setText(
                    "User activated successfully."
            );

            loadUsers();

        } catch (Exception e) {

            showError(
                    "Activation Failed",
                    getErrorMessage(e)
            );
        }
    }

    private void deactivateSelectedUser() {

        UserSummary selectedUser =
                usersTable.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {
            showWarning("Please select a user first.");
            return;
        }

        if (!selectedUser.isActive()) {
            showWarning("This account is already inactive.");
            return;
        }

        if (selectedUser.getUserID() == admin.getUserID()) {
            showWarning("You cannot deactivate your own account.");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Deactivate User");

        confirmation.setHeaderText(
                "Confirm Account Deactivation"
        );

        confirmation.setContentText(
                "Are you sure you want to deactivate " +
                        selectedUser.getFullName() + "?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    adminService.deactivateUser(
                            admin.getUserID(),
                            selectedUser.getUserID()
                    );

                    statusLabel.setText(
                            "User deactivated successfully."
                    );

                    loadUsers();

                } catch (Exception e) {

                    showError(
                            "Deactivation Failed",
                            getErrorMessage(e)
                    );
                }
            }
        });
    }

    private String buttonStyle(String color) {

        return
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 18 10 18;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;";
    }

    private String getErrorMessage(Throwable e) {

        Throwable cause = e;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        return cause.getMessage() == null
                ? "An unexpected error occurred."
                : cause.getMessage();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Warning");

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
