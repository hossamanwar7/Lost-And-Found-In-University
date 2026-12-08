USE LostAndFoundUniversity;
GO
 
INSERT INTO Roles (RoleName, Description) VALUES
('Admin', 'Reviews claims and manages the system'),
('User',  'Regular user: reports lost/found items and submits claims');

-- Categories
INSERT INTO Categories (CategoryName, Description) VALUES
('Electronics', 'Phones, laptops, chargers, headphones'),
('Books',       'Textbooks and notebooks'),
('Clothing',    'Jackets, hoodies, bags'),
('Accessories', 'Watches, glasses, jewelry'),
('Documents',   'ID cards, passports, certificates');

-- Locations
INSERT INTO Locations (LocationName, Details, Building) VALUES
('Main Library',    'Ground floor reading hall', 'Library Building'),
('Cafeteria',       'Near the coffee counter',   'Student Union'),
('Engineering Lab', 'Lab 204',                   'Engineering Building'),
('Parking Lot A',   'Near the main gate',        'Outdoor'),
('Lecture Hall 5',  'Second row, left side',     'Science Building');

-- Users  (passwords are stored as plain text for practice only, so you can log in with them directly)
--   ahmed -> Admin@123 | sara -> Sara@123 | omar -> Omar@123 | mona -> Mona@123 | youssef -> Youssef@123
INSERT INTO Users (RoleID, FullName, Email, Phone, PasswordHash) VALUES
(1, 'Ahmed Hassan',  'ahmed.hassan@university.edu',  '01001234567', 'Admin@123'),
(2, 'Sara Mohamed',  'sara.mohamed@university.edu',  '01112345678', 'Sara@123'),
(2, 'Omar Khaled',   'omar.khaled@university.edu',   '01223456789', 'Omar@123'),
(2, 'Mona Ibrahim',  'mona.ibrahim@university.edu',  '01534567890', 'Mona@123'),
(2, 'Youssef Adel',  'youssef.adel@university.edu',  NULL,          'Youssef@123');

-- Items
INSERT INTO Items (CategoryID, ItemName, Color, Brand, Description, CurrentStatus) VALUES
(1, 'Laptop',          'Silver', 'Apple',   'MacBook Air with a sticker on the lid', 'Claimed'),
(2, 'Java Textbook',   'Blue',   'Pearson', 'Java: The Complete Reference',          'Found'),
(3, 'Hoodie',          'Black',  'Nike',    'Black hoodie, size M',                  'Returned'),
(4, 'Wristwatch',      'Brown',  'Casio',   'Brown leather strap',                   'Found'),
(5, 'Student ID Card', 'White',  NULL,      'University ID card with blue strap',    'Found');

-- Attachments  (UploadedBy = Users)
INSERT INTO Attachments (UploadedBy, FileName, FileURL, FileType) VALUES
(2, 'laptop_photo.jpg',   'https://files.university.edu/uploads/laptop_photo.jpg',   'image/jpeg'),
(3, 'textbook_photo.jpg', 'https://files.university.edu/uploads/textbook_photo.jpg', 'image/jpeg'),
(2, 'hoodie_photo.png',   'https://files.university.edu/uploads/hoodie_photo.png',   'image/png'),
(4, 'watch_photo.jpg',    'https://files.university.edu/uploads/watch_photo.jpg',    'image/jpeg'),
(5, 'id_card_scan',       'https://files.university.edu/uploads/id_card_scan',       NULL);

-- ItemImages  (Items <-> Attachments)
INSERT INTO ItemImages (ItemID, AttachmentID) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 5);

-- LostReports  (Items, Users, Locations)
INSERT INTO LostReports (ItemID, UserID, LastSeenLocationID, AdditionalDetails, LostDate) VALUES
(1, 2, 1, 'Left on the desk near the window',      '2026-11-02'),
(2, 3, 2, 'Forgot it after lunch',                 '2026-11-05'),
(3, 2, 3, 'Left on a chair after the lab session', '2026-11-08'),
(4, 4, 4, 'Dropped while getting out of the car',  '2026-11-12'),
(5, 5, 5, 'Fell out of my pocket during lecture',  '2026-11-15');

