
        package gui.pages;

import Service.AuthService;
import Service.ClaimService;
import Service.TransactionManager;

import model.Claim;

import gui.components.Sidebar;
import gui.components.UIStyles;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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

public class MyClaimsPage {

    private final Stage stage;
    private final AuthService.AuthResult user;

    private final ClaimService claimService;
    private final TransactionManager tx;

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

    private VBox claimsContainer;

    private Label totalLabel;
    private Label pendingLabel;
    private Label approvedLabel;
    private Label rejectedLabel;

    private ComboBox<String> statusFilter;
    private TextField searchField;

    private List<Claim> allClaims;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy - hh:mm a");

    public MyClaimsPage(
            Stage stage,
            AuthService.AuthResult user,
            ClaimService claimService,
            TransactionManager tx,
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
        this.tx = tx;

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

        root.setStyle(
                "-fx-background-color: #F1F5F9;"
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

        VBox content = new VBox(22);

        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #F1F5F9;");

        // Header
        HBox header = createHeader();

        // Statistics
        HBox statistics = createStatistics();

        // Filters
        VBox filters = createFilters();

        // Claims
        claimsContainer = new VBox(15);

        Label claimsTitle = new Label("My Claim Requests");

        claimsTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 20)
        );

        claimsTitle.setTextFill(Color.web("#0F172A"));

        content.getChildren().addAll(
                header,
                statistics,
                filters,
                claimsTitle,
                claimsContainer
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F1F5F9; -fx-background-color: #F1F5F9;"
        );

        root.setCenter(scrollPane);

        loadClaims();

