-- ============================================================================
-- Seed Data Script for Student Placement Record Management System (MySQL)
-- Note: The Spring Boot DataInitializer also seeds this data automatically
-- on first startup when the database is empty.
-- Default demo password for seeded users: Admin@123 / Officer@123 / Student@123
-- ============================================================================

USE placement_db;

INSERT IGNORE INTO departments (code, name, hod_name) VALUES
('CSE', 'Computer Science and Engineering', 'Dr. R. Subramanian'),
('IT', 'Information Technology', 'Dr. K. Meenakshi'),
('ECE', 'Electronics and Communication Engineering', 'Dr. S. Venkatesh'),
('EEE', 'Electrical and Electronics Engineering', 'Dr. P. Anand'),
('MECH', 'Mechanical Engineering', 'Dr. M. Karthikeyan'),
('AIDS', 'Artificial Intelligence and Data Science', 'Dr. N. Divya');