-- FoundReports  (Items, Users, Locations)
INSERT INTO FoundReports (ItemID, UserID, FoundLocationID, FoundDate, HandedToAdmin) VALUES
(1, 3, 2, '2026-11-03', 1),
(2, 1, 1, '2026-11-06', 1),
(3, 3, 3, '2026-11-09', 0),
(4, 5, 5, '2026-11-13', 0),
(5, 4, 4, '2026-11-16', 1);

-- ItemStatusHistory  (Items, Users)
INSERT INTO ItemStatusHistory (ItemID, ChangedBy, Notes, OldStatus, NewStatus) VALUES
(1, 1, 'Claim approved by admin',         'Found',   'Claimed'),
(2, 1, 'Item received at admin office',   'Lost',    'Found'),
(3, 1, 'Handed back to the owner',        'Claimed', 'Returned'),
(4, 4, 'Found by a professor',            'Lost',    'Found'),
(5, 5, 'Reported directly as found',      NULL,      'Found');

-- Notifications  (Users, Items)
INSERT INTO Notifications (UserID, ItemID, Title, Message) VALUES
(2, 1, 'Item found',     'Your laptop has been found, please bring your ID.'),
(3, 2, 'Item found',     'A Java textbook matching your report was found.'),
(2, 3, 'Item returned',  'Your hoodie was returned successfully.'),
(4, 4, 'Claim update',   'Your claim on the wristwatch is under review.'),
(5, 5, 'New match',      'A student ID card was found near Parking Lot A.');

-- Claims  (FoundReports, Users claimant, Users reviewer)
INSERT INTO Claims (FoundReportID, ClaimantUserID, ReviewedBy, ClaimStatus, ReviewNotes) VALUES
(1, 2, 1,    'Approved', 'Serial number matches'),
(2, 3, NULL, 'Pending',  NULL),
(3, 2, 1,    'Approved', 'Owner described the size and brand correctly'),
(4, 4, 1,    'Rejected', 'Not enough proof of ownership'),
(5, 5, NULL, 'Pending',  NULL);

-- ClaimEvidence  (Claims, Attachments)
INSERT INTO ClaimEvidence (ClaimID, AttachmentID, EvidenceDescription) VALUES
(1, 1, 'Photo of the laptop with the sticker'),
(2, 2, 'Photo of my name written inside the book'),
(3, 3, 'Photo of me wearing the hoodie'),
(4, 4, 'Old photo wearing the watch'),
(5, 5, 'Scan of my ID card');
GO

-- =====================================================================
-- 2) UPDATE  (2 cases per table)
-- =====================================================================

-- Roles
UPDATE Roles SET Description = 'Full system access and claim review' WHERE RoleID = 1;
UPDATE Roles SET Description = 'Regular user: reports items and submits claims' WHERE RoleName = 'User';

-- Categories
UPDATE Categories SET Description = 'Phones, laptops, tablets, chargers' WHERE CategoryID = 1;
UPDATE Categories SET CategoryName = 'Clothes & Bags' WHERE CategoryName = 'Clothing';

-- Locations
UPDATE Locations SET Details = 'Ground floor, next to the info desk' WHERE LocationID = 1;
UPDATE Locations SET Building = 'Main Campus' WHERE LocationName = 'Cafeteria';

-- Users
UPDATE Users SET Phone = '01099998888' WHERE UserID = 2;
UPDATE Users SET IsActive = 0 WHERE Email = 'youssef.adel@university.edu';   -- soft delete

-- Items
UPDATE Items SET Color = 'Space Gray' WHERE ItemID = 1;
UPDATE Items SET Description = 'Brown leather strap, scratch on the glass' WHERE ItemName = 'Wristwatch';

-- Attachments
UPDATE Attachments SET FileName = 'macbook_photo.jpg' WHERE AttachmentID = 1;
UPDATE Attachments SET FileType = 'application/pdf' WHERE FileType IS NULL;

-- ItemImages  (composite PK: we change which attachment is linked)
UPDATE ItemImages SET AttachmentID = 3 WHERE ItemID = 1 AND AttachmentID = 1;
UPDATE ItemImages SET AttachmentID = 1 WHERE ItemID = 2 AND AttachmentID = 2;

-- LostReports
UPDATE LostReports SET AdditionalDetails = 'Left on the desk near the window, 2nd floor' WHERE LostReportID = 1;
UPDATE LostReports SET LastSeenLocationID = 2 WHERE ItemID = 3;

-- FoundReports
UPDATE FoundReports SET HandedToAdmin = 1 WHERE FoundReportID = 3;
UPDATE FoundReports SET FoundDate = '2026-11-07' WHERE ItemID = 2;