        return new Scene(root, 1200, 750);
    }

    // =========================================================
    // Header
    // =========================================================

    private HBox createHeader() {

        VBox titleBox = new VBox(6);

        Label title = new Label("My Claims");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 30)
        );

        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label(
                "Track and manage your submitted claim requests."
        );

        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#64748B"));

        titleBox.getChildren().addAll(title, subtitle);

        Button refreshButton = new Button("Refresh");

        UIStyles.styleSecondaryButton(refreshButton);

        refreshButton.setOnAction(e -> loadClaims());

        HBox header = new HBox(titleBox, refreshButton);

        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(20);

        HBox.setHgrow(titleBox, Priority.ALWAYS);

        return header;
    }

    // =========================================================
    // Statistics
    // =========================================================

    private HBox createStatistics() {

        totalLabel = new Label("0");
        pendingLabel = new Label("0");
        approvedLabel = new Label("0");
        rejectedLabel = new Label("0");

        VBox totalCard = createStatCard(
                "Total Claims",
                totalLabel,
                "#2563EB"
        );

        VBox pendingCard = createStatCard(
                "Pending",
                pendingLabel,
                "#D97706"
        );

        VBox approvedCard = createStatCard(
                "Approved",
                approvedLabel,
                "#16A34A"
        );

        VBox rejectedCard = createStatCard(
                "Rejected",
                rejectedLabel,
                "#DC2626"
        );

        HBox statistics = new HBox(
                15,
                totalCard,
                pendingCard,
                approvedCard,
                rejectedCard
        );

        statistics.setAlignment(Pos.CENTER);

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
        card.setPrefWidth(220);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: #E2E8F0;"
        );

        return card;
    }

    // =========================================================
    // Filters
    // =========================================================

    private VBox createFilters() {

        Label filterTitle = new Label("Filter Claims");

        filterTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 16)
        );

        searchField = new TextField();

        searchField.setPromptText(
                "Search by Claim ID or Found Report ID"
        );

        UIStyles.styleField(searchField);

        statusFilter = new ComboBox<>();

        statusFilter.getItems().addAll(
                "All",
                "Pending",
                "Approved",
                "Rejected"
        );

        statusFilter.setValue("All");

        statusFilter.setPrefWidth(180);

        Button searchButton = new Button("Search");

        UIStyles.styleButton(searchButton);

        searchButton.setOnAction(e -> applyFilters());

        Button clearButton = new Button("Clear");

        UIStyles.styleSecondaryButton(clearButton);

        clearButton.setOnAction(e -> {

            searchField.clear();
            statusFilter.setValue("All");

            displayClaims(allClaims);
        });

        HBox controls = new HBox(
                12,
                searchField,
                statusFilter,
                searchButton,
                clearButton
        );

        controls.setAlignment(Pos.CENTER_LEFT);

        VBox filters = new VBox(
                12,
                filterTitle,
                controls
        );

        filters.setPadding(new Insets(20));

        filters.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 12;"
        );

        return filters;
    }

    // =========================================================
    // Load Claims
    // =========================================================

    private void loadClaims() {

        try {

            allClaims = claimService.getMyClaims(user.getUserID());

            updateStatistics();

            applyFilters();

        } catch (Exception ex) {

            showError(
                    "Failed to load claims",
                    ex.getMessage()
            );
        }
    }

    // =========================================================
    // Statistics Update
    // =========================================================

    private void updateStatistics() {

        int pending = 0;
        int approved = 0;
        int rejected = 0;

        if (allClaims != null) {

            for (Claim claim : allClaims) {

                switch (claim.getClaimStatus()) {

                    case "Pending":
                        pending++;
                        break;

                    case "Approved":
                        approved++;
                        break;

                    case "Rejected":
                        rejected++;
                        break;
                }
            }
        }

        totalLabel.setText(String.valueOf(allClaims.size()));
        pendingLabel.setText(String.valueOf(pending));
        approvedLabel.setText(String.valueOf(approved));
        rejectedLabel.setText(String.valueOf(rejected));
    }

    // =========================================================
    // Apply Filters
    // =========================================================

    private void applyFilters() {

        if (allClaims == null) {
            return;
        }

        String status = statusFilter.getValue();

        String keyword = searchField.getText()
                .trim()
                .toLowerCase();

        ObservableList<Claim> filtered =
                FXCollections.observableArrayList();

        for (Claim claim : allClaims) {

            boolean matchesStatus =
                    status == null ||
                            status.equals("All") ||
                            status.equals(claim.getClaimStatus());

            boolean matchesKeyword =
                    keyword.isEmpty() ||
                            String.valueOf(claim.getClaimID()).contains(keyword) ||
                            String.valueOf(claim.getFoundReportID()).contains(keyword);

            if (matchesStatus && matchesKeyword) {
                filtered.add(claim);
            }
        }

        displayClaims(filtered);
    }

    // =========================================================
    // Display Claims
    // =========================================================

    private void displayClaims(List<Claim> claims) {

        claimsContainer.getChildren().clear();

        if (claims == null || claims.isEmpty()) {

            showEmptyState();

            return;
        }

        for (Claim claim : claims) {

            claimsContainer.getChildren().add(
                    createClaimCard(claim)
            );
        }
    }

    // =========================================================
    // Claim Card
    // =========================================================

    private VBox createClaimCard(Claim claim) {

        VBox card = new VBox(15);

        card.setPadding(new Insets(22));

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 12;"
        );

        // Top section
        HBox top = new HBox();

        VBox information = new VBox(7);

        Label claimTitle = new Label(
                "Claim #" + claim.getClaimID()
        );

        claimTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 18)
        );

        claimTitle.setTextFill(Color.web("#0F172A"));

        Label reportId = new Label(
                "Found Report ID: #" + claim.getFoundReportID()
        );

        reportId.setTextFill(Color.web("#64748B"));

        Label date = new Label(
                "Submitted: " +
                        claim.getClaimDate().format(DATE_FORMAT)
        );

        date.setTextFill(Color.web("#64748B"));

        information.getChildren().addAll(
                claimTitle,
                reportId,
                date
        );

        Label status = createStatusLabel(
                claim.getClaimStatus()
        );

        top.getChildren().addAll(information, status);

        top.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(information, Priority.ALWAYS);

        // Review notes
        VBox notesBox = new VBox(5);

        Label notesTitle = new Label("Admin Review Notes");

        notesTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 13)
        );

        notesTitle.setTextFill(Color.web("#334155"));

        String notes = claim.getReviewNotes();

        if (notes == null || notes.isBlank()) {
            notes = "No review notes available yet.";
        }

        Label notesText = new Label(notes);

        notesText.setWrapText(true);

        notesText.setTextFill(Color.web("#64748B"));

        notesBox.getChildren().addAll(
                notesTitle,
                notesText
        );

        // Buttons
        HBox actions = new HBox(10);

        Button detailsButton = new Button("View Details");

        UIStyles.styleSecondaryButton(detailsButton);

        detailsButton.setOnAction(e -> showClaimDetails(claim));

        actions.getChildren().add(detailsButton);

        if ("Pending".equals(claim.getClaimStatus())) {

            Button cancelButton = new Button("Cancel Claim");

            cancelButton.setStyle(
                    "-fx-background-color: #FEE2E2;" +
                            "-fx-text-fill: #B91C1C;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 7;" +
                            "-fx-padding: 9 16;"
            );

            cancelButton.setOnAction(e -> cancelClaim(claim));

            actions.getChildren().add(cancelButton);
        }

        card.getChildren().addAll(
                top,
                notesBox,
                actions
        );

        return card;
    }

    // =========================================================
    // Status Label
    // =========================================================

    private Label createStatusLabel(String status) {

        Label label = new Label(status);

        label.setFont(
                Font.font("Arial", FontWeight.BOLD, 12)
        );

        label.setPadding(new Insets(7, 13, 7, 13));

        switch (status) {

            case "Pending":

                label.setStyle(
                        "-fx-background-color: #FEF3C7;" +
                                "-fx-text-fill: #92400E;" +
                                "-fx-background-radius: 20;"
                );

                break;

            case "Approved":

                label.setStyle(
                        "-fx-background-color: #DCFCE7;" +
                                "-fx-text-fill: #166534;" +
                                "-fx-background-radius: 20;"
                );

                break;

            case "Rejected":

                label.setStyle(
                        "-fx-background-color: #FEE2E2;" +
                                "-fx-text-fill: #991B1B;" +
                                "-fx-background-radius: 20;"
                );

                break;
        }

        return label;
    }

    // =========================================================
    // View Claim Details
    // =========================================================

    private void showClaimDetails(Claim claim) {

        String notes = claim.getReviewNotes();

        if (notes == null || notes.isBlank()) {
            notes = "No review notes available.";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Claim Details");
        alert.setHeaderText("Claim #" + claim.getClaimID());

        alert.setContentText(
                "Claim ID: " + claim.getClaimID() + "\n\n" +

                        "Found Report ID: " +
                        claim.getFoundReportID() + "\n\n" +

                        "Claimant User ID: " +
                        claim.getClaimantUserID() + "\n\n" +

                        "Status: " +
                        claim.getClaimStatus() + "\n\n" +

                        "Submitted At: " +
                        claim.getClaimDate().format(DATE_FORMAT) + "\n\n" +

                        "Admin Notes: " + notes
        );

        alert.showAndWait();
    }

    // =========================================================
    // Cancel Claim
    // =========================================================

    private void cancelClaim(Claim claim) {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Cancel Claim");
        confirmation.setHeaderText("Cancel Claim #" + claim.getClaimID());

        confirmation.setContentText(
                "Are you sure you want to cancel this claim?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == javafx.scene.control.ButtonType.OK) {

                try {

                    claimService.cancelClaim(
                            claim.getClaimID(),
                            user.getUserID()
                    );

                    showInformation(
                            "Claim Cancelled",
                            "Your claim has been cancelled successfully."
                    );

                    loadClaims();

                } catch (Exception ex) {

                    showError(
                            "Failed to cancel claim",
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

        emptyBox.setPadding(new Insets(45));

        Label title = new Label("No Claims Found");

        title.setFont(
                Font.font("Arial", FontWeight.BOLD, 20)
        );

        title.setTextFill(Color.web("#334155"));

        Label message = new Label(
                "You haven't submitted any claim requests yet."
        );

        message.setTextFill(Color.web("#64748B"));

        emptyBox.getChildren().addAll(
                title,
                message
        );

        claimsContainer.getChildren().add(emptyBox);
    }

    // =========================================================
    // Alerts
    // =========================================================

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);

        alert.setContentText(
                message == null ? "An unexpected error occurred." : message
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
