CREATE DATABASE Power_Up_Tracker1;
GO
USE Power_Up_Tracker1;
GO
-- Users (Technicians and Admins)
CREATE TABLE Users (
    UserID INT IDENTITY PRIMARY KEY,
    UserName VARCHAR(100) NOT NULL,
    Password VARCHAR(100) NOT NULL,
    Role VARCHAR(20) CHECK (Role IN ('Technician', 'Admin')) NOT NULL
);
-- Areas
CREATE TABLE Areas (
    AreaID INT IDENTITY PRIMARY KEY,
    AreaName VARCHAR(100) UNIQUE NOT NULL,
    PowerStatus VARCHAR(50) DEFAULT 'On',
    ExpectedRestorationTime DATETIME NULL
);
-- Public outage reports
CREATE TABLE OutageReports (
    ReportID INT IDENTITY PRIMARY KEY,
    AreaName VARCHAR(100),
    ReportedAt DATETIME DEFAULT GETDATE()
);
-- Complaints from public users
CREATE TABLE Complaints (
    ComplaintID INT IDENTITY PRIMARY KEY,
    UserName VARCHAR(100),
    AreaName VARCHAR(100),
    Message TEXT,
    ComplaintDate DATETIME DEFAULT GETDATE()
);
-- Insert sample technician and admin
INSERT INTO Users (UserName, Password, Role) VALUES
('tech1', 'technician', 'Technician'),
('admin1', 'admin', 'Admin');

-- Insert sample areas
INSERT INTO Areas (AreaName, PowerStatus, ExpectedRestorationTime) VALUES
('Gulshan', 'Off', '2025-06-05 17:30'),
('Nazimabad', 'On', NULL),
('Malir', 'Off', '2025-06-05 18:00'),
('Clifton', 'On', NULL),
('Korangi', 'Off', '2025-06-05 19:15'),
('PECHS', 'On', NULL),
('North Nazimabad', 'Off', '2025-06-05 20:00'),
('Landhi', 'On', NULL),
('Federal B Area', 'Off', '2025-06-05 16:45'),
('Lyari', 'On', NULL);

-- Validate public login: password must be an existing area name
CREATE OR ALTER PROCEDURE ValidatePublicLogin
    @UserName VARCHAR(100),
    @Password VARCHAR(100)
AS
BEGIN
    IF EXISTS (SELECT 1 FROM Areas WHERE AreaName = @Password)
        SELECT 1 AS Valid;
    ELSE
        SELECT 0 AS Valid;
END;

-- Get current power status and expected restoration time for area
CREATE OR ALTER PROCEDURE GetPowerStatus
    @AreaName VARCHAR(100)
AS
BEGIN
    SELECT PowerStatus, ExpectedRestorationTime
    FROM Areas
    WHERE AreaName = @AreaName;
END;

-- Report a power outage: insert report and set power status to 'Off'
CREATE OR ALTER PROCEDURE ReportOutage
    @AreaName VARCHAR(100)
AS
BEGIN
    INSERT INTO OutageReports (AreaName)
    VALUES (@AreaName);

    UPDATE Areas
    SET PowerStatus = 'Off'
    WHERE AreaName = @AreaName;
END;

-- Submit complaint
CREATE OR ALTER PROCEDURE SubmitComplaint
    @UserName VARCHAR(100),
    @AreaName VARCHAR(100),
    @Message TEXT
AS
BEGIN
    INSERT INTO Complaints (UserName, AreaName, Message)
    VALUES (@UserName, @AreaName, @Message);
END;

-- Validate technician or admin login
CREATE OR ALTER PROCEDURE ValidateUser
    @UserName VARCHAR(100),
    @Password VARCHAR(100),
    @Role VARCHAR(20)
AS
BEGIN
    SELECT * FROM Users
    WHERE UserName = @UserName AND Password = @Password AND Role = @Role;
END;

-- Restore power (set power status to 'On' and clear restoration time)
CREATE OR ALTER PROCEDURE RestorePower
    @AreaName VARCHAR(100)
AS
BEGIN
    UPDATE Areas
    SET PowerStatus = 'On', ExpectedRestorationTime = NULL
    WHERE AreaName = @AreaName;
END;

-- Update expected restoration time
CREATE OR ALTER PROCEDURE UpdateOutageTime
    @AreaName VARCHAR(100),
    @NewTime DATETIME
