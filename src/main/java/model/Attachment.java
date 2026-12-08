package model;

import java.time.LocalDateTime;

/** Model for SQL table Attachments. */
public final class Attachment {
    private Integer attachmentID;
    private int uploadedBy;
    private String fileName;
    private String fileURL;
    private String fileType;
    private LocalDateTime uploadedAt = LocalDateTime.now(); // DB default: SYSDATETIME()

    public Attachment() {}

    /** New row: UploadedAt = now. */
    public Attachment(int uploadedBy, String fileName, String fileURL, String fileType) {
        setUploadedBy(uploadedBy);
        setFileName(fileName);
        setFileURL(fileURL);
        setFileType(fileType);
    }

    /** Existing row loaded from SQL Server. */
    public Attachment(int attachmentID, int uploadedBy, String fileName, String fileURL,
                      String fileType, LocalDateTime uploadedAt) {
        this(uploadedBy, fileName, fileURL, fileType);
        setAttachmentID(attachmentID);
        setUploadedAt(uploadedAt);
    }

    public Integer getAttachmentID() { return attachmentID; }
    public void setAttachmentID(int value) {
        Validate.positive("AttachmentID", value);
        if (this.attachmentID != null && this.attachmentID != value) throw new IllegalStateException("AttachmentID already assigned");
        this.attachmentID = value;
    }

    public int getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(int value) { this.uploadedBy = Validate.positive("UploadedBy", value); }

    public String getFileName() { return fileName; }
    public void setFileName(String value) { this.fileName = Validate.required("FileName", value, 100); }

    public String getFileURL() { return fileURL; }
    public void setFileURL(String value) { this.fileURL = Validate.required("FileURL", value, 500); }

    public String getFileType() { return fileType; }
    public void setFileType(String value) { this.fileType = Validate.optional("FileType", value, 50); }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime value) { this.uploadedAt = Validate.notNull("UploadedAt", value); }

    @Override
    public String toString() { return "Attachment{attachmentID=" + attachmentID + ", fileName=" + fileName + "}"; }
}
