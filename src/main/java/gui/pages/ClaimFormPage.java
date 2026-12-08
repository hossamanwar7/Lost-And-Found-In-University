package gui.pages;

import Service.AuthService;
import Service.ClaimService;
import Service.TransactionManager;

import dao.AttachmentDAO;

import gui.components.Sidebar;
import gui.components.UIStyles;

import model.Attachment;
import Service.ClaimRequest;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClaimFormPage {

    private final Stage stage;
    private final AuthService.AuthResult user;

    private final ClaimService claimService;
    private final AttachmentDAO attachmentDAO;
    private final TransactionManager transactionManager;

    private final int foundReportId;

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

    private final List<File> selectedFiles = new ArrayList<>();

    private VBox filesContainer;
    private TextArea descriptionArea;

    private Button submitButton;

    public ClaimFormPage(
            Stage stage,
            AuthService.AuthResult user,
            ClaimService claimService,
            AttachmentDAO attachmentDAO,
            TransactionManager transactionManager,
            int foundReportId,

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

        this.claimService = claimService;
        this.attachmentDAO = attachmentDAO;
        this.transactionManager = transactionManager;

        this.foundReportId = foundReportId;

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

    public void show() {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: " +
                        UIStyles.BACKGROUND_COLOR + ";"
        );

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

        root.setCenter(createContent());

        Scene scene = new Scene(root, 1200, 750);

        stage.setScene(scene);
        stage.setTitle("Submit Claim");
        stage.show();
    }

    private VBox createContent() {

        VBox content = new VBox(20);

        content.setPadding(new Insets(35));

        Label title = new Label("Claim Verification");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );

        Label subtitle = new Label(
                "Provide details and evidence to prove ownership of this item."
        );

        subtitle.setWrapText(true);

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748B;"
        );

        Label reportIdLabel = new Label(
                "Found Report ID: " + foundReportId
        );

        reportIdLabel.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #2563EB;"
        );

        Label descriptionLabel = new Label(
                "Unique Characteristics / Ownership Details"
        );

        descriptionLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;"
        );

        descriptionArea = new TextArea();

        descriptionArea.setPromptText(
                "Describe unique characteristics that prove this item belongs to you..."
        );

        descriptionArea.setPrefRowCount(5);

        descriptionArea.setWrapText(true);

        UIStyles.styleTextArea(descriptionArea);

        Label evidenceLabel = new Label("Evidence Attachments");

        evidenceLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;"
        );

        filesContainer = new VBox(10);

        Button uploadButton = new Button("Upload Evidence");

        UIStyles.styleSecondaryButton(uploadButton);

        uploadButton.setOnAction(event -> chooseFiles());

        Label supportedFiles = new Label(
                "You can select images or PDF files."
        );

        supportedFiles.setStyle(
                "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 12px;"
        );

        submitButton = new Button("Submit Claim");

        UIStyles.styleButton(submitButton);

        submitButton.setOnAction(event -> submitClaim());

        Button cancelButton = new Button("Cancel");

        UIStyles.styleSecondaryButton(cancelButton);

        cancelButton.setOnAction(event -> claimsAction.run());

        HBox buttons = new HBox(
                12,
                submitButton,
                cancelButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(15);

        form.setPadding(new Insets(25));

        form.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;"
        );

        form.getChildren().addAll(
                reportIdLabel,
                descriptionLabel,
                descriptionArea,
                evidenceLabel,
                uploadButton,
                supportedFiles,
                filesContainer,
                buttons
        );

        content.getChildren().addAll(
                title,
                subtitle,
                form
        );

        return content;
    }

    private void chooseFiles() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Select Claim Evidence");

        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "Images and PDF",
                        "*.png",
                        "*.jpg",
                        "*.jpeg",
                        "*.pdf"
                )
        );

        List<File> files = chooser.showOpenMultipleDialog(stage);

        if (files == null || files.isEmpty()) {
            return;
        }

        for (File file : files) {

            boolean alreadySelected = selectedFiles.stream()
                    .anyMatch(existing ->
                            existing.getAbsolutePath().equals(
                                    file.getAbsolutePath()
                            )
                    );

            if (!alreadySelected) {
                selectedFiles.add(file);
            }
        }

        refreshFilesList();
    }

    private void refreshFilesList() {

        filesContainer.getChildren().clear();

        if (selectedFiles.isEmpty()) {

            Label empty = new Label("No evidence selected.");

            empty.setStyle("-fx-text-fill: #64748B;");

            filesContainer.getChildren().add(empty);

            return;
        }

        for (File file : selectedFiles) {

            Label fileName = new Label(file.getName());

            fileName.setStyle(
                    "-fx-font-size: 13px;" +
                            "-fx-text-fill: #334155;"
            );

            Button removeButton = new Button("Remove");

            removeButton.setOnAction(event -> {

                selectedFiles.remove(file);

                refreshFilesList();
            });

            HBox row = new HBox(
                    12,
                    fileName,
                    removeButton
            );

            row.setAlignment(Pos.CENTER_LEFT);

            filesContainer.getChildren().add(row);
        }
    }

    private void submitClaim() {

        String description = descriptionArea.getText();

        if (description == null || description.isBlank()) {

            showWarning(
                    "Missing Details",
                    "Please describe the unique characteristics of the item."
            );

            return;
        }

        if (selectedFiles.isEmpty()) {

            showWarning(
                    "Missing Evidence",
                    "Please upload at least one evidence file."
            );

            return;
        }

        submitButton.setDisable(true);

        try {

            ClaimRequest request = new ClaimRequest();

            request.userId = user.getUserID();

            request.foundReportId = foundReportId;

            for (File selectedFile : selectedFiles) {

                Attachment attachment = saveAttachment(selectedFile);

                ClaimRequest.Evidence evidence =
                        new ClaimRequest.Evidence();

                evidence.attachmentId =
                        attachment.getAttachmentID();

                evidence.description =
                        description.trim() +
                                "\nEvidence file: " +
                                selectedFile.getName();

                request.evidence.add(evidence);
            }

            claimService.submitClaim(request);

            showInformation(
                    "Claim Submitted",
                    "Your claim has been submitted successfully.\n\n" +
                            "You will receive a notification when it is reviewed."
            );

            claimsAction.run();

        } catch (Exception e) {

            e.printStackTrace();

            showError(
                    "Claim Submission Failed",
                    getErrorMessage(e)
            );

        } finally {

            submitButton.setDisable(false);
        }
    }

    private Attachment saveAttachment(File source) throws IOException {

        Path uploadDirectory = Path.of(
                "uploads",
                "claims"
        );

        Files.createDirectories(uploadDirectory);

        String originalName = source.getName();

        String extension = "";

        int dotIndex = originalName.lastIndexOf('.');

        if (dotIndex >= 0) {
            extension = originalName.substring(dotIndex);
        }

        String storedName =
                UUID.randomUUID() + extension;

        Path destination =
                uploadDirectory.resolve(storedName);

        Files.copy(
                source.toPath(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
        );

        String fileURL =
                destination.toAbsolutePath().toString();

        String fileType =
                Files.probeContentType(destination);

        Attachment attachment = new Attachment(
                user.getUserID(),
                originalName,
                fileURL,
                fileType
        );

        transactionManager.execute(con -> {

            attachmentDAO.insert(con, attachment);

            return null;
        });

        return attachment;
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

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }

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