AS
BEGIN
    UPDATE Areas
    SET ExpectedRestorationTime = @NewTime
    WHERE AreaName = @AreaName;
END;

-- View all outage reports
CREATE OR ALTER PROCEDURE ViewOutages
AS
BEGIN
    SELECT * FROM OutageReports ORDER BY ReportedAt DESC;
END;

-- View all complaints
CREATE OR ALTER PROCEDURE ViewComplaints
AS
BEGIN
    SELECT * FROM Complaints ORDER BY ComplaintDate DESC;
END;

-- View all areas
CREATE OR ALTER PROCEDURE ViewAllAreas
AS
BEGIN
    SELECT * FROM Areas;
END;

-- Delete a specific outage report by ReportID
CREATE OR ALTER PROCEDURE DeleteOutageReport
    @ReportID INT
AS
BEGIN
    DELETE FROM OutageReports
    WHERE ReportID = @ReportID;
END;

-- Add a new area
CREATE OR ALTER PROCEDURE AddNewArea
    @AreaName VARCHAR(100)
AS
BEGIN
    IF NOT EXISTS (SELECT 1 FROM Areas WHERE AreaName = @AreaName)
        INSERT INTO Areas (AreaName) VALUES (@AreaName);
END;

-- Generate outage summary report (count outages per area)
CREATE OR ALTER PROCEDURE GenerateReport
AS
BEGIN
    SELECT AreaName, COUNT(*) AS TotalOutages
    FROM OutageReports
    GROUP BY AreaName;
END;


CREATE OR ALTER PROCEDURE GetAreaInfo
    @AreaName VARCHAR(100)
AS
BEGIN
    SELECT * FROM Areas WHERE AreaName = @AreaName;
END;

-- Fix SubmitComplaint procedure to handle public user complaints properly



CREATE OR ALTER PROCEDURE SubmitComplaint
    @UserName VARCHAR(100),
    @AreaName VARCHAR(100),
    @Message TEXT
AS
BEGIN
    -- Insert a new complaint into the Complaints table
    INSERT INTO Complaints (UserName, AreaName, Message)
    VALUES (@UserName, @AreaName, @Message);
END;


-- Add indexes for better performance
CREATE INDEX IX_Areas_AreaName ON Areas(AreaName);
CREATE INDEX IX_Users_UserName ON Users(UserName);
CREATE INDEX IX_OutageReports_AreaName ON OutageReports(AreaName);

-- Add audit trail
CREATE TABLE AuditLog (
    LogID INT IDENTITY PRIMARY KEY,
    UserName VARCHAR(100),
    Action VARCHAR(100),
    Timestamp DATETIME DEFAULT GETDATE(),
    Details TEXT
);


 -- Add this stored procedure to your SQL file
CREATE OR ALTER PROCEDURE GetUserLoginHistory
AS
BEGIN
    SELECT 
        LogID,
        UserName,
        Action,
        Timestamp,
        Details
    FROM AuditLog
    WHERE Action IN ('Public User Login', 'Technician Login', 'Admin Login', 'Logout')
    ORDER BY Timestamp DESC;
END;

-- Also add a general audit log viewer
CREATE OR ALTER PROCEDURE GetAllAuditLogs
AS
BEGIN
    SELECT 
        LogID,
        UserName,
        Action,
        Timestamp,
        Details
    FROM AuditLog
    ORDER BY Timestamp DESC;
END;


--Instead of trigger for when it's going to remove the last admin left in the system
CREATE TRIGGER PreventDeletingLastAdmin
ON Users
INSTEAD OF DELETE
AS
BEGIN
    -- Count how many admins will remain after deletion
    DECLARE @AdminsLeft INT;

    SELECT @AdminsLeft = (
        SELECT COUNT(*) 
        FROM Users 
        WHERE Role = 'Admin' AND UserID NOT IN (SELECT UserID FROM DELETED)
    );

    IF @AdminsLeft < 1
    BEGIN
        RAISERROR('You cannot delete the last remaining Admin.', 16, 1);
        ROLLBACK;
    END
    ELSE
    BEGIN
        -- Allow delete if at least one admin remains
        DELETE FROM Users
        WHERE UserID IN (SELECT UserID FROM DELETED);
    END
END;


--Admin/Tech delete Query
DELETE FROM Users
WHERE UserName = 'admin1' AND Role = 'Admin';

--Add new Admin/Tech
INSERT INTO Users (UserName, Password, Role)
VALUES ('admin2', 'adminpass', 'Admin');