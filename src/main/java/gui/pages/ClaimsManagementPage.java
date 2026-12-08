package gui.pages;

import Controller.ClaimController;
import Service.AuthService;
import model.Claim;
import model.ClaimEvidence;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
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


public class ClaimsManagementPage {

    private final Stage stage;
    private final AuthService.AuthResult admin;
    private final ClaimController claimController;

    private final Runnable dashboardAction;
    private final Runnable usersAction;
    private final Runnable dataViewerAction;
    private final Runnable logoutAction;

    private ListView<Claim> claimsList;

    private VBox detailsContainer;

    private Label pendingCountLabel;

    private TextField claimIdField;

    private TextArea reviewNotesArea;

    private TextArea evidenceArea;

    private Claim selectedClaim;

    private ObservableList<Claim> pendingClaims =
            FXCollections.observableArrayList();


    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy - hh:mm a");


    public ClaimsManagementPage(
            Stage stage,
            AuthService.AuthResult admin,
            ClaimController claimController,
            Runnable dashboardAction,
            Runnable usersAction,
            Runnable dataViewerAction,
            Runnable logoutAction
    ) {

        this.stage = stage;
        this.admin = admin;
        this.claimController = claimController;

        this.dashboardAction = dashboardAction;
        this.usersAction = usersAction;
        this.dataViewerAction = dataViewerAction;
        this.logoutAction = logoutAction;
    }


    // =========================================================
    // CREATE PAGE
    // =========================================================

    public void show() {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: #F5F3FF;"
        );

        root.setLeft(createSidebar());

        root.setCenter(createContent());

        Scene scene = new Scene(root, 1200, 750);

        stage.setScene(scene);

        stage.setTitle("Admin Claims Management");

        stage.show();

