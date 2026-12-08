package Service;

import dao.CategoryDAO;
import dao.ClaimDAO;
import dao.FoundReportDAO;
import dao.ItemDAO;
import dao.ItemStatusHistoryDAO;
import dao.LocationDAO;
import dao.MatchingDAO;
import dao.NotificationDAO;
import dao.UserDAO;

import model.FoundReport;
import model.Item;
import model.ItemSearchResult;
import model.ItemStatusHistory;
import model.Notification;
import model.User;

import java.sql.Connection;
import java.util.List;

public class FoundReportService {

    private static final int MIN_MATCH_SCORE = 60;

    private final TransactionManager tx;
    private final ValidationService validator = new ValidationService();

    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final FoundReportDAO foundReportDAO = new FoundReportDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final ItemStatusHistoryDAO historyDAO = new ItemStatusHistoryDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final MatchingDAO matchingDAO = new MatchingDAO();

    public FoundReportService(TransactionManager tx) {
        this.tx = tx;
    }


    // 1) Create found report
    // ---------------------------------------------------------------

    public FoundReport createReport(FoundReportRequest req) {

        validate(req);

        return tx.execute(con -> {

            User user = userDAO.findById(con, req.userId)
                    .orElseThrow(() ->
                            new NotFoundException("User not found: " + req.userId));

            if (!user.isActive()) {
                throw new ServiceException("This account is deactivated.");
            }

            categoryDAO.findById(con, req.categoryId)
                    .orElseThrow(() ->
                            new NotFoundException("Category not found: " + req.categoryId));

            locationDAO.findById(con, req.foundLocationId)
                    .orElseThrow(() ->
                            new NotFoundException("Location not found: " + req.foundLocationId));

            // 1. Create item with Found status

            Item item = new Item(
                    req.categoryId,
                    req.itemName.trim(),
                    req.color,
                    req.brand,
                    req.itemDescription
            );

            item.setCurrentStatus("Found");

            itemDAO.insert(con, item);

            // 2. Create found report

            FoundReport report = new FoundReport(
                    item.getItemID(),
                    req.userId,
                    req.foundLocationId,
                    req.foundDate
            );

            foundReportDAO.insert(con, report);

            // 3. Initial status history

            historyDAO.insert(con, new ItemStatusHistory(
                    item.getItemID(),
                    req.userId,
                    "Found report created",
                    null,
                    "Found"
            ));

            // 4. Notification for finder

            notificationDAO.insert(con, new Notification(
                    req.userId,
                    item.getItemID(),
                    "Found report registered",
                    "Your report for \"" + item.getItemName()
                            + "\" was registered."
            ));

            // 5. Notify owners of matching lost items

            notifyLostMatches(con, item.getItemID());

            return report;
        });
    }

    // ---------------------------------------------------------------
    // 2) Read
    // ---------------------------------------------------------------

