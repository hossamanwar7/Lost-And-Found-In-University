         package gui.pages;

import Service.AdminService;
import Service.AuthService;

import gui.components.AdminSidebar;
import gui.components.UIStyles;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import java.util.Map;

public class AdminDashboardPage {

    private final Stage stage;

    private final AuthService.AuthResult admin;

    private final AdminService adminService;

    private final Runnable usersAction;
    private final Runnable claimsAction;
    private final Runnable reportsAction;
    private final Runnable dataViewerAction;
    private final Runnable logoutAction;

    private GridPane statisticsGrid;

    // OLD CONSTRUCTOR - COMPATIBILITY

    public AdminDashboardPage(
            Stage stage,
            AuthService.AuthResult admin,
            AdminService adminService,
            Runnable usersAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        this(
                stage,
                admin,
                adminService,
                usersAction,
                null,
                null,
                dataViewerAction,
                logoutAction
        );
    }

    // CONSTRUCTOR WITH CLAIMS MANAGEMENT

    public AdminDashboardPage(
            Stage stage,
            AuthService.AuthResult admin,
            AdminService adminService,
            Runnable usersAction,
            Runnable claimsAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        this(
                stage,
                admin,
                adminService,
                usersAction,
                claimsAction,
                null,
                dataViewerAction,
                logoutAction
        );
    }

    // NEW CONSTRUCTOR - WITH REPORTS MANAGEMENT

    public AdminDashboardPage(
            Stage stage,
            AuthService.AuthResult admin,
            AdminService adminService,
            Runnable usersAction,
            Runnable claimsAction,
            Runnable reportsAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        this.stage = stage;
        this.admin = admin;
        this.adminService = adminService;

        this.usersAction = usersAction;
        this.claimsAction = claimsAction;
        this.reportsAction = reportsAction;
        this.dataViewerAction = dataViewerAction;
        this.logoutAction = logoutAction;
    }

    public void show() {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: " +
                        UIStyles.BACKGROUND_COLOR + ";"
        );

        root.setLeft(createSidebar());
        root.setCenter(createContent());

        Scene scene = new Scene(root, 1200, 750);

        stage.setScene(scene);
        stage.setTitle("Admin Dashboard");
        stage.show();

        loadStatistics();
    }

    private VBox createSidebar() {

        return AdminSidebar.create(
                this::refreshDashboard,
                usersAction,
                claimsAction,
                reportsAction,
                dataViewerAction,
                logoutAction
        );
    }

    private VBox createContent() {

        VBox content = new VBox(25);

        content.setPadding(new Insets(30));

        Label title = new Label("Admin Dashboard");

        title.setStyle(
                "-fx-font-size: 30px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        UIStyles.DARK_COLOR + ";"
        );

        Label welcome = new Label(
                "Welcome back, " + admin.getFullName()
        );

        welcome.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-text-fill: #64748B;"
        );

        VBox header = new VBox(8, title, welcome);

        Label statisticsTitle =
                new Label("System Statistics");

        statisticsTitle.setStyle(
                "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        UIStyles.DARK_COLOR + ";"
        );

        statisticsGrid = new GridPane();

        statisticsGrid.setHgap(20);
        statisticsGrid.setVgap(20);

        // REFRESH BUTTON

        Button refreshButton =
                new Button("Refresh Statistics");

        UIStyles.styleSecondaryButton(refreshButton);

        refreshButton.setOnAction(
                event -> loadStatistics()
        );

        // USERS BUTTON

        Button usersButton =
                new Button("Manage Users");

        UIStyles.styleButton(usersButton);

        usersButton.setOnAction(event -> {

            if (usersAction != null) {
                usersAction.run();
            }

        });

        // CLAIMS BUTTON

        Button claimsButton =
                new Button("Claims Management");

        UIStyles.styleButton(claimsButton);

        claimsButton.setOnAction(event -> {

            if (claimsAction != null) {
                claimsAction.run();
            }

        });

        // REPORTS BUTTON

        Button reportsButton =
                new Button("Reports Management");

        UIStyles.styleButton(reportsButton);

        reportsButton.setOnAction(event -> {

            if (reportsAction != null) {
                reportsAction.run();
            }

        });

        // DATA VIEWER BUTTON

        Button dataViewerButton =
                new Button("Open Admin Data Viewer");

        UIStyles.styleButton(dataViewerButton);

        dataViewerButton.setOnAction(event -> {

            if (dataViewerAction != null) {
                dataViewerAction.run();
            }

        });

        // ACTION BUTTONS

        HBox buttons = new HBox(
                15,
                refreshButton,
                usersButton,
                claimsButton,
                reportsButton,
                dataViewerButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(
                header,
                statisticsTitle,
                statisticsGrid,
                buttons
        );

        return content;
    }

    private void loadStatistics() {

        try {

            Map<String, Integer> statistics =
                    adminService.getStatistics(
                            admin.getUserID()
                    );

            statisticsGrid.getChildren().clear();

            int column = 0;
            int row = 0;

            for (Map.Entry<String, Integer> entry
                    : statistics.entrySet()) {

                VBox card = createStatisticCard(
                        entry.getKey(),
                        entry.getValue()
                );

                statisticsGrid.add(
                        card,
                        column,
                        row
                );

                column++;

                if (column == 3) {
                    column = 0;
                    row++;
                }
            }

        } catch (Exception e) {

            showError(
                    "Statistics Error",
                    getErrorMessage(e)
            );
        }
    }

    private VBox createStatisticCard(
            String title,
            int value
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-text-fill: #64748B;" +
                        "-fx-font-weight: bold;"
        );

        Label valueLabel =
                new Label(String.valueOf(value));

        valueLabel.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " +
                        UIStyles.PRIMARY_COLOR + ";"
        );

        VBox card = new VBox(
                15,
                titleLabel,
                valueLabel
        );

        card.setPadding(new Insets(25));

        card.setPrefWidth(270);
        card.setPrefHeight(140);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 12;"
        );

        return card;
    }

    private void refreshDashboard() {

        loadStatistics();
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

    private void showError(
            String title,
            String message
    ) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
