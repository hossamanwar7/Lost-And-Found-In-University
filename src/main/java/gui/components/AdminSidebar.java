         package gui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class AdminSidebar {

    private AdminSidebar() {
    }

    // OLD VERSION - COMPATIBILITY
    public static VBox create(
            Runnable dashboardAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        return create(
                dashboardAction,
                null,
                null,
                null,
                dataViewerAction,
                logoutAction
        );
    }

    // VERSION WITH MANAGE USERS
    public static VBox create(
            Runnable dashboardAction,
            Runnable usersAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        return create(
                dashboardAction,
                usersAction,
                null,
                null,
                dataViewerAction,
                logoutAction
        );
    }

    // VERSION WITH CLAIMS MANAGEMENT
    public static VBox create(
            Runnable dashboardAction,
            Runnable usersAction,
            Runnable claimsAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        return create(
                dashboardAction,
                usersAction,
                claimsAction,
                null,
                dataViewerAction,
                logoutAction
        );
    }

    // NEW VERSION - WITH REPORTS MANAGEMENT
    public static VBox create(
            Runnable dashboardAction,
            Runnable usersAction,
            Runnable claimsAction,
            Runnable reportsAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        VBox sidebar = new VBox(12);

        sidebar.setPrefWidth(UIStyles.SIDEBAR_WIDTH);
        sidebar.setMinWidth(200);
        sidebar.setMaxHeight(Double.MAX_VALUE);

        sidebar.setPadding(
                new Insets(20, 12, 15, 12)
        );

        sidebar.setStyle(
                "-fx-background-color: " +
                        UIStyles.DARK_COLOR + ";"
        );

        // LOGO

        Label appTitle = new Label("Lost & Found");

        appTitle.setStyle(
                "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label universityLabel =
                new Label("University System");

        universityLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #A5B4FC;"
        );

        Label adminLabel = new Label("ADMIN PANEL");

        adminLabel.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #818CF8;"
        );

        VBox logoBox = new VBox(
                5,
                appTitle,
                universityLabel,
                adminLabel
        );

        logoBox.setPadding(
                new Insets(0, 0, 15, 8)
        );

        Separator separator = new Separator();

        // MENU LABEL

        Label menuLabel = new Label("ADMIN MENU");

        menuLabel.setStyle(
                "-fx-text-fill: #A5B4FC;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        // MENU BUTTONS

        Button dashboardButton =
                createButton(
                        "Admin Dashboard",
                        dashboardAction
                );

        Button usersButton =
                createButton(
                        "Manage Users",
                        usersAction
                );

        Button claimsButton =
                createButton(
                        "Claims Management",
                        claimsAction
                );

        Button reportsButton =
                createButton(
                        "Reports Management",
                        reportsAction
                );

        Button dataViewerButton =
                createButton(
                        "Manage Data",
                        dataViewerAction
                );

        // SCROLLABLE MENU

        VBox menuContent = new VBox(
                10,
                menuLabel,
                dashboardButton,
                usersButton,
                claimsButton,
                reportsButton,
                dataViewerButton
        );

        menuContent.setPadding(
                new Insets(12, 0, 12, 0)
        );

        menuContent.setFillWidth(true);

        ScrollPane menuScroll = new ScrollPane(menuContent);

        menuScroll.setFitToWidth(true);
        menuScroll.setFitToHeight(false);

        menuScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        menuScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        menuScroll.setPannable(true);

        menuScroll.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background: transparent;" +
                        "-fx-border-color: transparent;"
        );

        VBox.setVgrow(menuScroll, Priority.ALWAYS);

        // LOGOUT BUTTON

        Button logoutButton = new Button("Logout");

        logoutButton.setMaxWidth(Double.MAX_VALUE);
        logoutButton.setMinHeight(42);
        logoutButton.setPrefHeight(42);

        String logoutStyle =
                "-fx-background-color: #991B1B;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 12;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;";

        String logoutHoverStyle =
                "-fx-background-color: #B91C1C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 12;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;";

        logoutButton.setStyle(logoutStyle);

        logoutButton.setOnMouseEntered(event ->
                logoutButton.setStyle(logoutHoverStyle)
        );

        logoutButton.setOnMouseExited(event ->
                logoutButton.setStyle(logoutStyle)
        );

        logoutButton.setOnAction(event -> {

            if (logoutAction != null) {
                logoutAction.run();
            }

        });

        // ADD COMPONENTS

        sidebar.getChildren().addAll(
                logoBox,
                separator,
                menuScroll,
                logoutButton
        );

        return sidebar;
    }

    private static Button createButton(
            String text,
            Runnable action
    ) {

        Button button = new Button(text);

        UIStyles.styleSidebarButton(button);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(event -> {

            if (action != null) {
                action.run();
            }

        });

        return button;
    }
}
