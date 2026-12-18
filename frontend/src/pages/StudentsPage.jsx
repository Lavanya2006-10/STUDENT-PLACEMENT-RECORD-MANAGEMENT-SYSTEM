import React, { useCallback, useEffect, useState } from 'react';
import {
  FaCamera,
  FaDownload,
  FaEdit,
  FaEye,
  FaFileExcel,
  FaFilePdf,
  FaPlus,
  FaSearch,
  FaSort,
  FaTrash,
  FaUpload,
} from 'react-icons/fa';
import api, { downloadAuthorizedFile, extractErrorMessage } from '../services/api';
import { ConfirmModal } from '../components/ConfirmModal';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { PaginationBar } from '../components/PaginationBar';
import { StatusBadge } from '../components/StatusBadge';

const EMPTY_FORM = {
  registerNumber: '',
  name: '',
  email: '',
  phone: '',
  departmentId: '',
  yearOfStudy: 4,
  cgpa: '8.00',
  tenthPercentage: '90.00',
  twelfthPercentage: '88.00',
  backlogCount: 0,
  graduationYear: 2027,
  skills: '',
  placementStatus: 'UNPLACED',
  password: '',
};

export function StudentsPage() {
  const [studentsPage, setStudentsPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 10 });
  const [departments, setDepartments] = useState([]);
  const [batches, setBatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  // Filters & sorting
  const [search, setSearch] = useState('');
  const [departmentId, setDepartmentId] = useState('');
  const [graduationYear, setGraduationYear] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [sortBy, setSortBy] = useState('createdAt');
  const [sortDir, setSortDir] = useState('desc');

  // Modals
  const [showFormModal, setShowFormModal] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState('');

  const [selectedProfile, setSelectedProfile] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadMeta = useCallback(async () => {
    const [deptRes, batchRes] = await Promise.all([api.get('/departments'), api.get('/students/batches')]);
    setDepartments(deptRes.data);
    setBatches(batchRes.data);
  }, []);

  const loadStudents = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = { page, size: 10, sortBy, sortDir };
      if (search.trim()) params.search = search.trim();
      if (departmentId) params.departmentId = departmentId;
      if (graduationYear) params.graduationYear = graduationYear;
      if (statusFilter) params.status = statusFilter;
      const res = await api.get('/students', { params });
      setStudentsPage(res.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to fetch students'));
    } finally {
      setLoading(false);
    }
  }, [page, sortBy, sortDir, search, departmentId, graduationYear, statusFilter]);

  useEffect(() => {
    loadMeta();
  }, [loadMeta]);

  useEffect(() => {
    loadStudents();
  }, [loadStudents]);

  const toggleSort = (field) => {
    if (sortBy === field) {
      setSortDir((d) => (d === 'asc' ? 'desc' : 'asc'));
    } else {
      setSortBy(field);
      setSortDir('asc');
    }
    setPage(0);
  };

  const openAddModal = () => {
    setEditingId(null);
    setForm({ ...EMPTY_FORM, departmentId: departments[0]?.id || '' });
    setFormError('');
    setShowFormModal(true);
  };

  const openEditModal = (s) => {
    setEditingId(s.id);
    setForm({
      registerNumber: s.registerNumber,
      name: s.name,
      email: s.email,
      phone: s.phone,
      departmentId: s.departmentId,
      yearOfStudy: s.yearOfStudy,
      cgpa: s.cgpa,
      tenthPercentage: s.tenthPercentage,
      twelfthPercentage: s.twelfthPercentage,
      backlogCount: s.backlogCount,
      graduationYear: s.graduationYear,
      skills: s.skills || '',
      placementStatus: s.placementStatus,
      password: '',
    });
    setFormError('');
    setShowFormModal(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setFormError('');
    try {
      const payload = {
        ...form,
        departmentId: Number(form.departmentId),
        yearOfStudy: Number(form.yearOfStudy),
        cgpa: Number(form.cgpa),
        tenthPercentage: Number(form.tenthPercentage),
        twelfthPercentage: Number(form.twelfthPercentage),
        backlogCount: Number(form.backlogCount),
        graduationYear: Number(form.graduationYear),
      };
      if (editingId) {
        await api.put(`/students/${editingId}`, payload);
        setNotice('Student record updated successfully.');
      } else {
        await api.post('/students', payload);
        setNotice('New student record added successfully.');
      }
      setShowFormModal(false);
      await loadStudents();
      await loadMeta();
    } catch (err) {
      setFormError(extractErrorMessage(err, 'Failed to save student'));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await api.delete(`/students/${deleteTarget.id}`);
      setDeleteTarget(null);
      setNotice('Student record deleted.');
      await loadStudents();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to delete student'));
    } finally {
      setDeleting(false);
    }
  };

  const handlePhotoUpload = async (studentId, file) => {
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    try {
      const res = await api.post(`/students/${studentId}/photo`, fd);
      setSelectedProfile(res.data);
      setNotice('Student photograph updated.');
      await loadStudents();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to upload photo'));
    }
  };

  const handleResumeUpload = async (studentId, file) => {
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    fd.append('makePrimary', 'true');
    try {
      await api.post(`/students/${studentId}/resumes`, fd);
      const updated = await api.get(`/students/${studentId}`);
      setSelectedProfile(updated.data);
      setNotice('Resume uploaded successfully.');
      await loadStudents();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to upload resume'));
    }
  };

  const handleExport = async (type) => {
    try {
      const params = new URLSearchParams();
      if (departmentId) params.set('departmentId', departmentId);
      if (graduationYear) params.set('graduationYear', graduationYear);
      if (statusFilter) params.set('status', statusFilter);
      if (search.trim()) params.set('search', search.trim());
      const q = params.toString() ? `?${params.toString()}` : '';
      await downloadAuthorizedFile(
        `/api/students/export/${type}${q}`,
        `student_records.${type === 'excel' ? 'xlsx' : 'pdf'}`
      );
    } catch (err) {
      setError(extractErrorMessage(err, 'Export failed'));
    }
  };

  return (
    <div className="d-flex flex-column gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h4 className="fw-bold mb-0">Student Records Management</h4>
          <small className="text-muted">Manage student academic profiles, photos, resumes &amp; exports</small>
        </div>
        <div className="d-flex flex-wrap gap-2">
          <button className="btn btn-outline-success btn-sm d-flex align-items-center gap-1" onClick={() => handleExport('excel')}>
            <FaFileExcel /> Export Excel
          </button>
          <button className="btn btn-outline-danger btn-sm d-flex align-items-center gap-1" onClick={() => handleExport('pdf')}>
            <FaFilePdf /> Export PDF
          </button>
          <button className="btn btn-brand btn-sm d-flex align-items-center gap-1" onClick={openAddModal}>
            <FaPlus /> Add Student
          </button>
        </div>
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

      {/* Search & Filters */}
      <div className="portal-card p-3">
        <div className="row g-2 align-items-end">
          <div className="col-md-4">
            <label className="form-label small fw-semibold mb-1">Search</label>
            <div className="input-group input-group-sm">
              <span className="input-group-text bg-light">
                <FaSearch />
              </span>
              <input
                className="form-control"
                placeholder="Name, Register No, Email, Skills..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
              />
            </div>
          </div>
          <div className="col-md-3">
            <label className="form-label small fw-semibold mb-1">Department</label>
            <select
              className="form-select form-select-sm"
              value={departmentId}
              onChange={(e) => {
                setDepartmentId(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Departments</option>
              {departments.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.code} - {d.name}
                </option>
              ))}
            </select>
          </div>
          <div className="col-md-2">
            <label className="form-label small fw-semibold mb-1">Batch</label>
            <select
              className="form-select form-select-sm"
              value={graduationYear}
              onChange={(e) => {
                setGraduationYear(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Batches</option>
              {batches.map((b) => (
                <option key={b} value={b}>
                  {b}
                </option>
              ))}
            </select>
          </div>
          <div className="col-md-3">
            <label className="form-label small fw-semibold mb-1">Placement Status</label>
            <select
              className="form-select form-select-sm"
              value={statusFilter}
              onChange={(e) => {
                setStatusFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Statuses</option>
              <option value="PLACED">Placed</option>
              <option value="UNPLACED">Unplaced</option>
            </select>
          </div>
        </div>
      </div>

      {/* Table */}
      <div className="portal-card p-3">
        {loading ? (
          <LoadingSpinner />
        ) : studentsPage.content.length === 0 ? (
          <div className="text-center py-5 text-muted">No matching student records found.</div>
        ) : (
          <>
            <div className="table-responsive">
              <table className="table table-modern table-hover mb-0">
                <thead>
                  <tr>
                    <th style={{ cursor: 'pointer' }} onClick={() => toggleSort('registerNumber')}>
                      Reg No <FaSort className="ms-1" />
                    </th>
                    <th style={{ cursor: 'pointer' }} onClick={() => toggleSort('name')}>
                      Student <FaSort className="ms-1" />
                    </th>
                    <th>Dept / Batch</th>
                    <th style={{ cursor: 'pointer' }} onClick={() => toggleSort('cgpa')}>
                      CGPA <FaSort className="ms-1" />
                    </th>
                    <th>10th / 12th</th>
                    <th>Backlogs</th>
                    <th>Status</th>
                    <th className="text-end">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {studentsPage.content.map((s) => (
                    <tr key={s.id}>
                      <td className="fw-semibold text-primary">{s.registerNumber}</td>
                      <td>
                        <div className="d-flex align-items-center gap-2">
                          {s.photoUrl ? (
                            <img src={s.photoUrl} alt={s.name} className="avatar-circle" />
                          ) : (
                            <div className="avatar-circle">{s.name[0]}</div>
                          )}
                          <div>
                            <div className="fw-semibold">{s.name}</div>
                            <small className="text-muted">{s.email}</small>
                          </div>
                        </div>
                      </td>
                      <td>
                        <span className="badge bg-light text-dark border">{s.departmentCode}</span>{' '}
                        <small className="text-muted">{s.graduationYear}</small>
                      </td>
                      <td className="fw-bold">{s.cgpa}</td>
                      <td className="small text-muted">
                        {s.tenthPercentage}% / {s.twelfthPercentage}%
                      </td>
                      <td>
                        <span className={`badge ${s.backlogCount > 0 ? 'bg-danger-subtle text-danger' : 'bg-success-subtle text-success'}`}>
                          {s.backlogCount}
                        </span>
                      </td>
                      <td>
                        <StatusBadge value={s.placementStatus} />
                      </td>
                      <td className="text-end">
                        <div className="btn-group btn-group-sm">
                          <button className="btn btn-outline-primary" title="View Profile" onClick={() => setSelectedProfile(s)}>
                            <FaEye />
                          </button>
                          <button className="btn btn-outline-secondary" title="Edit" onClick={() => openEditModal(s)}>
                            <FaEdit />
                          </button>
                          <button className="btn btn-outline-danger" title="Delete" onClick={() => setDeleteTarget(s)}>
                            <FaTrash />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <PaginationBar
              page={studentsPage.page}
              totalPages={studentsPage.totalPages}
              totalElements={studentsPage.totalElements}
              size={studentsPage.size}
              onPageChange={setPage}
            />
          </>
        )}
      </div>

      {/* Add/Edit Student Modal */}
      {showFormModal && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-lg modal-dialog-centered">
              <form className="modal-content border-0 shadow-lg rounded-4" onSubmit={handleSave}>
                <div className="modal-header">
                  <h5 className="modal-title fw-bold">{editingId ? 'Edit Student Record' : 'Add New Student'}</h5>
                  <button type="button" className="btn-close" onClick={() => setShowFormModal(false)} />
                </div>
                <div className="modal-body">
                  {formError && <div className="alert alert-danger py-2">{formError}</div>}
                  <div className="row g-3">
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Register Number *</label>
                      <input
                        className="form-control"
                        value={form.registerNumber}
                        onChange={(e) => setForm({ ...form, registerNumber: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Student Name *</label>
                      <input
                        className="form-control"
                        value={form.name}
                        onChange={(e) => setForm({ ...form, name: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Email *</label>
                      <input
                        type="email"
                        className="form-control"
                        value={form.email}
                        onChange={(e) => setForm({ ...form, email: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Phone *</label>
                      <input
                        className="form-control"
                        value={form.phone}
                        onChange={(e) => setForm({ ...form, phone: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Department *</label>
                      <select
                        className="form-select"
                        value={form.departmentId}
                        onChange={(e) => setForm({ ...form, departmentId: e.target.value })}
                        required
                      >
                        {departments.map((d) => (
                          <option key={d.id} value={d.id}>
                            {d.code} - {d.name}
                          </option>
                        ))}
                      </select>
                    </div>
                    <div className="col-md-4">
                      <label className="form-label small fw-semibold">Placement Status</label>
                      <select
                        className="form-select"
                        value={form.placementStatus}
                        onChange={(e) => setForm({ ...form, placementStatus: e.target.value })}
                      >
                        <option value="UNPLACED">UNPLACED</option>
                        <option value="PLACED">PLACED</option>
                      </select>
                    </div>
                    <div className="col-md-2">
                      <label className="form-label small fw-semibold">Year *</label>
                      <input
                        type="number"
                        min={1}
                        max={5}
                        className="form-control"
                        value={form.yearOfStudy}
                        onChange={(e) => setForm({ ...form, yearOfStudy: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-2">
                      <label className="form-label small fw-semibold">CGPA *</label>
                      <input
                        type="number"
                        step="0.01"
                        min={0}
                        max={10}
                        className="form-control"
                        value={form.cgpa}
                        onChange={(e) => setForm({ ...form, cgpa: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-2">
                      <label className="form-label small fw-semibold">10th % *</label>
                      <input
                        type="number"
                        step="0.01"
                        min={0}
                        max={100}
                        className="form-control"
                        value={form.tenthPercentage}
                        onChange={(e) => setForm({ ...form, tenthPercentage: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-2">
                      <label className="form-label small fw-semibold">12th % *</label>
                      <input
                        type="number"
                        step="0.01"
                        min={0}
                        max={100}
                        className="form-control"
                        value={form.twelfthPercentage}
                        onChange={(e) => setForm({ ...form, twelfthPercentage: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-2">
                      <label className="form-label small fw-semibold">Backlogs *</label>
                      <input
                        type="number"
                        min={0}
                        max={30}
                        className="form-control"
                        value={form.backlogCount}
                        onChange={(e) => setForm({ ...form, backlogCount: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-2">
                      <label className="form-label small fw-semibold">Batch *</label>
                      <input
                        type="number"
                        min={2020}
                        max={2035}
                        className="form-control"
                        value={form.graduationYear}
                        onChange={(e) => setForm({ ...form, graduationYear: e.target.value })}
                        required
                      />
                    </div>
                    <div className="col-md-8">
                      <label className="form-label small fw-semibold">Skills</label>
                      <input
                        className="form-control"
                        value={form.skills}
                        onChange={(e) => setForm({ ...form, skills: e.target.value })}
                      />
                    </div>
                    {!editingId && (
                      <div className="col-md-4">
                        <label className="form-label small fw-semibold">Login Password</label>
                        <input
                          type="password"
                          className="form-control"
                          placeholder="Default: Student@123"
                          value={form.password}
                          onChange={(e) => setForm({ ...form, password: e.target.value })}
                        />
                      </div>
                    )}
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-light" onClick={() => setShowFormModal(false)}>
                    Cancel
                  </button>
                  <button type="submit" className="btn btn-brand" disabled={saving}>
                    {saving ? 'Saving...' : editingId ? 'Save Changes' : 'Create Student'}
                  </button>
                </div>
              </form>
            </div>
          </div>
          <div className="modal-backdrop fade show" />
        </>
      )}

      {/* Student Profile Modal */}
      {selectedProfile && (
        <>
          <div className="modal fade show d-block" tabIndex="-1">
            <div className="modal-dialog modal-lg modal-dialog-centered">
              <div className="modal-content border-0 shadow-lg rounded-4">
                <div className="modal-header">
                  <h5 className="modal-title fw-bold">Complete Student Profile</h5>
                  <button type="button" className="btn-close" onClick={() => setSelectedProfile(null)} />
                </div>
                <div className="modal-body">
                  <div className="d-flex flex-wrap align-items-center gap-3 pb-3 border-bottom mb-3">
                    {selectedProfile.photoUrl ? (
                      <img
                        src={selectedProfile.photoUrl}
                        alt={selectedProfile.name}
                        className="avatar-circle"
                        style={{ width: 72, height: 72 }}
                      />
                    ) : (
                      <div className="avatar-circle fs-3" style={{ width: 72, height: 72 }}>
                        {selectedProfile.name[0]}
                      </div>
                    )}
                    <div className="flex-grow-1">
                      <h5 className="fw-bold mb-1">{selectedProfile.name}</h5>
                      <div className="text-muted small">
                        {selectedProfile.registerNumber} • {selectedProfile.departmentName} • Batch{' '}
                        {selectedProfile.graduationYear}
                      </div>
                      <div className="mt-1">
                        <StatusBadge value={selectedProfile.placementStatus} />
                      </div>
                    </div>
                    <label className="btn btn-outline-primary btn-sm mb-0">
                      <FaCamera className="me-1" /> Upload Photo
                      <input
                        type="file"
                        hidden
                        accept="image/*"
                        onChange={(e) => handlePhotoUpload(selectedProfile.id, e.target.files?.[0])}
                      />
                    </label>
                  </div>

                  <div className="row g-3 small mb-3">
                    <div className="col-md-6">
                      <strong>Email:</strong> {selectedProfile.email}
                    </div>
                    <div className="col-md-6">
                      <strong>Phone:</strong> {selectedProfile.phone}
                    </div>
                    <div className="col-md-3">
                      <strong>Year:</strong> {selectedProfile.yearOfStudy}
                    </div>
                    <div className="col-md-3">
                      <strong>CGPA:</strong> {selectedProfile.cgpa}
                    </div>
                    <div className="col-md-3">
                      <strong>10th / 12th:</strong> {selectedProfile.tenthPercentage}% / {selectedProfile.twelfthPercentage}%
                    </div>
                    <div className="col-md-3">
                      <strong>Backlogs:</strong> {selectedProfile.backlogCount}
                    </div>
                    <div className="col-12">
                      <strong>Skills:</strong> {selectedProfile.skills || 'Not specified'}
                    </div>
                  </div>

                  <div className="border-top pt-3">
                    <div className="d-flex justify-content-between align-items-center mb-2">
                      <strong className="small">Resumes ({selectedProfile.resumes?.length || 0})</strong>
                      <label className="btn btn-outline-primary btn-sm mb-0">
                        <FaUpload className="me-1" /> Upload Resume
                        <input
                          type="file"
                          hidden
                          accept=".pdf,.doc,.docx"
                          onChange={(e) => handleResumeUpload(selectedProfile.id, e.target.files?.[0])}
                        />
                      </label>
                    </div>
                    {selectedProfile.resumes?.length ? (
                      <div className="list-group">
                        {selectedProfile.resumes.map((r) => (
                          <div
                            key={r.id}
                            className="list-group-item d-flex justify-content-between align-items-center"
                          >
                            <div>
                              <span className="fw-semibold small">{r.originalFileName}</span>
                              {r.isPrimary && <span className="badge bg-primary ms-2">Primary</span>}
                            </div>
                            <button
                              type="button"
                              className="btn btn-sm btn-outline-secondary"
                              onClick={() => downloadAuthorizedFile(r.downloadUrl, r.originalFileName)}
                            >
                              <FaDownload className="me-1" /> Download
                            </button>
                          </div>
                        ))}
                      </div>
                    ) : (
                      <div className="text-muted small">No resume uploaded yet.</div>
                    )}
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="modal-backdrop fade show" />
        </>
      )}

      <ConfirmModal
        show={Boolean(deleteTarget)}
        title="Delete Student Record"
        message={`Are you sure you want to permanently delete ${deleteTarget?.name} (${deleteTarget?.registerNumber})?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
