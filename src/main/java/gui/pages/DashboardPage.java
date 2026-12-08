package gui.pages;

import Service.AuthService;
import Service.ActivityService;
import Service.DashboardService;
import Service.ActivityService.ActivitySummary;

import gui.components.Sidebar;
import gui.components.StatCard;
import gui.components.UIStyles;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;

import model.LostReport;
import model.FoundReport;
import model.Claim;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class DashboardPage {

    private final Stage stage;

    private final DashboardService dashboardService;
    private final ActivityService activityService;

    private final AuthService.AuthResult user;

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


    public DashboardPage(
            Stage stage,
            DashboardService dashboardService,
            ActivityService activityService,
            AuthService.AuthResult user,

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

        this.dashboardService = dashboardService;
        this.activityService = activityService;

        this.user = user;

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


    // =========================================
    // SHOW DASHBOARD
    // =========================================

    public void show() {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: " +
                        UIStyles.BACKGROUND_COLOR + ";"
        );


        // =========================================
        // SIDEBAR
        // =========================================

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


        // Sidebar ScrollPane

        ScrollPane sidebarScroll = new ScrollPane(sidebar);

        sidebarScroll.setFitToWidth(true);

        sidebarScroll.setFitToHeight(false);

        sidebarScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        sidebarScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        sidebarScroll.setMinWidth(310);

        sidebarScroll.setPrefWidth(310);

        sidebarScroll.setMaxWidth(310);

        sidebarScroll.setPannable(true);

        sidebarScroll.setStyle(
                "-fx-background-color: #0F172A;" +
                        "-fx-background: #0F172A;" +
                        "-fx-border-color: transparent;"
        );

        root.setLeft(sidebarScroll);


        // =========================================
        // DASHBOARD CONTENT
        // =========================================

        VBox content = createDashboardContent();


        // Main ScrollPane

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setFitToHeight(false);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPannable(true);

        scrollPane.setStyle(
                "-fx-background-color: " +
                        UIStyles.BACKGROUND_COLOR + ";" +
                        "-fx-background: " +
                        UIStyles.BACKGROUND_COLOR + ";" +
                        "-fx-border-color: transparent;"
        );

        root.setCenter(scrollPane);


        // =========================================
        // SCENE
        // =========================================

        Scene scene = new Scene(root, 1200, 750);

        stage.setScene(scene);

        stage.setTitle(
                "Lost & Found University - Dashboard"
        );

        stage.show();
    }


    // =========================================
    // DASHBOARD CONTENT
    // =========================================

    private VBox createDashboardContent() {

        VBox content = new VBox(25);

        content.setPadding(
                new Insets(30, 30, 50, 30)
        );

        content.setFillWidth(true);

        content.setMaxWidth(Double.MAX_VALUE);

        // Prevent vertical compression
        content.setMinHeight(Region.USE_PREF_SIZE);


        // Welcome

        Label welcomeLabel = new Label(
                "Welcome, " + user.getFullName() + "!"
        );

        welcomeLabel.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );


        Label subtitle = new Label(
                "Here's what's happening with your account."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #64748B;"
        );


        VBox welcomeSection = new VBox(
                7,
                welcomeLabel,
                subtitle
        );


        // Statistics

        VBox statisticsSection =
                createStatisticsSection();


        // Quick Actions

        VBox quickActionsSection =
                createQuickActionsSection();


        // Bottom Section

        HBox bottomSection = new HBox(20);

        bottomSection.setAlignment(Pos.TOP_LEFT);

        bottomSection.setFillHeight(true);

        bottomSection.setMaxWidth(Double.MAX_VALUE);


        VBox recentActivity =
                createRecentActivity();

        VBox accountInformation =
                createAccountInformation();


        HBox.setHgrow(
                recentActivity,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                accountInformation,
                Priority.ALWAYS
        );


        recentActivity.setMinWidth(0);

        accountInformation.setMinWidth(0);

        recentActivity.setMaxWidth(Double.MAX_VALUE);

        accountInformation.setMaxWidth(Double.MAX_VALUE);


        bottomSection.getChildren().addAll(
                recentActivity,
                accountInformation
        );


        // Add All Sections

        content.getChildren().addAll(
                welcomeSection,
                statisticsSection,
                quickActionsSection,
                bottomSection
        );

        return content;
    }


    // =========================================
    // STATISTICS SECTION
    // =========================================

    private VBox createStatisticsSection() {

        VBox section = new VBox(15);

        Label title = new Label("Overview");

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );


        var stats = dashboardService.getUserDashboard(
                user.getUserID()
        );


        GridPane grid = new GridPane();

        grid.setHgap(15);

        grid.setVgap(15);

        grid.setMaxWidth(Double.MAX_VALUE);


        grid.add(
                StatCard.create(
                        "Lost Reports",
                        String.valueOf(
                                stats.getLostReportsCount()
                        ),
                        "#DBEAFE"
                ),
                0, 0
        );


        grid.add(
                StatCard.create(
                        "Found Reports",
                        String.valueOf(
                                stats.getFoundReportsCount()
                        ),
                        "#DCFCE7"
                ),
                1, 0
        );


        grid.add(
                StatCard.create(
                        "My Claims",
                        String.valueOf(
                                stats.getClaimsCount()
                        ),
                        "#FEF3C7"
                ),
                2, 0
        );


        grid.add(
                StatCard.create(
                        "Pending Claims",
                        String.valueOf(
                                stats.getPendingClaimsCount()
                        ),
                        "#FCE7F3"
                ),
                0, 1
        );


        grid.add(
                StatCard.create(
                        "Unread Notifications",
                        String.valueOf(
                                stats.getUnreadNotificationsCount()
                        ),
                        "#EDE9FE"
                ),
                1, 1
        );


        grid.add(
                StatCard.create(
                        "Total Reports",
                        String.valueOf(
                                stats.getTotalReportsCount()
                        ),
                        "#E2E8F0"
                ),
                2, 1
        );


        section.getChildren().addAll(
                title,
                grid
        );

        return section;
    }


    // =========================================
    // QUICK ACTIONS
    // =========================================

    private VBox createQuickActionsSection() {

        VBox section = new VBox(15);

        Label title = new Label("Quick Actions");

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );


        HBox buttons = new HBox(12);

        buttons.setAlignment(Pos.CENTER_LEFT);


        Button reportLostButton =
                createActionButton("Report Lost Item");

        Button reportFoundButton =
                createActionButton("Report Found Item");

        Button browseButton =
                createActionButton("Browse Items");

        Button matchingButton =
                createActionButton("Smart Matching");


        reportLostButton.setOnAction(
                event -> lostAction.run()
        );

        reportFoundButton.setOnAction(
                event -> foundAction.run()
        );

        browseButton.setOnAction(
                event -> browseAction.run()
        );

        matchingButton.setOnAction(
                event -> smartMatchingAction.run()
        );


        buttons.getChildren().addAll(
                reportLostButton,
                reportFoundButton,
                browseButton,
                matchingButton
        );


        section.getChildren().addAll(
                title,
                buttons
        );

        return section;
    }


    // =========================================
    // RECENT ACTIVITY
    // =========================================

    private VBox createRecentActivity() {

        VBox section = new VBox(15);

        section.setPadding(new Insets(20));

        section.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;"
        );


        Label title = new Label("Recent Activity");

        title.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );


        VBox activityList = new VBox(12);


        ActivitySummary activity =
                activityService.getMyActivity(
                        user.getUserID()
                );


        List<ActivityEntry> entries =
                new ArrayList<>();


        // Lost Reports

        for (LostReport report : activity.getLostReports()) {

            entries.add(
                    new ActivityEntry(
                            "Lost Report Created",
                            "Item ID: " + report.getItemID(),
                            report.getCreatedAt()
                    )
            );
        }


        // Found Reports

        for (FoundReport report : activity.getFoundReports()) {

            entries.add(
                    new ActivityEntry(
                            "Found Report Created",
                            "Item ID: " + report.getItemID(),
                            report.getCreatedAt()
                    )
            );
        }


        // Claims

        for (Claim claim : activity.getClaims()) {

            entries.add(
                    new ActivityEntry(
                            "Claim Submitted",
                            "Claim ID: " + claim.getClaimID()
                                    + " | Status: "
                                    + claim.getClaimStatus(),
                            claim.getClaimDate()
                    )
            );
        }


        // Sort Activities

        entries.sort(
                Comparator.comparing(
                        ActivityEntry::date,
                        Comparator.nullsLast(
                                Comparator.reverseOrder()
                        )
                )
        );


        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "dd MMM yyyy - hh:mm a"
                );


        int limit = Math.min(entries.size(), 10);


        for (int i = 0; i < limit; i++) {

            ActivityEntry entry = entries.get(i);

            VBox item = new VBox(5);


            Label activityTitle =
                    new Label(entry.title());

            activityTitle.setStyle(
                    "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: #1E293B;"
            );


            Label description =
                    new Label(entry.description());

            description.setStyle(
                    "-fx-font-size: 12px;" +
                            "-fx-text-fill: #64748B;"
            );


            Label date = new Label(
                    entry.date() == null
                            ? "Date unavailable"
                            : entry.date().format(formatter)
            );

            date.setStyle(
                    "-fx-font-size: 11px;" +
                            "-fx-text-fill: #94A3B8;"
            );


            item.getChildren().addAll(
                    activityTitle,
                    description,
                    date
            );


            item.setPadding(
                    new Insets(8, 0, 8, 0)
            );


            activityList.getChildren().add(item);
        }


        if (entries.isEmpty()) {

            Label emptyLabel = new Label(
                    "No recent activity to display."
            );

            emptyLabel.setStyle(
                    "-fx-text-fill: #94A3B8;" +
                            "-fx-font-size: 13px;"
            );

            activityList.getChildren().add(
                    emptyLabel
            );
        }


        section.getChildren().addAll(
                title,
                activityList
        );

        return section;
    }


    // =========================================
    // ACCOUNT INFORMATION
    // =========================================

    private VBox createAccountInformation() {

        VBox section = new VBox(18);

        section.setPadding(new Insets(20));

        section.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;"
        );


        Label title = new Label(
                "Account Information"
        );

        title.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #0F172A;"
        );


        var stats = dashboardService.getUserDashboard(
                user.getUserID()
        );


        VBox information = new VBox(15);


        information.getChildren().addAll(

                createInfoRow(
                        "Full Name",
                        user.getFullName()
                ),

                createInfoRow(
                        "Email",
                        user.getEmail()
                ),

                createInfoRow(
                        "Role",
                        user.getRoleName()
                ),

                createInfoRow(
                        "Unread Notifications",
                        String.valueOf(
                                stats.getUnreadNotificationsCount()
                        )
                )
        );


        section.getChildren().addAll(
                title,
                information
        );

        return section;
    }


    // =========================================
    // INFORMATION ROW
    // =========================================

    private HBox createInfoRow(
            String title,
            String value
    ) {

        VBox labels = new VBox(5);


        Label name = new Label(title);

        name.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #64748B;"
        );


        Label data = new Label(
                value == null
                        ? "Not available"
                        : value
        );

        data.setWrapText(true);

        data.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1E293B;"
        );


        labels.getChildren().addAll(
                name,
                data
        );

        return new HBox(labels);
    }


    // =========================================
    // ACTION BUTTON
    // =========================================

    private Button createActionButton(String text) {

        Button button = new Button(text);

        UIStyles.styleButton(button);

        button.setMaxWidth(
                Double.MAX_VALUE
        );

        return button;
    }


    // =========================================
    // ACTIVITY ENTRY
    // =========================================

    private record ActivityEntry(
            String title,
            String description,
            LocalDateTime date
    ) {
    }

}