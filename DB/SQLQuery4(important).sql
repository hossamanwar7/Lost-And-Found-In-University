 
USE LostAndFoundUniversity;
GO

-- 1) Roles
CREATE TABLE Roles (
    RoleID      int IDENTITY(1,1) PRIMARY KEY,
    RoleName    nvarchar(20) NOT NULL UNIQUE,
    Description nvarchar(100) NULL
);

-- 2) Categories
CREATE TABLE Categories (
    CategoryID   int IDENTITY(1,1) PRIMARY KEY,
    CategoryName nvarchar(50) NOT NULL UNIQUE,
    Description  nvarchar(100) NULL
);

-- 3) Locations
CREATE TABLE Locations (
    LocationID   int IDENTITY(1,1) PRIMARY KEY,
    LocationName nvarchar(50) NOT NULL,
    Details      nvarchar(100) NULL,
    Building     nvarchar(50) NULL
);

-- 4) Users
CREATE TABLE Users (
    UserID       int IDENTITY(1,1) PRIMARY KEY,
    RoleID       int NOT NULL,
    FullName     nvarchar(100) NOT NULL,
    Email        nvarchar(100) NOT NULL CONSTRAINT UQ_Users_Email UNIQUE,
    Phone        varchar(20) NULL,
    PasswordHash varchar(255) NOT NULL,          -- bcrypt = 60 chars, SHA-256 hex = 64
    IsActive     bit NOT NULL DEFAULT 1,         -- soft delete instead of deleting users
    CreatedAt    datetime2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Users_Roles FOREIGN KEY (RoleID) REFERENCES Roles(RoleID),
    CONSTRAINT CK_Users_Email CHECK (Email LIKE '%_@_%._%')
);

-- 5) Items
CREATE TABLE Items (
    ItemID        int IDENTITY(1,1) PRIMARY KEY,
    CategoryID    int NOT NULL,
    ItemName      nvarchar(50) NOT NULL,
    Color         nvarchar(30) NULL,
    Brand         nvarchar(30) NULL,
    Description   nvarchar(100) NULL,
    CurrentStatus nvarchar(20) NOT NULL DEFAULT 'Lost',
    CONSTRAINT FK_Items_Categories FOREIGN KEY (CategoryID) REFERENCES Categories(CategoryID),
    CONSTRAINT CK_Items_Status CHECK (CurrentStatus IN ('Lost','Found','Claimed','Returned'))
);

-- 6) Attachments
CREATE TABLE Attachments (
    AttachmentID int IDENTITY(1,1) PRIMARY KEY,
    UploadedBy   int NOT NULL,
    FileName     nvarchar(100) NOT NULL,
    FileURL      nvarchar(500) NOT NULL,
    FileType     varchar(50) NULL,
    UploadedAt   datetime2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Attachments_Users FOREIGN KEY (UploadedBy) REFERENCES Users(UserID)
);

-- 6b) ItemImages (optional: link photos to items)
CREATE TABLE ItemImages (
    ItemID       int NOT NULL,
    AttachmentID int NOT NULL,
    PRIMARY KEY (ItemID, AttachmentID),
    CONSTRAINT FK_ItemImages_Items FOREIGN KEY (ItemID) REFERENCES Items(ItemID) ON DELETE CASCADE,
    CONSTRAINT FK_ItemImages_Attachments FOREIGN KEY (AttachmentID) REFERENCES Attachments(AttachmentID)
);

-- 7) LostReports
CREATE TABLE LostReports (
    LostReportID       int IDENTITY(1,1) PRIMARY KEY,
    ItemID             int NOT NULL UNIQUE,      -- one lost report per item
    UserID             int NOT NULL,
    LastSeenLocationID int NOT NULL,
    AdditionalDetails  nvarchar(100) NULL,
    LostDate           date NULL,
    CreatedAt          datetime2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_LostReports_Items FOREIGN KEY (ItemID) REFERENCES Items(ItemID) ON DELETE CASCADE,
    CONSTRAINT FK_LostReports_Users FOREIGN KEY (UserID) REFERENCES Users(UserID),
    CONSTRAINT FK_LostReports_Locations FOREIGN KEY (LastSeenLocationID) REFERENCES Locations(LocationID),
    CONSTRAINT CK_LostReports_Date CHECK (LostDate IS NULL OR LostDate <= CAST(GETDATE() AS date))
);

-- 8) FoundReports
CREATE TABLE FoundReports (
    FoundReportID   int IDENTITY(1,1) PRIMARY KEY,
    ItemID          int NOT NULL UNIQUE,         -- one found report per item
    UserID          int NOT NULL,
    FoundLocationID int NOT NULL,
    FoundDate       date NULL,
    CreatedAt       datetime2 NOT NULL DEFAULT SYSDATETIME(),
    HandedToAdmin   bit NOT NULL DEFAULT 0,
    CONSTRAINT FK_FoundReports_Items FOREIGN KEY (ItemID) REFERENCES Items(ItemID) ON DELETE CASCADE,
    CONSTRAINT FK_FoundReports_Users FOREIGN KEY (UserID) REFERENCES Users(UserID),
    CONSTRAINT FK_FoundReports_Locations FOREIGN KEY (FoundLocationID) REFERENCES Locations(LocationID),
    CONSTRAINT CK_FoundReports_Date CHECK (FoundDate IS NULL OR FoundDate <= CAST(GETDATE() AS date))
);

