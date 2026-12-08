         package gui;

import Service.*;

import Controller.ClaimController;
import Controller.ReportController;

import connection.DBConnection;

import dao.UserDAO;
import dao.RoleDAO;
import dao.ItemDAO;
import dao.LostReportDAO;
import dao.FoundReportDAO;
import dao.ClaimDAO;
import dao.NotificationDAO;
import dao.CategoryDAO;
import dao.LocationDAO;
import dao.MatchingDAO;
import dao.AttachmentDAO;

import gui.pages.LoginPage;
import gui.pages.RegisterPage;
import gui.pages.DashboardPage;
import gui.pages.LostReportPage;
import gui.pages.FoundReportPage;
import gui.pages.MyReportsPage;
import gui.pages.MyClaimsPage;
import gui.pages.NotificationsPage;
import gui.pages.MyProfilePage;
import gui.pages.BrowseItemsPage;
import gui.pages.SmartMatchingPage;
import gui.pages.ClaimFormPage;

import gui.pages.AdminUsersPage;
import gui.pages.AdminDashboardPage;
import gui.pages.AdminDataViewerPage;
import gui.pages.ClaimsManagementPage;
import gui.pages.AdminReportsPage;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import model.LostReport;
import model.FoundReport;

public class MainApp extends Application {

    // =========================================
    // STAGE
    // =========================================

    private Stage stage;


    // =========================================
    // DATABASE
    // =========================================

    private TransactionManager transactionManager;


    // =========================================
    // DAOs
    // =========================================

    private UserDAO userDAO;
    private RoleDAO roleDAO;
    private ItemDAO itemDAO;

    private LostReportDAO lostReportDAO;
    private FoundReportDAO foundReportDAO;

    private ClaimDAO claimDAO;
    private NotificationDAO notificationDAO;

    private CategoryDAO categoryDAO;
    private LocationDAO locationDAO;

    private MatchingDAO matchingDAO;
    private AttachmentDAO attachmentDAO;


    // =========================================
    // VALIDATION
    // =========================================

    private ValidationService validationService;


    // =========================================
    // SERVICES
    // =========================================

    private AuthService authService;
    private ActivityService activityService;
    private DashboardService dashboardService;

    private LostReportService lostReportService;
    private FoundReportService foundReportService;

    private ClaimService claimService;
    private NotificationService notificationService;
    private UserService userService;
    private SearchService searchService;
    private MatchingService matchingService;


    // =========================================
    // CONTROLLERS
    // =========================================

    private ClaimController claimController;
    private ReportController reportController;


    // =========================================
    // ADMIN SERVICE
    // =========================================

    private AdminService adminService;


    // =========================================
    // CURRENT USER
    // =========================================

    private AuthService.AuthResult currentUser;


    // =========================================
    // START APPLICATION
    // =========================================

    @Override
    public void start(Stage primaryStage) {

        this.stage = primaryStage;

        stage.setTitle("Lost & Found University");

        // WINDOW SETTINGS

        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setResizable(true);
        stage.setMaximized(true);

        try {

            initializeDatabase();

            initializeDAOs();

            // CREATE ADMIN ACCOUNT IF NOT EXISTS

            initializeAdminAccount();

            initializeServices();

            showLoginPage();

            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            showStartupError(e);
        }
    }


    // =========================================
    // INITIALIZE DATABASE
    // =========================================

    private void initializeDatabase() {

        transactionManager =
                new TransactionManager(DBConnection::getConnection);

        try (var connection = DBConnection.getConnection()) {

            if (!connection.isValid(5)) {

                throw new RuntimeException(
                        "Database connection is not valid."
                );
            }

            System.out.println(
                    "Database Connected Successfully"
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Could not connect to the database.",
                    e
            );
        }
    }


    // =========================================
    // INITIALIZE DAOs
    // =========================================

    private void initializeDAOs() {

        userDAO = new UserDAO();

        roleDAO = new RoleDAO();

        itemDAO = new ItemDAO();

        lostReportDAO = new LostReportDAO();

        foundReportDAO = new FoundReportDAO();

        claimDAO = new ClaimDAO();

        notificationDAO = new NotificationDAO();

        attachmentDAO = new AttachmentDAO();

        categoryDAO = new CategoryDAO();

        locationDAO = new LocationDAO();

        matchingDAO = new MatchingDAO();
    }


