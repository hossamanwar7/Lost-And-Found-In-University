package Service;

import dao.CategoryDAO;
import dao.ItemDAO;
import dao.ItemStatusHistoryDAO;
import dao.LocationDAO;
import dao.LostReportDAO;
import dao.NotificationDAO;
import dao.UserDAO;
import dao.MatchingDAO;

import model.Item;
import model.ItemSearchResult;
import model.ItemStatusHistory;
import model.LostReport;
import model.Notification;
import model.User;

import java.util.List;

public class LostReportService {

    private static final int MIN_MATCH_SCORE = 60;

    private final TransactionManager tx;
    private final ValidationService validator = new ValidationService();

    private final UserDAO userDAO = new UserDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final LocationDAO locationDAO = new LocationDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final LostReportDAO lostReportDAO = new LostReportDAO();
    private final ItemStatusHistoryDAO historyDAO = new ItemStatusHistoryDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final MatchingDAO matchingDAO = new MatchingDAO();

    public LostReportService(TransactionManager tx) {
        this.tx = tx;
    }

    // ---------------------------------------------------------------
    // 1) Create lost report
    // ---------------------------------------------------------------

    public LostReport createReport(LostReportRequest req) {

        validate(req);

        return tx.execute(con -> {

            User user = userDAO.findById(con, req.userId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "User not found: " + req.userId
                            ));

            if (!user.isActive()) {
                throw new ServiceException(
                        "This account is deactivated."
                );
            }

            categoryDAO.findById(con, req.categoryId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Category not found: " + req.categoryId
                            ));

            locationDAO.findById(con, req.lastSeenLocationId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Location not found: " + req.lastSeenLocationId
                            ));

            // 1. Create item

            Item item = new Item(
                    req.categoryId,
                    req.itemName.trim(),
                    req.color,
                    req.brand,
                    req.itemDescription
            );

            itemDAO.insert(con, item);

            // 2. Create lost report

            LostReport report = new LostReport(
                    item.getItemID(),
                    req.userId,
                    req.lastSeenLocationId,
                    req.additionalDetails,
                    req.lostDate
            );

            lostReportDAO.insert(con, report);

            // 3. Initial status history

            historyDAO.insert(con, new ItemStatusHistory(
                    item.getItemID(),
                    req.userId,
                    "Lost report created",
                    null,
                    "Lost"
            ));

            // 4. Notification to report owner

            notificationDAO.insert(con, new Notification(
                    req.userId,
                    item.getItemID(),
                    "Lost report registered",
                    "Your report for \"" + item.getItemName()
                            + "\" was registered."
            ));

            // 5. Find matching Found Reports and notify their owners

            notifyFoundMatches(con, item.getItemID());

            return report;
        });
    }

    // ---------------------------------------------------------------
    // 2) Matching
    // ---------------------------------------------------------------

    private void notifyFoundMatches(
            java.sql.Connection con,
            int lostItemId
    ) {

        List<ItemSearchResult> matches =
                matchingDAO.findFoundMatchesForLostItem(
                        con,
                        lostItemId
                );

        for (ItemSearchResult match : matches) {

            if (match.matchScore < MIN_MATCH_SCORE) {
                continue;
            }

            String title = "Possible Item Match";

            String message =
                    "A possible matching lost item was reported: "
                            + match.itemName
                            + ". Match score: "
                            + match.matchScore
                            + "%.";

            notificationDAO.insert(con, new Notification(
                    match.reportUserId,
                    lostItemId,
                    title,
                    message
            ));
        }
    }

    // ---------------------------------------------------------------
    // 3) Read
    // ---------------------------------------------------------------

    public LostReport getById(int reportId) {

        validator.validatePositiveId(reportId, "Report ID");

        return tx.execute(con ->
                lostReportDAO.findById(con, reportId)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "LostReport not found: " + reportId
                                ))
        );
    }

    public List<LostReport> getAll() {

        return tx.execute(lostReportDAO::findAll);
    }

    public List<LostReport> getMyReports(int userId) {

        validator.validatePositiveId(userId, "User ID");

        return tx.execute(con -> {

            User user = userDAO.findById(con, userId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "User not found: " + userId
                            ));

            if (!user.isActive()) {
                throw new ServiceException(
                        "This account is deactivated."
                );
            }

            return lostReportDAO.findByUserId(con, userId);
        });
    }

    // ---------------------------------------------------------------
    // 4) Update
    // ---------------------------------------------------------------

    public void updateReport(int reportId, LostReportRequest req) {

        validator.validatePositiveId(reportId, "Report ID");
        validate(req);

        tx.run(con -> {

            LostReport report = lostReportDAO.findById(con, reportId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "LostReport not found: " + reportId
                            ));

            if (report.getUserID() != req.userId) {
                throw new ServiceException(
                        "You can only edit your own report."
                );
            }

            User user = userDAO.findById(con, req.userId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "User not found: " + req.userId
                            ));

            if (!user.isActive()) {
                throw new ServiceException(
                        "This account is deactivated."
                );
            }

            Item item = itemDAO.findById(con, report.getItemID())
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Item not found: " + report.getItemID()
                            ));

            if (!"Lost".equals(item.getCurrentStatus())) {
                throw new ServiceException(
                        "Report can't be edited when item status is "
                                + item.getCurrentStatus()
                );
            }

            locationDAO.findById(con, req.lastSeenLocationId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Location not found: " + req.lastSeenLocationId
                            ));

            categoryDAO.findById(con, req.categoryId)
                    .orElseThrow(() ->
                            new NotFoundException(
                                    "Category not found: " + req.categoryId
                            ));

            // Update item

            item.setCategoryID(req.categoryId);
            item.setItemName(req.itemName.trim());
            item.setColor(req.color);
            item.setBrand(req.brand);
            item.setDescription(req.itemDescription);

            itemDAO.update(con, item);

            // Update lost report

            report.setLastSeenLocationID(req.lastSeenLocationId);
            report.setAdditionalDetails(req.additionalDetails);
            report.setLostDate(req.lostDate);

            lostReportDAO.update(con, report);
        });
    }

    // ---------------------------------------------------------------
    // 5) Validation
    // ---------------------------------------------------------------

    private void validate(LostReportRequest req) {

        validator.validateNotNull(req, "Request");

        validator.validatePositiveId(req.userId, "User ID");
        validator.validatePositiveId(req.categoryId, "Category");
        validator.validatePositiveId(
                req.lastSeenLocationId,
                "Last seen location"
        );

        validator.validateRequired(
                req.itemName,
                50,
                "Item name"
        );

        validator.validateOptional(req.color, 30, "Color");
        validator.validateOptional(req.brand, 30, "Brand");

        validator.validateOptional(
                req.itemDescription,
                100,
                "Item description"
        );

        validator.validateOptional(
                req.additionalDetails,
                100,
                "Additional details"
        );

        // LostDate is nullable in the database.
        validator.validateDateOptional(
                req.lostDate,
                "Lost date"
        );
    }
}