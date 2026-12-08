package gui.pages;

import Service.AuthService;
import Service.SearchPage;
import Service.SearchService;

import gui.components.Sidebar;
import gui.components.UIStyles;

import model.Category;
import model.Location;
import model.SearchCriteria;
import model.ItemSearchResult;

import javafx.collections.FXCollections;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.Scene;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import javafx.util.StringConverter;

import java.util.List;
import java.util.function.IntConsumer;

public class BrowseItemsPage {

    private final Stage stage;

    private final AuthService.AuthResult user;

    private final SearchService searchService;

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

    private final IntConsumer claimAction;


    // =========================================
    // FILTER CONTROLS
    // =========================================

    private TextField keywordField;
    private TextField colorField;

    private ComboBox<Category> categoryComboBox;
    private ComboBox<Location> locationComboBox;

    private ComboBox<String> statusComboBox;
    private ComboBox<String> reportTypeComboBox;

    private DatePicker dateFromPicker;
    private DatePicker dateToPicker;

    private CheckBox includeClosedCheckBox;


    // =========================================
    // RESULTS CONTROLS
    // =========================================

    private VBox resultsContainer;

    private Label resultsLabel;
    private Label pageLabel;

    private Button previousButton;
    private Button nextButton;


    // =========================================
    // PAGINATION
    // =========================================

    private int currentPage = 1;

    private final int pageSize = 10;

    private int totalPages = 1;


    // =========================================
    // CONSTRUCTOR
    // =========================================

    public BrowseItemsPage(
            Stage stage,
            AuthService.AuthResult user,
            SearchService searchService,

            Runnable dashboardAction,
            Runnable lostAction,
            Runnable foundAction,
            Runnable browseAction,
            Runnable smartMatchingAction,
            Runnable reportsAction,
            Runnable claimsAction,
            Runnable notificationsAction,
            Runnable profileAction,
            Runnable logoutAction,

            IntConsumer claimAction
    ) {

        this.stage = stage;
        this.user = user;

        this.searchService = searchService;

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

        this.claimAction = claimAction;
    }


    // =========================================
    // SHOW PAGE
    // =========================================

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