    // =========================================
    // INITIALIZE ADMIN ACCOUNT
    // =========================================

    private void initializeAdminAccount() {

        AdminInitializer adminInitializer =
                new AdminInitializer(
                        transactionManager,
                        userDAO,
                        roleDAO
                );

        adminInitializer.initialize();
    }


    // =========================================
    // INITIALIZE SERVICES
    // =========================================

    private void initializeServices() {

        validationService = new ValidationService();


        // AUTHENTICATION

        authService = new AuthService(
                userDAO,
                roleDAO,
                transactionManager,
                validationService
        );


        // NOTIFICATIONS

        notificationService =
                new NotificationService(transactionManager);


        // SMART MATCHING

        matchingService = new MatchingService(
                matchingDAO,
                notificationService
        );


        // ACTIVITY

        activityService = new ActivityService(
                userDAO,
                lostReportDAO,
                foundReportDAO,
                claimDAO,
                notificationDAO,
                transactionManager,
                validationService
        );


        // DASHBOARD

        dashboardService = new DashboardService(
                userDAO,
                roleDAO,
                itemDAO,
                lostReportDAO,
                foundReportDAO,
                claimDAO,
                activityService,
                transactionManager,
                validationService
        );


        // REPORTS

        lostReportService =
                new LostReportService(transactionManager);

        foundReportService =
                new FoundReportService(transactionManager);

        reportController = new ReportController(
                lostReportService,
                foundReportService
        );


        // CLAIMS

        claimService =
                new ClaimService(transactionManager);

        claimController =
                new ClaimController(claimService);


        // USER

        userService = new UserService(
                userDAO,
                transactionManager,
                validationService
        );


        // SEARCH

        searchService =
                new SearchService(transactionManager);


        // ADMIN

        adminService = new AdminService(
                transactionManager,
                userDAO,
                roleDAO,
                itemDAO,
                lostReportDAO,
                foundReportDAO,
                claimDAO
        );
    }


    // =========================================
    // LOGIN PAGE
    // =========================================

    private void showLoginPage() {

        LoginPage loginPage = new LoginPage(
                stage,
                authService,
                this::handleLoginSuccess,
                this::showRegisterPage
        );

        loginPage.show();
    }


    // =========================================
    // REGISTER PAGE
    // =========================================

    private void showRegisterPage() {

        RegisterPage registerPage = new RegisterPage(
                stage,
                authService,
                this::handleLoginSuccess,
                this::showLoginPage
        );

        registerPage.show();
    }


    // =========================================
    // LOGIN / REGISTER SUCCESS
    // =========================================

    private void handleLoginSuccess(
            AuthService.AuthResult result
    ) {

        if (result == null) {

            showError(
                    "Authentication Error",
                    "Could not retrieve user information."
            );

            return;
        }

        currentUser = result;

        System.out.println(
                "Logged in successfully: " +
                        currentUser.getFullName()
        );

        // ADMIN LOGIN

        if ("Admin".equalsIgnoreCase(
                currentUser.getRoleName()
        )) {

            showAdminDashboardPage();

        } else {

            // NORMAL USER LOGIN

            showDashboardPage();
        }
    }


    // =========================================
    // USER DASHBOARD PAGE
    // =========================================

    private void showDashboardPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        DashboardPage page = new DashboardPage(
                stage,
                dashboardService,
                activityService,
                currentUser,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        page.show();
    }


    // =========================================
    // ADMIN DASHBOARD PAGE
    // =========================================

    private void showAdminDashboardPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (!isAdmin()) {

            showError(
                    "Access Denied",
                    "Admin privileges are required."
            );

            showDashboardPage();

            return;
        }

        AdminDashboardPage page =
                new AdminDashboardPage(
                        stage,
                        currentUser,
                        adminService,
                        this::showAdminUsersPage,
                        this::showAdminClaimsPage,
                        this::showAdminReportsPage,
                        this::showAdminDataViewerPage,
                        this::logout
                );