    public FoundReport getById(int reportId) {

        validator.validatePositiveId(reportId, "Report ID");

        return tx.execute(con ->
                foundReportDAO.findById(con, reportId)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "FoundReport not found: " + reportId))
        );
    }

    public List<FoundReport> getAll() {

        return tx.execute(foundReportDAO::findAll);
    }

    public List<FoundReport> getMyReports(int userId) {

        validator.validatePositiveId(userId, "User ID");

        return tx.execute(con -> {

            User user = userDAO.findById(con, userId)
                    .orElseThrow(() ->
                            new NotFoundException("User not found: " + userId));

            if (!user.isActive()) {
                throw new ServiceException("This account is deactivated.");
            }

            return foundReportDAO.findByUserId(con, userId);
        });
    }

    // ---------------------------------------------------------------
    // 3) Update
    // ---------------------------------------------------------------

    public void updateReport(int reportId, FoundReportRequest req) {

        validator.validatePositiveId(reportId, "Report ID");
        validate(req);

        tx.run(con -> {

            FoundReport report = loadEditableReport(
                    con,
                    reportId,
                    req.userId
            );

            Item item = itemDAO.findById(con, report.getItemID())
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Item not found: " + report.getItemID()));

            locationDAO.findById(con, req.foundLocationId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Location not found: " + req.foundLocationId));

            categoryDAO.findById(con, req.categoryId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Category not found: " + req.categoryId));

            // Update item

            item.setCategoryID(req.categoryId);
            item.setItemName(req.itemName.trim());
            item.setColor(req.color);
            item.setBrand(req.brand);
            item.setDescription(req.itemDescription);

            itemDAO.update(con, item);

            // Update found report

            report.setFoundLocationID(req.foundLocationId);
            report.setFoundDate(req.foundDate);

            // HandedToAdmin is intentionally not updated here.

            foundReportDAO.update(con, report);
        });
    }

    // ---------------------------------------------------------------
    // 4) Mark item as handed to admin
    // ---------------------------------------------------------------

    public void markHandedToAdmin(int reportId, int userId) {

        validator.validatePositiveId(reportId, "Report ID");
        validator.validatePositiveId(userId, "User ID");

        tx.run(con -> {

            FoundReport report = loadOwnedFoundReport(
                    con,
                    reportId,
                    userId
            );

            if (report.isHandedToAdmin()) {
                return;
            }

            foundReportDAO.updateHandedToAdmin(
                    con,
                    reportId,
                    true
            );
        });
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    /**
     * Checks ownership, item status, and whether claims exist.
     * Used only when editing a report.
     */
    private FoundReport loadEditableReport(
            Connection con,
            int reportId,
            int userId
    ) {

        FoundReport report = loadOwnedFoundReport(
                con,
                reportId,
                userId
        );

        if (!claimDAO.findByFoundReportId(con, reportId).isEmpty()) {
            throw new ServiceException(
                    "Report can't be edited after claims were submitted."
            );
        }

        return report;
    }

    /**
     * Checks ownership and item status.
     * Does not block handover when claims exist.
     */
    private FoundReport loadOwnedFoundReport(
            Connection con,
            int reportId,
            int userId
    ) {

        FoundReport report = foundReportDAO.findById(con, reportId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "FoundReport not found: " + reportId));

        if (report.getUserID() != userId) {
            throw new ServiceException(
                    "You can only manage your own report."
            );
        }

        User user = userDAO.findById(con, userId)
                .orElseThrow(() ->
                        new NotFoundException("User not found: " + userId));

        if (!user.isActive()) {
            throw new ServiceException("This account is deactivated.");
        }

        Item item = itemDAO.findById(con, report.getItemID())
                .orElseThrow(() ->
                        new NotFoundException(
                                "Item not found: " + report.getItemID()));

        if (!"Found".equals(item.getCurrentStatus())) {
            throw new ServiceException(
                    "This operation is not allowed when item status is "
                            + item.getCurrentStatus()
            );
        }

        return report;
    }

    // ---------------------------------------------------------------
    // Matching notifications
    // ---------------------------------------------------------------

    /**
     * Finds possible lost-item matches for the newly created found item.
     * Notifies owners when the match score reaches the minimum threshold.
     */
    private void notifyLostMatches(
            Connection con,
            int foundItemId
    ) {

        List<ItemSearchResult> matches =
                matchingDAO.findLostMatchesForFoundItem(
                        con,
                        foundItemId
                );

        for (ItemSearchResult match : matches) {

            if (match.matchScore < MIN_MATCH_SCORE) {
                continue;
            }

            notificationDAO.insert(con, new Notification(
                    match.reportUserId,
                    foundItemId,
                    "Possible Item Match",
                    "A possible matching found item was reported: "
                            + match.itemName
                            + ". Match score: "
                            + match.matchScore
                            + "%."
            ));
        }
    }

    // ---------------------------------------------------------------
    // Validation
    // ---------------------------------------------------------------

    private void validate(FoundReportRequest req) {

        validator.validateNotNull(req, "Request");

        validator.validatePositiveId(req.userId, "User ID");
        validator.validatePositiveId(req.categoryId, "Category");
        validator.validatePositiveId(
                req.foundLocationId,
                "Found location"
        );

        validator.validateRequired(req.itemName, 50, "Item name");

        validator.validateOptional(req.color, 30, "Color");
        validator.validateOptional(req.brand, 30, "Brand");
        validator.validateOptional(
                req.itemDescription,
                100,
                "Item description"
        );

        // FoundDate is nullable in the database.
        validator.validateDateOptional(req.foundDate, "Found date");
    }
}