-- ItemStatusHistory
UPDATE ItemStatusHistory SET Notes = 'Claim approved after serial number check' WHERE HistoryID = 1;
UPDATE ItemStatusHistory SET Notes = 'Received at admin office and logged' WHERE ItemID = 2;

-- Notifications
UPDATE Notifications SET IsRead = 1 WHERE NotificationID = 1;
UPDATE Notifications SET IsRead = 1, Message = 'Please collect your item from the admin office.' WHERE UserID = 3;

-- Claims
UPDATE Claims SET ClaimStatus = 'Approved', ReviewedBy = 1, ReviewNotes = 'Name inside the book matches' WHERE ClaimID = 2;
UPDATE Claims SET ReviewNotes = 'Rejected: no proof of ownership provided' WHERE ClaimID = 4;

-- ClaimEvidence
UPDATE ClaimEvidence SET EvidenceDescription = 'Clear photo of the laptop and its sticker' WHERE EvidenceID = 1;
UPDATE ClaimEvidence SET EvidenceDescription = 'Name written inside the front cover' WHERE ClaimID = 2;
GO

-- =====================================================================
-- 3) SELECT  (different styles)
-- =====================================================================

-- 3.1) Everything in each table
SELECT * FROM Roles;

SELECT * FROM Categories;

SELECT * FROM Locations;
SELECT * FROM Users;
SELECT * FROM Items;
SELECT * FROM Attachments;
SELECT * FROM ItemImages;
SELECT * FROM LostReports;

SELECT * FROM FoundReports;



SELECT * FROM ItemStatusHistory;
SELECT * FROM Notifications;
SELECT * FROM Claims;
SELECT * FROM ClaimEvidence;

-- 3.2) By a key / specific value
SELECT * FROM Users          WHERE UserID = 2;
SELECT * FROM Users          WHERE Email = 'omar.khaled@university.edu';
SELECT * FROM Items          WHERE CurrentStatus = 'Found';
SELECT * FROM Claims         WHERE ClaimStatus = 'Pending';
SELECT * FROM Notifications  WHERE UserID = 2 AND IsRead = 0;

-- 3.3) Specific columns + ORDER BY / TOP / DISTINCT
SELECT FullName, Email FROM Users ORDER BY FullName;
SELECT TOP 3 ItemName, Brand, CurrentStatus FROM Items ORDER BY ItemID DESC;
SELECT DISTINCT CurrentStatus FROM Items;

-- 3.4) LIKE / IN / BETWEEN / IS NULL
SELECT * FROM Users       WHERE FullName LIKE 'S%';
SELECT * FROM Users       WHERE Email LIKE '%@university.edu';
SELECT * FROM Items       WHERE CurrentStatus IN ('Found', 'Returned');
SELECT * FROM LostReports WHERE LostDate BETWEEN '2026-11-01' AND '2026-11-10';
SELECT * FROM Items       WHERE Brand IS NULL;
SELECT * FROM Claims      WHERE ReviewedBy IS NULL;

-- 3.5) Aggregates: COUNT / GROUP BY / HAVING
SELECT COUNT(*) AS TotalItems FROM Items;
SELECT CurrentStatus, COUNT(*) AS Total FROM Items GROUP BY CurrentStatus;
SELECT ClaimStatus,   COUNT(*) AS Total FROM Claims GROUP BY ClaimStatus HAVING COUNT(*) >= 1;
SELECT UserID, COUNT(*) AS LostReportsCount FROM LostReports GROUP BY UserID HAVING COUNT(*) > 1;

-- 3.6) Subqueries
-- users who reported at least one lost item
SELECT UserID, FullName
FROM Users
WHERE UserID IN (SELECT UserID FROM LostReports);

-- items that have an approved claim
SELECT ItemID, ItemName
FROM Items
WHERE ItemID IN (
    SELECT fr.ItemID
    FROM FoundReports fr
    WHERE fr.FoundReportID IN (SELECT FoundReportID FROM Claims WHERE ClaimStatus = 'Approved')
);

-- items that have NO claims at all (NOT EXISTS, correlated)
SELECT i.ItemID, i.ItemName
FROM Items i
WHERE NOT EXISTS (
    SELECT 1
    FROM FoundReports fr
    JOIN Claims c ON c.FoundReportID = fr.FoundReportID
    WHERE fr.ItemID = i.ItemID
);

