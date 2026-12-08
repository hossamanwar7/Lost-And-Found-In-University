USE LostAndFoundUniversity;
GO

BEGIN TRY
    BEGIN TRANSACTION;

    --------------------------------------------------
    -- 1. Roles
    --------------------------------------------------

    IF NOT EXISTS (SELECT 1 FROM Roles WHERE RoleName = 'User')
        INSERT INTO Roles (RoleName, Description)
        VALUES ('User', 'Regular university user');

    IF NOT EXISTS (SELECT 1 FROM Roles WHERE RoleName = 'Admin')
        INSERT INTO Roles (RoleName, Description)
        VALUES ('Admin', 'System administrator');


    --------------------------------------------------
    -- 2. Categories
    --------------------------------------------------

    IF NOT EXISTS (SELECT 1 FROM Categories WHERE CategoryName = 'Electronics')
        INSERT INTO Categories VALUES ('Electronics', 'Electronic devices');

    IF NOT EXISTS (SELECT 1 FROM Categories WHERE CategoryName = 'Personal Items')
        INSERT INTO Categories VALUES ('Personal Items', 'Personal belongings');

    IF NOT EXISTS (SELECT 1 FROM Categories WHERE CategoryName = 'Accessories')
        INSERT INTO Categories VALUES ('Accessories', 'Personal accessories');

    IF NOT EXISTS (SELECT 1 FROM Categories WHERE CategoryName = 'Documents')
        INSERT INTO Categories VALUES ('Documents', 'University documents');


    --------------------------------------------------
    -- 3. Locations
    --------------------------------------------------

    IF NOT EXISTS (SELECT 1 FROM Locations WHERE LocationName = 'Library')
        INSERT INTO Locations VALUES ('Library', 'Main university library', 'Building A');

    IF NOT EXISTS (SELECT 1 FROM Locations WHERE LocationName = 'Cafeteria')
        INSERT INTO Locations VALUES ('Cafeteria', 'University cafeteria', 'Building B');

    IF NOT EXISTS (SELECT 1 FROM Locations WHERE LocationName = 'Lecture Hall')
        INSERT INTO Locations VALUES ('Lecture Hall', 'Main lecture hall', 'Building C');

    IF NOT EXISTS (SELECT 1 FROM Locations WHERE LocationName = 'Computer Lab')
        INSERT INTO Locations VALUES ('Computer Lab', 'Computer laboratory', 'Building D');

    IF NOT EXISTS (SELECT 1 FROM Locations WHERE LocationName = 'Sports Area')
        INSERT INTO Locations VALUES ('Sports Area', 'University sports area', 'Building E');

    IF NOT EXISTS (SELECT 1 FROM Locations WHERE LocationName = 'Student Affairs')
        INSERT INTO Locations VALUES ('Student Affairs', 'Student services office', 'Building F');


    --------------------------------------------------
    -- 4. Create 8 Users
    --------------------------------------------------

    DECLARE @UserRoleID INT =
        (SELECT RoleID FROM Roles WHERE RoleName = 'User');

    /*
      مهم:
      استبدل HASH_HERE بهاش BCrypt حقيقي لكلمة مرور Demo123!
      لا تستخدم كلمة المرور نفسها كنص عادي في PasswordHash.
    */

    INSERT INTO Users
    (RoleID, FullName, Email, Phone, PasswordHash)
    VALUES
    (@UserRoleID, 'Ahmed Mohamed', 'ahmed.demo1@university.com', '01010000001', 'HASH_HERE'),
    (@UserRoleID, 'Mariam Ali', 'mariam.demo2@university.com', '01010000002', 'HASH_HERE'),
    (@UserRoleID, 'Omar Hassan', 'omar.demo3@university.com', '01010000003', 'HASH_HERE'),
    (@UserRoleID, 'Salma Ibrahim', 'salma.demo4@university.com', '01010000004', 'HASH_HERE'),
    (@UserRoleID, 'Youssef Khaled', 'youssef.demo5@university.com', '01010000005', 'HASH_HERE'),
    (@UserRoleID, 'Nour Mahmoud', 'nour.demo6@university.com', '01010000006', 'HASH_HERE'),
    (@UserRoleID, 'Ali Mostafa', 'ali.demo7@university.com', '01010000007', 'HASH_HERE'),
    (@UserRoleID, 'Farah Samir', 'farah.demo8@university.com', '01010000008', 'HASH_HERE');


    --------------------------------------------------
    -- 5. Create 8 Lost Items
    --------------------------------------------------

    DECLARE @Electronics INT =
        (SELECT CategoryID FROM Categories WHERE CategoryName = 'Electronics');

    DECLARE @Personal INT =
        (SELECT CategoryID FROM Categories WHERE CategoryName = 'Personal Items');

    DECLARE @Accessories INT =
        (SELECT CategoryID FROM Categories WHERE CategoryName = 'Accessories');

    DECLARE @Documents INT =
        (SELECT CategoryID FROM Categories WHERE CategoryName = 'Documents');

    INSERT INTO Items
    (CategoryID, ItemName, Color, Brand, Description, CurrentStatus)
    VALUES
    (@Electronics, 'Laptop', 'Silver', 'HP', 'HP laptop with university stickers', 'Lost'),
    (@Personal, 'Wallet', 'Black', 'Leather', 'Black wallet containing personal cards', 'Lost'),
    (@Documents, 'Student ID', 'Blue', 'University', 'University student identity card', 'Lost'),
    (@Electronics, 'Headphones', 'White', 'Sony', 'Wireless headphones', 'Lost'),
    (@Accessories, 'Watch', 'Black', 'Casio', 'Black digital wrist watch', 'Lost'),
    (@Personal, 'Backpack', 'Blue', 'Nike', 'Blue backpack with books', 'Lost'),
    (@Electronics, 'Mobile Phone', 'Black', 'Samsung', 'Samsung phone with black case', 'Lost'),
    (@Accessories, 'Keys', 'Silver', 'Metal', 'Keys with a small red keychain', 'Lost');


    --------------------------------------------------
    -- 6. Create 8 Found Items
    --------------------------------------------------

    INSERT INTO Items
    (CategoryID, ItemName, Color, Brand, Description, CurrentStatus)
    VALUES
    (@Electronics, 'Laptop', 'Silver', 'HP', 'HP laptop found in the library', 'Found'),
    (@Personal, 'Wallet', 'Black', 'Leather', 'Black wallet found near cafeteria', 'Found'),
    (@Documents, 'Student ID', 'Blue', 'University', 'Student ID found in lecture hall', 'Found'),
    (@Electronics, 'Headphones', 'White', 'Sony', 'Sony headphones found in computer lab', 'Found'),
    (@Accessories, 'Watch', 'Black', 'Casio', 'Casio watch found in sports area', 'Found'),
    (@Personal, 'Backpack', 'Blue', 'Nike', 'Blue backpack found in library', 'Found'),
    (@Electronics, 'Mobile Phone', 'Black', 'Samsung', 'Samsung phone found in cafeteria', 'Found'),
    (@Accessories, 'Keys', 'Silver', 'Metal', 'Keys found near student affairs', 'Found');


    --------------------------------------------------
    -- 7. Create Lost Reports
    --------------------------------------------------

    DECLARE @Library INT =
        (SELECT LocationID FROM Locations WHERE LocationName = 'Library');

    DECLARE @Cafeteria INT =
        (SELECT LocationID FROM Locations WHERE LocationName = 'Cafeteria');

    DECLARE @LectureHall INT =
        (SELECT LocationID FROM Locations WHERE LocationName = 'Lecture Hall');

    DECLARE @Lab INT =
        (SELECT LocationID FROM Locations WHERE LocationName = 'Computer Lab');

    DECLARE @Sports INT =
        (SELECT LocationID FROM Locations WHERE LocationName = 'Sports Area');

    DECLARE @Affairs INT =
        (SELECT LocationID FROM Locations WHERE LocationName = 'Student Affairs');

    DECLARE @LostItem1 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Laptop' AND CurrentStatus = 'Lost');

    DECLARE @LostItem2 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Wallet' AND CurrentStatus = 'Lost');

    DECLARE @LostItem3 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Student ID' AND CurrentStatus = 'Lost');

    DECLARE @LostItem4 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Headphones' AND CurrentStatus = 'Lost');

    DECLARE @LostItem5 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Watch' AND CurrentStatus = 'Lost');

    DECLARE @LostItem6 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Backpack' AND CurrentStatus = 'Lost');

    DECLARE @LostItem7 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Mobile Phone' AND CurrentStatus = 'Lost');

    DECLARE @LostItem8 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Keys' AND CurrentStatus = 'Lost');

    DECLARE @U1 INT = (SELECT UserID FROM Users WHERE Email = 'ahmed.demo1@university.com');
    DECLARE @U2 INT = (SELECT UserID FROM Users WHERE Email = 'mariam.demo2@university.com');
    DECLARE @U3 INT = (SELECT UserID FROM Users WHERE Email = 'omar.demo3@university.com');
    DECLARE @U4 INT = (SELECT UserID FROM Users WHERE Email = 'salma.demo4@university.com');
    DECLARE @U5 INT = (SELECT UserID FROM Users WHERE Email = 'youssef.demo5@university.com');
    DECLARE @U6 INT = (SELECT UserID FROM Users WHERE Email = 'nour.demo6@university.com');
    DECLARE @U7 INT = (SELECT UserID FROM Users WHERE Email = 'ali.demo7@university.com');
    DECLARE @U8 INT = (SELECT UserID FROM Users WHERE Email = 'farah.demo8@university.com');

    INSERT INTO LostReports
    (ItemID, UserID, LastSeenLocationID, AdditionalDetails, LostDate)
    VALUES
    (@LostItem1, @U1, @Library, 'Laptop was left on a library desk', '2026-11-20'),
    (@LostItem2, @U2, @Cafeteria, 'Wallet may have been dropped near the tables', '2026-11-21'),
    (@LostItem3, @U3, @LectureHall, 'Student ID was lost after the lecture', '2026-11-22'),
    (@LostItem4, @U4, @Lab, 'Headphones were left beside the computer', '2026-11-23'),
    (@LostItem5, @U5, @Sports, 'Watch was lost during sports activities', '2026-11-24'),
    (@LostItem6, @U6, @Library, 'Backpack containing books and notebooks', '2026-11-25'),
    (@LostItem7, @U7, @Cafeteria, 'Phone was missing after lunch', '2026-11-26'),
    (@LostItem8, @U8, @Affairs, 'Keys with a red keychain', '2026-11-27');


    --------------------------------------------------
    -- 8. Create Found Reports
    --------------------------------------------------

    DECLARE @FoundItem1 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Laptop' AND CurrentStatus = 'Found');

    DECLARE @FoundItem2 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Wallet' AND CurrentStatus = 'Found');

    DECLARE @FoundItem3 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Student ID' AND CurrentStatus = 'Found');

    DECLARE @FoundItem4 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Headphones' AND CurrentStatus = 'Found');

    DECLARE @FoundItem5 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Watch' AND CurrentStatus = 'Found');

    DECLARE @FoundItem6 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Backpack' AND CurrentStatus = 'Found');

    DECLARE @FoundItem7 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Mobile Phone' AND CurrentStatus = 'Found');

    DECLARE @FoundItem8 INT =
        (SELECT ItemID FROM Items WHERE ItemName = 'Keys' AND CurrentStatus = 'Found');

    INSERT INTO FoundReports
    (ItemID, UserID, FoundLocationID, FoundDate, HandedToAdmin)
    VALUES
    (@FoundItem1, @U3, @Library, '2026-11-20', 1),
    (@FoundItem2, @U4, @Cafeteria, '2026-11-21', 1),
    (@FoundItem3, @U5, @LectureHall, '2026-11-22', 1),
    (@FoundItem4, @U6, @Lab, '2026-11-23', 0),
    (@FoundItem5, @U7, @Sports, '2026-11-24', 1),
    (@FoundItem6, @U8, @Library, '2026-11-25', 0),
    (@FoundItem7, @U1, @Cafeteria, '2026-11-26', 0),
    (@FoundItem8, @U2, @Affairs, '2026-11-27', 0);


    --------------------------------------------------
    -- 9. Claims
    --------------------------------------------------

    DECLARE @F1 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem1);
    DECLARE @F2 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem2);
    DECLARE @F3 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem3);
    DECLARE @F4 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem4);
    DECLARE @F5 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem5);
    DECLARE @F6 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem6);
    DECLARE @F7 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem7);
    DECLARE @F8 INT = (SELECT FoundReportID FROM FoundReports WHERE ItemID = @FoundItem8);

    DECLARE @AdminID INT =
        (SELECT TOP 1 UserID FROM Users
         WHERE RoleID = (SELECT RoleID FROM Roles WHERE RoleName = 'Admin')
         ORDER BY UserID);

    INSERT INTO Claims
    (FoundReportID, ClaimantUserID, ReviewedBy, ClaimStatus, ReviewNotes)
    VALUES
    (@F1, @U1, @AdminID, 'Approved', 'Item details verified and returned to owner'),
    (@F2, @U2, @AdminID, 'Approved', 'Wallet ownership verified and returned'),
    (@F3, @U3, @AdminID, 'Approved', 'Student ID verified and returned'),
    (@F5, @U5, @AdminID, 'Approved', 'Watch ownership verified and returned'),
    (@F4, @U4, NULL, 'Pending', 'Waiting for ownership verification'),
    (@F6, @U6, NULL, 'Pending', 'Waiting for admin review'),
    (@F7, @U7, @AdminID, 'Rejected', 'Insufficient ownership evidence'),
    (@F8, @U8, @AdminID, 'Rejected', 'Claim details do not match the item');


    --------------------------------------------------
    -- 10. Update Returned Items
    --------------------------------------------------

    UPDATE Items
    SET CurrentStatus = 'Returned'
    WHERE ItemID IN (@FoundItem1, @FoundItem2, @FoundItem3, @FoundItem5);


    --------------------------------------------------
    -- 11. Item Status History
    --------------------------------------------------

    INSERT INTO ItemStatusHistory
    (ItemID, ChangedBy, Notes, OldStatus, NewStatus)
    VALUES
    (@FoundItem1, @AdminID, 'Approved claim and returned to owner', 'Found', 'Returned'),
    (@FoundItem2, @AdminID, 'Approved claim and returned to owner', 'Found', 'Returned'),
    (@FoundItem3, @AdminID, 'Approved claim and returned to owner', 'Found', 'Returned'),
    (@FoundItem5, @AdminID, 'Approved claim and returned to owner', 'Found', 'Returned');


    --------------------------------------------------
    -- 12. Notifications
    --------------------------------------------------

    INSERT INTO Notifications
    (UserID, ItemID, Title, Message, IsRead)
    VALUES
    (@U1, @FoundItem1, 'Claim Approved', 'Your laptop claim has been approved. Your item has been returned.', 0),
    (@U2, @FoundItem2, 'Claim Approved', 'Your wallet claim has been approved. Your item has been returned.', 0),
    (@U3, @FoundItem3, 'Claim Approved', 'Your student ID claim has been approved. Your item has been returned.', 0),
    (@U5, @FoundItem5, 'Claim Approved', 'Your watch claim has been approved. Your item has been returned.', 0),
    (@U4, @FoundItem4, 'Claim Pending', 'Your headphones claim is waiting for review.', 0),
    (@U6, @FoundItem6, 'Claim Pending', 'Your backpack claim is waiting for review.', 0),
    (@U7, @FoundItem7, 'Claim Rejected', 'Your mobile phone claim was rejected.', 0),
    (@U8, @FoundItem8, 'Claim Rejected', 'Your keys claim was rejected.', 0);

    COMMIT TRANSACTION;

    PRINT 'Demo data inserted successfully.';

END TRY
BEGIN CATCH

    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;

    THROW;

END CATCH;
GO