package com.placement.service;

import com.placement.dto.AnalyticsDtos;
import com.placement.dto.CompanyDtos;
import com.placement.entity.Company;
import com.placement.entity.Student;
import com.placement.entity.User;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.CompanyRepository;
import com.placement.repository.StudentRepository;
import com.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final EligibilityService eligibilityService;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public AnalyticsDtos.PageResponse<CompanyDtos.CompanyResponse> searchCompanies(
            boolean activeOnly, String search, Long currentStudentUserId, Pageable pageable) {
        Student student = currentStudentUserId != null
                ? studentRepository.findByUserId(currentStudentUserId).orElse(null)
                : null;
        Page<CompanyDtos.CompanyResponse> page = companyRepository
                .searchCompanies(activeOnly, search, pageable)
                .map(c -> toResponse(c, student));
        return AnalyticsDtos.PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public List<CompanyDtos.CompanyResponse> getAllActiveCompanies() {
        return companyRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(c -> toResponse(c, null))
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyDtos.CompanyResponse getCompanyById(Long id, Long currentStudentUserId) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        Student student = currentStudentUserId != null
                ? studentRepository.findByUserId(currentStudentUserId).orElse(null)
                : null;
        return toResponse(company, student);
    }

    @Transactional
    public CompanyDtos.CompanyResponse createCompany(CompanyDtos.CompanyRequest req, Long creatorUserId) {
        String name = req.getName().trim();
        String role = req.getJobRole().trim();
        if (companyRepository.existsByNameIgnoreCaseAndJobRoleIgnoreCase(name, role)) {
            throw new DuplicateResourceException("Company '" + name + "' with role '" + role + "' already exists.");
        }

        User creator = creatorUserId != null ? userRepository.findById(creatorUserId).orElse(null) : null;

        Company company = Company.builder()
                .name(name)
                .industry(req.getIndustry())
                .website(req.getWebsite())
                .description(req.getDescription())
                .hrName(req.getHrName().trim())
                .hrEmail(req.getHrEmail().trim())
                .hrPhone(req.getHrPhone().trim())
                .jobRole(role)
                .jobDescription(req.getJobDescription())
                .salaryPackageLpa(req.getSalaryPackageLpa())
                .jobLocation(req.getJobLocation().trim())
                .requiredSkills(req.getRequiredSkills())
                .minCgpa(req.getMinCgpa())
                .maxBacklogs(req.getMaxBacklogs())
                .applicationDeadline(req.getApplicationDeadline())
                .active(req.getActive() != null ? req.getActive() : true)
                .createdBy(creator)
                .build();
        company = companyRepository.save(company);

        auditLogService.log("CREATE_COMPANY", "COMPANY", company.getId(),
                "Added company " + company.getName() + " (" + company.getJobRole() + ", " + company.getSalaryPackageLpa() + " LPA)");
        return toResponse(company, null);
    }

    @Transactional
    public CompanyDtos.CompanyResponse updateCompany(Long id, CompanyDtos.CompanyRequest req) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));

        String name = req.getName().trim();
        String role = req.getJobRole().trim();
        boolean changedKey = !company.getName().equalsIgnoreCase(name) || !company.getJobRole().equalsIgnoreCase(role);
        if (changedKey && companyRepository.existsByNameIgnoreCaseAndJobRoleIgnoreCase(name, role)) {
            throw new DuplicateResourceException("Company '" + name + "' with role '" + role + "' already exists.");
        }

        company.setName(name);
        company.setIndustry(req.getIndustry());
        company.setWebsite(req.getWebsite());
        company.setDescription(req.getDescription());
        company.setHrName(req.getHrName().trim());
        company.setHrEmail(req.getHrEmail().trim());
        company.setHrPhone(req.getHrPhone().trim());
        company.setJobRole(role);
        company.setJobDescription(req.getJobDescription());
        company.setSalaryPackageLpa(req.getSalaryPackageLpa());
        company.setJobLocation(req.getJobLocation().trim());
        company.setRequiredSkills(req.getRequiredSkills());
        company.setMinCgpa(req.getMinCgpa());
        company.setMaxBacklogs(req.getMaxBacklogs());
        company.setApplicationDeadline(req.getApplicationDeadline());
        if (req.getActive() != null) {
            company.setActive(req.getActive());
        }

        company = companyRepository.save(company);
        auditLogService.log("UPDATE_COMPANY", "COMPANY", company.getId(),
                "Updated company " + company.getName() + " (" + company.getJobRole() + ")");
        return toResponse(company, null);
    }

    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        String name = company.getName() + " - " + company.getJobRole();
        companyRepository.delete(company);
        auditLogService.log("DELETE_COMPANY", "COMPANY", id, "Deleted company: " + name);
    }

    public CompanyDtos.CompanyResponse toResponse(Company c, Student student) {
        Boolean eligible = null;
        List<String> reasons = null;
        if (student != null) {
            EligibilityService.EligibilityResult res = eligibilityService.evaluate(student, c);
            eligible = res.eligible();
            reasons = res.reasons();
        }
        return CompanyDtos.CompanyResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .industry(c.getIndustry())
                .website(c.getWebsite())
                .description(c.getDescription())
                .hrName(c.getHrName())
                .hrEmail(c.getHrEmail())
                .hrPhone(c.getHrPhone())
                .jobRole(c.getJobRole())
                .jobDescription(c.getJobDescription())
                .salaryPackageLpa(c.getSalaryPackageLpa())
                .jobLocation(c.getJobLocation())
                .requiredSkills(c.getRequiredSkills())
                .minCgpa(c.getMinCgpa())
                .maxBacklogs(c.getMaxBacklogs())
                .applicationDeadline(c.getApplicationDeadline())
                .active(c.getActive())
                .createdAt(c.getCreatedAt())
                .eligible(eligible)
                .eligibilityReasons(reasons)
                .build();
    }
}
