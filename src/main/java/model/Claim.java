package model;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Model for SQL table Claims. Uniqueness rules (one claim per user per found report,
 * one approved claim per found report) are enforced by SQL constraints/indexes.
 */
public final class Claim {
    /** Mirrors CK_Claims_Status. */
    public static final Set<String> STATUSES = Set.of("Pending", "Approved", "Rejected");

    private Integer claimID;
    private int foundReportID;
    private int claimantUserID;
    private Integer reviewedBy;                            // nullable FK
    private LocalDateTime claimDate = LocalDateTime.now(); // DB default: SYSDATETIME()
    private String claimStatus = "Pending";                // DB default
    private String reviewNotes;

    public Claim() {}

    /** New row: ClaimDate = now, ClaimStatus = 'Pending', not reviewed yet. */
    public Claim(int foundReportID, int claimantUserID) {
        setFoundReportID(foundReportID);
        setClaimantUserID(claimantUserID);
    }

    /** Existing row loaded from SQL Server. */
    public Claim(int claimID, int foundReportID, int claimantUserID, Integer reviewedBy,
                 LocalDateTime claimDate, String claimStatus, String reviewNotes) {
        this(foundReportID, claimantUserID);
        setClaimID(claimID);
        setReviewedBy(reviewedBy);
        setClaimDate(claimDate);
        setClaimStatus(claimStatus);
        setReviewNotes(reviewNotes);
    }

    public Integer getClaimID() { return claimID; }
    public void setClaimID(int value) {
        Validate.positive("ClaimID", value);
        if (this.claimID != null && this.claimID != value) throw new IllegalStateException("ClaimID already assigned");
        this.claimID = value;
    }

    public int getFoundReportID() { return foundReportID; }
    public void setFoundReportID(int value) { this.foundReportID = Validate.positive("FoundReportID", value); }

    public int getClaimantUserID() { return claimantUserID; }
    public void setClaimantUserID(int value) { this.claimantUserID = Validate.positive("ClaimantUserID", value); }

    public Integer getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(Integer value) { this.reviewedBy = Validate.positiveOrNull("ReviewedBy", value); }

    public LocalDateTime getClaimDate() { return claimDate; }
    public void setClaimDate(LocalDateTime value) { this.claimDate = Validate.notNull("ClaimDate", value); }

    public String getClaimStatus() { return claimStatus; }
    public void setClaimStatus(String value) {
        Validate.required("ClaimStatus", value, 10);
        if (!STATUSES.contains(value)) throw new IllegalArgumentException("ClaimStatus must be one of " + STATUSES);
        this.claimStatus = value;
    }

    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String value) { this.reviewNotes = Validate.optional("ReviewNotes", value, 200); }

    @Override
    public String toString() {
        return "Claim{claimID=" + claimID + ", foundReportID=" + foundReportID + ", claimantUserID=" + claimantUserID + ", status=" + claimStatus + "}";
    }
}
