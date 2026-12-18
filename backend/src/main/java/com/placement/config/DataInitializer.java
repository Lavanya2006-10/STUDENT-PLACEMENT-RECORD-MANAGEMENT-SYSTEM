package com.placement.config;

import com.placement.entity.*;
import com.placement.entity.enums.*;
import com.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRoundRepository interviewRoundRepository;
    private final PlacementResultRepository placementResultRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }

        // 1. Departments
        Department cse = departmentRepository.save(Department.builder().code("CSE").name("Computer Science and Engineering").hodName("Dr. R. Subramanian").build());
        Department it = departmentRepository.save(Department.builder().code("IT").name("Information Technology").hodName("Dr. K. Meenakshi").build());
        Department ece = departmentRepository.save(Department.builder().code("ECE").name("Electronics and Communication Engineering").hodName("Dr. S. Venkatesh").build());
        Department eee = departmentRepository.save(Department.builder().code("EEE").name("Electrical and Electronics Engineering").hodName("Dr. P. Anand").build());
        Department mech = departmentRepository.save(Department.builder().code("MECH").name("Mechanical Engineering").hodName("Dr. M. Karthikeyan").build());
        Department aids = departmentRepository.save(Department.builder().code("AIDS").name("Artificial Intelligence and Data Science").hodName("Dr. N. Divya").build());

        // 2. Staff Users
        User admin = userRepository.save(User.builder()
                .username("admin")
                .email("admin@college.edu")
                .passwordHash(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN)
                .fullName("Dr. Aravind Krishnan (Placement Dean)")
                .active(true)
                .build());

        User officer = userRepository.save(User.builder()
                .username("officer")
                .email("officer@college.edu")
                .passwordHash(passwordEncoder.encode("Officer@123"))
                .role(Role.PLACEMENT_OFFICER)
                .fullName("Priya Dharshini (Placement Officer)")
                .active(true)
                .build());

        // 3. Students
        List<Student> students = new ArrayList<>();
        students.add(createSeedStudent("24CSR001", "Aarav Sharma", "student1@college.edu", "9876543210", cse, 4, "8.95", "94.2", "92.5", 0, 2027, "Java, Spring Boot, React, MySQL, AWS", PlacementStatus.PLACED));
        students.add(createSeedStudent("24ITR002", "Lavanya S", "student2@college.edu", "9876543211", it, 4, "9.20", "95.8", "94.0", 0, 2027, "Java, Python, React, Spring Boot, Docker", PlacementStatus.PLACED));
        students.add(createSeedStudent("24CSR003", "Karthik Raja", "student3@college.edu", "9876543212", cse, 4, "8.35", "90.0", "88.4", 0, 2027, "JavaScript, Node.js, React, MongoDB", PlacementStatus.UNPLACED));
        students.add(createSeedStudent("24ADR004", "Divya Bharathi", "student4@college.edu", "9876543213", aids, 4, "9.10", "93.5", "91.8", 0, 2027, "Python, TensorFlow, SQL, PowerBI, React", PlacementStatus.PLACED));
        students.add(createSeedStudent("24ECR005", "Vikram Aditya", "student5@college.edu", "9876543214", ece, 4, "7.80", "88.0", "86.5", 0, 2027, "Embedded C, IoT, Java, MATLAB", PlacementStatus.PLACED));
        students.add(createSeedStudent("24ITR006", "Sneha Nair", "student6@college.edu", "9876543215", it, 4, "7.45", "85.2", "84.0", 1, 2027, "Java, HTML, CSS, Bootstrap, SQL", PlacementStatus.UNPLACED));
        students.add(createSeedStudent("24EER007", "Rohan Verma", "student7@college.edu", "9876543216", eee, 4, "6.40", "79.0", "77.5", 2, 2027, "PLC, AutoCAD, Python, C", PlacementStatus.UNPLACED));
        students.add(createSeedStudent("24MER008", "Sanjay Kumar", "student8@college.edu", "9876543217", mech, 4, "7.20", "84.0", "82.0", 0, 2027, "SolidWorks, ANSYS, Python, Six Sigma", PlacementStatus.UNPLACED));
        students.add(createSeedStudent("23CSR009", "Meera Krishnan", "student9@college.edu", "9876543218", cse, 4, "8.75", "92.0", "90.5", 0, 2026, "Java, Microservices, React, Kubernetes", PlacementStatus.PLACED));
        students.add(createSeedStudent("23ITR010", "Pranav Menon", "student10@college.edu", "9876543219", it, 4, "8.10", "89.0", "87.2", 0, 2026, "C++, Python, Django, PostgreSQL", PlacementStatus.PLACED));
        students.add(createSeedStudent("23ECR011", "Ananya Iyer", "student11@college.edu", "9876543220", ece, 4, "7.95", "87.5", "86.0", 0, 2026, "VLSI, Verilog, Python, C++", PlacementStatus.UNPLACED));
        students.add(createSeedStudent("24ADR012", "Harishankar P", "student12@college.edu", "9876543221", aids, 3, "8.55", "91.0", "89.5", 0, 2028, "Machine Learning, FastAPI, React, SQL", PlacementStatus.UNPLACED));

        // 4. Companies
        LocalDate future1 = LocalDate.now().plusDays(25);
        LocalDate future2 = LocalDate.now().plusDays(40);
        LocalDate future3 = LocalDate.now().plusDays(60);

        Company zoho = companyRepository.save(Company.builder()
                .name("Zoho Corporation").industry("Enterprise SaaS")
                .website("https://www.zoho.com").description("Leading global SaaS & product engineering company")
                .hrName("Suresh Babu").hrEmail("campus@zohocorp.com").hrPhone("044-67447070")
                .jobRole("Member Technical Staff").jobDescription("Full-stack product engineering on Java, JS & cloud services")
                .salaryPackageLpa(new BigDecimal("8.40")).jobLocation("Chennai")
                .requiredSkills("Java, Data Structures, JavaScript, SQL")
                .minCgpa(new BigDecimal("7.50")).maxBacklogs(0).applicationDeadline(future2)
                .active(true).createdBy(officer).build());

        Company amazon = companyRepository.save(Company.builder()
                .name("Amazon").industry("Cloud & E-Commerce")
                .website("https://www.amazon.jobs").description("Software Development Engineer Campus Hiring")
                .hrName("Neha Kapoor").hrEmail("university-recruiting@amazon.com").hrPhone("080-41970000")
                .jobRole("SDE-1").jobDescription("Build scalable distributed systems and customer-facing services")
                .salaryPackageLpa(new BigDecimal("24.00")).jobLocation("Bengaluru / Hyderabad")
                .requiredSkills("DSA, Java, Python, Distributed Systems, AWS")
                .minCgpa(new BigDecimal("8.50")).maxBacklogs(0).applicationDeadline(future1)
                .active(true).createdBy(admin).build());

        Company tcs = companyRepository.save(Company.builder()
                .name("Tata Consultancy Services").industry("IT Services")
                .website("https://www.tcs.com").description("TCS Digital & Ninja National Qualifier")
                .hrName("Ramesh Nair").hrEmail("careers.tcs@tcs.com").hrPhone("022-67789999")
                .jobRole("Systems Engineer - Digital").jobDescription("Enterprise application development and cloud modernization")
                .salaryPackageLpa(new BigDecimal("7.00")).jobLocation("Chennai / Pune / Bengaluru")
                .requiredSkills("Java, Python, SQL, Web Technologies")
                .minCgpa(new BigDecimal("6.50")).maxBacklogs(1).applicationDeadline(future3)
                .active(true).createdBy(officer).build());

        Company freshworks = companyRepository.save(Company.builder()
                .name("Freshworks").industry("SaaS CRM")
                .website("https://www.freshworks.com").description("Modern SaaS customer engagement software")
                .hrName("Kavya Ramesh").hrEmail("campus@freshworks.com").hrPhone("044-66678040")
                .jobRole("Software Engineer").jobDescription("React frontend and Java/Ruby backend platform development")
                .salaryPackageLpa(new BigDecimal("12.50")).jobLocation("Chennai")
                .requiredSkills("React, Java, REST APIs, MySQL")
                .minCgpa(new BigDecimal("8.00")).maxBacklogs(0).applicationDeadline(future2)
                .active(true).createdBy(officer).build());

        Company infosys = companyRepository.save(Company.builder()
                .name("Infosys").industry("IT Consulting")
                .website("https://www.infosys.com").description("Specialist Programmer & Systems Engineer Program")
                .hrName("Anil Kulkarni").hrEmail("talent@infosys.com").hrPhone("080-28520261")
                .jobRole("Specialist Programmer").jobDescription("Full stack engineering and enterprise digital solutions")
                .salaryPackageLpa(new BigDecimal("9.50")).jobLocation("Mysuru / Bengaluru")
                .requiredSkills("Java, Spring Boot, Angular/React, SQL")
                .minCgpa(new BigDecimal("7.00")).maxBacklogs(0).applicationDeadline(future2)
                .active(true).createdBy(officer).build());

        Company bosch = companyRepository.save(Company.builder()
                .name("Bosch Global Software").industry("Automotive & IoT")
                .website("https://www.bosch-softwaretechnologies.com").description("Embedded & Mobility Software Engineering")
                .hrName("Deepak Menon").hrEmail("hr@bosch.in").hrPhone("080-66575000")
                .jobRole("Associate Software Engineer").jobDescription("Embedded C, AUTOSAR, and connected mobility systems")
                .salaryPackageLpa(new BigDecimal("6.80")).jobLocation("Coimbatore / Bengaluru")
                .requiredSkills("C, C++, Embedded Systems, Python")
                .minCgpa(new BigDecimal("7.00")).maxBacklogs(1).applicationDeadline(future3)
                .active(true).createdBy(officer).build());

        Company accenture = companyRepository.save(Company.builder()
                .name("Accenture").industry("Consulting & Technology")
                .website("https://www.accenture.com").description("Advanced Associate Software Engineer Drive")
                .hrName("Shruti Das").hrEmail("campus.india@accenture.com").hrPhone("080-41060000")
                .jobRole("Associate Software Engineer").jobDescription("Application engineering and cloud analytics")
                .salaryPackageLpa(new BigDecimal("6.50")).jobLocation("Hyderabad / Chennai")
                .requiredSkills("Java, SQL, Cloud Basics, Problem Solving")
                .minCgpa(new BigDecimal("6.00")).maxBacklogs(2).applicationDeadline(future3)
                .active(true).createdBy(officer).build());

        Company cognizant = companyRepository.save(Company.builder()
                .name("Cognizant").industry("IT Services")
                .website("https://www.cognizant.com").description("GenC Next Campus Hiring")
                .hrName("Vikram Seth").hrEmail("genc@cognizant.com").hrPhone("044-42096000")
                .jobRole("Programmer Analyst - GenC Next").jobDescription("Full-stack engineering with Spring Boot and React")
                .salaryPackageLpa(new BigDecimal("6.75")).jobLocation("Chennai / Coimbatore")
                .requiredSkills("Java, Spring Boot, React, MySQL")
                .minCgpa(new BigDecimal("6.50")).maxBacklogs(1).applicationDeadline(future3)
                .active(true).createdBy(officer).build());

        // 5. Placement Drives
        PlacementDrive dAmazon = driveRepository.save(PlacementDrive.builder()
                .driveName("Amazon SDE-1 Campus Drive 2027").academicYear("2026-2027")
                .company(amazon).driveDate(LocalDate.now().plusDays(14))
                .venue("Main Auditorium & Coding Lab 1").mode(DriveMode.ON_CAMPUS)
                .eligibilityNotes("CGPA >= 8.50 with zero standing arrears").status(DriveStatus.UPCOMING).createdBy(admin).build());

        PlacementDrive dZoho = driveRepository.save(PlacementDrive.builder()
                .driveName("Zoho Product Engineering Drive 2027").academicYear("2026-2027")
                .company(zoho).driveDate(LocalDate.now().plusDays(8))
                .venue("Placement Seminar Hall A").mode(DriveMode.ON_CAMPUS)
                .eligibilityNotes("Strong coding & problem solving rounds").status(DriveStatus.ONGOING).createdBy(officer).build());

        PlacementDrive dFreshworks = driveRepository.save(PlacementDrive.builder()
                .driveName("Freshworks SaaS Hiring 2027").academicYear("2026-2027")
                .company(freshworks).driveDate(LocalDate.now().plusDays(20))
                .venue("Virtual Assessment + Campus Interview").mode(DriveMode.HYBRID)
                .eligibilityNotes("Full-stack Java/React skills preferred").status(DriveStatus.UPCOMING).createdBy(officer).build());

        PlacementDrive dTcs = driveRepository.save(PlacementDrive.builder()
                .driveName("TCS Digital Campus Recruitment 2027").academicYear("2026-2027")
                .company(tcs).driveDate(LocalDate.now().plusDays(30))
                .venue("Central Computing Center").mode(DriveMode.ON_CAMPUS)
                .eligibilityNotes("Max 1 backlog allowed").status(DriveStatus.UPCOMING).createdBy(officer).build());

        PlacementDrive dBosch = driveRepository.save(PlacementDrive.builder()
                .driveName("Bosch Mobility Tech Drive 2027").academicYear("2026-2027")
                .company(bosch).driveDate(LocalDate.now().minusDays(10))
                .venue("ECE Seminar Complex").mode(DriveMode.ON_CAMPUS)
                .eligibilityNotes("Core & Embedded Software roles").status(DriveStatus.COMPLETED).createdBy(officer).build());

        PlacementDrive dInfosysPrev = driveRepository.save(PlacementDrive.builder()
                .driveName("Infosys Specialist Drive 2026").academicYear("2025-2026")
                .company(infosys).driveDate(LocalDate.now().minusMonths(6))
                .venue("Placement Block B").mode(DriveMode.ON_CAMPUS)
                .status(DriveStatus.COMPLETED).createdBy(officer).build());

        PlacementDrive dAccenturePrev = driveRepository.save(PlacementDrive.builder()
                .driveName("Accenture Early Hiring 2025").academicYear("2024-2025")
                .company(accenture).driveDate(LocalDate.now().minusMonths(16))
                .venue("Online Assessment Portal").mode(DriveMode.ONLINE)
                .status(DriveStatus.COMPLETED).createdBy(officer).build());

        driveRepository.save(PlacementDrive.builder()
                .driveName("Cognizant GenC Next Drive 2027").academicYear("2026-2027")
                .company(cognizant).driveDate(LocalDate.now().plusDays(35))
                .venue("IT Park Auditorium").mode(DriveMode.ON_CAMPUS)
                .status(DriveStatus.UPCOMING).createdBy(officer).build());

        // 6. Applications, Interview Rounds & Placement Results across all 7 statuses
        Application a1 = createApp(students.get(1), dAmazon, amazon, ApplicationStatus.SELECTED, "Outstanding DSA and system design performance");
        createRound(a1, RoundType.APTITUDE, "Online Coding Assessment", LocalDateTime.now().minusDays(20), "HackerRank Portal", "96", "100", RoundResult.CLEARED, "Solved all problems optimally", officer);
        createRound(a1, RoundType.TECHNICAL, "Technical Bar Raiser", LocalDateTime.now().minusDays(15), "Interview Panel 1", "94", "100", RoundResult.CLEARED, "Strong Java & architecture depth", officer);
        createRound(a1, RoundType.HR, "Leadership Principles & HR", LocalDateTime.now().minusDays(12), "Zoom Room A", "95", "100", RoundResult.CLEARED, "Excellent ownership mindset", officer);
        createResult(a1, LocalDate.now().minusDays(10), OfferStatus.ACCEPTED);

        Application a2 = createApp(students.get(0), dFreshworks, freshworks, ApplicationStatus.SELECTED, "Selected for Software Engineer role");
        createRound(a2, RoundType.APTITUDE, "Screening Test", LocalDateTime.now().minusDays(18), "Placement Lab 2", "90", "100", RoundResult.CLEARED, "Top 5% score", officer);
        createRound(a2, RoundType.TECHNICAL, "Full-Stack Pairing Round", LocalDateTime.now().minusDays(14), "Seminar Hall B", "91", "100", RoundResult.CLEARED, "Clean React & Spring Boot API design", officer);
        createRound(a2, RoundType.HR, "Final Culture Fit", LocalDateTime.now().minusDays(11), "Board Room", "92", "100", RoundResult.CLEARED, "Strong communication", officer);
        createResult(a2, LocalDate.now().minusDays(9), OfferStatus.ISSUED);

        Application a3 = createApp(students.get(3), dZoho, zoho, ApplicationStatus.SELECTED, "Strong algorithmic problem solving");
        createRound(a3, RoundType.APTITUDE, "Zoho C/Java Aptitude", LocalDateTime.now().minusDays(8), "Lab 1", "88", "100", RoundResult.CLEARED, "Accurate logic", officer);
        createRound(a3, RoundType.TECHNICAL, "Advanced Programming Round", LocalDateTime.now().minusDays(6), "Hall A", "90", "100", RoundResult.CLEARED, "Clean modular code", officer);
        createRound(a3, RoundType.HR, "HR Discussion", LocalDateTime.now().minusDays(4), "Room 204", "89", "100", RoundResult.CLEARED, "Recommended for offer", officer);
        createResult(a3, LocalDate.now().minusDays(3), OfferStatus.ISSUED);

        Application a4 = createApp(students.get(4), dBosch, bosch, ApplicationStatus.SELECTED, "Strong embedded C knowledge");
        createResult(a4, LocalDate.now().minusDays(7), OfferStatus.ACCEPTED);

        Application a5 = createApp(students.get(8), dInfosysPrev, infosys, ApplicationStatus.SELECTED, "Batch 2026 Specialist Programmer");
        createResult(a5, LocalDate.now().minusMonths(5), OfferStatus.ACCEPTED);

        Application a6 = createApp(students.get(9), dAccenturePrev, accenture, ApplicationStatus.SELECTED, "Early hiring offer");
        createResult(a6, LocalDate.now().minusMonths(15), OfferStatus.ACCEPTED);

        // Pipeline statuses for active students
        Application a7 = createApp(students.get(2), dZoho, zoho, ApplicationStatus.TECHNICAL_CLEARED, "Cleared Round 2 coding; HR round scheduled");
        createRound(a7, RoundType.APTITUDE, "Zoho Aptitude & C", LocalDateTime.now().minusDays(5), "Lab 1", "84", "100", RoundResult.CLEARED, "Good speed", officer);
        createRound(a7, RoundType.TECHNICAL, "System Design & Coding", LocalDateTime.now().minusDays(2), "Hall A", "86", "100", RoundResult.CLEARED, "Solid JavaScript & SQL", officer);
        createRound(a7, RoundType.HR, "Final HR Interview", LocalDateTime.now().plusDays(2), "Placement Block Room 102", null, "100", RoundResult.PENDING, "Bring academic transcripts", officer);

        Application a8 = createApp(students.get(2), dFreshworks, freshworks, ApplicationStatus.APTITUDE_CLEARED, "Cleared online test; technical scheduled");
        createRound(a8, RoundType.APTITUDE, "Online Aptitude", LocalDateTime.now().minusDays(3), "Mettle Test", "82", "100", RoundResult.CLEARED, "Passed cutoff", officer);
        createRound(a8, RoundType.TECHNICAL, "Technical Interview 1", LocalDateTime.now().plusDays(4), "https://meet.google.com/placement-fw-01", null, "100", RoundResult.PENDING, "Prepare React hooks & REST APIs", officer);

        Application a9 = createApp(students.get(5), dTcs, tcs, ApplicationStatus.SHORTLISTED, "Shortlisted based on resume & eligibility");
        createApp(students.get(7), dTcs, tcs, ApplicationStatus.APPLIED, "Application submitted");
        Application a10 = createApp(students.get(0), dZoho, zoho, ApplicationStatus.HR_CLEARED, "Cleared HR, awaiting final offer approval");
        createRound(a10, RoundType.HR, "Executive HR", LocalDateTime.now().minusDays(1), "Room 101", "91", "100", RoundResult.CLEARED, "Very strong candidate", officer);

        Application a11 = createApp(students.get(5), dBosch, bosch, ApplicationStatus.REJECTED, "Did not clear technical cutoff");
        createRound(a11, RoundType.APTITUDE, "Bosch Online Test", LocalDateTime.now().minusDays(12), "Online", "54", "100", RoundResult.FAILED, "Below 60% cutoff", officer);

        // 7. Notifications
        notificationRepository.save(Notification.builder()
                .user(students.get(1).getUser())
                .title("Congratulations! Amazon Offer Issued")
                .message("You have been selected as SDE-1 at Amazon (24.00 LPA). Download your offer letter from Placement History.")
                .type(NotificationType.OFFER).isRead(false).emailSent(true).build());

        notificationRepository.save(Notification.builder()
                .user(students.get(2).getUser())
                .title("HR Interview Scheduled: Zoho Corporation")
                .message("Your HR interview is scheduled in 2 days at Placement Block Room 102.")
                .type(NotificationType.INTERVIEW).isRead(false).emailSent(true).build());

        notificationRepository.save(Notification.builder()
                .user(students.get(2).getUser())
                .title("New Eligible Drive: TCS Digital")
                .message("TCS Digital Campus Recruitment 2027 (7.00 LPA) is open for applications.")
                .type(NotificationType.DRIVE).isRead(false).emailSent(false).build());

        // 8. Initial Audit Logs
        auditLogRepository.save(AuditLog.builder()
                .actorUser(admin).actorUsername(admin.getUsername()).actorRole(Role.ADMIN.name())
                .action("SYSTEM_INITIALIZED").entityType("SYSTEM").entityId("1")
                .details("Initialized placement portal with sample departments, students, companies, drives, and results.")
                .ipAddress("127.0.0.1").build());
    }

    private Student createSeedStudent(String regNo, String name, String email, String phone, Department dept,
                                    int yearOfStudy, String cgpa, String tenth, String twelfth,
                                    int backlogs, int gradYear, String skills, PlacementStatus status) {
        User user = userRepository.save(User.builder()
                .username(regNo)
                .email(email)
                .passwordHash(passwordEncoder.encode("Student@123"))
                .role(Role.STUDENT)
                .fullName(name)
                .active(true)
                .build());
        return studentRepository.save(Student.builder()
                .user(user)
                .registerNumber(regNo)
                .name(name)
                .email(email)
                .phone(phone)
                .department(dept)
                .yearOfStudy(yearOfStudy)
                .cgpa(new BigDecimal(cgpa))
                .tenthPercentage(new BigDecimal(tenth))
                .twelfthPercentage(new BigDecimal(twelfth))
                .backlogCount(backlogs)
                .graduationYear(gradYear)
                .skills(skills)
                .placementStatus(status)
                .build());
    }

    private Application createApp(Student s, PlacementDrive d, Company c, ApplicationStatus status, String remarks) {
        return applicationRepository.save(Application.builder()
                .student(s).drive(d).company(c).status(status).remarks(remarks).build());
    }

    private void createRound(Application app, RoundType type, String name, LocalDateTime at,
                             String venue, String score, String maxScore, RoundResult result,
                             String feedback, User actor) {
        interviewRoundRepository.save(InterviewRound.builder()
                .application(app)
                .roundType(type)
                .roundName(name)
                .scheduledAt(at)
                .venueOrLink(venue)
                .score(score != null ? new BigDecimal(score) : null)
                .maxScore(new BigDecimal(maxScore))
                .result(result)
                .feedback(feedback)
                .updatedBy(actor)
                .build());
    }

    private void createResult(Application app, LocalDate selectedAt, OfferStatus offerStatus) {
        placementResultRepository.save(PlacementResult.builder()
                .application(app)
                .student(app.getStudent())
                .company(app.getCompany())
                .drive(app.getDrive())
                .packageLpa(app.getCompany().getSalaryPackageLpa())
                .jobRole(app.getCompany().getJobRole())
                .offerStatus(offerStatus)
                .selectedAt(selectedAt)
                .build());
    }
}