-- 9) ItemStatusHistory
CREATE TABLE ItemStatusHistory (
    HistoryID  int IDENTITY(1,1) PRIMARY KEY,
    ItemID     int NOT NULL,
    ChangedBy  int NOT NULL,
    Notes      nvarchar(200) NULL,
    OldStatus  nvarchar(20) NULL,                -- NULL for the first status
    NewStatus  nvarchar(20) NOT NULL,
    ChangeDate datetime2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_History_Items FOREIGN KEY (ItemID) REFERENCES Items(ItemID) ON DELETE CASCADE,
    CONSTRAINT FK_History_Users FOREIGN KEY (ChangedBy) REFERENCES Users(UserID)
);

-- 10) Notifications
CREATE TABLE Notifications (
    NotificationID int IDENTITY(1,1) PRIMARY KEY,
    UserID         int NOT NULL,
    ItemID         int NOT NULL,
    Title          nvarchar(50) NOT NULL,
    Message        nvarchar(200) NULL,
    CreatedAt      datetime2 NOT NULL DEFAULT SYSDATETIME(),
    IsRead         bit NOT NULL DEFAULT 0,
    CONSTRAINT FK_Notifications_Users FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE,
    CONSTRAINT FK_Notifications_Items FOREIGN KEY (ItemID) REFERENCES Items(ItemID)
);

-- 11) Claims
CREATE TABLE Claims (
    ClaimID        int IDENTITY(1,1) PRIMARY KEY,
    FoundReportID  int NOT NULL,                 -- not UNIQUE: several people may claim the same item
    ClaimantUserID int NOT NULL,
    ReviewedBy     int NULL,
    ClaimDate      datetime2 NOT NULL DEFAULT SYSDATETIME(),
    ClaimStatus    nvarchar(10) NOT NULL DEFAULT 'Pending',
    ReviewNotes    nvarchar(200) NULL,
    CONSTRAINT FK_Claims_FoundReports FOREIGN KEY (FoundReportID) REFERENCES FoundReports(FoundReportID) ON DELETE CASCADE,
    CONSTRAINT FK_Claims_Claimant FOREIGN KEY (ClaimantUserID) REFERENCES Users(UserID),
    CONSTRAINT FK_Claims_Reviewer FOREIGN KEY (ReviewedBy) REFERENCES Users(UserID),
    CONSTRAINT CK_Claims_Status CHECK (ClaimStatus IN ('Pending','Approved','Rejected')),
    CONSTRAINT UQ_Claims_OnePerUser UNIQUE (FoundReportID, ClaimantUserID)
);

-- only ONE approved claim per found report
CREATE UNIQUE INDEX UX_Claims_OneApproved
    ON Claims(FoundReportID) WHERE ClaimStatus = 'Approved';

-- 12) ClaimEvidence
CREATE TABLE ClaimEvidence (
    EvidenceID          int IDENTITY(1,1) PRIMARY KEY,
    ClaimID             int NOT NULL,
    AttachmentID        int NOT NULL,
    SubmittedAt         datetime2 NOT NULL DEFAULT SYSDATETIME(),
    EvidenceDescription nvarchar(200) NULL,
    CONSTRAINT FK_Evidence_Claims FOREIGN KEY (ClaimID) REFERENCES Claims(ClaimID) ON DELETE CASCADE,
    CONSTRAINT FK_Evidence_Attachments FOREIGN KEY (AttachmentID) REFERENCES Attachments(AttachmentID),
    CONSTRAINT UQ_Evidence UNIQUE (ClaimID, AttachmentID)
);

-- =====================================================
-- Indexes on foreign keys (SQL Server doesn't create them automatically)
-- =====================================================
CREATE INDEX IX_Users_RoleID          ON Users(RoleID);
CREATE INDEX IX_Items_CategoryID      ON Items(CategoryID);
CREATE INDEX IX_Items_Status          ON Items(CurrentStatus);
CREATE INDEX IX_Attachments_UploadedBy ON Attachments(UploadedBy);
CREATE INDEX IX_LostReports_UserID    ON LostReports(UserID);
CREATE INDEX IX_LostReports_Location  ON LostReports(LastSeenLocationID);
CREATE INDEX IX_FoundReports_UserID   ON FoundReports(UserID);
CREATE INDEX IX_FoundReports_Location ON FoundReports(FoundLocationID);
CREATE INDEX IX_History_ItemID        ON ItemStatusHistory(ItemID);
CREATE INDEX IX_Notifications_User    ON Notifications(UserID, IsRead);
CREATE INDEX IX_Claims_Claimant       ON Claims(ClaimantUserID);
CREATE INDEX IX_Evidence_ClaimID      ON ClaimEvidence(ClaimID);
GO