        VBox content = createBrowseContent();

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
                "-fx-background: " +
                        UIStyles.BACKGROUND_COLOR + ";" +
                        "-fx-background-color: " +
                        UIStyles.BACKGROUND_COLOR + ";"
        );

        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1200, 750);

        stage.setScene(scene);
        stage.setTitle("Browse Items");
        stage.show();

        // Initial search
        performSearch();
    }


    // =========================================
    // MAIN CONTENT
    // =========================================

    private VBox createBrowseContent() {

        VBox content = new VBox(20);

        content.setPadding(new Insets(30));

        Label title = new Label("Browse Items");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );

        Label subtitle = new Label(
                "Search for lost and found items around your university."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748B;"
        );

        VBox filters = createFiltersSection();

        HBox resultsHeader = new HBox();

        resultsHeader.setAlignment(Pos.CENTER_LEFT);

        resultsLabel = new Label("Search Results");

        resultsLabel.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );

        resultsHeader.getChildren().add(resultsLabel);

        resultsContainer = new VBox(15);

        HBox pagination = createPagination();

        content.getChildren().addAll(
                title,
                subtitle,
                filters,
                resultsHeader,
                resultsContainer,
                pagination
        );

        return content;
    }


    // =========================================
    // FILTERS SECTION
    // =========================================

    private VBox createFiltersSection() {

        VBox section = new VBox(15);

        section.setPadding(new Insets(20));

        section.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;"
        );

        Label title = new Label("Search Filters");

        title.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );


        // KEYWORD

        keywordField = new TextField();

        keywordField.setPromptText(
                "Search by item name or description..."
        );

        UIStyles.styleField(keywordField);


        // COLOR

        colorField = new TextField();

        colorField.setPromptText("Color");

        UIStyles.styleField(colorField);


        // CATEGORY

        categoryComboBox = new ComboBox<>();

        categoryComboBox.setPromptText("All Categories");

        categoryComboBox.setMaxWidth(Double.MAX_VALUE);


        // LOCATION

        locationComboBox = new ComboBox<>();

        locationComboBox.setPromptText("All Locations");

        locationComboBox.setMaxWidth(Double.MAX_VALUE);


        // STATUS

        statusComboBox = new ComboBox<>();

        statusComboBox.setPromptText("All Statuses");

        statusComboBox.setItems(
                FXCollections.observableArrayList(
                        "All",
                        "Lost",
                        "Found",
                        "Claimed",
                        "Returned"
                )
        );

        statusComboBox.setValue("All");

        statusComboBox.setMaxWidth(Double.MAX_VALUE);


        // REPORT TYPE

        reportTypeComboBox = new ComboBox<>();

        reportTypeComboBox.setPromptText("All Report Types");

        reportTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "All",
                        "Lost",
                        "Found"
                )
        );

        reportTypeComboBox.setValue("All");

        reportTypeComboBox.setMaxWidth(Double.MAX_VALUE);


        // DATE FROM

        dateFromPicker = new DatePicker();

        dateFromPicker.setPromptText("Date From");

        dateFromPicker.setMaxWidth(Double.MAX_VALUE);


        // DATE TO

        dateToPicker = new DatePicker();

        dateToPicker.setPromptText("Date To");

        dateToPicker.setMaxWidth(Double.MAX_VALUE);


        // INCLUDE CLOSED

        includeClosedCheckBox =
                new CheckBox("Include Closed Items");

        includeClosedCheckBox.setSelected(false);

        includeClosedCheckBox.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #334155;"
        );


        // LOAD CATEGORIES AND LOCATIONS

        loadFilterOptions();


        // FILTER GRID

        GridPane grid = new GridPane();

        grid.setHgap(15);

        grid.setVgap(15);

        grid.add(createField("Keyword", keywordField), 0, 0);

        grid.add(createField("Color", colorField), 1, 0);

        grid.add(createField("Category", categoryComboBox), 2, 0);

        grid.add(createField("Location", locationComboBox), 0, 1);

        grid.add(createField("Status", statusComboBox), 1, 1);

        grid.add(createField("Report Type", reportTypeComboBox), 2, 1);

        grid.add(createField("Date From", dateFromPicker), 0, 2);

        grid.add(createField("Date To", dateToPicker), 1, 2);

        grid.add(includeClosedCheckBox, 2, 2);


        // SEARCH BUTTON

        Button searchButton = new Button("Search");

        UIStyles.styleButton(searchButton);

        searchButton.setOnAction(event -> {

            currentPage = 1;

            performSearch();
        });


        // RESET BUTTON

        Button resetButton = new Button("Reset Filters");

        UIStyles.styleSecondaryButton(resetButton);

        resetButton.setOnAction(event -> resetFilters());


        HBox buttons = new HBox(
                10,
                searchButton,
                resetButton
        );

        section.getChildren().addAll(
                title,
                grid,
                buttons
        );

        return section;
    }


    // =========================================
    // LOAD FILTER OPTIONS
    // =========================================

    private void loadFilterOptions() {

        try {

            List<Category> categories =
                    searchService.getCategories();

            categoryComboBox.setItems(
                    FXCollections.observableArrayList(categories)
            );

            categoryComboBox.setConverter(
                    new StringConverter<>() {

                        @Override
                        public String toString(Category category) {

                            return category == null
                                    ? ""
                                    : category.getCategoryName();
                        }

                        @Override
                        public Category fromString(String value) {
                            return null;
                        }
                    }
            );


            List<Location> locations =
                    searchService.getLocations();

            locationComboBox.setItems(
                    FXCollections.observableArrayList(locations)
            );

            locationComboBox.setConverter(
                    new StringConverter<>() {

                        @Override
                        public String toString(Location location) {

                            return location == null
                                    ? ""
                                    : location.getLocationName();
                        }

                        @Override
                        public Location fromString(String value) {
                            return null;
                        }
                    }
            );

        } catch (Exception e) {

            showError(
                    "Could not load search filters",
                    e
            );
        }
    }


    // =========================================
    // PERFORM SEARCH
    // =========================================

    private void performSearch() {

        try {

            SearchCriteria criteria =
                    new SearchCriteria();

            criteria.keyword =
                    emptyToNull(keywordField.getText());

            criteria.color =
                    emptyToNull(colorField.getText());


            Category selectedCategory =
                    categoryComboBox.getValue();

            if (selectedCategory != null) {

                criteria.categoryId =
                        selectedCategory.getCategoryID();
            }


            Location selectedLocation =
                    locationComboBox.getValue();

            if (selectedLocation != null) {

                criteria.locationId =
                        selectedLocation.getLocationID();
            }


            String selectedStatus =
                    statusComboBox.getValue();

            if (selectedStatus != null
                    && !selectedStatus.equals("All")) {

                criteria.status = selectedStatus;
            }


            String selectedReportType =
                    reportTypeComboBox.getValue();

            if ("Lost".equals(selectedReportType)) {

                criteria.reportType = SearchCriteria.LOST;

            } else if ("Found".equals(selectedReportType)) {

                criteria.reportType = SearchCriteria.FOUND;
            }


            criteria.dateFrom = dateFromPicker.getValue();

            criteria.dateTo = dateToPicker.getValue();


            if (criteria.dateFrom != null
                    && criteria.dateTo != null
                    && criteria.dateFrom.isAfter(criteria.dateTo)) {

                showWarning(
                        "Invalid Date Range",
                        "Date From cannot be after Date To."
                );

                return;
            }


            criteria.includeClosed =
                    includeClosedCheckBox.isSelected();

            criteria.page = currentPage;

            criteria.pageSize = pageSize;


            SearchPage page =
                    searchService.search(criteria);

            displayResults(page);

        } catch (Exception e) {

            e.printStackTrace();

            showError(
                    "Search Failed",
                    e
            );
        }
    }


    // =========================================
    // DISPLAY RESULTS
    // =========================================

    private void displayResults(SearchPage page) {

        resultsContainer.getChildren().clear();

        if (page == null || page.results == null
                || page.results.isEmpty()) {

            Label emptyLabel = new Label(
                    "No items found matching your search."
            );

            emptyLabel.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-text-fill: #64748B;"
            );

            VBox emptyCard = new VBox(emptyLabel);

            emptyCard.setPadding(new Insets(25));

            emptyCard.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-background-radius: 12;"
            );

            resultsContainer.getChildren().add(emptyCard);

            resultsLabel.setText("Search Results (0)");

            totalPages = 1;

            updatePagination();

            return;
        }


        resultsLabel.setText(
                "Search Results (" + page.total + ")"
        );

        totalPages = Math.max(1, page.totalPages);

        currentPage = page.page;


        for (ItemSearchResult result : page.results) {

            resultsContainer.getChildren().add(
                    createBrowseItemCard(result)
            );
        }

        updatePagination();
    }


    // =========================================
    // CREATE ITEM CARD
    // =========================================

    private VBox createBrowseItemCard(ItemSearchResult item) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;"
        );


        // ITEM NAME

        Label name = new Label(
                safeText(item.itemName, "Unknown Item")
        );

        name.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );


        // STATUS

        Label status = new Label(
                safeText(item.status, "Unknown")
        );

        status.setStyle(getStatusStyle(item.status));


        // REPORT TYPE

        Label reportType = new Label(
                safeText(item.reportType, "Report")
        );

        reportType.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #2563EB;"
        );


        HBox topRow = new HBox(
                12,
                name,
                status,
                reportType
        );

        topRow.setAlignment(Pos.CENTER_LEFT);


        // ITEM INFORMATION

        Label color = createDetailLabel("Color", item.color);

        Label brand = createDetailLabel("Brand", item.brand);

        Label category = createDetailLabel("Category", item.categoryName);

        Label location = createDetailLabel("Location", item.locationName);

        Label building = createDetailLabel("Building", item.building);

        Label description = createDetailLabel(
                "Description",
                item.description
        );

        Label eventDate = createDetailLabel(
                "Event Date",
                String.valueOf(item.eventDate)
        );

        Label reportId = createDetailLabel(
                "Report ID",
                getReportId(item)
        );


        GridPane details = new GridPane();

        details.setHgap(25);

        details.setVgap(10);

        details.add(color, 0, 0);

        details.add(brand, 1, 0);

        details.add(category, 0, 1);

        details.add(location, 1, 1);

        details.add(building, 0, 2);

        details.add(eventDate, 1, 2);

        details.add(reportId, 0, 3);

        details.add(description, 1, 3);


        card.getChildren().addAll(
                topRow,
                details
        );


        // =========================================
        // CLAIM BUTTON
        // =========================================

        if ("Found".equalsIgnoreCase(item.status)
                && item.foundReportId != null) {

            Button claimButton =
                    new Button("This Might Be Mine");

            UIStyles.styleButton(claimButton);

            claimButton.setOnAction(event ->
                    claimAction.accept(item.foundReportId)
            );

            HBox actionBox = new HBox(claimButton);

            actionBox.setAlignment(Pos.CENTER_RIGHT);

            card.getChildren().add(actionBox);
        }


        return card;
    }


    // =========================================
    // DETAIL LABEL
    // =========================================

    private Label createDetailLabel(
            String title,
            Object value
    ) {

        String text = value == null
                ? "Not available"
                : value.toString();

        Label label = new Label(
                title + ": " + text
        );

        label.setWrapText(true);

        label.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #475569;"
        );

        return label;
    }


    // =========================================
    // REPORT ID
    // =========================================

    private String getReportId(ItemSearchResult item) {

        if (item.lostReportId != null) {

            return String.valueOf(item.lostReportId);
        }

        if (item.foundReportId != null) {

            return String.valueOf(item.foundReportId);
        }

        return "Not available";
    }


    // =========================================
    // SAFE TEXT
    // =========================================

    private String safeText(String value, String fallback) {

        if (value == null || value.isBlank()) {
            return fallback;
        }

        return value;
    }


    // =========================================
    // STATUS STYLE
    // =========================================

    private String getStatusStyle(String status) {

        String background;
        String foreground;

        if (status == null) {

            background = "#E2E8F0";
            foreground = "#334155";

        } else {

            switch (status.toLowerCase()) {

                case "lost" -> {
                    background = "#FEE2E2";
                    foreground = "#B91C1C";
                }

                case "found" -> {
                    background = "#DCFCE7";
                    foreground = "#15803D";
                }

                case "claimed" -> {
                    background = "#FEF3C7";
                    foreground = "#B45309";
                }

                case "returned" -> {
                    background = "#DBEAFE";
                    foreground = "#1D4ED8";
                }

                default -> {
                    background = "#E2E8F0";
                    foreground = "#334155";
                }
            }
        }

        return
                "-fx-background-color: " + background + ";" +
                        "-fx-text-fill: " + foreground + ";" +
                        "-fx-padding: 5 10 5 10;" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;";
    }


    // =========================================
    // PAGINATION
    // =========================================

    private HBox createPagination() {

        HBox pagination = new HBox(15);

        pagination.setAlignment(Pos.CENTER);

        previousButton = new Button("Previous");

        nextButton = new Button("Next");

        pageLabel = new Label("Page 1 of 1");

        UIStyles.styleSecondaryButton(previousButton);

        UIStyles.styleButton(nextButton);


        previousButton.setOnAction(event -> {

            if (currentPage > 1) {

                currentPage--;

                performSearch();
            }
        });


        nextButton.setOnAction(event -> {

            if (currentPage < totalPages) {

                currentPage++;

                performSearch();
            }
        });


        pagination.getChildren().addAll(
                previousButton,
                pageLabel,
                nextButton
        );

        return pagination;
    }


    // =========================================
    // UPDATE PAGINATION
    // =========================================

    private void updatePagination() {

        pageLabel.setText(
                "Page " + currentPage + " of " + totalPages
        );

        previousButton.setDisable(currentPage <= 1);

        nextButton.setDisable(currentPage >= totalPages);
    }


    // =========================================
    // RESET FILTERS
    // =========================================

    private void resetFilters() {

        keywordField.clear();

        colorField.clear();

        categoryComboBox.setValue(null);

        locationComboBox.setValue(null);

        statusComboBox.setValue("All");

        reportTypeComboBox.setValue("All");

        dateFromPicker.setValue(null);

        dateToPicker.setValue(null);

        includeClosedCheckBox.setSelected(false);

        currentPage = 1;

        performSearch();
    }


    // =========================================
    // FORM FIELD
    // =========================================

    private VBox createField(String title, Node field) {

        Label label = new Label(title);

        label.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #334155;"
        );

        VBox box = new VBox(7, label, field);

        box.setMaxWidth(Double.MAX_VALUE);

        GridPane.setHgrow(box, Priority.ALWAYS);

        return box;
    }


    // =========================================
    // EMPTY STRING TO NULL
    // =========================================

    private String emptyToNull(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }


    // =========================================
    // WARNING ALERT
    // =========================================

    private void showWarning(
            String title,
            String message
    ) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Warning");

        alert.setHeaderText(title);

        alert.setContentText(message);

        alert.showAndWait();
    }


    // =========================================
    // ERROR ALERT
    // =========================================

    private void showError(
            String title,
            Exception e
    ) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Error");

        alert.setHeaderText(title);

        alert.setContentText(getErrorMessage(e));

        alert.showAndWait();
    }


    // =========================================
    // ERROR MESSAGE
    // =========================================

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