        refreshClaims();
    }


    // =========================================================
    // SIDEBAR
    // =========================================================

    private VBox createSidebar() {

        VBox sidebar = new VBox(18);

        sidebar.setPadding(new Insets(25, 15, 20, 15));

        sidebar.setPrefWidth(220);

        sidebar.setStyle(
                "-fx-background-color: #1E1B4B;"
        );

        Label logo = new Label("Lost & Found");

        logo.setFont(
                Font.font("System", FontWeight.BOLD, 22)
        );

        logo.setTextFill(Color.WHITE);

        Label adminLabel = new Label(
                "Administrator\n" + admin.getFullName()
        );

        adminLabel.setTextFill(
                Color.web("#C7D2FE")
        );

        adminLabel.setWrapText(true);

        Separator separator = new Separator();

        Button dashboardButton =
                createSidebarButton("Dashboard");

        Button usersButton =
                createSidebarButton("Manage Users");

        Button claimsButton =
                createSidebarButton("Claims Management");

        Button dataButton =
                createSidebarButton("Admin Data Viewer");

        dashboardButton.setOnAction(
                e -> dashboardAction.run()
        );

        usersButton.setOnAction(
                e -> usersAction.run()
        );

        dataButton.setOnAction(
                e -> dataViewerAction.run()
        );

        claimsButton.setStyle(
                "-fx-background-color: #6366F1;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12;" +
                        "-fx-cursor: hand;"
        );

        VBox menu = new VBox(
                10,
                dashboardButton,
                usersButton,
                claimsButton,
                dataButton
        );

        VBox.setVgrow(menu, Priority.ALWAYS);

        Button logoutButton =
                createSidebarButton("Logout");

        logoutButton.setStyle(
                "-fx-background-color: #DC2626;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12;" +
                        "-fx-cursor: hand;"
        );

        logoutButton.setOnAction(
                e -> logoutAction.run()
        );

        sidebar.getChildren().addAll(
                logo,
                adminLabel,
                separator,
                menu,
                logoutButton
        );

        return sidebar;
    }


    private Button createSidebarButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(Pos.CENTER_LEFT);

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #E0E7FF;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 12;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color: #312E81;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 8;" +
                                "-fx-padding: 12;" +
                                "-fx-cursor: hand;"
                )
        );

        button.setOnMouseExited(e ->
                button.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: #E0E7FF;" +
                                "-fx-background-radius: 8;" +
                                "-fx-padding: 12;" +
                                "-fx-cursor: hand;"
                )
        );

        return button;
    }


    // =========================================================
    // MAIN CONTENT
    // =========================================================

    private VBox createContent() {

        VBox content = new VBox(20);

        content.setPadding(
                new Insets(30)
        );

        Label title = new Label(
                "Claims Management"
        );

        title.setFont(
                Font.font("System", FontWeight.BOLD, 30)
        );

        title.setTextFill(
                Color.web("#312E81")
        );

        Label subtitle = new Label(
                "Review claim requests, inspect evidence, and manage item returns."
        );

        subtitle.setTextFill(
                Color.web("#71717A")
        );

        HBox header = createHeader();

        HBox mainSection = createMainSection();

        content.getChildren().addAll(
                title,
                subtitle,
                header,
                mainSection
        );

        VBox.setVgrow(mainSection, Priority.ALWAYS);

        return content;
    }


    // =========================================================
    // HEADER
    // =========================================================

    private HBox createHeader() {

        HBox header = new HBox(15);

        header.setAlignment(
                Pos.CENTER_LEFT
        );

        VBox statsBox = new VBox(5);

        Label statsTitle = new Label(
                "Pending Claims"
        );

        statsTitle.setTextFill(
                Color.web("#71717A")
        );

        pendingCountLabel = new Label("0");

        pendingCountLabel.setFont(
                Font.font("System", FontWeight.BOLD, 26)
        );

        pendingCountLabel.setTextFill(
                Color.web("#6366F1")
        );

        statsBox.setPadding(
                new Insets(18)
        );

        statsBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E4E4E7;" +
                        "-fx-border-radius: 12;"
        );

        statsBox.getChildren().addAll(
                statsTitle,
                pendingCountLabel
        );

        Button refreshButton =
                createPrimaryButton("Refresh");

        refreshButton.setOnAction(
                e -> refreshClaims()
        );

        header.getChildren().addAll(
                statsBox,
                refreshButton
        );

        return header;
    }


    // =========================================================
    // CLAIM LIST + DETAILS
    // =========================================================

    private HBox createMainSection() {

        HBox main = new HBox(20);

        main.setAlignment(
                Pos.TOP_LEFT
        );

        VBox listBox = createClaimsListBox();

        VBox detailsBox = createDetailsBox();

        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        main.getChildren().addAll(
                listBox,
                detailsBox
        );

        VBox.setVgrow(main, Priority.ALWAYS);

        return main;
    }


    private VBox createClaimsListBox() {

        VBox box = new VBox(12);

        box.setPadding(
                new Insets(20)
        );

        box.setPrefWidth(350);

        box.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E4E4E7;" +
                        "-fx-border-radius: 12;"
        );

        Label title = new Label(
                "Pending Requests"
        );

        title.setFont(
                Font.font("System", FontWeight.BOLD, 18)
        );

        claimsList = new ListView<>();

        claimsList.setItems(
                pendingClaims
        );

        claimsList.setCellFactory(
                list -> new javafx.scene.control.ListCell<>() {

                    @Override
                    protected void updateItem(
                            Claim claim,
                            boolean empty
                    ) {

                        super.updateItem(claim, empty);

                        if (empty || claim == null) {

                            setText(null);

                        } else {

                            setText(
                                    "Claim #" + claim.getClaimID() +
                                            "\nFound Report #" +
                                            claim.getFoundReportID() +
                                            "\nClaimant #" +
                                            claim.getClaimantUserID() +
                                            "\nStatus: " +
                                            claim.getClaimStatus()
                            );
                        }
                    }
                }
        );

        claimsList.setOnMouseClicked(e -> {

            Claim claim =
                    claimsList.getSelectionModel()
                            .getSelectedItem();

            if (claim != null) {

                selectedClaim = claim;

                claimIdField.setText(
                        String.valueOf(
                                claim.getClaimID()
                        )
                );

                displayClaimDetails(claim);
            }
        });

        VBox.setVgrow(
                claimsList,
                Priority.ALWAYS
        );

        box.getChildren().addAll(
                title,
                claimsList
        );

        return box;
    }


    // =========================================================
    // DETAILS PANEL
    // =========================================================

    private VBox createDetailsBox() {

        detailsContainer = new VBox(15);

        detailsContainer.setPadding(
                new Insets(20)
        );

        detailsContainer.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E4E4E7;" +
                        "-fx-border-radius: 12;"
        );

        Label title = new Label(
                "Claim Details"
        );

        title.setFont(
                Font.font("System", FontWeight.BOLD, 20)
        );

        Label instructions = new Label(
                "Select a claim from the list to inspect its information and evidence."
        );

        instructions.setWrapText(true);

        instructions.setTextFill(
                Color.web("#71717A")
        );

        claimIdField = new TextField();

        claimIdField.setPromptText(
                "Enter Claim ID to load an existing claim"
        );

        Button loadButton =
                createPrimaryButton("Load Claim");

        loadButton.setOnAction(
                e -> loadClaimById()
        );

        HBox loadBox = new HBox(
                10,
                claimIdField,
                loadButton
        );

        HBox.setHgrow(
                claimIdField,
                Priority.ALWAYS
        );

        reviewNotesArea = new TextArea();

        reviewNotesArea.setPromptText(
                "Enter review notes or rejection reason..."
        );

        reviewNotesArea.setWrapText(true);

        reviewNotesArea.setPrefRowCount(3);

        evidenceArea = new TextArea();

        evidenceArea.setEditable(false);

        evidenceArea.setWrapText(true);

        evidenceArea.setPromptText(
                "Claim evidence will appear here."
        );

        evidenceArea.setPrefRowCount(6);

        Button approveButton =
                createSuccessButton("Approve Claim");

        Button rejectButton =
                createDangerButton("Reject Claim");

        Button returnedButton =
                createWarningButton("Mark as Returned");

        approveButton.setOnAction(
                e -> approveSelectedClaim()
        );

        rejectButton.setOnAction(
                e -> rejectSelectedClaim()
        );

        returnedButton.setOnAction(
                e -> markSelectedClaimReturned()
        );

        HBox actions = new HBox(
                10,
                approveButton,
                rejectButton,
                returnedButton
        );

        actions.setAlignment(
                Pos.CENTER_LEFT
        );

        Label notesLabel = new Label(
                "Review Notes / Rejection Reason"
        );

        notesLabel.setFont(
                Font.font("System", FontWeight.BOLD, 14)
        );

        Label evidenceLabel = new Label(
                "Submitted Evidence"
        );

        evidenceLabel.setFont(
                Font.font("System", FontWeight.BOLD, 14)
        );

        detailsContainer.getChildren().addAll(
                title,
                instructions,
                loadBox,
                new Separator(),
                notesLabel,
                reviewNotesArea,
                actions,
                new Separator(),
                evidenceLabel,
                evidenceArea
        );

        VBox.setVgrow(
                evidenceArea,
                Priority.ALWAYS
        );

        return detailsContainer;
    }


    // =========================================================
    // DISPLAY CLAIM DETAILS
    // =========================================================

    private void displayClaimDetails(
            Claim claim
    ) {

        detailsContainer.getChildren().clear();

        Label title = new Label(
                "Claim #" + claim.getClaimID()
        );

        title.setFont(
                Font.font("System", FontWeight.BOLD, 22)
        );

        Label foundReport = new Label(
                "Found Report ID: " +
                        claim.getFoundReportID()
        );

        Label claimant = new Label(
                "Claimant User ID: " +
                        claim.getClaimantUserID()
        );

        Label status = new Label(
                "Claim Status: " +
                        claim.getClaimStatus()
        );

        Label claimDate = new Label(
                "Claim Date: " +
                        (claim.getClaimDate() == null
                                ? "Not Available"
                                : claim.getClaimDate().format(
                                DATE_FORMAT
                        ))
        );

        Label reviewer = new Label(
                "Reviewed By: " +
                        (claim.getReviewedBy() == null
                                ? "Not Reviewed"
                                : claim.getReviewedBy())
        );

        Label reviewNotes = new Label(
                "Existing Review Notes: " +
                        (claim.getReviewNotes() == null
                                ? "None"
                                : claim.getReviewNotes())
        );

        reviewNotes.setWrapText(true);

        reviewNotesArea = new TextArea();

        reviewNotesArea.setPromptText(
                "Enter review notes or rejection reason..."
        );

        reviewNotesArea.setWrapText(true);

        reviewNotesArea.setPrefRowCount(3);

        evidenceArea = new TextArea();

        evidenceArea.setEditable(false);

        evidenceArea.setWrapText(true);

        Button approveButton =
                createSuccessButton("Approve Claim");

        Button rejectButton =
                createDangerButton("Reject Claim");

        Button returnedButton =
                createWarningButton("Mark as Returned");

        approveButton.setOnAction(
                e -> approveSelectedClaim()
        );

        rejectButton.setOnAction(
                e -> rejectSelectedClaim()
        );

        returnedButton.setOnAction(
                e -> markSelectedClaimReturned()
        );

        HBox actions = new HBox(
                10,
                approveButton,
                rejectButton,
                returnedButton
        );

        Label evidenceTitle = new Label(
                "Submitted Evidence"
        );

        evidenceTitle.setFont(
                Font.font("System", FontWeight.BOLD, 14)
        );

        detailsContainer.getChildren().addAll(
                title,
                foundReport,
                claimant,
                status,
                claimDate,
                reviewer,
                reviewNotes,
                new Separator(),
                new Label("Review Notes / Rejection Reason"),
                reviewNotesArea,
                actions,
                new Separator(),
                evidenceTitle,
                evidenceArea
        );

        VBox.setVgrow(
                evidenceArea,
                Priority.ALWAYS
        );

        loadEvidence(claim.getClaimID());
    }


    // =========================================================
    // LOAD EVIDENCE
    // =========================================================

    private void loadEvidence(
            int claimId
    ) {

        try {

            List<ClaimEvidence> evidence =
                    claimController.getEvidence(
                            claimId,
                            admin.getUserID()
                    );

            StringBuilder result =
                    new StringBuilder();

            if (evidence == null || evidence.isEmpty()) {

                result.append(
                        "No evidence was submitted for this claim."
                );

            } else {

                for (ClaimEvidence item : evidence) {

                    result.append(
                            "Evidence ID: "
                    ).append(
                            item.getEvidenceID()
                    ).append("\n");

                    result.append(
                            "Attachment ID: "
                    ).append(
                            item.getAttachmentID()
                    ).append("\n");

                    result.append(
                            "Description: "
                    ).append(
                            item.getEvidenceDescription()
                    ).append("\n");

                    result.append(
                            "Submitted At: "
                    ).append(
                            item.getSubmittedAt() == null
                                    ? "Not Available"
                                    : item.getSubmittedAt().format(
                                    DATE_FORMAT
                            )
                    );

                    result.append(
                            "\n\n--------------------------\n\n"
                    );
                }
            }

            evidenceArea.setText(
                    result.toString()
            );

        } catch (Exception e) {

            evidenceArea.setText(
                    "Could not load evidence.\n\n" +
                            getErrorMessage(e)
            );
        }
    }


    // =========================================================
    // REFRESH CLAIMS
    // =========================================================

    private void refreshClaims() {

        try {

            List<Claim> claims =
                    claimController.getPendingClaims(
                            admin.getUserID()
                    );

            pendingClaims.clear();

            if (claims != null) {

                pendingClaims.addAll(
                        claims
                );
            }

            pendingCountLabel.setText(
                    String.valueOf(
                            pendingClaims.size()
                    )
            );

            selectedClaim = null;

            evidenceArea.clear();

            reviewNotesArea.clear();

        } catch (Exception e) {

            showError(
                    "Claims Loading Error",
                    getErrorMessage(e)
            );
        }
    }


    // =========================================================
    // LOAD CLAIM BY ID
    // =========================================================

    private void loadClaimById() {

        try {

            String value =
                    claimIdField.getText().trim();

            if (value.isEmpty()) {

                showError(
                        "Missing Claim ID",
                        "Please enter a Claim ID."
                );

                return;
            }

            int claimId =
                    Integer.parseInt(value);

            Claim claim =
                    claimController.getClaimById(
                            claimId,
                            admin.getUserID()
                    );

            if (claim == null) {

                showError(
                        "Claim Not Found",
                        "No claim was found with this ID."
                );

                return;
            }

            selectedClaim = claim;

            displayClaimDetails(
                    claim
            );

        } catch (NumberFormatException e) {

            showError(
                    "Invalid Claim ID",
                    "Claim ID must be a number."
            );

        } catch (Exception e) {

            showError(
                    "Claim Loading Error",
                    getErrorMessage(e)
            );
        }
    }


    // =========================================================
    // APPROVE
    // =========================================================

    private void approveSelectedClaim() {

        if (!validateSelectedClaim()) {
            return;
        }

        try {

            if (!"Pending".equalsIgnoreCase(
                    selectedClaim.getClaimStatus()
            )) {

                showError(
                        "Invalid Claim Status",
                        "Only Pending Claims can be approved."
                );

                return;
            }

            claimController.approveClaim(
                    selectedClaim.getClaimID(),
                    admin.getUserID(),
                    reviewNotesArea.getText().trim()
            );

            showInformation(
                    "Claim Approved",
                    "Claim #" +
                            selectedClaim.getClaimID() +
                            " was approved successfully."
            );

            refreshClaims();

        } catch (Exception e) {

            showError(
                    "Approval Error",
                    getErrorMessage(e)
            );
        }
    }


    // =========================================================
    // REJECT
    // =========================================================

    private void rejectSelectedClaim() {

        if (!validateSelectedClaim()) {
            return;
        }

        try {

            if (!"Pending".equalsIgnoreCase(
                    selectedClaim.getClaimStatus()
            )) {

                showError(
                        "Invalid Claim Status",
                        "Only Pending Claims can be rejected."
                );

                return;
            }

            String reason =
                    reviewNotesArea.getText().trim();

            if (reason.isEmpty()) {

                showError(
                        "Rejection Reason Required",
                        "Please enter a reason before rejecting the claim."
                );

                return;
            }

            claimController.rejectClaim(
                    selectedClaim.getClaimID(),
                    admin.getUserID(),
                    reason
            );

            showInformation(
                    "Claim Rejected",
                    "Claim #" +
                            selectedClaim.getClaimID() +
                            " was rejected successfully."
            );

            refreshClaims();

        } catch (Exception e) {

            showError(
                    "Rejection Error",
                    getErrorMessage(e)
            );
        }
    }


    // =========================================================
    // MARK RETURNED
    // =========================================================

    private void markSelectedClaimReturned() {

        if (!validateSelectedClaim()) {
            return;
        }

        try {

            if (!"Approved".equalsIgnoreCase(
                    selectedClaim.getClaimStatus()
            )) {

                showError(
                        "Invalid Claim Status",
                        "Only Approved Claims can be marked as Returned."
                );

                return;
            }

            claimController.markReturned(
                    selectedClaim.getClaimID(),
                    admin.getUserID()
            );

            showInformation(
                    "Item Returned",
                    "Claim #" +
                            selectedClaim.getClaimID() +
                            " was marked as Returned successfully."
            );

            refreshClaims();

        } catch (Exception e) {

            showError(
                    "Return Error",
                    getErrorMessage(e)
            );
        }
    }


    // =========================================================
    // VALIDATE SELECTION
    // =========================================================

    private boolean validateSelectedClaim() {

        if (selectedClaim == null) {

            showError(
                    "No Claim Selected",
                    "Please select a claim first or load it by ID."
            );

            return false;
        }

        return true;
    }


    // =========================================================
    // BUTTON STYLES
    // =========================================================

    private Button createPrimaryButton(
            String text
    ) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: #6366F1;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 18;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }


    private Button createSuccessButton(
            String text
    ) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: #16A34A;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }


    private Button createDangerButton(
            String text
    ) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: #DC2626;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }


    private Button createWarningButton(
            String text
    ) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: #F59E0B;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }


    // =========================================================
    // ALERTS
    // =========================================================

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


    private String getErrorMessage(
            Exception e
    ) {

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