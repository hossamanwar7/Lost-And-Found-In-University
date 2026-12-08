package model;

import java.time.LocalDateTime;

/** Model for SQL table ClaimEvidence. (ClaimID, AttachmentID) is UNIQUE. */
public final class ClaimEvidence {
    private Integer evidenceID;
    private int claimID;
    private int attachmentID;
    private LocalDateTime submittedAt = LocalDateTime.now(); // DB default: SYSDATETIME()
    private String evidenceDescription;

    public ClaimEvidence() {}

    /** New row: SubmittedAt = now. */
    public ClaimEvidence(int claimID, int attachmentID, String evidenceDescription) {
        setClaimID(claimID);
        setAttachmentID(attachmentID);
        setEvidenceDescription(evidenceDescription);
    }

    /** Existing row loaded from SQL Server. */
    public ClaimEvidence(int evidenceID, int claimID, int attachmentID,
                         LocalDateTime submittedAt, String evidenceDescription) {
        this(claimID, attachmentID, evidenceDescription);
        setEvidenceID(evidenceID);
        setSubmittedAt(submittedAt);
    }

    public Integer getEvidenceID() { return evidenceID; }
    public void setEvidenceID(int value) {
        Validate.positive("EvidenceID", value);
        if (this.evidenceID != null && this.evidenceID != value) throw new IllegalStateException("EvidenceID already assigned");
        this.evidenceID = value;
    }

    public int getClaimID() { return claimID; }
    public void setClaimID(int value) { this.claimID = Validate.positive("ClaimID", value); }

    public int getAttachmentID() { return attachmentID; }
    public void setAttachmentID(int value) { this.attachmentID = Validate.positive("AttachmentID", value); }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime value) { this.submittedAt = Validate.notNull("SubmittedAt", value); }

    public String getEvidenceDescription() { return evidenceDescription; }
    public void setEvidenceDescription(String value) { this.evidenceDescription = Validate.optional("EvidenceDescription", value, 200); }

    @Override
    public String toString() { return "ClaimEvidence{evidenceID=" + evidenceID + ", claimID=" + claimID + ", attachmentID=" + attachmentID + "}"; }
}
