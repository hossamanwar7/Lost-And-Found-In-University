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

public class LoginPage {

    private final Stage stage;
    private final AuthService authService;

    private final Consumer<AuthService.AuthResult> onLoginSuccess;
    private final Runnable onRegisterClick;

    public LoginPage(
            Stage stage,
            AuthService authService,
            Consumer<AuthService.AuthResult> onLoginSuccess,
            Runnable onRegisterClick
    ) {

        this.stage = stage;
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
        this.onRegisterClick = onRegisterClick;
    }

    // =====================================
    // SHOW LOGIN PAGE
    // =====================================

    public void show() {

        Label title = new Label("Lost & Found University");

        title.setStyle(
                "-fx-font-size: 30px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1E293B;"
        );

        Label subtitle = new Label("Welcome Back!");

        subtitle.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-text-fill: #64748B;"
        );

        // =====================================
        // EMAIL FIELD
        // =====================================

        TextField emailField = new TextField();

        emailField.setPromptText("Email");

        UIStyles.styleField(emailField);

        // =====================================
        // PASSWORD FIELD
        // =====================================

        PasswordField passwordField = new PasswordField();

        passwordField.setPromptText("Password");

        UIStyles.styleField(passwordField);

        // =====================================
        // LOGIN BUTTON
        // =====================================

        Button loginButton = new Button("Login");

        UIStyles.styleButton(loginButton);

        // =====================================
        // MESSAGE LABEL
        // =====================================

        Label messageLabel = new Label();

        messageLabel.setWrapText(true);

        messageLabel.setStyle(
                "-fx-text-fill: #DC2626;"
        );

        // =====================================
        // CREATE ACCOUNT LABEL
        // =====================================

        Label createAccountLabel =
                new Label("Don't have an account? Create Account");

        createAccountLabel.setStyle(
                "-fx-text-fill: #2563EB;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-size: 14px;"
        );

        createAccountLabel.setOnMouseClicked(event -> {

            if (onRegisterClick != null) {
                onRegisterClick.run();
            }

        });

        // =====================================
        // LOGIN ACTION
        // =====================================

        loginButton.setOnAction(event -> {

            String email = emailField.getText().trim();

            String password = passwordField.getText();

            if (email.isEmpty() || password.isEmpty()) {

                messageLabel.setText(
                        "Please enter email and password."
                );

                return;
            }

            loginButton.setDisable(true);

            messageLabel.setStyle(
                    "-fx-text-fill: #2563EB;"
            );

            messageLabel.setText("Signing in...");

            try {

                AuthService.AuthResult result =
                        authService.login(email, password);

                if (onLoginSuccess != null) {
                    onLoginSuccess.accept(result);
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

                loginButton.setDisable(false);
            }
        });

        // =====================================
        // FORM
        // =====================================

        VBox form = new VBox(
                15,
                title,
                subtitle,
                emailField,
                passwordField,
                loginButton,
                messageLabel,
                createAccountLabel
        );

        form.setAlignment(Pos.CENTER);

        form.setPadding(new Insets(40));

        form.setMaxWidth(420);

        form.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;"
        );

        // =====================================
        // ROOT
        // =====================================

        StackPane root = new StackPane(form);

        root.setPadding(new Insets(30));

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