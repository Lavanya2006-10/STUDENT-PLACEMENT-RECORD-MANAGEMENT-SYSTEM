package com.placement.service;

import com.placement.entity.Company;
import com.placement.entity.Student;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class EligibilityService {

    public record EligibilityResult(boolean eligible, List<String> reasons) {}

    public EligibilityResult evaluate(Student student, Company company) {
        List<String> reasons = new ArrayList<>();
        if (student == null || company == null) {
            reasons.add("Missing student or company profile");
            return new EligibilityResult(false, reasons);
        }

        if (!Boolean.TRUE.equals(company.getActive())) {
            reasons.add("Company hiring is currently inactive");
        }
        if (company.getApplicationDeadline() != null && company.getApplicationDeadline().isBefore(LocalDate.now())) {
            reasons.add("Application deadline (" + company.getApplicationDeadline() + ") has passed");
        }
        if (student.getCgpa().compareTo(company.getMinCgpa()) < 0) {
            reasons.add("CGPA " + student.getCgpa() + " is below minimum required " + company.getMinCgpa());
        }
        if (student.getBacklogCount() > company.getMaxBacklogs()) {
            reasons.add("Active backlogs (" + student.getBacklogCount() + ") exceed maximum allowed (" + company.getMaxBacklogs() + ")");
        }

        if (reasons.isEmpty()) {
            reasons.add("Meets CGPA (" + company.getMinCgpa() + "+) and backlog (<= " + company.getMaxBacklogs() + ") criteria");
            return new EligibilityResult(true, reasons);
        }
        return new EligibilityResult(false, reasons);
    }
}
