
        package gui.pages;

import Service.AuthService;
import Service.NotificationService;

import model.Notification;

import gui.components.Sidebar;
import gui.components.UIStyles;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.scene.paint.Color;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationsPage {

    private final Stage stage;
    private final AuthService.AuthResult user;
    private final NotificationService notificationService;

    private final Runnable dashboardAction;
    private final Runnable lostAction;
    private final Runnable foundAction;
    private final Runnable browseAction;
    private final Runnable smartMatchingAction;
    private final Runnable reportsAction;
    private final Runnable claimsAction;
    private final Runnable notificationsAction;
    private final Runnable profileAction;
    private final Runnable logoutAction;

    private VBox notificationsContainer;

    private Label totalLabel;
    private Label unreadLabel;

    private List<Notification> allNotifications;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy - hh:mm a");


    public NotificationsPage(
            Stage stage,
            AuthService.AuthResult user,
            NotificationService notificationService,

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
        this.user = user;
        this.notificationService = notificationService;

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


    // =========================================================
    // Main Page
    // =========================================================

    public Scene createPage() {

        BorderPane root = new BorderPane();

        root.setStyle("-fx-background-color: #F1F5F9;");

        VBox sidebar = Sidebar.create(
                dashboardAction,
                lostAction,
                foundAction,
                browseAction,
                smartMatchingAction,
                reportsAction,
                claimsAction,
                notificationsAction,
                profileAction,
                logoutAction
        );

        root.setLeft(sidebar);

        VBox content = new VBox(22);

        content.setPadding(new Insets(30));

        HBox header = createHeader();

        HBox statistics = createStatistics();

        notificationsContainer = new VBox(15);

        Label sectionTitle = new Label("Recent Notifications");

        sectionTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 20)
        );

        sectionTitle.setTextFill(Color.web("#0F172A"));

        content.getChildren().addAll(
                header,
                statistics,
                sectionTitle,
                notificationsContainer
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
                "-fx-background: #F1F5F9;" +
                        "-fx-background-color: #F1F5F9;"
        );

        root.setCenter(scrollPane);

        loadNotifications();

        return new Scene(root, 1200, 750);
    }


    // =========================================================
    // Header
    // =========================================================

    private HBox createHeader() {

        VBox titleBox = new VBox(6);

        Label title = new Label("Notifications");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 30)
        );

        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label(
                "Stay updated with your Lost & Found activities."
        );

        subtitle.setTextFill(Color.web("#64748B"));

        Button refreshButton = new Button("Refresh");

        UIStyles.styleSecondaryButton(refreshButton);

        refreshButton.setOnAction(e -> loadNotifications());

        Button markAllButton = new Button("Mark All as Read");

        UIStyles.styleButton(markAllButton);

        markAllButton.setOnAction(e -> markAllAsRead());

        titleBox.getChildren().addAll(title, subtitle);

        HBox actions = new HBox(10, refreshButton, markAllButton);

        actions.setAlignment(Pos.CENTER_RIGHT);

        HBox header = new HBox(titleBox, actions);

        header.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(titleBox, Priority.ALWAYS);

        return header;
    }


    // =========================================================
    // Statistics
    // =========================================================

    private HBox createStatistics() {

        totalLabel = new Label("0");

        unreadLabel = new Label("0");

        VBox totalCard = createStatCard(
                "Total Notifications",
                totalLabel,
                "#2563EB"
        );

        VBox unreadCard = createStatCard(
                "Unread Notifications",
                unreadLabel,
                "#DC2626"
        );

        HBox statistics = new HBox(
                15,
                totalCard,
                unreadCard
        );

        return statistics;
    }


    private VBox createStatCard(
            String title,
            Label value,
            String color
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setFont(Font.font("Arial", 13));

        titleLabel.setTextFill(Color.web("#64748B"));

        value.setFont(
                Font.font("Arial", FontWeight.BOLD, 26)
        );

        value.setTextFill(Color.web(color));

        VBox card = new VBox(12, titleLabel, value);

        card.setPadding(new Insets(20));

        card.setPrefWidth(240);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 12;"
        );

        return card;
    }


    // =========================================================
    // Load Notifications
    // =========================================================

    private void loadNotifications() {

        try {

            allNotifications =
                    notificationService.getMyNotifications(
                            user.getUserID()
                    );

            updateStatistics();

            displayNotifications();

        } catch (Exception ex) {

            showError(
                    "Failed to Load Notifications",
                    ex.getMessage()
            );
        }
    }


    // =========================================================
    // Update Statistics
    // =========================================================

    private void updateStatistics() {

        int total = allNotifications.size();

        int unread = 0;

        for (Notification notification : allNotifications) {

            if (!notification.isRead()) {
                unread++;
            }
        }

        totalLabel.setText(String.valueOf(total));

        unreadLabel.setText(String.valueOf(unread));
    }


    // =========================================================
    // Display Notifications
    // =========================================================

    private void displayNotifications() {

        notificationsContainer.getChildren().clear();

        if (allNotifications == null || allNotifications.isEmpty()) {

            showEmptyState();

            return;
        }

        for (Notification notification : allNotifications) {

            notificationsContainer.getChildren().add(
                    createNotificationCard(notification)
            );
        }
    }


    // =========================================================
    // Notification Card
    // =========================================================

    private VBox createNotificationCard(Notification notification) {

        VBox card = new VBox(13);

        card.setPadding(new Insets(20));

        String background = notification.isRead()
                ? "white"
                : "#EFF6FF";

        String border = notification.isRead()
                ? "#E2E8F0"
                : "#93C5FD";

        card.setStyle(
                "-fx-background-color: " + background + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + border + ";" +
                        "-fx-border-radius: 12;"
        );

        // Header

        HBox header = new HBox();

        VBox information = new VBox(7);

        Label title = new Label(notification.getTitle());

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 17)
        );

        title.setTextFill(Color.web("#0F172A"));

        Label date = new Label(
                notification.getCreatedAt().format(DATE_FORMAT)
        );

        date.setTextFill(Color.web("#64748B"));

        information.getChildren().addAll(title, date);

        Label status = new Label(
                notification.isRead() ? "Read" : "Unread"
        );

        status.setPadding(new Insets(6, 12, 6, 12));

        status.setFont(
                Font.font("Arial", FontWeight.BOLD, 12)
        );

        status.setStyle(
                notification.isRead()
                        ? "-fx-background-color: #E2E8F0;" +
                        "-fx-text-fill: #475569;" +
                        "-fx-background-radius: 20;"
                        : "-fx-background-color: #DBEAFE;" +
                        "-fx-text-fill: #1D4ED8;" +
                        "-fx-background-radius: 20;"
        );

        header.getChildren().addAll(information, status);

        header.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(information, Priority.ALWAYS);

        // Message

        Label message = new Label(
                notification.getMessage() == null
                        ? "No additional details."
                        : notification.getMessage()
        );

        message.setWrapText(true);

        message.setFont(Font.font("Arial", 14));

        message.setTextFill(Color.web("#475569"));

        // Item ID

        Label itemId = new Label(
                "Related Item ID: #" + notification.getItemID()
        );

        itemId.setFont(Font.font("Arial", 12));

        itemId.setTextFill(Color.web("#64748B"));

        // Actions

        HBox actions = new HBox(10);

        if (!notification.isRead()) {

            Button markReadButton = new Button("Mark as Read");

            UIStyles.styleButton(markReadButton);

            markReadButton.setOnAction(
                    e -> markAsRead(notification)
            );

            actions.getChildren().add(markReadButton);
        }

        Button deleteButton = new Button("Delete");

        deleteButton.setStyle(
                "-fx-background-color: #FEE2E2;" +
                        "-fx-text-fill: #B91C1C;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 7;" +
                        "-fx-padding: 9 16;"
        );

        deleteButton.setOnAction(
                e -> deleteNotification(notification)
        );

        actions.getChildren().add(deleteButton);

        card.getChildren().addAll(
                header,
                message,
                itemId,
                actions
        );

        return card;
    }


    // =========================================================
    // Mark One as Read
    // =========================================================

    private void markAsRead(Notification notification) {

        try {

            notificationService.markAsRead(
                    notification.getNotificationID(),
                    user.getUserID()
            );

            loadNotifications();

        } catch (Exception ex) {

            showError(
                    "Failed to Mark Notification",
                    ex.getMessage()
            );
        }
    }


    // =========================================================
    // Mark All as Read
    // =========================================================

    private void markAllAsRead() {

        try {

            int updated =
                    notificationService.markAllAsRead(
                            user.getUserID()
                    );

            loadNotifications();

            showInformation(
                    "Notifications Updated",
                    updated + " notification(s) marked as read."
            );

        } catch (Exception ex) {

            showError(
                    "Failed to Update Notifications",
                    ex.getMessage()
            );
        }
    }


    // =========================================================
    // Delete Notification
    // =========================================================

    private void deleteNotification(Notification notification) {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Notification");

        confirmation.setHeaderText("Delete Notification");

        confirmation.setContentText(
                "Are you sure you want to delete this notification?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == javafx.scene.control.ButtonType.OK) {

                try {

                    notificationService.delete(
                            notification.getNotificationID(),
                            user.getUserID()
                    );

                    loadNotifications();

                } catch (Exception ex) {

                    showError(
                            "Failed to Delete Notification",
                            ex.getMessage()
                    );
                }
            }
        });
    }


    // =========================================================
    // Empty State
    // =========================================================

    private void showEmptyState() {

        VBox emptyBox = new VBox(12);

        emptyBox.setAlignment(Pos.CENTER);

        emptyBox.setPadding(new Insets(50));

        Label title = new Label("No Notifications Yet");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 20)
        );

        title.setTextFill(Color.web("#334155"));

        Label message = new Label(
                "You will see updates about your reports and claims here."
        );

        message.setTextFill(Color.web("#64748B"));

        emptyBox.getChildren().addAll(title, message);

        notificationsContainer.getChildren().add(emptyBox);
    }


    // =========================================================
    // Alerts
    // =========================================================

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(
                message == null
                        ? "An unexpected error occurred."
                        : message
        );

        alert.showAndWait();
    }


    private void showInformation(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }
}
