package com.placement.service;

import com.placement.dto.AnalyticsDtos;
import com.placement.entity.*;
import com.placement.entity.enums.ApplicationStatus;
import com.placement.entity.enums.DriveStatus;
import com.placement.entity.enums.PlacementStatus;
import com.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardAnalyticsService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final PlacementResultRepository resultRepository;

    @Transactional(readOnly = true)
    public AnalyticsDtos.DashboardSummary getSummary() {
        List<Student> students = studentRepository.findAll();
        List<Department> departments = departmentRepository.findAll();
        List<PlacementDrive> drives = driveRepository.findAll();
        List<Application> applications = applicationRepository.findAll();
        List<PlacementResult> results = resultRepository.findAll();

        long totalStudents = students.size();
        // Eligible baseline: CGPA >= 6.0 and backlogs <= 2
        long eligibleStudents = students.stream()
                .filter(s -> s.getCgpa().compareTo(new BigDecimal("6.00")) >= 0 && s.getBacklogCount() <= 2)
                .count();
        long placedStudents = students.stream()
                .filter(s -> s.getPlacementStatus() == PlacementStatus.PLACED)
                .count();
        long unplacedStudents = Math.max(0, totalStudents - placedStudents);
        long totalCompanies = companyRepository.count();
        long activeDrives = drives.stream()
                .filter(d -> d.getStatus() == DriveStatus.UPCOMING || d.getStatus() == DriveStatus.ONGOING)
                .count();
        long totalOffers = results.size();
        double placementPct = totalStudents > 0
                ? BigDecimal.valueOf((placedStudents * 100.0) / totalStudents).setScale(1, RoundingMode.HALF_UP).doubleValue()
                : 0.0;

        BigDecimal avgPackage = calculateAveragePackage(results);
        BigDecimal maxPackage = calculateMaxPackage(results);

        // Department-wise stats
        List<AnalyticsDtos.DepartmentStat> deptStats = departments.stream()
                .map(dept -> {
                    List<Student> deptStudents = students.stream()
                            .filter(s -> s.getDepartment().getId().equals(dept.getId()))
                            .toList();
                    long dTotal = deptStudents.size();
                    long dEligible = deptStudents.stream()
                            .filter(s -> s.getCgpa().compareTo(new BigDecimal("6.00")) >= 0 && s.getBacklogCount() <= 2)
                            .count();
                    long dPlaced = deptStudents.stream()
                            .filter(s -> s.getPlacementStatus() == PlacementStatus.PLACED)
                            .count();
                    long dUnplaced = Math.max(0, dTotal - dPlaced);
                    double dPct = dTotal > 0
                            ? BigDecimal.valueOf((dPlaced * 100.0) / dTotal).setScale(1, RoundingMode.HALF_UP).doubleValue()
                            : 0.0;
                    List<PlacementResult> deptResults = results.stream()
                            .filter(r -> r.getStudent().getDepartment().getId().equals(dept.getId()))
                            .toList();

                    return AnalyticsDtos.DepartmentStat.builder()
                            .departmentId(dept.getId())
                            .departmentCode(dept.getCode())
                            .departmentName(dept.getName())
                            .totalStudents(dTotal)
                            .eligibleStudents(dEligible)
                            .placedStudents(dPlaced)
                            .unplacedStudents(dUnplaced)
                            .placementPercentage(dPct)
                            .totalOffers(deptResults.size())
                            .averagePackageLpa(calculateAveragePackage(deptResults))
                            .highestPackageLpa(calculateMaxPackage(deptResults))
                            .build();
                })
                .sorted(Comparator.comparing(AnalyticsDtos.DepartmentStat::getDepartmentCode))
                .toList();

        // Academic year-wise stats
        Set<String> years = new TreeSet<>();
        drives.forEach(d -> years.add(d.getAcademicYear()));
        List<AnalyticsDtos.YearlyStat> yearlyStats = years.stream()
                .map(year -> {
                    List<PlacementDrive> yearDrives = drives.stream()
                            .filter(d -> year.equals(d.getAcademicYear()))
                            .toList();
                    Set<Long> yearDriveIds = new HashSet<>();
                    yearDrives.forEach(d -> yearDriveIds.add(d.getId()));

                    long yearApps = applications.stream()
                            .filter(a -> yearDriveIds.contains(a.getDrive().getId()))
                            .count();
                    List<PlacementResult> yearResults = results.stream()
                            .filter(r -> yearDriveIds.contains(r.getDrive().getId()))
                            .toList();
                    long uniquePlaced = yearResults.stream()
                            .map(r -> r.getStudent().getId())
                            .distinct()
                            .count();

                    return AnalyticsDtos.YearlyStat.builder()
                            .academicYear(year)
                            .drivesCount(yearDrives.size())
                            .applicationsCount(yearApps)
                            .offersCount(yearResults.size())
                            .placedStudentsCount(uniquePlaced)
                            .averagePackageLpa(calculateAveragePackage(yearResults))
                            .highestPackageLpa(calculateMaxPackage(yearResults))
                            .build();
                })
                .toList();

        // Application pipeline counts
        Map<String, Long> pipeline = new LinkedHashMap<>();
        for (ApplicationStatus st : ApplicationStatus.values()) {
            long count = applications.stream().filter(a -> a.getStatus() == st).count();
            pipeline.put(st.name(), count);
        }

        // Recent placement activities
        List<AnalyticsDtos.ActivityItem> recent = new ArrayList<>();
        resultRepository.findTop10ByOrderByCreatedAtDesc().forEach(r -> recent.add(
                AnalyticsDtos.ActivityItem.builder()
                        .title(r.getStudent().getName() + " selected at " + r.getCompany().getName())
                        .subtitle(r.getJobRole() + " • " + r.getPackageLpa() + " LPA (" + r.getStudent().getDepartment().getCode() + ")")
                        .status("SELECTED")
                        .timestamp(r.getCreatedAt())
                        .build()
        ));
        applicationRepository.findTop10ByOrderByUpdatedAtDesc().stream()
                .filter(a -> a.getStatus() != ApplicationStatus.SELECTED)
                .limit(6)
                .forEach(a -> recent.add(
                        AnalyticsDtos.ActivityItem.builder()
                                .title(a.getStudent().getName() + " - " + a.getCompany().getName())
                                .subtitle(a.getDrive().getDriveName() + " • " + a.getStatus().name().replace('_', ' '))
                                .status(a.getStatus().name())
                                .timestamp(a.getUpdatedAt())
                                .build()
                ));
        recent.sort(Comparator.comparing(AnalyticsDtos.ActivityItem::getTimestamp).reversed());
        List<AnalyticsDtos.ActivityItem> topActivities = recent.stream().limit(10).toList();

        return AnalyticsDtos.DashboardSummary.builder()
                .totalStudents(totalStudents)
                .eligibleStudents(eligibleStudents)
                .placedStudents(placedStudents)
                .unplacedStudents(unplacedStudents)
                .totalCompanies(totalCompanies)
                .activeDrives(activeDrives)
                .totalOffers(totalOffers)
                .placementPercentage(placementPct)
                .averagePackageLpa(avgPackage)
                .highestPackageLpa(maxPackage)
                .departmentStats(deptStats)
                .yearlyStats(yearlyStats)
                .applicationPipeline(pipeline)
                .recentActivities(topActivities)
                .build();
    }

    private BigDecimal calculateAveragePackage(List<PlacementResult> results) {
        if (results.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = results.stream()
                .map(PlacementResult::getPackageLpa)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(results.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateMaxPackage(List<PlacementResult> results) {
        return results.stream()
                .map(PlacementResult::getPackageLpa)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }
}
