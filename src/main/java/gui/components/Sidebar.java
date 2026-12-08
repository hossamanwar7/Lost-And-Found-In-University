package gui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class Sidebar {

    private Sidebar() {
    }

    public static VBox create(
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

        VBox logoBox = new VBox(
                5,
                appTitle,
                universityLabel
        );

        logoBox.setPadding(
                new Insets(0, 0, 15, 8)
        );

        Separator separator = new Separator();

        // MENU LABEL

        Label menuLabel = new Label("MAIN MENU");

        menuLabel.setStyle(
                "-fx-text-fill: #A5B4FC;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        // MENU BUTTONS

        Button dashboardButton =
                createButton("Dashboard", dashboardAction);

        Button lostButton =
                createButton("Report Lost Item", lostAction);

        Button foundButton =
                createButton("Report Found Item", foundAction);

        Button browseButton =
                createButton("Browse Items", browseAction);

        Button smartMatchingButton =
                createButton("Smart Matching", smartMatchingAction);

        Button reportsButton =
                createButton("My Reports", reportsAction);

        Button claimsButton =
                createButton("My Claims", claimsAction);

        Button notificationsButton =
                createButton("Notifications", notificationsAction);

        Button profileButton =
                createButton("My Profile", profileAction);

        // SCROLLABLE MENU

        VBox menuContent = new VBox(
                10,
                menuLabel,
                dashboardButton,
                lostButton,
                foundButton,
                browseButton,
                smartMatchingButton,
                reportsButton,
                claimsButton,
                notificationsButton,
                profileButton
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

        logoutButton.setStyle(
                "-fx-background-color: #991B1B;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 12;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        logoutButton.setOnMouseEntered(event ->
                logoutButton.setStyle(
                        "-fx-background-color: #B91C1C;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: CENTER_LEFT;" +
                                "-fx-padding: 12;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;"
                )
        );

        logoutButton.setOnMouseExited(event ->
                logoutButton.setStyle(
                        "-fx-background-color: #991B1B;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: CENTER_LEFT;" +
                                "-fx-padding: 12;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;"
                )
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