import React, { useCallback, useEffect, useState } from 'react';
import { FaCheckCircle, FaEdit, FaExternalLinkAlt, FaPlus, FaSearch, FaTimesCircle, FaTrash } from 'react-icons/fa';
import { useAuth } from '../context/AuthContext';
import api, { extractErrorMessage } from '../services/api';
import { ConfirmModal } from '../components/ConfirmModal';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { PaginationBar } from '../components/PaginationBar';

const EMPTY_COMPANY = {
  name: '',
  industry: '',
  website: '',
  description: '',
  hrName: '',
  hrEmail: '',
  hrPhone: '',
  jobRole: '',
  jobDescription: '',
  salaryPackageLpa: '8.00',
  jobLocation: '',
  requiredSkills: '',
  minCgpa: '7.00',
  maxBacklogs: 0,
  applicationDeadline: '',
  active: true,
};

export function CompaniesPage() {
  const { isStaff, isStudent } = useAuth();
  const [companiesPage, setCompaniesPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 9 });
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_COMPANY);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState('');

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadCompanies = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 9, activeOnly: isStudent };
      if (search.trim()) params.search = search.trim();
      const res = await api.get('/companies', { params });
      setCompaniesPage(res.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load companies'));
    } finally {
      setLoading(false);
    }
  }, [page, search, isStudent]);

  useEffect(() => {
    loadCompanies();
  }, [loadCompanies]);

  const openAdd = () => {
    setEditingId(null);
    setForm({ ...EMPTY_COMPANY, applicationDeadline: new Date(Date.now() + 30 * 86400000).toISOString().slice(0, 10) });
    setFormError('');
    setShowModal(true);
  };

  const openEdit = (c) => {
    setEditingId(c.id);
    setForm({
      name: c.name,
      industry: c.industry || '',
      website: c.website || '',
      description: c.description || '',
      hrName: c.hrName,
      hrEmail: c.hrEmail,
      hrPhone: c.hrPhone,
      jobRole: c.jobRole,
      jobDescription: c.jobDescription || '',
      salaryPackageLpa: c.salaryPackageLpa,
      jobLocation: c.jobLocation,
      requiredSkills: c.requiredSkills || '',
      minCgpa: c.minCgpa,
      maxBacklogs: c.maxBacklogs,
      applicationDeadline: c.applicationDeadline,
      active: c.active,
    });
    setFormError('');
    setShowModal(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setFormError('');
    try {
      const payload = {
        ...form,
        salaryPackageLpa: Number(form.salaryPackageLpa),
        minCgpa: Number(form.minCgpa),
        maxBacklogs: Number(form.maxBacklogs),
      };
      if (editingId) {
        await api.put(`/companies/${editingId}`, payload);
        setNotice('Company updated successfully.');
      } else {
        await api.post('/companies', payload);
        setNotice('Company added successfully.');
      }
      setShowModal(false);
      await loadCompanies();
    } catch (err) {
      setFormError(extractErrorMessage(err, 'Failed to save company'));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await api.delete(`/companies/${deleteTarget.id}`);
      setDeleteTarget(null);
      setNotice('Company deleted.');
      await loadCompanies();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to delete company'));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="d-flex flex-column gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h4 className="fw-bold mb-0">{isStudent ? 'Recruiting Companies & Eligibility' : 'Company Management'}</h4>
          <small className="text-muted">
            {isStudent
              ? 'Automatic CGPA & backlog eligibility check across campus recruiters'
              : 'Manage partner companies, job roles, salary packages & eligibility criteria'}
          </small>
        </div>
        {isStaff && (
          <button className="btn btn-brand btn-sm d-flex align-items-center gap-1" onClick={openAdd}>
            <FaPlus /> Add Company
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
        <div className="input-group input-group-sm" style={{ maxWidth: 420 }}>
          <span className="input-group-text bg-light">
            <FaSearch />
          </span>
          <input
            className="form-control"
            placeholder="Search company, role, location or skills..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(0);
            }}
          />
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : companiesPage.content.length === 0 ? (
        <div className="portal-card p-5 text-center text-muted">No companies found.</div>
      ) : (
        <>
          <div className="row g-3">
            {companiesPage.content.map((c) => (
              <div className="col-md-6 col-xl-4" key={c.id}>
                <div className="portal-card p-3 p-md-4 h-100 d-flex flex-column justify-content-between">
                  <div>
                    <div className="d-flex justify-content-between align-items-start gap-2 mb-2">
                      <div>
                        <h6 className="fw-bold mb-0">{c.name}</h6>
                        <small className="text-primary fw-semibold">{c.jobRole}</small>
                      </div>
                      <span className="badge bg-primary-subtle text-primary fs-6">
                        {c.salaryPackageLpa} LPA
                      </span>
                    </div>

                    <div className="small text-muted mb-2">
                      {c.jobLocation} • Deadline: <strong>{c.applicationDeadline}</strong>
                    </div>

                    <div className="d-flex flex-wrap gap-2 mb-2 small">
                      <span className="badge bg-light text-dark border">Min CGPA: {c.minCgpa}</span>
                      <span className="badge bg-light text-dark border">Max Backlogs: {c.maxBacklogs}</span>
                      {!c.active && <span className="badge bg-secondary">Inactive</span>}
                    </div>

                    {c.requiredSkills && (
                      <div className="small text-secondary mb-2">
                        <strong>Skills:</strong> {c.requiredSkills}
                      </div>
                    )}

                    <div className="small text-muted border-top pt-2 mt-2">
                      HR: {c.hrName} ({c.hrEmail})
                      {c.website && (
                        <a
                          href={c.website}
                          target="_blank"
                          rel="noreferrer"
                          className="ms-2 text-decoration-none"
                        >
                          <FaExternalLinkAlt size={11} />
                        </a>
                      )}
                    </div>

                    {isStudent && c.eligible !== null && (
                      <div
                        className={`mt-3 p-2 rounded-3 small ${
                          c.eligible ? 'bg-success-subtle text-success' : 'bg-danger-subtle text-danger'
                        }`}
                      >
                        <div className="fw-bold d-flex align-items-center gap-1">
                          {c.eligible ? <FaCheckCircle /> : <FaTimesCircle />}
                          {c.eligible ? 'Eligible' : 'Not Eligible'}
                        </div>
                        <div style={{ fontSize: '0.78rem' }}>{(c.eligibilityReasons || []).join(' • ')}</div>
                      </div>
                    )}
                  </div>

                  {isStaff && (
                    <div className="d-flex justify-content-end gap-2 mt-3 pt-2 border-top">
                      <button className="btn btn-sm btn-outline-secondary" onClick={() => openEdit(c)}>
                        <FaEdit /> Edit
                      </button>
                      <button className="btn btn-sm btn-outline-danger" onClick={() => setDeleteTarget(c)}>
                        <FaTrash /> Delete
                      </button>
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>

          <div className="portal-card p-3">
            <PaginationBar
              page={companiesPage.page}
              totalPages={companiesPage.totalPages}
              totalElements={companiesPage.totalElements}
              size={companiesPage.size}
              onPageChange={setPage}
            />
          </div>
        </>
      )}

      {/* Company Form Modal */}
      {showModal && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-lg modal-dialog-centered">
              <form className="modal-content border-0 shadow-lg rounded-4" onSubmit={handleSave}>
                <div className="modal-header">
                  <h5 className="modal-title fw-bold">{editingId ? 'Edit Company' : 'Add Recruiting Company'}</h5>
                  <button type="button" className="btn-close" onClick={() => setShowModal(false)} />
                </div>
                <div className="modal-body">
                  {formError && <div className="alert alert-danger py-2">{formError}</div>}
                  <div className="row g-3">
                    <div className="col-md-6">
                      <label className="form-label small fw-semibold">Company Name *</label>
                      <input className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
                    </div>
                    <div className="col-md-6">
                      <label className="form-label small fw-semibold">Job Role *</label>
                      <input className="form-control" value={form.jobRole} onChange={(e) => setForm({ ...form, jobRole: e.target.value })} required />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Industry</label>
                      <input className="form-control" value={form.industry} onChange={(e) => setForm({ ...form, industry: e.target.value })} />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Website</label>
                      <input className="form-control" value={form.website} onChange={(e) => setForm({ ...form, website: e.target.value })} />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Job Location *</label>
                      <input className="form-control" value={form.jobLocation} onChange={(e) => setForm({ ...form, jobLocation: e.target.value })} required />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">HR Name *</label>
                      <input className="form-control" value={form.hrName} onChange={(e) => setForm({ ...form, hrName: e.target.value })} required />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">HR Email *</label>
                      <input type="email" className="form-control" value={form.hrEmail} onChange={(e) => setForm({ ...form, hrEmail: e.target.value })} required />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">HR Phone *</label>
                      <input className="form-control" value={form.hrPhone} onChange={(e) => setForm({ ...form, hrPhone: e.target.value })} required />
                    </div>
                    <div className="col-md-3">
                      <label className="form-label small fw-semibold">Package (LPA) *</label>
                      <input type="number" step="0.01" className="form-control" value={form.salaryPackageLpa} onChange={(e) => setForm({ ...form, salaryPackageLpa: e.target.value })} required />
                    </div>
                    <div className="col-md-3">
                      <label className="form-label small fw-semibold">Min CGPA *</label>
                      <input type="number" step="0.01" max={10} className="form-control" value={form.minCgpa} onChange={(e) => setForm({ ...form, minCgpa: e.target.value })} required />
                    </div>
                    <div className="col-md-3">
                      <label className="form-label small fw-semibold">Max Backlogs *</label>
                      <input type="number" min={0} className="form-control" value={form.maxBacklogs} onChange={(e) => setForm({ ...form, maxBacklogs: e.target.value })} required />
                    </div>
                    <div className="col-md-3">
                      <label className="form-label small fw-semibold">Deadline *</label>
                      <input type="date" className="form-control" value={form.applicationDeadline} onChange={(e) => setForm({ ...form, applicationDeadline: e.target.value })} required />
                    </div>
                    <div className="col-12">
                      <label className="form-label small fw-semibold">Required Skills</label>
                      <input className="form-control" value={form.requiredSkills} onChange={(e) => setForm({ ...form, requiredSkills: e.target.value })} />
                    </div>
                    <div className="col-12">
                      <label className="form-label small fw-semibold">Job Description</label>
                      <textarea className="form-control" rows={2} value={form.jobDescription} onChange={(e) => setForm({ ...form, jobDescription: e.target.value })} />
                    </div>
                    <div className="col-12">
                      <div className="form-check">
                        <input
                          type="checkbox"
                          id="companyActive"
                          className="form-check-input"
                          checked={Boolean(form.active)}
                          onChange={(e) => setForm({ ...form, active: e.target.checked })}
                        />
                        <label className="form-check-label small" htmlFor="companyActive">
                          Company is actively hiring
                        </label>
                      </div>
                    </div>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-light" onClick={() => setShowModal(false)}>Cancel</button>
                  <button type="submit" className="btn btn-brand" disabled={saving}>{saving ? 'Saving...' : 'Save Company'}</button>
                </div>
              </form>
            </div>
          </div>
          <div className="modal-backdrop fade show" />
        </>
      )}

      <ConfirmModal
        show={Boolean(deleteTarget)}
        title="Delete Company"
        message={`Delete ${deleteTarget?.name} (${deleteTarget?.jobRole})? Related drives and applications will also be removed.`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
