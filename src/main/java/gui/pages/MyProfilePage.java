package gui.pages;

import Service.AuthService;
import Service.UserService;
import Service.UserService.UserProfile;

import gui.components.Sidebar;
import gui.components.UIStyles;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.scene.paint.Color;

import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class MyProfilePage {

    private final Stage stage;
    private final AuthService.AuthResult user;
    private final UserService userService;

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

    private TextField fullNameField;
    private TextField emailField;
    private TextField phoneField;

    private Label userIdLabel;
    private Label roleLabel;
    private Label statusLabel;
    private Label createdAtLabel;

    private Button saveButton;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMMM yyyy - hh:mm a");

    public MyProfilePage(
            Stage stage,
            AuthService.AuthResult user,
            UserService userService,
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
        this.userService = userService;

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

        VBox profileCard = createProfileCard();

        content.getChildren().addAll(
                header,
                profileCard
        );

        root.setCenter(content);

        loadProfile();

        return new Scene(root, 1200, 750);
    }

    // =========================================================
    // Header
    // =========================================================

    private HBox createHeader() {

        VBox titleBox = new VBox(6);

        Label title = new Label("My Profile");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 30)
        );

        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label(
                "View and manage your account information."
        );

        subtitle.setFont(Font.font("Arial", 14));

        subtitle.setTextFill(Color.web("#64748B"));

        titleBox.getChildren().addAll(
                title,
                subtitle
        );

        Button refreshButton = new Button("Refresh");

        UIStyles.styleSecondaryButton(refreshButton);

        refreshButton.setOnAction(e -> loadProfile());

        HBox header = new HBox(
                titleBox,
                refreshButton
        );

        header.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(titleBox, Priority.ALWAYS);

        return header;
    }

    // =========================================================
    // Profile Card
    // =========================================================

    private VBox createProfileCard() {

        VBox card = new VBox(25);

        card.setPadding(new Insets(30));

        card.setMaxWidth(850);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 15;"
        );

        HBox accountHeader = createAccountHeader();

        Label personalTitle = createSectionTitle(
                "Personal Information"
        );

        GridPane personalGrid = new GridPane();

        personalGrid.setHgap(25);

        personalGrid.setVgap(20);

        fullNameField = new TextField();

        fullNameField.setPromptText("Enter your full name");

        UIStyles.styleField(fullNameField);

        emailField = new TextField();

        emailField.setEditable(false);

        emailField.setFocusTraversable(false);

        UIStyles.styleField(emailField);

        phoneField = new TextField();

        phoneField.setPromptText("Enter your phone number");

        UIStyles.styleField(phoneField);

        addField(
                personalGrid,
                "Full Name",
                fullNameField,
                0,
                0
        );

        addField(
                personalGrid,
                "Email Address",
                emailField,
                1,
                0
        );

        addField(
                personalGrid,
                "Phone Number",
                phoneField,
                0,
                1
        );

        Label accountTitle = createSectionTitle(
                "Account Information"
        );

        GridPane accountGrid = new GridPane();

        accountGrid.setHgap(25);

        accountGrid.setVgap(20);

        userIdLabel = createInfoLabel();

        roleLabel = createInfoLabel();

        statusLabel = createInfoLabel();

        createdAtLabel = createInfoLabel();

        addInfo(
                accountGrid,
                "User ID",
                userIdLabel,
                0,
                0
        );

        addInfo(
                accountGrid,
                "Account Role",
                roleLabel,
                1,
                0
        );

        addInfo(
                accountGrid,
                "Account Status",
                statusLabel,
                0,
                1
        );

        addInfo(
                accountGrid,
                "Created At",
                createdAtLabel,
                1,
                1
        );

        saveButton = new Button("Save Changes");

        UIStyles.styleButton(saveButton);

        saveButton.setPrefWidth(160);

        saveButton.setOnAction(e -> updateProfile());

        HBox buttons = new HBox(saveButton);

        buttons.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(
                accountHeader,
                createDivider(),
                personalTitle,
                personalGrid,
                createDivider(),
                accountTitle,
                accountGrid,
                createDivider(),
                buttons
        );

        return card;
    }

    // =========================================================
    // Account Header
    // =========================================================

    private HBox createAccountHeader() {

        VBox information = new VBox(7);

        Label title = new Label("Account Details");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 21)
        );

        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label(
                "Your personal and account information."
        );

        subtitle.setTextFill(Color.web("#64748B"));

        information.getChildren().addAll(
                title,
                subtitle
        );

        HBox header = new HBox(information);

        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    // =========================================================
    // Section Title
    // =========================================================

    private Label createSectionTitle(String text) {

        Label label = new Label(text);

        label.setFont(
                Font.font("Arial", FontWeight.BOLD, 17)
        );

        label.setTextFill(Color.web("#1E293B"));

        return label;
    }

    // =========================================================
    // Add Editable Field
    // =========================================================

    private void addField(
            GridPane grid,
            String title,
            TextField field,
            int column,
            int row
    ) {

        VBox box = new VBox(8);

        Label label = new Label(title);

        label.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        label.setTextFill(Color.web("#475569"));

        box.getChildren().addAll(
                label,
                field
        );

        field.setPrefWidth(300);

        grid.add(box, column, row);
    }

    // =========================================================
    // Add Read Only Information
    // =========================================================

    private void addInfo(
            GridPane grid,
            String title,
            Label value,
            int column,
            int row
    ) {

        VBox box = new VBox(8);

        Label label = new Label(title);

        label.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        label.setTextFill(Color.web("#475569"));

        box.getChildren().addAll(
                label,
                value
        );

        grid.add(box, column, row);
    }

    private Label createInfoLabel() {

        Label label = new Label("-");

        label.setFont(
                Font.font("Arial", 14)
        );

        label.setTextFill(Color.web("#334155"));

        return label;
    }

    // =========================================================
    // Divider
    // =========================================================

    private javafx.scene.layout.Region createDivider() {

        javafx.scene.layout.Region divider =
                new javafx.scene.layout.Region();

        divider.setPrefHeight(1);

        divider.setMaxHeight(1);

        divider.setStyle(
                "-fx-background-color: #E2E8F0;"
        );

        return divider;
    }

    // =========================================================
    // Load Profile
    // =========================================================

    private void loadProfile() {

        try {

            UserProfile profile =
                    userService.getProfile(user.getUserID());

            fullNameField.setText(
                    profile.getFullName()
            );

            emailField.setText(
                    profile.getEmail()
            );

            phoneField.setText(
                    profile.getPhone() == null
                            ? ""
                            : profile.getPhone()
            );

            userIdLabel.setText(
                    String.valueOf(profile.getUserID())
            );

            roleLabel.setText(
                    user.getRoleName()
            );

            statusLabel.setText(
                    profile.isActive()
                            ? "Active"
                            : "Inactive"
            );

            statusLabel.setTextFill(
                    profile.isActive()
                            ? Color.web("#16A34A")
                            : Color.web("#DC2626")
            );

            createdAtLabel.setText(
                    profile.getCreatedAt().format(DATE_FORMAT)
            );

            saveButton.setDisable(!profile.isActive());

        } catch (Exception ex) {

            showError(
                    "Failed to Load Profile",
                    ex.getMessage()
            );
        }
    }

    // =========================================================
    // Update Profile
    // =========================================================

    private void updateProfile() {

        String fullName = fullNameField.getText().trim();

        String phone = phoneField.getText().trim();

        if (fullName.isEmpty()) {

            showWarning(
                    "Validation Error",
                    "Full Name is required."
            );

            fullNameField.requestFocus();

            return;
        }

        try {

            userService.updateProfile(
                    user.getUserID(),
                    fullName,
                    phone
            );

            showInformation(
                    "Profile Updated",
                    "Your profile has been updated successfully."
            );

            loadProfile();

        } catch (Exception ex) {

            showError(
                    "Failed to Update Profile",
                    ex.getMessage()
            );
        }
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

    private void showWarning(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle(title);

        alert.setHeaderText(title);

        alert.setContentText(message);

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