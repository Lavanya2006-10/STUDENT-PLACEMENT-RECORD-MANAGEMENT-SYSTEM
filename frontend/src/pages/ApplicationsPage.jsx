import React, { useCallback, useEffect, useState } from 'react';
import { FaCalendarPlus, FaCheckDouble, FaDownload, FaSearch, FaUpload } from 'react-icons/fa';
import api, { downloadAuthorizedFile, extractErrorMessage } from '../services/api';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { PaginationBar } from '../components/PaginationBar';
import { StatusBadge } from '../components/StatusBadge';

const APP_STATUSES = [
  'APPLIED',
  'SHORTLISTED',
  'APTITUDE_CLEARED',
  'TECHNICAL_CLEARED',
  'HR_CLEARED',
  'SELECTED',
  'REJECTED',
];

export function ApplicationsPage() {
  const [appsPage, setAppsPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 10 });
  const [drives, setDrives] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const [driveId, setDriveId] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);

  // Status update modal
  const [statusModalApp, setStatusModalApp] = useState(null);
  const [nextStatus, setNextStatus] = useState('SHORTLISTED');
  const [remarks, setRemarks] = useState('');
  const [offeredPackageLpa, setOfferedPackageLpa] = useState('');
  const [savingStatus, setSavingStatus] = useState(false);

  // Interview round modal
  const [roundModalApp, setRoundModalApp] = useState(null);
  const [roundForm, setRoundForm] = useState({
    roundType: 'APTITUDE',
    roundName: 'Aptitude & Coding Assessment',
    scheduledAt: '',
    venueOrLink: '',
    score: '',
    maxScore: '100',
    result: 'PENDING',
    feedback: '',
  });
  const [savingRound, setSavingRound] = useState(false);

  const loadApplications = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 10 };
      if (driveId) params.driveId = driveId;
      if (statusFilter) params.status = statusFilter;
      if (search.trim()) params.search = search.trim();
      const res = await api.get('/applications', { params });
      setAppsPage(res.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load applications'));
    } finally {
      setLoading(false);
    }
  }, [page, driveId, statusFilter, search]);

  useEffect(() => {
    api.get('/drives?size=100').then((res) => setDrives(res.data.content || []));
  }, []);

  useEffect(() => {
    loadApplications();
  }, [loadApplications]);

  const openStatusModal = (app) => {
    setStatusModalApp(app);
    setNextStatus(app.status);
    setRemarks(app.remarks || '');
    setOfferedPackageLpa(app.salaryPackageLpa || '');
  };

  const handleStatusSave = async (e) => {
    e.preventDefault();
    setSavingStatus(true);
    try {
      await api.patch(`/applications/${statusModalApp.id}/status`, {
        status: nextStatus,
        remarks,
        offeredPackageLpa: nextStatus === 'SELECTED' && offeredPackageLpa ? Number(offeredPackageLpa) : null,
      });
      setNotice(`Application status updated to ${nextStatus.replace(/_/g, ' ')}.`);
      setStatusModalApp(null);
      await loadApplications();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to update status'));
    } finally {
      setSavingStatus(false);
    }
  };

  const openRoundModal = (app) => {
    setRoundModalApp(app);
    setRoundForm({
      roundType: 'APTITUDE',
      roundName: 'Aptitude & Coding Round',
      scheduledAt: new Date(Date.now() + 86400000).toISOString().slice(0, 16),
      venueOrLink: 'Placement Block Hall A',
      score: '',
      maxScore: '100',
      result: 'PENDING',
      feedback: '',
    });
  };

  const handleSaveRound = async (e) => {
    e.preventDefault();
    setSavingRound(true);
    try {
      await api.put(`/applications/${roundModalApp.id}/rounds`, {
        ...roundForm,
        scheduledAt: roundForm.scheduledAt ? `${roundForm.scheduledAt}:00`.slice(0, 19) : null,
        score: roundForm.score !== '' ? Number(roundForm.score) : null,
        maxScore: roundForm.maxScore !== '' ? Number(roundForm.maxScore) : null,
      });
      setNotice('Interview round updated and student notified.');
      setRoundModalApp(null);
      await loadApplications();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to save interview round'));
    } finally {
      setSavingRound(false);
    }
  };

  const handleOfferUpload = async (resultId, file) => {
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    try {
      await api.post(`/results/${resultId}/offer-letter`, fd);
      setNotice('Custom offer letter PDF uploaded.');
      await loadApplications();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to upload offer letter'));
    }
  };

  return (
    <div className="d-flex flex-column gap-3">
      <div>
        <h4 className="fw-bold mb-0">Applications, Interview Rounds &amp; Selections</h4>
        <small className="text-muted">
          Shortlist students, record Aptitude / Technical / HR interview results &amp; issue offer letters
        </small>
      </div>

      {notice && (
        <div className="alert alert-success alert-dismissible py-2 mb-0">
          {notice}
          <button type="button" className="btn-close" onClick={() => setNotice('')} />
        </div>
      )}
      {error && (
        <div className="alert alert-danger alert-dismissible py-2 mb-0">
          {error}
          <button type="button" className="btn-close" onClick={() => setError('')} />
        </div>
      )}

      <div className="portal-card p-3">
        <div className="row g-2">
          <div className="col-md-4">
            <div className="input-group input-group-sm">
              <span className="input-group-text bg-light">
                <FaSearch />
              </span>
              <input
                className="form-control"
                placeholder="Student name, reg no, company..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
              />
            </div>
          </div>
          <div className="col-md-4">
            <select
              className="form-select form-select-sm"
              value={driveId}
              onChange={(e) => {
                setDriveId(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Placement Drives</option>
              {drives.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.driveName} ({d.company?.name})
                </option>
              ))}
            </select>
          </div>
          <div className="col-md-4">
            <select
              className="form-select form-select-sm"
              value={statusFilter}
              onChange={(e) => {
                setStatusFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Application Statuses</option>
              {APP_STATUSES.map((s) => (
                <option key={s} value={s}>
                  {s.replace(/_/g, ' ')}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      <div className="portal-card p-3">
        {loading ? (
          <LoadingSpinner />
        ) : appsPage.content.length === 0 ? (
          <div className="text-center py-5 text-muted">No applications found.</div>
        ) : (
          <>
            <div className="table-responsive">
              <table className="table table-modern table-hover mb-0">
                <thead>
                  <tr>
                    <th>Student</th>
                    <th>Company &amp; Drive</th>
                    <th>Academic</th>
                    <th>Status</th>
                    <th>Rounds</th>
                    <th>Offer</th>
                    <th className="text-end">Manage</th>
                  </tr>
                </thead>
                <tbody>
                  {appsPage.content.map((a) => (
                    <tr key={a.id}>
                      <td>
                        <div className="fw-semibold">{a.studentName}</div>
                        <small className="text-muted">
                          {a.registerNumber} • {a.departmentCode}
                        </small>
                      </td>
                      <td>
                        <div className="fw-semibold text-primary">{a.companyName}</div>
                        <small className="text-muted">
                          {a.jobRole} ({a.salaryPackageLpa} LPA)
                        </small>
                      </td>
                      <td className="small">
                        CGPA: <strong>{a.studentCgpa}</strong>
                        <br />
                        Backlogs: <strong>{a.studentBacklogs}</strong>
                      </td>
                      <td>
                        <StatusBadge value={a.status} />
                      </td>
                      <td>
                        {a.interviewRounds?.length ? (
                          <div className="d-flex flex-column gap-1">
                            {a.interviewRounds.map((r) => (
                              <small key={r.id} className="d-flex align-items-center gap-1">
                                <span className="fw-semibold">{r.roundType}:</span>
                                <StatusBadge value={r.result} />
                                {r.score != null && <span className="text-muted">({r.score}/{r.maxScore})</span>}
                              </small>
                            ))}
                          </div>
                        ) : (
                          <small className="text-muted">Not scheduled</small>
                        )}
                      </td>
                      <td>
                        {a.placementResult ? (
                          <div className="d-flex flex-wrap gap-1 align-items-center">
                            <button
                              className="btn btn-outline-success btn-sm"
                              onClick={() =>
                                downloadAuthorizedFile(
                                  `/api/files/offers/${a.placementResult.id}`,
                                  `Offer_${a.registerNumber}.pdf`
                                )
                              }
                            >
                              <FaDownload /> PDF
                            </button>
                            <label className="btn btn-outline-secondary btn-sm mb-0" title="Upload custom PDF">
                              <FaUpload />
                              <input
                                type="file"
                                hidden
                                accept=".pdf"
                                onChange={(e) => handleOfferUpload(a.placementResult.id, e.target.files?.[0])}
                              />
                            </label>
                          </div>
                        ) : (
                          <small className="text-muted">-</small>
                        )}
                      </td>
                      <td className="text-end">
                        <div className="btn-group btn-group-sm">
                          <button
                            className="btn btn-outline-primary"
                            title="Update Application Status"
                            onClick={() => openStatusModal(a)}
                          >
                            <FaCheckDouble className="me-1" /> Status
                          </button>
                          <button
                            className="btn btn-outline-secondary"
                            title="Schedule / Score Interview Round"
                            onClick={() => openRoundModal(a)}
                          >
                            <FaCalendarPlus className="me-1" /> Round
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <PaginationBar
              page={appsPage.page}
              totalPages={appsPage.totalPages}
              totalElements={appsPage.totalElements}
              size={appsPage.size}
              onPageChange={setPage}
            />
          </>
        )}
      </div>

      {/* Status Modal */}
      {statusModalApp && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-dialog-centered">
              <form className="modal-content border-0 shadow-lg rounded-4" onSubmit={handleStatusSave}>
                <div className="modal-header">
                  <h5 className="modal-title fw-bold">Update Application Status</h5>
                  <button type="button" className="btn-close" onClick={() => setStatusModalApp(null)} />
                </div>
                <div className="modal-body">
                  <p className="small text-muted">
                    <strong>{statusModalApp.studentName}</strong> ({statusModalApp.registerNumber}) —{' '}
                    {statusModalApp.companyName}
                  </p>
                  <div className="mb-3">
                    <label className="form-label small fw-semibold">Application Stage</label>
                    <select className="form-select" value={nextStatus} onChange={(e) => setNextStatus(e.target.value)}>
                      {APP_STATUSES.map((s) => (
                        <option key={s} value={s}>
                          {s.replace(/_/g, ' ')}
                        </option>
                      ))}
                    </select>
                  </div>
                  {nextStatus === 'SELECTED' && (
                    <div className="mb-3">
                      <label className="form-label small fw-semibold">Final Offered Package (LPA)</label>
                      <input
                        type="number"
                        step="0.01"
                        className="form-control"
                        value={offeredPackageLpa}
                        onChange={(e) => setOfferedPackageLpa(e.target.value)}
                      />
                      <small className="text-success">
                        Selecting a student automatically updates their status to PLACED and generates an Offer Letter PDF.
                      </small>
                    </div>
                  )}
                  <div className="mb-2">
                    <label className="form-label small fw-semibold">Remarks</label>
                    <textarea className="form-control" rows={2} value={remarks} onChange={(e) => setRemarks(e.target.value)} />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-light" onClick={() => setStatusModalApp(null)}>Cancel</button>
                  <button type="submit" className="btn btn-brand" disabled={savingStatus}>
                    {savingStatus ? 'Updating...' : 'Save Status'}
                  </button>
                </div>
              </form>
            </div>
          </div>
          <div className="modal-backdrop fade show" />
        </>
      )}

      {/* Interview Round Modal */}
      {roundModalApp && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-dialog-centered">
              <form className="modal-content border-0 shadow-lg rounded-4" onSubmit={handleSaveRound}>
                <div className="modal-header">
                  <h5 className="modal-title fw-bold">Interview Round Management</h5>
                  <button type="button" className="btn-close" onClick={() => setRoundModalApp(null)} />
                </div>
                <div className="modal-body">
                  <p className="small text-muted">
                    {roundModalApp.studentName} • {roundModalApp.companyName}
                  </p>
                  <div className="row g-2">
                    <div className="col-md-5">
                      <label className="form-label small fw-semibold">Round Type</label>
                      <select
                        className="form-select"
                        value={roundForm.roundType}
                        onChange={(e) => setRoundForm({ ...roundForm, roundType: e.target.value })}
                      >
                        <option value="APTITUDE">APTITUDE</option>
                        <option value="TECHNICAL">TECHNICAL</option>
                        <option value="HR">HR</option>
                      </select>
                    </div>
                    <div className="col-md-7">
                      <label className="form-label small fw-semibold">Round Name *</label>
                      <input
                        className="form-control"
                        value={roundForm.roundName}
                        onChange={(e) => setRoundForm({ ...roundForm, roundName: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-6">
                      <label className="form-label small fw-semibold">Scheduled Date &amp; Time</label>
                      <input
                        type="datetime-local"
                        className="form-control"
                        value={roundForm.scheduledAt}
                        onChange={(e) => setRoundForm({ ...roundForm, scheduledAt: e.target.value })}
                      />
                    </div>
                    <div className="col-md-6">
                      <label className="form-label small fw-semibold">Result</label>
                      <select
                        className="form-select"
                        value={roundForm.result}
                        onChange={(e) => setRoundForm({ ...roundForm, result: e.target.value })}
                      >
                        <option value="PENDING">PENDING</option>
                        <option value="CLEARED">CLEARED</option>
                        <option value="FAILED">FAILED</option>
                      </select>
                    </div>
                    <div className="col-12">
                      <label className="form-label small fw-semibold">Venue or Meeting Link</label>
                      <input
                        className="form-control"
                        value={roundForm.venueOrLink}
                        onChange={(e) => setRoundForm({ ...roundForm, venueOrLink: e.target.value })}
                      />
                    </div>
                    <div className="col-md-6">
                      <label className="form-label small fw-semibold">Score</label>
                      <input
                        type="number"
                        step="0.01"
                        className="form-control"
                        value={roundForm.score}
                        onChange={(e) => setRoundForm({ ...roundForm, score: e.target.value })}
                      />
                    </div>
                    <div className="col-md-6">
                      <label className="form-label small fw-semibold">Max Score</label>
                      <input
                        type="number"
                        step="0.01"
                        className="form-control"
                        value={roundForm.maxScore}
                        onChange={(e) => setRoundForm({ ...roundForm, maxScore: e.target.value })}
                      />
                    </div>
                    <div className="col-12">
                      <label className="form-label small fw-semibold">Interviewer Feedback</label>
                      <textarea
                        className="form-control"
                        rows={2}
                        value={roundForm.feedback}
                        onChange={(e) => setRoundForm({ ...roundForm, feedback: e.target.value })}
                      />
                    </div>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-light" onClick={() => setRoundModalApp(null)}>Cancel</button>
                  <button type="submit" className="btn btn-brand" disabled={savingRound}>
                    {savingRound ? 'Saving...' : 'Save Round'}
                  </button>
                </div>
              </form>
            </div>
          </div>
          <div className="modal-backdrop fade show" />
        </>
      )}
    </div>
  );
}