        page.show();
    }


    // =========================================
    // ADMIN USERS PAGE
    // =========================================

    private void showAdminUsersPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (!isAdmin()) {

            showError(
                    "Access Denied",
                    "Admin privileges are required."
            );

            showDashboardPage();

            return;
        }

        AdminUsersPage page =
                new AdminUsersPage(
                        stage,
                        currentUser,
                        adminService,
                        this::showAdminDashboardPage,
                        this::showAdminDataViewerPage,
                        this::logout
                );

        page.show();
    }


    // =========================================
    // ADMIN CLAIMS MANAGEMENT PAGE
    // =========================================

    private void showAdminClaimsPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (!isAdmin()) {

            showError(
                    "Access Denied",
                    "Admin privileges are required."
            );

            showDashboardPage();

            return;
        }

        ClaimsManagementPage page =
                new ClaimsManagementPage(
                        stage,
                        currentUser,
                        claimController,
                        this::showAdminDashboardPage,
                        this::showAdminUsersPage,
                        this::showAdminDataViewerPage,
                        this::logout
                );

        page.show();
    }


    // =========================================
    // ADMIN REPORTS MANAGEMENT PAGE
    // =========================================

    private void showAdminReportsPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (!isAdmin()) {

            showError(
                    "Access Denied",
                    "Admin privileges are required."
            );

            showDashboardPage();

            return;
        }

        AdminReportsPage page =
                new AdminReportsPage(
                        stage,
                        reportController,
                        this::showAdminDashboardPage,
                        this::showAdminUsersPage,
                        this::showAdminClaimsPage,
                        this::showAdminDataViewerPage,
                        this::logout
                );

        page.show();
    }


    // =========================================
    // ADMIN DATA VIEWER PAGE
    // =========================================

    private void showAdminDataViewerPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (!isAdmin()) {

            showError(
                    "Access Denied",
                    "Admin privileges are required."
            );

            showDashboardPage();

            return;
        }

        AdminDataViewerPage page =
                new AdminDataViewerPage(
                        stage,
                        currentUser,
                        adminService,

                        this::showAdminDashboardPage,
                        this::showLostReportPage,
                        this::showFoundReportPage,
                        this::showBrowseItemsPage,
                        this::showSmartMatchingPage,
                        this::showMyReportsPage,
                        this::showMyClaimsPage,
                        this::showNotificationsPage,
                        this::showMyProfilePage,
                        this::logout
                );

        page.show();
    }


    // =========================================
    // CHECK ADMIN
    // =========================================

    private boolean isAdmin() {

        return currentUser != null
                && "Admin".equalsIgnoreCase(
                currentUser.getRoleName()
        );
    }


    // =========================================
    // LOST REPORT PAGE
    // =========================================

    private void showLostReportPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        LostReportPage page = new LostReportPage(
                stage,
                currentUser,
                lostReportService,
                transactionManager,
                categoryDAO,
                locationDAO,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        page.show();
    }


    // =========================================
    // FOUND REPORT PAGE
    // =========================================

    private void showFoundReportPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        FoundReportPage page = new FoundReportPage(
                stage,
                currentUser,
                foundReportService,
                transactionManager,
                categoryDAO,
                locationDAO,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        page.show();
    }


    // =========================================
    // MY REPORTS PAGE
    // =========================================

    private void showMyReportsPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        try {

            MyReportsPage page = new MyReportsPage(
                    stage,
                    currentUser,
                    transactionManager,
                    lostReportService,
                    foundReportService,

                    this::showDashboardPage,
                    this::showLostReportPage,
                    this::showFoundReportPage,
                    this::showBrowseItemsPage,
                    this::showSmartMatchingPage,
                    this::showMyReportsPage,
                    this::showMyClaimsPage,
                    this::showNotificationsPage,
                    this::showMyProfilePage,
                    this::logout,

                    this::handleEditLostReport,
                    this::handleEditFoundReport
            );

            Parent root = page.createPage();

            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle("My Reports");
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();

            showError(
                    "My Reports Error",
                    e.getClass().getSimpleName() + "\n\n" +
                            (e.getMessage() == null
                                    ? "Unexpected error occurred."
                                    : e.getMessage())
            );
        }
    }


    // =========================================
    // EDIT LOST REPORT
    // =========================================

    private void handleEditLostReport(LostReport report) {

        if (!isUserLoggedIn() || report == null) {
            return;
        }

        if (isAdmin()) {
            showAdminDashboardPage();
            return;
        }

        LostReportPage page = new LostReportPage(
                stage,
                currentUser,
                lostReportService,
                transactionManager,
                categoryDAO,
                locationDAO,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout,

                report
        );

        page.show();
    }


    // =========================================
    // EDIT FOUND REPORT
    // =========================================

    private void handleEditFoundReport(FoundReport report) {

        if (!isUserLoggedIn() || report == null) {
            return;
        }

        if (isAdmin()) {
            showAdminDashboardPage();
            return;
        }

        FoundReportPage page = new FoundReportPage(
                stage,
                currentUser,
                foundReportService,
                transactionManager,
                categoryDAO,
                locationDAO,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout,

                report
        );

        page.show();
    }


    // =========================================
    // MY CLAIMS PAGE
    // =========================================

    private void showMyClaimsPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        MyClaimsPage page = new MyClaimsPage(
                stage,
                currentUser,
                claimService,
                transactionManager,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        stage.setScene(page.createPage());

        stage.setTitle("My Claims");

        stage.show();
    }


    // =========================================
    // CLAIM FORM PAGE
    // =========================================

    private void showClaimFormPage(int foundReportId) {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        ClaimFormPage page = new ClaimFormPage(
                stage,
                currentUser,

                claimService,
                attachmentDAO,
                transactionManager,

                foundReportId,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        page.show();
    }


    // =========================================
    // NOTIFICATIONS PAGE
    // =========================================

    private void showNotificationsPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        NotificationsPage page = new NotificationsPage(
                stage,
                currentUser,
                notificationService,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        stage.setScene(page.createPage());

        stage.setTitle("Notifications");

        stage.show();
    }


    // =========================================
    // MY PROFILE PAGE
    // =========================================

    private void showMyProfilePage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        MyProfilePage page = new MyProfilePage(
                stage,
                currentUser,
                userService,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        stage.setScene(page.createPage());

        stage.setTitle("My Profile");

        stage.show();
    }


    // =========================================
    // BROWSE ITEMS PAGE
    // =========================================

    private void showBrowseItemsPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        BrowseItemsPage page = new BrowseItemsPage(
                stage,
                currentUser,
                searchService,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout,

                this::showClaimFormPage
        );

        page.show();
    }


    // =========================================
    // SMART MATCHING PAGE
    // =========================================

    private void showSmartMatchingPage() {

        if (!isUserLoggedIn()) {
            return;
        }

        if (isAdmin()) {

            showAdminDashboardPage();

            return;
        }

        SmartMatchingPage page = new SmartMatchingPage(
                stage,
                currentUser,
                transactionManager,
                lostReportDAO,
                foundReportDAO,
                matchingService,

                this::showDashboardPage,
                this::showLostReportPage,
                this::showFoundReportPage,
                this::showBrowseItemsPage,
                this::showSmartMatchingPage,
                this::showMyReportsPage,
                this::showMyClaimsPage,
                this::showNotificationsPage,
                this::showMyProfilePage,
                this::logout
        );

        page.show();
    }


    // =========================================
    // LOGOUT
    // =========================================

    private void logout() {

        currentUser = null;

        showLoginPage();
    }


    // =========================================
    // CHECK LOGIN
    // =========================================

    private boolean isUserLoggedIn() {

        if (currentUser == null) {

            showLoginPage();

            return false;
        }

        return true;
    }


    // =========================================
    // INFORMATION ALERT
    // =========================================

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


    // =========================================
    // ERROR ALERT
    // =========================================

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


    // =========================================
    // STARTUP ERROR
    // =========================================

    private void showStartupError(Exception e) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle("Application Error");

        alert.setHeaderText(
                "Could not start Lost & Found University"
        );

        alert.setContentText(
                e.getMessage() == null
                        ? "An unexpected error occurred."
                        : e.getMessage()
        );

        alert.showAndWait();
    }


    // =========================================
    // MAIN
    // =========================================

    public static void main(String[] args) {

        launch(args);
    }
}

