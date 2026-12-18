import React, { useCallback, useEffect, useState } from 'react';
import { FaCalendarAlt, FaCheckCircle, FaEdit, FaMapMarkerAlt, FaPaperPlane, FaPlus, FaSearch, FaTimesCircle, FaTrash } from 'react-icons/fa';
import { useAuth } from '../context/AuthContext';
import api, { extractErrorMessage } from '../services/api';
import { ConfirmModal } from '../components/ConfirmModal';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { PaginationBar } from '../components/PaginationBar';
import { StatusBadge } from '../components/StatusBadge';

const EMPTY_DRIVE = {
  driveName: '',
  academicYear: '2026-2027',
  companyId: '',
  driveDate: '',
  venue: '',
  mode: 'ON_CAMPUS',
  eligibilityNotes: '',
  status: 'UPCOMING',
};

export function DrivesPage() {
  const { isStaff, isStudent } = useAuth();
  const [drivesPage, setDrivesPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 9 });
  const [companies, setCompanies] = useState([]);
  const [academicYears, setAcademicYears] = useState([]);
  const [myResumes, setMyResumes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  // Filters
  const [search, setSearch] = useState('');
  const [academicYear, setAcademicYear] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);

  // Staff Drive Modal
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_DRIVE);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState('');
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  // Student Apply Modal
  const [applyTarget, setApplyTarget] = useState(null);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [applyRemarks, setApplyRemarks] = useState('');
  const [applying, setApplying] = useState(false);

  const loadMeta = useCallback(async () => {
    const reqs = [api.get('/drives/academic-years'), api.get('/companies/active')];
    if (isStudent) reqs.push(api.get('/students/me'));
    const results = await Promise.all(reqs);
    setAcademicYears(results[0].data);
    setCompanies(results[1].data);
    if (isStudent && results[2]?.data) {
      const resList = results[2].data.resumes || [];
      setMyResumes(resList);
      const primary = resList.find((r) => r.isPrimary) || resList[0];
      if (primary) setSelectedResumeId(String(primary.id));
    }
  }, [isStudent]);

  const loadDrives = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 9 };
      if (search.trim()) params.search = search.trim();
      if (academicYear) params.academicYear = academicYear;
      if (statusFilter) params.status = statusFilter;
      const res = await api.get('/drives', { params });
      setDrivesPage(res.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load placement drives'));
    } finally {
      setLoading(false);
    }
  }, [page, search, academicYear, statusFilter]);

  useEffect(() => {
    loadMeta();
  }, [loadMeta]);

  useEffect(() => {
    loadDrives();
  }, [loadDrives]);

  const openAdd = () => {
    setEditingId(null);
    setForm({
      ...EMPTY_DRIVE,
      companyId: companies[0]?.id || '',
      driveDate: new Date(Date.now() + 14 * 86400000).toISOString().slice(0, 10),
    });
    setFormError('');
    setShowModal(true);
  };

  const openEdit = (d) => {
    setEditingId(d.id);
    setForm({
      driveName: d.driveName,
      academicYear: d.academicYear,
      companyId: d.company?.id || '',
      driveDate: d.driveDate,
      venue: d.venue,
      mode: d.mode,
      eligibilityNotes: d.eligibilityNotes || '',
      status: d.status,
    });
    setFormError('');
    setShowModal(true);
  };

  const handleSaveDrive = async (e) => {
    e.preventDefault();
    setSaving(true);
    setFormError('');
    try {
      const payload = { ...form, companyId: Number(form.companyId) };
      if (editingId) {
        await api.put(`/drives/${editingId}`, payload);
        setNotice('Placement drive updated.');
      } else {
        await api.post('/drives', payload);
        setNotice('Placement drive created and eligible students notified.');
      }
      setShowModal(false);
      await loadDrives();
      await loadMeta();
    } catch (err) {
      setFormError(extractErrorMessage(err, 'Failed to save drive'));
    } finally {
      setSaving(false);
    }
  };

  const handleDeleteDrive = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await api.delete(`/drives/${deleteTarget.id}`);
      setDeleteTarget(null);
      setNotice('Placement drive deleted.');
      await loadDrives();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to delete drive'));
    } finally {
      setDeleting(false);
    }
  };

  const handleApply = async (e) => {
    e.preventDefault();
    if (!applyTarget) return;
    setApplying(true);
    setError('');
    try {
      await api.post('/applications', {
        driveId: applyTarget.id,
        resumeId: selectedResumeId ? Number(selectedResumeId) : null,
        remarks: applyRemarks,
      });
      setNotice(`Successfully applied for ${applyTarget.driveName}!`);
      setApplyTarget(null);
      setApplyRemarks('');
      await loadDrives();
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not submit application'));
    } finally {
      setApplying(false);
    }
  };

  return (
    <div className="d-flex flex-column gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h4 className="fw-bold mb-0">Placement Drives</h4>
          <small className="text-muted">
            {isStudent
              ? 'Browse campus drives, verify smart eligibility & submit applications'
              : 'Schedule campus recruitment drives and track applicant counts'}
          </small>
        </div>
        {isStaff && (
          <button className="btn btn-brand btn-sm d-flex align-items-center gap-1" onClick={openAdd}>
            <FaPlus /> Create Placement Drive
          </button>
        )}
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
          <div className="col-md-5">
            <div className="input-group input-group-sm">
              <span className="input-group-text bg-light">
                <FaSearch />
              </span>
              <input
                className="form-control"
                placeholder="Search drive, company, role, venue..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
              />
            </div>
          </div>
          <div className="col-md-3">
            <select
              className="form-select form-select-sm"
              value={academicYear}
              onChange={(e) => {
                setAcademicYear(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Academic Years</option>
              {academicYears.map((y) => (
                <option key={y} value={y}>
                  {y}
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
              <option value="">All Drive Statuses</option>
              <option value="UPCOMING">UPCOMING</option>
              <option value="ONGOING">ONGOING</option>
              <option value="COMPLETED">COMPLETED</option>
              <option value="CANCELLED">CANCELLED</option>
            </select>
          </div>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : drivesPage.content.length === 0 ? (
        <div className="portal-card p-5 text-center text-muted">No placement drives found.</div>
      ) : (
        <>
          <div className="row g-3">
            {drivesPage.content.map((d) => (
              <div className="col-md-6 col-xl-4" key={d.id}>
                <div className="portal-card p-3 p-md-4 h-100 d-flex flex-column justify-content-between">
                  <div>
                    <div className="d-flex justify-content-between align-items-start gap-2 mb-2">
                      <div>
                        <span className="badge bg-light text-dark border mb-1">{d.academicYear}</span>
                        <h6 className="fw-bold mb-0">{d.driveName}</h6>
                        <small className="text-primary fw-semibold">
                          {d.company?.name} • {d.company?.jobRole}
                        </small>
                      </div>
                      <StatusBadge value={d.status} />
                    </div>

                    <div className="small text-muted d-flex flex-column gap-1 my-2">
                      <div>
                        <FaCalendarAlt className="me-1 text-primary" /> {d.driveDate} ({d.mode?.replace('_', ' ')})
                      </div>
                      <div>
                        <FaMapMarkerAlt className="me-1 text-primary" /> {d.venue}
                      </div>
                    </div>

                    <div className="d-flex flex-wrap gap-2 small mb-2">
                      <span className="badge bg-primary-subtle text-primary">{d.company?.salaryPackageLpa} LPA</span>
                      <span className="badge bg-light text-dark border">Min CGPA: {d.company?.minCgpa}</span>
                      <span className="badge bg-light text-dark border">Max Backlogs: {d.company?.maxBacklogs}</span>
                    </div>

                    {d.eligibilityNotes && <p className="small text-secondary mb-2">{d.eligibilityNotes}</p>}

                    {isStaff && (
                      <div className="small text-muted border-top pt-2 mt-2">
                        Applicants: <strong>{d.totalApplications}</strong> | Selected:{' '}
                        <strong className="text-success">{d.selectedCount}</strong>
                      </div>
                    )}

                    {isStudent && d.eligible !== null && (
                      <div
                        className={`mt-2 p-2 rounded-3 small ${
                          d.eligible ? 'bg-success-subtle text-success' : 'bg-danger-subtle text-danger'
                        }`}
                      >
                        <div className="fw-bold d-flex align-items-center gap-1">
                          {d.eligible ? <FaCheckCircle /> : <FaTimesCircle />}
                          {d.eligible ? 'You are Eligible' : 'Not Eligible'}
                        </div>
                        <div style={{ fontSize: '0.76rem' }}>{(d.eligibilityReasons || []).join(' • ')}</div>
                      </div>
                    )}
                  </div>

                  <div className="mt-3 pt-2 border-top d-flex justify-content-between align-items-center">
                    {isStaff ? (
                      <div className="d-flex gap-2 ms-auto">
                        <button className="btn btn-sm btn-outline-secondary" onClick={() => openEdit(d)}>
                          <FaEdit /> Edit
                        </button>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => setDeleteTarget(d)}>
                          <FaTrash /> Delete
                        </button>
                      </div>
                    ) : d.alreadyApplied ? (
                      <div className="d-flex align-items-center justify-content-between w-100">
                        <small className="text-muted">Application Status:</small>
                        <StatusBadge value={d.myApplicationStatus} />
                      </div>
                    ) : (
                      <button
                        className="btn btn-brand btn-sm w-100 d-flex align-items-center justify-content-center gap-2"
                        disabled={!d.eligible || d.status === 'COMPLETED' || d.status === 'CANCELLED'}
                        onClick={() => setApplyTarget(d)}
                      >
                        <FaPaperPlane /> Apply for Drive
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="portal-card p-3">
            <PaginationBar
              page={drivesPage.page}
              totalPages={drivesPage.totalPages}
              totalElements={drivesPage.totalElements}
              size={drivesPage.size}
              onPageChange={setPage}
            />
          </div>
        </>
      )}

      {/* Create/Edit Drive Modal */}
      {showModal && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-lg modal-dialog-centered">
              <form className="modal-content border-0 shadow-lg rounded-4" onSubmit={handleSaveDrive}>
                <div className="modal-header">
                  <h5 className="modal-title fw-bold">{editingId ? 'Edit Placement Drive' : 'Create Placement Drive'}</h5>
                  <button type="button" className="btn-close" onClick={() => setShowModal(false)} />
                </div>
                <div className="modal-body">
                  {formError && <div className="alert alert-danger py-2">{formError}</div>}
                  <div className="row g-3">
                    <div className="col-md-8">
                      <label className="form-label small fw-semibold">Drive Name *</label>
                      <input className="form-control" value={form.driveName} onChange={(e) => setForm({ ...form, driveName: e.target.value })} required />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Academic Year *</label>
                      <input className="form-control" placeholder="2026-2027" value={form.academicYear} onChange={(e) => setForm({ ...form, academicYear: e.target.value })} required />
                    </div>
                    <div className="col-md-6">
                      <label className="form-label small fw-semibold">Company *</label>
                      <select className="form-select" value={form.companyId} onChange={(e) => setForm({ ...form, companyId: e.target.value })} required>
                        {companies.map((c) => (
                          <option key={c.id} value={c.id}>
                            {c.name} — {c.jobRole} ({c.salaryPackageLpa} LPA)
                          </option>
                        ))}
                      </select>
                    </div>
                    <div className="col-md-3">
                      <label className="form-label small fw-semibold">Drive Date *</label>
                      <input type="date" className="form-control" value={form.driveDate} onChange={(e) => setForm({ ...form, driveDate: e.target.value })} required />
                    </div>
                    <div className="col-md-3">
                      <label className="form-label small fw-semibold">Mode</label>
                      <select className="form-select" value={form.mode} onChange={(e) => setForm({ ...form, mode: e.target.value })}>
                        <option value="ON_CAMPUS">ON CAMPUS</option>
                        <option value="ONLINE">ONLINE</option>
                        <option value="HYBRID">HYBRID</option>
                      </select>
                    </div>
                    <div className="col-md-8">
                      <label className="form-label small fw-semibold">Venue / Assessment Link *</label>
                      <input className="form-control" value={form.venue} onChange={(e) => setForm({ ...form, venue: e.target.value })} required />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Status</label>
                      <select className="form-select" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                        <option value="UPCOMING">UPCOMING</option>
                        <option value="ONGOING">ONGOING</option>
                        <option value="COMPLETED">COMPLETED</option>
                        <option value="CANCELLED">CANCELLED</option>
                      </select>
                    </div>
                    <div className="col-12">
                      <label className="form-label small fw-semibold">Eligibility &amp; Instructions</label>
                      <textarea className="form-control" rows={2} value={form.eligibilityNotes} onChange={(e) => setForm({ ...form, eligibilityNotes: e.target.value })} />
                    </div>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-light" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn btn-brand" disabled={saving}>{saving ? 'Saving...' : 'Save Drive'}</button>
                </div>
              </form>
            </div>
          </div>
          <div className="modal-backdrop fade show" />
        </>
      )}

      {/* Student Apply Modal */}
      {applyTarget && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-dialog-centered">
              <form className="modal-content border-0 shadow-lg rounded-4" onSubmit={handleApply}>
                <div className="modal-header">
                  <h5 className="modal-title fw-bold">Apply to {applyTarget.company?.name}</h5>
                  <button type="button" className="btn-close" onClick={() => setApplyTarget(null)} />
                </div>
                <div className="modal-body">
                  <p className="small text-muted mb-3">
                    Drive: <strong>{applyTarget.driveName}</strong> ({applyTarget.company?.jobRole} • {applyTarget.company?.salaryPackageLpa} LPA)
                  </p>
                  <div className="mb-3">
                    <label className="form-label small fw-semibold">Attach Resume</label>
                    {myResumes.length > 0 ? (
                      <select
                        className="form-select"
                        value={selectedResumeId}
                        onChange={(e) => setSelectedResumeId(e.target.value)}
                      >
                        {myResumes.map((r) => (
                          <option key={r.id} value={r.id}>
                            {r.originalFileName} {r.isPrimary ? '(Primary)' : ''}
                          </option>
                        ))}
                      </select>
                    ) : (
                      <div className="alert alert-warning py-2 small mb-0">
                        No resume uploaded yet. You can still apply or upload a resume in My Profile first.
                      </div>
                    )}
                  </div>
                  <div className="mb-2">
                    <label className="form-label small fw-semibold">Note to Placement Cell (Optional)</label>
                    <textarea
                      className="form-control"
                      rows={2}
                      value={applyRemarks}
                      onChange={(e) => setApplyRemarks(e.target.value)}
                      placeholder="Any relevant certifications or preferred location..."
                    />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-light" onClick={() => setApplyTarget(null)}>Cancel</button>
                  <button type="submit" className="btn btn-brand" disabled={applying}>
                    {applying ? 'Submitting...' : 'Confirm Application'}
                  </button>
                </div>
              </form>
            </div>
          </div>
          <div className="modal-backdrop fade show" />
        </>
      )}

      <ConfirmModal
        show={Boolean(deleteTarget)}
        title="Delete Placement Drive"
        message={`Delete "${deleteTarget?.driveName}"? Associated applications will also be removed.`}
        loading={deleting}
        onConfirm={handleDeleteDrive}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
