package gui.pages;

import Service.AuthService;
import gui.components.UIStyles;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import java.util.function.Consumer;

public class RegisterPage {

    private final Stage stage;
    private final AuthService authService;

    private final Consumer<AuthService.AuthResult> onRegisterSuccess;
    private final Runnable onLoginClick;

    public RegisterPage(
            Stage stage,
            AuthService authService,
            Consumer<AuthService.AuthResult> onRegisterSuccess,
            Runnable onLoginClick
    ) {

        this.stage = stage;
        this.authService = authService;
        this.onRegisterSuccess = onRegisterSuccess;
        this.onLoginClick = onLoginClick;
    }

    // =====================================
    // SHOW REGISTER PAGE
    // =====================================

    public void show() {

        Label title = new Label("Create Account");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1E293B;"
        );

        Label subtitle =
                new Label("Join Lost & Found University");

        subtitle.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-text-fill: #64748B;"
        );

        // =====================================
        // FULL NAME
        // =====================================

        TextField fullNameField = new TextField();

        fullNameField.setPromptText("Full Name");

        UIStyles.styleField(fullNameField);

        // =====================================
        // EMAIL
        // =====================================

        TextField emailField = new TextField();

        emailField.setPromptText("Email");

        UIStyles.styleField(emailField);

        // =====================================
        // PHONE
        // =====================================

        TextField phoneField = new TextField();

        phoneField.setPromptText("Phone Number");

        UIStyles.styleField(phoneField);

        // =====================================
        // PASSWORD
        // =====================================

        PasswordField passwordField = new PasswordField();

        passwordField.setPromptText("Password");

        UIStyles.styleField(passwordField);

        // =====================================
        // CONFIRM PASSWORD
        // =====================================

        PasswordField confirmPasswordField =
                new PasswordField();

        confirmPasswordField.setPromptText("Confirm Password");

        UIStyles.styleField(confirmPasswordField);

        // =====================================
        // REGISTER BUTTON
        // =====================================

        Button registerButton =
                new Button("Create Account");

        UIStyles.styleButton(registerButton);

        // =====================================
        // MESSAGE
        // =====================================

        Label messageLabel = new Label();

        messageLabel.setWrapText(true);

        messageLabel.setStyle(
                "-fx-text-fill: #DC2626;"
        );

        // =====================================
        // LOGIN LABEL
        // =====================================

        Label loginLabel =
                new Label("Already have an account? Login");

        loginLabel.setStyle(
                "-fx-text-fill: #2563EB;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-size: 14px;"
        );

        loginLabel.setOnMouseClicked(event -> {

            if (onLoginClick != null) {
                onLoginClick.run();
            }

        });

        // =====================================
        // REGISTER ACTION
        // =====================================

        registerButton.setOnAction(event -> {

            String fullName =
                    fullNameField.getText().trim();

            String email =
                    emailField.getText().trim();

            String phone =
                    phoneField.getText().trim();

            String password =
                    passwordField.getText();

            String confirmPassword =
                    confirmPasswordField.getText();

            // =====================================
            // VALIDATION
            // =====================================

            if (fullName.isEmpty()
                    || email.isEmpty()
                    || password.isEmpty()
                    || confirmPassword.isEmpty()) {

                messageLabel.setText(
                        "Please fill in all required fields."
                );

                return;
            }

            if (!password.equals(confirmPassword)) {

                messageLabel.setText(
                        "Passwords do not match."
                );

                return;
            }

            // =====================================
            // REGISTER
            // =====================================

            registerButton.setDisable(true);

            messageLabel.setStyle(
                    "-fx-text-fill: #2563EB;"
            );

            messageLabel.setText("Creating account...");

            try {

                AuthService.AuthResult result =
                        authService.register(
                                fullName,
                                email,
                                phone,
                                password
                        );

                if (onRegisterSuccess != null) {
                    onRegisterSuccess.accept(result);
                }

            } catch (Exception e) {

                e.printStackTrace();

                messageLabel.setStyle(
                        "-fx-text-fill: #DC2626;"
                );

                messageLabel.setText(
                        getErrorMessage(e)
                );

            } finally {

                registerButton.setDisable(false);
            }
        });

        // =====================================
        // FORM
        // =====================================

        VBox form = new VBox(
                12,
                title,
                subtitle,
                fullNameField,
                emailField,
                phoneField,
                passwordField,
                confirmPasswordField,
                registerButton,
                messageLabel,
                loginLabel
        );

        form.setAlignment(Pos.CENTER);

        form.setPadding(new Insets(30));

        form.setMaxWidth(420);

        form.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;"
        );

        // =====================================
        // ROOT
        // =====================================

        StackPane root = new StackPane(form);

        root.setPadding(new Insets(20));

        root.setStyle(
                "-fx-background-color: " +
                        UIStyles.BACKGROUND_COLOR + ";"
        );

        // =====================================
        // SCENE
        // =====================================

        stage.setScene(
                new Scene(root, 1000, 650)
        );
    }

    // =====================================
    // ERROR MESSAGE
    // =====================================

    private String getErrorMessage(Exception e) {

        Throwable cause = e;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        String message = cause.getMessage();

        if (message == null || message.isBlank()) {
            message = e.getMessage();
        }

        return message == null
                ? "An unexpected error occurred."
                : message;
    }
}