-- users who never uploaded an attachment
SELECT FullName
FROM Users u
WHERE NOT EXISTS (SELECT 1 FROM Attachments a WHERE a.UploadedBy = u.UserID);

-- scalar subquery in the SELECT list: unread notifications per user
SELECT u.UserID, u.FullName,
       (SELECT COUNT(*) FROM Notifications n WHERE n.UserID = u.UserID AND n.IsRead = 0) AS UnreadNotifications
FROM Users u;

-- compare with a scalar subquery: items lost earlier than the average lost date
SELECT *
FROM LostReports
WHERE LostDate < (SELECT MIN(FoundDate) FROM FoundReports WHERE FoundDate IS NOT NULL) + 5;

-- category name through a subquery
SELECT ItemName
FROM Items
WHERE CategoryID = (SELECT CategoryID FROM Categories WHERE CategoryName = 'Electronics');

-- =====================================================================
-- 4) JOINS  (every relation in the schema)
-- =====================================================================

-- Users -> Roles
SELECT u.UserID, u.FullName, r.RoleName
FROM Users u
INNER JOIN Roles r ON r.RoleID = u.RoleID;

-- Items -> Categories
SELECT i.ItemID, i.ItemName, c.CategoryName, i.CurrentStatus
FROM Items i
INNER JOIN Categories c ON c.CategoryID = i.CategoryID;

-- Attachments -> Users (UploadedBy)
SELECT a.AttachmentID, a.FileName, u.FullName AS UploadedBy
FROM Attachments a
INNER JOIN Users u ON u.UserID = a.UploadedBy;

-- ItemImages -> Items + Attachments
SELECT i.ItemName, a.FileName, a.FileURL
FROM ItemImages ii
INNER JOIN Items i       ON i.ItemID = ii.ItemID
INNER JOIN Attachments a ON a.AttachmentID = ii.AttachmentID;

-- LostReports -> Items + Users + Locations
SELECT lr.LostReportID, i.ItemName, u.FullName AS ReportedBy,
       l.LocationName AS LastSeenAt, lr.LostDate
FROM LostReports lr
INNER JOIN Items i     ON i.ItemID = lr.ItemID
INNER JOIN Users u     ON u.UserID = lr.UserID
INNER JOIN Locations l ON l.LocationID = lr.LastSeenLocationID;

-- FoundReports -> Items + Users + Locations
SELECT fr.FoundReportID, i.ItemName, u.FullName AS FoundBy,
       l.LocationName AS FoundAt, fr.FoundDate, fr.HandedToAdmin
FROM FoundReports fr
INNER JOIN Items i     ON i.ItemID = fr.ItemID
INNER JOIN Users u     ON u.UserID = fr.UserID
INNER JOIN Locations l ON l.LocationID = fr.FoundLocationID;

-- ItemStatusHistory -> Items + Users (ChangedBy)
SELECT h.HistoryID, i.ItemName, u.FullName AS ChangedBy,
       h.OldStatus, h.NewStatus, h.ChangeDate
FROM ItemStatusHistory h
INNER JOIN Items i ON i.ItemID = h.ItemID
INNER JOIN Users u ON u.UserID = h.ChangedBy;

-- Notifications -> Users + Items
SELECT n.NotificationID, u.FullName, i.ItemName, n.Title, n.Message, n.IsRead
FROM Notifications n
INNER JOIN Users u ON u.UserID = n.UserID
INNER JOIN Items i ON i.ItemID = n.ItemID;

-- Claims -> FoundReports + Items + Users (claimant) + Users (reviewer, LEFT because it can be NULL)
SELECT c.ClaimID, i.ItemName,
       claimant.FullName AS Claimant,
       reviewer.FullName AS Reviewer,
       c.ClaimStatus, c.ReviewNotes
FROM Claims c
INNER JOIN FoundReports fr  ON fr.FoundReportID = c.FoundReportID
INNER JOIN Items i          ON i.ItemID = fr.ItemID
INNER JOIN Users claimant   ON claimant.UserID = c.ClaimantUserID
LEFT  JOIN Users reviewer   ON reviewer.UserID = c.ReviewedBy;

-- ClaimEvidence -> Claims + Attachments
SELECT ce.EvidenceID, ce.ClaimID, a.FileName, ce.EvidenceDescription
FROM ClaimEvidence ce
INNER JOIN Claims c      ON c.ClaimID = ce.ClaimID
INNER JOIN Attachments a ON a.AttachmentID = ce.AttachmentID;

