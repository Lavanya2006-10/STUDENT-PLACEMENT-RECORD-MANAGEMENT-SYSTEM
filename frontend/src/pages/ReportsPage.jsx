import React, { useCallback, useEffect, useState } from 'react';
import { Bar } from 'react-chartjs-2';
import { FaDownload, FaFileExcel, FaFilePdf, FaSearch, FaUpload } from 'react-icons/fa';
import api, { downloadAuthorizedFile, extractErrorMessage } from '../services/api';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { PaginationBar } from '../components/PaginationBar';
import { StatusBadge } from '../components/StatusBadge';

export function ReportsPage() {
  const [summary, setSummary] = useState(null);
  const [resultsPage, setResultsPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 10 });
  const [departments, setDepartments] = useState([]);
  const [academicYears, setAcademicYears] = useState([]);

  const [deptFilter, setDeptFilter] = useState('');
  const [yearFilter, setYearFilter] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const loadAnalytics = useCallback(async () => {
    const [sumRes, deptRes, yrRes] = await Promise.all([
      api.get('/analytics/dashboard'),
      api.get('/departments'),
      api.get('/drives/academic-years'),
    ]);
    setSummary(sumRes.data);
    setDepartments(deptRes.data);
    setAcademicYears(yrRes.data);
  }, []);

  const loadResults = useCallback(async () => {
    try {
      const params = { page, size: 10 };
      if (deptFilter) params.departmentId = deptFilter;
      if (yearFilter) params.academicYear = yearFilter;
      if (search.trim()) params.search = search.trim();
      const res = await api.get('/results', { params });
      setResultsPage(res.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to fetch placement results'));
    }
  }, [page, deptFilter, yearFilter, search]);

  useEffect(() => {
    setLoading(true);
    Promise.all([loadAnalytics(), loadResults()])
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load reports')))
      .finally(() => setLoading(false));
  }, [loadAnalytics, loadResults]);

  const handleOfferUpload = async (resultId, file) => {
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    try {
      await api.post(`/results/${resultId}/offer-letter`, fd);
      setNotice('Offer letter uploaded.');
      await loadResults();
    } catch (err) {
      setError(extractErrorMessage(err, 'Offer letter upload failed'));
    }
  };

  if (loading) return <LoadingSpinner />;
  if (!summary) return <div className="alert alert-danger">{error || 'Unable to load reports'}</div>;

  const deptComparisonChart = {
    labels: summary.departmentStats.map((d) => d.departmentCode),
    datasets: [
      {
        label: 'Placement Rate (%)',
        data: summary.departmentStats.map((d) => d.placementPercentage),
        backgroundColor: 'rgba(37, 99, 235, 0.85)',
        borderRadius: 6,
      },
      {
        label: 'Highest Package (LPA)',
        data: summary.departmentStats.map((d) => Number(d.highestPackageLpa)),
        backgroundColor: 'rgba(124, 58, 237, 0.8)',
        borderRadius: 6,
      },
    ],
  };

  return (
    <div className="d-flex flex-column gap-4">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h4 className="fw-bold mb-0">Placement Reports, Analytics &amp; Offer Register</h4>
          <small className="text-muted">Department comparison, academic year reports &amp; downloadable Excel/PDF reports</small>
        </div>
        <div className="d-flex flex-wrap gap-2">
          <button
            className="btn btn-outline-success btn-sm d-flex align-items-center gap-1"
            onClick={() => downloadAuthorizedFile('/api/analytics/export/excel', 'placement_analytics_report.xlsx')}
          >
            <FaFileExcel /> Export Analytics Excel
          </button>
          <button
            className="btn btn-outline-danger btn-sm d-flex align-items-center gap-1"
            onClick={() => downloadAuthorizedFile('/api/analytics/export/pdf', 'placement_analytics_report.pdf')}
          >
            <FaFilePdf /> Export Analytics PDF
          </button>
        </div>
      </div>

      {notice && (
        <div className="alert alert-success alert-dismissible py-2 mb-0">
          {notice}
          <button type="button" className="btn-close" onClick={() => setNotice('')} />
        </div>
      )}
      {error && <div className="alert alert-danger py-2 mb-0">{error}</div>}

      <div className="row g-4">
        <div className="col-lg-6">
          <div className="portal-card p-3 p-md-4 h-100">
            <h6 className="fw-bold mb-3">Department-wise Performance Comparison</h6>
            <div style={{ height: 270 }}>
              <Bar data={deptComparisonChart} options={{ responsive: true, maintainAspectRatio: false }} />
            </div>
          </div>
        </div>
        <div className="col-lg-6">
          <div className="portal-card p-3 p-md-4 h-100">
            <h6 className="fw-bold mb-3">Academic Year-wise Placement Report</h6>
            <div className="table-responsive">
              <table className="table table-modern mb-0">
                <thead>
                  <tr>
                    <th>Academic Year</th>
                    <th>Drives</th>
                    <th>Applications</th>
                    <th>Offers</th>
                    <th>Avg LPA</th>
                    <th>Max LPA</th>
                  </tr>
                </thead>
                <tbody>
                  {summary.yearlyStats.map((y) => (
                    <tr key={y.academicYear}>
                      <td className="fw-semibold text-primary">{y.academicYear}</td>
                      <td>{y.drivesCount}</td>
                      <td>{y.applicationsCount}</td>
                      <td className="fw-bold text-success">{y.offersCount}</td>
                      <td>{y.averagePackageLpa}</td>
                      <td className="fw-semibold">{y.highestPackageLpa}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      {/* Placement Results & Offer Letters */}
      <div className="portal-card p-3 p-md-4">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
          <h5 className="fw-bold mb-0">Selected Students &amp; Offer Letters</h5>
          <div className="d-flex flex-wrap gap-2">
            <div className="input-group input-group-sm" style={{ width: 220 }}>
              <span className="input-group-text bg-light">
                <FaSearch />
              </span>
              <input
                className="form-control"
                placeholder="Search student or company"
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
              />
            </div>
            <select
              className="form-select form-select-sm"
              style={{ width: 150 }}
              value={deptFilter}
              onChange={(e) => {
                setDeptFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Depts</option>
              {departments.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.code}
                </option>
              ))}
            </select>
            <select
              className="form-select form-select-sm"
              style={{ width: 150 }}
              value={yearFilter}
              onChange={(e) => {
                setYearFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Years</option>
              {academicYears.map((y) => (
                <option key={y} value={y}>
                  {y}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="table-responsive">
          <table className="table table-modern table-hover mb-0">
            <thead>
              <tr>
                <th>Student</th>
                <th>Dept</th>
                <th>Company &amp; Role</th>
                <th>Year</th>
                <th>Package</th>
                <th>Offer Status</th>
                <th className="text-end">Offer Letter</th>
              </tr>
            </thead>
            <tbody>
              {resultsPage.content.map((r) => (
                <tr key={r.id}>
                  <td>
                    <div className="fw-semibold">{r.studentName}</div>
                    <small className="text-muted">{r.registerNumber}</small>
                  </td>
                  <td>{r.departmentCode}</td>
                  <td>
                    <div className="fw-semibold text-primary">{r.companyName}</div>
                    <small className="text-muted">{r.jobRole}</small>
                  </td>
                  <td>{r.academicYear}</td>
                  <td className="fw-bold">{r.packageLpa} LPA</td>
                  <td>
                    <StatusBadge value={r.offerStatus} />
                  </td>
                  <td className="text-end">
                    <div className="btn-group btn-group-sm">
                      <button
                        className="btn btn-outline-success"
                        onClick={() => downloadAuthorizedFile(`/api/files/offers/${r.id}`, `Offer_${r.registerNumber}.pdf`)}
                      >
                        <FaDownload /> PDF
                      </button>
                      <label className="btn btn-outline-secondary mb-0" title="Replace Offer PDF">
                        <FaUpload />
                        <input
                          type="file"
                          hidden
                          accept=".pdf"
                          onChange={(e) => handleOfferUpload(r.id, e.target.files?.[0])}
                        />
                      </label>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <PaginationBar
          page={resultsPage.page}
          totalPages={resultsPage.totalPages}
          totalElements={resultsPage.totalElements}
          size={resultsPage.size}
          onPageChange={setPage}
        />
      </div>
    </div>
  );
}
