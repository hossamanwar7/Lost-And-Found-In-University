package Service;

import dao.AttachmentDAO;
import dao.ClaimDAO;
import dao.ClaimEvidenceDAO;
import dao.FoundReportDAO;
import dao.ItemDAO;
import dao.ItemStatusHistoryDAO;
import dao.NotificationDAO;
import dao.RoleDAO;
import dao.UserDAO;

import model.Attachment;
import model.Claim;
import model.ClaimEvidence;
import model.FoundReport;
import model.Item;
import model.ItemStatusHistory;
import model.Notification;
import model.Role;
import model.User;

import java.sql.Connection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClaimService {

    private static final String ADMIN_ROLE = "Admin";

    private final TransactionManager tx;
    private final ValidationService validator = new ValidationService();

    private final UserDAO userDAO = new UserDAO();
    private final RoleDAO roleDAO = new RoleDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final FoundReportDAO foundReportDAO = new FoundReportDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final ClaimEvidenceDAO claimEvidenceDAO = new ClaimEvidenceDAO();
    private final AttachmentDAO attachmentDAO = new AttachmentDAO();
    private final ItemStatusHistoryDAO historyDAO = new ItemStatusHistoryDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public ClaimService(TransactionManager tx) {
        this.tx = tx;
    }

    // ===============================================================
    // 1. Submit Claim
    // ===============================================================

    public Claim submitClaim(ClaimRequest req) {

        validateSubmit(req);

        return tx.execute(con -> {

            User claimant = userDAO.findById(con, req.userId)
                    .orElseThrow(() ->
                            new NotFoundException("User not found: " + req.userId));

            if (!claimant.isActive()) {
                throw new ServiceException("This account is deactivated.");
            }

            FoundReport found = foundReportDAO.findById(con, req.foundReportId)
                    .orElseThrow(() ->
                            new NotFoundException("FoundReport not found: " + req.foundReportId));

            Item item = itemDAO.findById(con, found.getItemID())
                    .orElseThrow(() ->
                            new NotFoundException("Item not found: " + found.getItemID()));

            if (!"Found".equals(item.getCurrentStatus())) {
                throw new ServiceException(
                        "This item is not available for claims (status: "
                                + item.getCurrentStatus() + ").");
            }

            if (found.getUserID() == req.userId) {
                throw new ServiceException(
                        "You can't claim an item you reported as found.");
            }

            if (claimDAO.existsByFoundReportAndClaimant(
                    con, req.foundReportId, req.userId)) {

                throw new ServiceException(
                        "You already submitted a claim for this item.");
            }

            Set<Integer> seen = new HashSet<>();

            for (ClaimRequest.Evidence e : req.evidence) {

                if (!seen.add(e.attachmentId)) {
                    throw new ValidationException(
                            "Attachment " + e.attachmentId + " was sent twice.");
                }

                Attachment attachment = attachmentDAO.findById(con, e.attachmentId)
                        .orElseThrow(() ->
                                new NotFoundException(
                                        "Attachment not found: " + e.attachmentId));

                if (attachment.getUploadedBy() != req.userId) {
                    throw new ServiceException(
                            "Attachment " + e.attachmentId
                                    + " was not uploaded by you.");
                }
            }

            Claim claim = new Claim(req.foundReportId, req.userId);
            claimDAO.insert(con, claim);

            for (ClaimRequest.Evidence e : req.evidence) {

                claimEvidenceDAO.insert(
                        con,
                        new ClaimEvidence(
                                claim.getClaimID(),
                                e.attachmentId,
                                e.description
                        )
                );
            }

            String itemName = item.getItemName();

            notify(
                    con,
                    req.userId,
                    item.getItemID(),
                    "Claim submitted",
                    "Your claim for \"" + itemName + "\" is waiting for review."
            );

            notify(
                    con,
                    found.getUserID(),
                    item.getItemID(),
                    "New claim on your found item",
                    "Someone submitted a claim for \"" + itemName + "\"."
            );

            notifyAdmins(
                    con,
                    item.getItemID(),
                    "Claim needs review",
                    "A new claim was submitted for \"" + itemName + "\".",
                    req.userId
            );

            return claim;
        });
    }

    // ===============================================================
    // 2. Approve Claim (Admin Only)
    // ===============================================================

    public void approveClaim(int claimId, int reviewerId, String notes) {

        validator.validatePositiveId(claimId, "Claim ID");
        validator.validatePositiveId(reviewerId, "Reviewer ID");
        validator.validateOptional(notes, 200, "Review notes");

        tx.run(con -> {

            requireAdmin(con, reviewerId);

            Claim claim = loadPendingClaim(con, claimId);

            FoundReport found = loadFoundReport(con, claim.getFoundReportID());

            Item item = loadItem(con, found.getItemID());

            if (!"Found".equals(item.getCurrentStatus())) {
                throw new ServiceException(
                        "Item can't be approved when its status is "
                                + item.getCurrentStatus());
            }

            claim.setReviewedBy(reviewerId);
            claim.setClaimStatus("Approved");
            claim.setReviewNotes(notes);

            claimDAO.update(con, claim);

            itemDAO.updateStatus(con, item.getItemID(), "Claimed");

            historyDAO.insert(
                    con,
                    new ItemStatusHistory(
                            item.getItemID(),
                            reviewerId,
                            "Claim approved",
                            "Found",
                            "Claimed"
                    )
            );

            notify(
                    con,
                    claim.getClaimantUserID(),
                    item.getItemID(),
                    "Claim approved",
                    "Your claim for \"" + item.getItemName() + "\" was approved."
            );

            for (Claim other :
                    claimDAO.findByFoundReportId(con, claim.getFoundReportID())) {

                if (other.getClaimID().equals(claim.getClaimID())) {
                    continue;
                }

                if ("Pending".equals(other.getClaimStatus())) {

                    rejectInternal(
                            con,
                            other,
                            reviewerId,
                            "Another claim was approved for this item.",
                            item
                    );
                }
            }
        });
    }

    // ===============================================================
    // 3. Reject Claim (Admin Only)
    // ===============================================================

    public void rejectClaim(int claimId, int reviewerId, String reason) {

        validator.validatePositiveId(claimId, "Claim ID");
        validator.validatePositiveId(reviewerId, "Reviewer ID");
        validator.validateRequired(reason, 200, "Rejection reason");

        tx.run(con -> {

            requireAdmin(con, reviewerId);

            Claim claim = loadPendingClaim(con, claimId);

            FoundReport found = loadFoundReport(con, claim.getFoundReportID());

            Item item = loadItem(con, found.getItemID());

            rejectInternal(con, claim, reviewerId, reason, item);
        });
    }

    // ===============================================================
    // 4. Mark Item as Returned (Admin Only)
    // ===============================================================

    public void markReturned(int claimId, int adminId) {

        validator.validatePositiveId(claimId, "Claim ID");
        validator.validatePositiveId(adminId, "Admin ID");

        tx.run(con -> {

            requireAdmin(con, adminId);

            Claim claim = claimDAO.findById(con, claimId)
                    .orElseThrow(() ->
                            new NotFoundException("Claim not found: " + claimId));

            if (!"Approved".equals(claim.getClaimStatus())) {
                throw new ServiceException(
                        "Only an approved claim can be marked as returned.");
            }

            FoundReport found = loadFoundReport(con, claim.getFoundReportID());

            Item item = loadItem(con, found.getItemID());

            if (!"Claimed".equals(item.getCurrentStatus())) {
                throw new ServiceException(
                        "Item can't be returned when its status is "
                                + item.getCurrentStatus());
            }

            itemDAO.updateStatus(con, item.getItemID(), "Returned");

            historyDAO.insert(
                    con,
                    new ItemStatusHistory(
                            item.getItemID(),
                            adminId,
                            "Item handed to owner",
                            "Claimed",
                            "Returned"
                    )
            );

            notify(
                    con,
                    claim.getClaimantUserID(),
                    item.getItemID(),
                    "Item returned",
                    "\"" + item.getItemName() + "\" was marked as returned to you."
            );
        });
    }

    // ===============================================================
    // 5. Cancel Own Claim
    // ===============================================================

    public void cancelClaim(int claimId, int userId) {

        validator.validatePositiveId(claimId, "Claim ID");
        validator.validatePositiveId(userId, "User ID");

        tx.run(con -> {

            User user = userDAO.findById(con, userId)
                    .orElseThrow(() ->
                            new NotFoundException("User not found: " + userId));

            if (!user.isActive()) {
                throw new ServiceException("This account is deactivated.");
            }

            Claim claim = loadPendingClaim(con, claimId);

            if (claim.getClaimantUserID() != userId) {
                throw new ServiceException(
                        "You can only cancel your own claim.");
            }

            claimDAO.deleteById(con, claimId);
        });
    }

    // ===============================================================
    // 6. Read Claim
    // ===============================================================

    public Claim getById(int claimId, int requesterId) {

        validator.validatePositiveId(claimId, "Claim ID");
        validator.validatePositiveId(requesterId, "Requester ID");

        return tx.execute(con -> {

            Claim claim = claimDAO.findById(con, claimId)
                    .orElseThrow(() ->
                            new NotFoundException("Claim not found: " + claimId));

            requireClaimAccess(con, claim, requesterId);

            return claim;
        });
    }

    public List<Claim> getMyClaims(int userId) {

        validator.validatePositiveId(userId, "User ID");

        return tx.execute(con -> {

            User user = userDAO.findById(con, userId)
                    .orElseThrow(() ->
                            new NotFoundException("User not found: " + userId));

            if (!user.isActive()) {
                throw new ServiceException("This account is deactivated.");
            }

            return claimDAO.findByClaimantUserId(con, userId);
        });
    }

    public List<Claim> getPendingClaims(int adminId) {

        validator.validatePositiveId(adminId, "Admin ID");

        return tx.execute(con -> {

            requireAdmin(con, adminId);

            return claimDAO.findByStatus(con, "Pending");
        });
    }

    public List<ClaimEvidence> getEvidence(int claimId, int requesterId) {

        validator.validatePositiveId(claimId, "Claim ID");
        validator.validatePositiveId(requesterId, "Requester ID");

        return tx.execute(con -> {

            Claim claim = claimDAO.findById(con, claimId)
                    .orElseThrow(() ->
                            new NotFoundException("Claim not found: " + claimId));

            requireClaimAccess(con, claim, requesterId);

            return claimEvidenceDAO.findByClaimId(con, claimId);
        });
    }

    // ===============================================================
    // Helpers
    // ===============================================================

    private void requireClaimAccess(
            Connection con,
            Claim claim,
            int requesterId) {

        User requester = userDAO.findById(con, requesterId)
                .orElseThrow(() ->
                        new NotFoundException("User not found: " + requesterId));

        if (!requester.isActive()) {
            throw new ServiceException("This account is deactivated.");
        }

        if (claim.getClaimantUserID() == requesterId) {
            return;
        }

        requireAdmin(con, requesterId);
    }

    private void rejectInternal(
            Connection con,
            Claim claim,
            int reviewerId,
            String reason,
            Item item) {

        claim.setReviewedBy(reviewerId);
        claim.setClaimStatus("Rejected");
        claim.setReviewNotes(reason);

        claimDAO.update(con, claim);

        notify(
                con,
                claim.getClaimantUserID(),
                item.getItemID(),
                "Claim rejected",
                "Your claim for \"" + item.getItemName()
                        + "\" was rejected: " + reason
        );
    }

    private User requireAdmin(Connection con, int userId) {

        User user = userDAO.findById(con, userId)
                .orElseThrow(() ->
                        new NotFoundException("User not found: " + userId));

        if (!user.isActive()) {
            throw new ServiceException("This account is deactivated.");
        }

        Role role = roleDAO.findById(con, user.getRoleID())
                .orElseThrow(() ->
                        new NotFoundException("Role not found: " + user.getRoleID()));

        if (!ADMIN_ROLE.equalsIgnoreCase(role.getRoleName())) {
            throw new ServiceException("Only an admin can do this.");
        }

        return user;
    }

    private Claim loadPendingClaim(Connection con, int claimId) {

        Claim claim = claimDAO.findById(con, claimId)
                .orElseThrow(() ->
                        new NotFoundException("Claim not found: " + claimId));

        if (!"Pending".equals(claim.getClaimStatus())) {
            throw new ServiceException(
                    "Claim was already " + claim.getClaimStatus() + ".");
        }

        return claim;
    }

    private FoundReport loadFoundReport(Connection con, int foundReportId) {

        return foundReportDAO.findById(con, foundReportId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "FoundReport not found: " + foundReportId));
    }

    private Item loadItem(Connection con, int itemId) {

        return itemDAO.findById(con, itemId)
                .orElseThrow(() ->
                        new NotFoundException("Item not found: " + itemId));
    }

    private void notifyAdmins(
            Connection con,
            int itemId,
            String title,
            String message,
            int excludeUserId) {

        roleDAO.findByName(con, ADMIN_ROLE).ifPresent(role -> {

            for (User admin : userDAO.findByRole(con, role.getRoleID())) {

                if (admin.isActive() && admin.getUserID() != excludeUserId) {

                    notify(
                            con,
                            admin.getUserID(),
                            itemId,
                            title,
                            message
                    );
                }
            }
        });
    }

    private void notify(
            Connection con,
            int userId,
            int itemId,
            String title,
            String message) {

        notificationDAO.insert(
                con,
                new Notification(
                        userId,
                        itemId,
                        truncate(title, 50),
                        truncate(message, 200)
                )
        );
    }

    private String truncate(String text, int max) {

        return text.length() <= max
                ? text
                : text.substring(0, max);
    }

    // ===============================================================
    // Validation
    // ===============================================================

    private void validateSubmit(ClaimRequest req) {

        validator.validateNotNull(req, "Request");

        validator.validatePositiveId(req.userId, "User ID");

        validator.validatePositiveId(req.foundReportId, "Found report");

        validator.validateNotNull(req.evidence, "Evidence");

        if (req.evidence.isEmpty()) {
            throw new ValidationException(
                    "At least one piece of evidence is required.");
        }

        for (ClaimRequest.Evidence e : req.evidence) {

            validator.validateNotNull(e, "Evidence item");

            validator.validatePositiveId(e.attachmentId, "Attachment");

            validator.validateOptional(
                    e.description,
                    200,
                    "Evidence description"
            );
        }
    }
}