-- LEFT JOIN: all items, even those without a claim
SELECT i.ItemName, c.ClaimID, c.ClaimStatus
FROM Items i
LEFT JOIN FoundReports fr ON fr.ItemID = i.ItemID
LEFT JOIN Claims c        ON c.FoundReportID = fr.FoundReportID;

-- LEFT JOIN + GROUP BY: number of claims per found item
SELECT i.ItemName, COUNT(c.ClaimID) AS ClaimsCount
FROM Items i
LEFT JOIN FoundReports fr ON fr.ItemID = i.ItemID
LEFT JOIN Claims c        ON c.FoundReportID = fr.FoundReportID
GROUP BY i.ItemName;

-- Big join: full story of every item
SELECT i.ItemID, i.ItemName, cat.CategoryName, i.CurrentStatus,
       owner.FullName   AS LostBy,    ll.LocationName AS LastSeenAt,  lr.LostDate,
       finder.FullName  AS FoundBy,   fl.LocationName AS FoundAt,     fr.FoundDate,
       claimant.FullName AS Claimant, c.ClaimStatus
FROM Items i
INNER JOIN Categories cat   ON cat.CategoryID = i.CategoryID
LEFT  JOIN LostReports lr   ON lr.ItemID = i.ItemID
LEFT  JOIN Users owner      ON owner.UserID = lr.UserID
LEFT  JOIN Locations ll     ON ll.LocationID = lr.LastSeenLocationID
LEFT  JOIN FoundReports fr  ON fr.ItemID = i.ItemID
LEFT  JOIN Users finder     ON finder.UserID = fr.UserID
LEFT  JOIN Locations fl     ON fl.LocationID = fr.FoundLocationID
LEFT  JOIN Claims c         ON c.FoundReportID = fr.FoundReportID
LEFT  JOIN Users claimant   ON claimant.UserID = c.ClaimantUserID;
GO

-- =====================================================================
-- 5) DELETE  (2 cases per table, child tables first to respect FKs)
-- =====================================================================

-- ClaimEvidence
DELETE FROM ClaimEvidence WHERE EvidenceID = 5;
DELETE FROM ClaimEvidence WHERE ClaimID = 4;

-- Claims
DELETE FROM Claims WHERE ClaimID = 5;
DELETE FROM Claims WHERE ClaimStatus = 'Rejected';

-- Notifications
DELETE FROM Notifications WHERE NotificationID = 5;
DELETE FROM Notifications WHERE UserID = 4;

-- ItemStatusHistory
DELETE FROM ItemStatusHistory WHERE HistoryID = 5;
DELETE FROM ItemStatusHistory WHERE ItemID = 4;

-- ItemImages
DELETE FROM ItemImages WHERE ItemID = 5 AND AttachmentID = 5;
DELETE FROM ItemImages WHERE ItemID = 4;

-- LostReports
DELETE FROM LostReports WHERE LostReportID = 5;
DELETE FROM LostReports WHERE ItemID = 4;

-- FoundReports
DELETE FROM FoundReports WHERE FoundReportID = 5;
DELETE FROM FoundReports WHERE ItemID = 4;

-- Attachments
DELETE FROM Attachments WHERE AttachmentID = 5;
DELETE FROM Attachments WHERE UploadedBy = 4;

-- Items
DELETE FROM Items WHERE ItemID = 5;
DELETE FROM Items WHERE ItemName = 'Wristwatch';

-- Users
DELETE FROM Users WHERE UserID = 5;
DELETE FROM Users WHERE Email = 'mona.ibrahim@university.edu';

-- Roles (we only keep Admin and User, so we add two temporary roles and delete them)
INSERT INTO Roles (RoleName, Description) VALUES ('TempRole1', 'temporary'), ('TempRole2', 'temporary');
DELETE FROM Roles WHERE RoleName = 'TempRole1';
DELETE FROM Roles WHERE RoleName = 'TempRole2';

-- Categories
DELETE FROM Categories WHERE CategoryID = 5;
DELETE FROM Categories WHERE CategoryName = 'Accessories';

-- Locations
DELETE FROM Locations WHERE LocationID = 5;
DELETE FROM Locations WHERE LocationName = 'Parking Lot A';
GO
