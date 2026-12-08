
        package gui.pages;

import Service.AuthService;
import Service.MatchingService;
import Service.TransactionManager;

import dao.LostReportDAO;
import dao.FoundReportDAO;

import gui.components.Sidebar;
import gui.components.UIStyles;

import model.LostReport;
import model.FoundReport;
import model.ItemSearchResult;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SmartMatchingPage {

    private final Stage stage;
    private final AuthService.AuthResult user;
    private final TransactionManager transactionManager;

    private final LostReportDAO lostReportDAO;
    private final FoundReportDAO foundReportDAO;
    private final MatchingService matchingService;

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

    private VBox strongMatchesContainer;
    private VBox possibleMatchesContainer;

    private Label summaryLabel;

    public SmartMatchingPage(
            Stage stage,
            AuthService.AuthResult user,
            TransactionManager transactionManager,
            LostReportDAO lostReportDAO,
            FoundReportDAO foundReportDAO,
            MatchingService matchingService,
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
        this.transactionManager = transactionManager;

        this.lostReportDAO = lostReportDAO;
        this.foundReportDAO = foundReportDAO;
        this.matchingService = matchingService;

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
                "-fx-background-color: "
                        + UIStyles.BACKGROUND_COLOR + ";"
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

        Label title = new Label("Smart Matching");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );

        Label subtitle = new Label(
                "Potential matches related to your own lost and found reports."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748B;"
        );

        summaryLabel = new Label("Finding matches...");

        summaryLabel.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #475569;"
        );

        strongMatchesContainer = new VBox(14);
        possibleMatchesContainer = new VBox(14);

        content.getChildren().addAll(
                title,
                subtitle,
                summaryLabel,
                createSectionTitle("Strong Matches", "80% - 100%"),
                strongMatchesContainer,
                createSectionTitle("Possible Matches", "60% - 79%"),
                possibleMatchesContainer
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1200, 750);

        stage.setScene(scene);
        stage.setTitle("Smart Matching");
        stage.show();

        loadMatches();
    }

    private HBox createSectionTitle(
            String titleText,
            String range
    ) {

        Label title = new Label(titleText);

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );

        Label badge = new Label(range);

        badge.setStyle(
                "-fx-background-color: #DBEAFE;" +
                        "-fx-text-fill: #1D4ED8;" +
                        "-fx-padding: 5 10 5 10;" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        HBox row = new HBox(10, title, badge);

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private void loadMatches() {

        try {

            List<ItemSearchResult> matches =
                    transactionManager.execute(con -> {

                        Map<Integer, ItemSearchResult> uniqueMatches =
                                new LinkedHashMap<>();

                        List<LostReport> myLostReports =
                                lostReportDAO.findByUserId(
                                        con,
                                        user.getUserID()
                                );

                        List<FoundReport> myFoundReports =
                                foundReportDAO.findByUserId(
                                        con,
                                        user.getUserID()
                                );

                        // Search for found items matching the user's lost reports.
                        for (LostReport report : myLostReports) {

                            List<ItemSearchResult> results =
                                    matchingService.findMatchesForLostItem(
                                            con,
                                            report.getItemID()
                                    );

                            addBestMatches(uniqueMatches, results);
                        }

                        // Search for lost items matching the user's found reports.
                        for (FoundReport report : myFoundReports) {

                            List<ItemSearchResult> results =
                                    matchingService.findMatchesForFoundItem(
                                            con,
                                            report.getItemID()
                                    );

                            addBestMatches(uniqueMatches, results);
                        }

                        return new ArrayList<>(uniqueMatches.values());
                    });

            displayMatches(matches);

        } catch (Exception e) {

            e.printStackTrace();

            showError(
                    "Could not load matching results",
                    e.getMessage()
            );
        }
    }

    private void addBestMatches(
            Map<Integer, ItemSearchResult> uniqueMatches,
            List<ItemSearchResult> results
    ) {

        if (results == null) {
            return;
        }

        for (ItemSearchResult result : results) {

            if (result == null || result.matchScore < 60) {
                continue;
            }

            ItemSearchResult existing =
                    uniqueMatches.get(result.itemId);

            if (existing == null ||
                    result.matchScore > existing.matchScore) {

                uniqueMatches.put(result.itemId, result);
            }
        }
    }

    private void displayMatches(
            List<ItemSearchResult> matches
    ) {

        strongMatchesContainer.getChildren().clear();
        possibleMatchesContainer.getChildren().clear();

        int strongCount = 0;
        int possibleCount = 0;

        if (matches != null) {

            matches.sort(
                    (a, b) -> Integer.compare(
                            b.matchScore,
                            a.matchScore
                    )
            );

            for (ItemSearchResult match : matches) {

                if (match.matchScore >= 80) {

                    strongMatchesContainer.getChildren().add(
                            createMatchCard(match)
                    );

                    strongCount++;

                } else if (match.matchScore >= 60) {

                    possibleMatchesContainer.getChildren().add(
                            createMatchCard(match)
                    );

                    possibleCount++;
                }
            }
        }

        summaryLabel.setText(
                "Found " +
                        (strongCount + possibleCount) +
                        " potential match(es) for your reports."
        );

        if (strongCount == 0) {

            strongMatchesContainer.getChildren().add(
                    createEmptyMessage(
                            "No strong matches found yet."
                    )
            );
        }

        if (possibleCount == 0) {

            possibleMatchesContainer.getChildren().add(
                    createEmptyMessage(
                            "No possible matches found yet."
                    )
            );
        }
    }

    private VBox createMatchCard(
            ItemSearchResult item
    ) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(18));

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 12;"
        );

        ImageView imageView = new ImageView();

        imageView.setFitWidth(125);
        imageView.setFitHeight(110);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        Image image = loadItemImage(item.itemId);

        if (image != null) {
            imageView.setImage(image);
        }

        VBox imageBox = new VBox(imageView);

        imageBox.setMinWidth(140);
        imageBox.setAlignment(Pos.CENTER);

        imageBox.setStyle(
                "-fx-background-color: #F1F5F9;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 8;"
        );

        Label name = new Label(
                safeText(item.itemName, "Unknown Item")
        );

        name.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );

        String reportType = getReportType(item);

        Label reportTypeLabel = new Label(
                reportType + " report"
        );

        reportTypeLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #2563EB;"
        );

        Label location = detailLabel(
                "Location",
                item.locationName
        );

        Label date = detailLabel(
                "Date",
                item.eventDate
        );

        Label status = detailLabel(
                "Status",
                item.status
        );

        Label category = detailLabel(
                "Category",
                item.categoryName
        );

        Label score = new Label(
                item.matchScore + "% Match"
        );

        score.setStyle(
                "-fx-background-color: " +
                        (item.matchScore >= 80
                                ? "#DCFCE7"
                                : "#FEF3C7") + ";" +

                        "-fx-text-fill: " +
                        (item.matchScore >= 80
                                ? "#15803D"
                                : "#B45309") + ";" +

                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 7 12 7 12;" +
                        "-fx-background-radius: 20;"
        );

        Button viewButton = new Button("View Details");

        UIStyles.styleButton(viewButton);

        viewButton.setOnAction(
                event -> showDetails(item)
        );

        VBox information = new VBox(
                8,
                name,
                reportTypeLabel,
                location,
                date,
                status,
                category
        );

        HBox.setHgrow(
                information,
                Priority.ALWAYS
        );

        VBox right = new VBox(
                12,
                score,
                viewButton
        );

        right.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(
                18,
                imageBox,
                information,
                right
        );

        row.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().add(row);

        return card;
    }

    private String getReportType(
            ItemSearchResult item
    ) {

        if (item.lostReportId != null) {
            return "Lost";
        }

        if (item.foundReportId != null) {
            return "Found";
        }

        return "Potential Match";
    }

    private Label detailLabel(
            String title,
            Object value
    ) {

        Label label = new Label(
                title + ": " +
                        (value == null
                                ? "Not available"
                                : value.toString())
        );

        label.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #475569;"
        );

        label.setWrapText(true);

        return label;
    }

    private VBox createEmptyMessage(
            String message
    ) {

        Label label = new Label(message);

        label.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #64748B;"
        );

        VBox box = new VBox(label);

        box.setPadding(new Insets(18));

        box.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;"
        );

        return box;
    }

    private Image loadItemImage(int itemId) {

        try {

            String fileUrl = transactionManager.execute(con -> {

                String sql =
                        "SELECT TOP 1 a.FileURL " +
                                "FROM ItemImages ii " +
                                "INNER JOIN Attachments a " +
                                "ON a.AttachmentID = ii.AttachmentID " +
                                "WHERE ii.ItemID = ? " +
                                "ORDER BY a.UploadedAt DESC";

                try (PreparedStatement statement =
                             con.prepareStatement(sql)) {

                    statement.setInt(1, itemId);

                    try (ResultSet resultSet =
                                 statement.executeQuery()) {

                        if (resultSet.next()) {
                            return resultSet.getString("FileURL");
                        }

                        return null;
                    }

                } catch (SQLException e) {

                    throw new RuntimeException(
                            "Could not load item image.",
                            e
                    );
                }
            });

            if (fileUrl == null || fileUrl.isBlank()) {
                return null;
            }

            String imageLocation = fileUrl.trim();

            if (!imageLocation.matches(
                    "(?i)^[a-z][a-z0-9+.-]*:.*"
            )) {

                imageLocation = new File(
                        imageLocation
                ).toURI().toString();
            }

            Image image = new Image(
                    imageLocation,
                    125,
                    110,
                    true,
                    true,
                    true
            );

            return image.isError() ? null : image;

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }

    private void showDetails(
            ItemSearchResult item
    ) {

        String details =
                "Item: " +
                        safeText(item.itemName, "Unknown") + "\n" +

                        "Report Type: " +
                        getReportType(item) + "\n" +

                        "Category: " +
                        safeText(item.categoryName, "Not available") + "\n" +

                        "Color: " +
                        safeText(item.color, "Not available") + "\n" +

                        "Brand: " +
                        safeText(item.brand, "Not available") + "\n" +

                        "Location: " +
                        safeText(item.locationName, "Not available") + "\n" +

                        "Building: " +
                        safeText(item.building, "Not available") + "\n" +

                        "Date: " +
                        (item.eventDate == null
                                ? "Not available"
                                : item.eventDate.toString()) + "\n" +

                        "Match Score: " +
                        item.matchScore + "%\n\n" +

                        "Description:\n" +
                        safeText(item.description, "No description.");

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("Match Details");
        alert.setHeaderText("Potential Matching Item");
        alert.setContentText(details);

        alert.showAndWait();
    }

    private String safeText(
            String value,
            String fallback
    ) {

        return value == null || value.isBlank()
                ? fallback
                : value;
    }

    private void showError(
            String title,
            String message
    ) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle("Smart Matching");
        alert.setHeaderText(title);

        alert.setContentText(
                message == null || message.isBlank()
                        ? "An unexpected error occurred."
                        : message
        );

        alert.showAndWait();
    }
}
