import React, { useCallback, useEffect, useState } from 'react';
import { FaPlus, FaSearch, FaShieldAlt, FaToggleOff, FaToggleOn, FaTrash } from 'react-icons/fa';
import api, { extractErrorMessage } from '../services/api';
import { ConfirmModal } from '../components/ConfirmModal';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { PaginationBar } from '../components/PaginationBar';

export function AdminUsersAndLogsPage() {
  const [tab, setTab] = useState('logs');
  const [logsPage, setLogsPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 15 });
  const [logSearch, setLogSearch] = useState('');
  const [logPage, setLogPage] = useState(0);

  const [staffPage, setStaffPage] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 20 });
  const [newUser, setNewUser] = useState({ username: '', email: '', fullName: '', password: '', role: 'PLACEMENT_OFFICER' });

  const [departments, setDepartments] = useState([]);
  const [newDept, setNewDept] = useState({ code: '', name: '', hodName: '' });
  const [deleteDept, setDeleteDept] = useState(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const loadLogs = useCallback(async () => {
    setLoading(true);
    try {
      const params = { page: logPage, size: 15 };
      if (logSearch.trim()) params.search = logSearch.trim();
      const res = await api.get('/audit-logs', { params });
      setLogsPage(res.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load audit logs'));
    } finally {
      setLoading(false);
    }
  }, [logPage, logSearch]);

  const loadStaffAndDepts = useCallback(async () => {
    const [uRes, dRes] = await Promise.all([api.get('/users'), api.get('/departments')]);
    setStaffPage(uRes.data);
    setDepartments(dRes.data);
  }, []);

  useEffect(() => {
    loadLogs();
  }, [loadLogs]);

  useEffect(() => {
    loadStaffAndDepts().catch(() => {});
  }, [loadStaffAndDepts]);

  const handleCreateUser = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/users', newUser);
      setNewUser({ username: '', email: '', fullName: '', password: '', role: 'PLACEMENT_OFFICER' });
      setNotice('Staff account created successfully.');
      await loadStaffAndDepts();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to create user'));
    }
  };

  const handleToggleActive = async (id) => {
    await api.patch(`/users/${id}/toggle-active`);
    await loadStaffAndDepts();
  };

  const handleCreateDept = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/departments', newDept);
      setNewDept({ code: '', name: '', hodName: '' });
      setNotice('Department added.');
      await loadStaffAndDepts();
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to add department'));
    }
  };

  const handleDeleteDept = async () => {
    if (!deleteDept) return;
    try {
      await api.delete(`/departments/${deleteDept.id}`);
      setDeleteDept(null);
      setNotice('Department deleted.');
      await loadStaffAndDepts();
    } catch (err) {
      setError(extractErrorMessage(err, 'Cannot delete department with existing students'));
      setDeleteDept(null);
    }
  };

  return (
    <div className="d-flex flex-column gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h4 className="fw-bold mb-0 d-flex align-items-center gap-2">
            <FaShieldAlt className="text-primary" /> Admin Governance, Staff &amp; Audit Logs
          </h4>
          <small className="text-muted">Monitor system audit trails, manage placement officers &amp; engineering departments</small>
        </div>
        <div className="btn-group btn-group-sm">
          <button className={`btn ${tab === 'logs' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => setTab('logs')}>
            Audit Logs
          </button>
          <button className={`btn ${tab === 'users' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => setTab('users')}>
            Staff Accounts
          </button>
          <button className={`btn ${tab === 'depts' ? 'btn-primary' : 'btn-outline-primary'}`} onClick={() => setTab('depts')}>
            Departments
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

      {tab === 'logs' && (
        <div className="portal-card p-3 p-md-4">
          <div className="input-group input-group-sm mb-3" style={{ maxWidth: 380 }}>
            <span className="input-group-text bg-light">
              <FaSearch />
            </span>
            <input
              className="form-control"
              placeholder="Search actor, action, entity, details..."
              value={logSearch}
              onChange={(e) => {
                setLogSearch(e.target.value);
                setLogPage(0);
              }}
            />
          </div>

          {loading ? (
            <LoadingSpinner />
          ) : (
            <div className="table-responsive">
              <table className="table table-modern table-hover mb-0">
                <thead>
                  <tr>
                    <th>Timestamp</th>
                    <th>Actor</th>
                    <th>Action</th>
                    <th>Entity</th>
                    <th>Details</th>
                    <th>IP</th>
                  </tr>
                </thead>
                <tbody>
                  {logsPage.content.map((l) => (
                    <tr key={l.id}>
                      <td className="small text-muted">{l.createdAt?.replace('T', ' ').slice(0, 19)}</td>
                      <td>
                        <div className="fw-semibold small">{l.actorUsername}</div>
                        <small className="text-muted">{l.actorRole}</small>
                      </td>
                      <td>
                        <span className="badge bg-primary-subtle text-primary">{l.action}</span>
                      </td>
                      <td className="small">
                        {l.entityType} {l.entityId ? `#${l.entityId}` : ''}
                      </td>
                      <td className="small">{l.details}</td>
                      <td className="small text-muted">{l.ipAddress}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          <PaginationBar
            page={logsPage.page}
            totalPages={logsPage.totalPages}
            totalElements={logsPage.totalElements}
            size={logsPage.size}
            onPageChange={setLogPage}
          />
        </div>
      )}

      {tab === 'users' && (
        <div className="row g-4">
          <div className="col-lg-5">
            <form className="portal-card p-3 p-md-4" onSubmit={handleCreateUser}>
              <h6 className="fw-bold mb-3">Create Admin / Placement Officer</h6>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Full Name *</label>
                <input className="form-control form-control-sm" value={newUser.fullName} onChange={(e) => setNewUser({ ...newUser, fullName: e.target.value })} required />
              </div>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Username *</label>
                <input className="form-control form-control-sm" value={newUser.username} onChange={(e) => setNewUser({ ...newUser, username: e.target.value })} required />
              </div>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Email *</label>
                <input type="email" className="form-control form-control-sm" value={newUser.email} onChange={(e) => setNewUser({ ...newUser, email: e.target.value })} required />
              </div>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Password *</label>
                <input type="password" minLength={6} className="form-control form-control-sm" value={newUser.password} onChange={(e) => setNewUser({ ...newUser, password: e.target.value })} required />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">Role *</label>
                <select className="form-select form-select-sm" value={newUser.role} onChange={(e) => setNewUser({ ...newUser, role: e.target.value })}>
                  <option value="PLACEMENT_OFFICER">Placement Officer</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </div>
              <button type="submit" className="btn btn-brand btn-sm w-100">
                <FaPlus className="me-1" /> Create Staff Account
              </button>
            </form>
          </div>

          <div className="col-lg-7">
            <div className="portal-card p-3 p-md-4">
              <h6 className="fw-bold mb-3">Staff Accounts</h6>
              <div className="table-responsive">
                <table className="table table-modern mb-0">
                  <thead>
                    <tr>
                      <th>Name &amp; Email</th>
                      <th>Role</th>
                      <th>Status</th>
                      <th className="text-end">Toggle</th>
                    </tr>
                  </thead>
                  <tbody>
                    {staffPage.content.map((u) => (
                      <tr key={u.id}>
                        <td>
                          <div className="fw-semibold">{u.fullName}</div>
                          <small className="text-muted">{u.email}</small>
                        </td>
                        <td>
                          <span className="badge bg-info-subtle text-info-emphasis">{u.role}</span>
                        </td>
                        <td>
                          <span className={`badge ${u.active ? 'bg-success-subtle text-success' : 'bg-danger-subtle text-danger'}`}>
                            {u.active ? 'Active' : 'Disabled'}
                          </span>
                        </td>
                        <td className="text-end">
                          <button className="btn btn-sm btn-outline-secondary" onClick={() => handleToggleActive(u.id)}>
                            {u.active ? <FaToggleOn className="text-success" /> : <FaToggleOff />}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      )}

      {tab === 'depts' && (
        <div className="row g-4">
          <div className="col-lg-4">
            <form className="portal-card p-3 p-md-4" onSubmit={handleCreateDept}>
              <h6 className="fw-bold mb-3">Add Department</h6>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Code *</label>
                <input className="form-control form-control-sm" placeholder="e.g. CSD" value={newDept.code} onChange={(e) => setNewDept({ ...newDept, code: e.target.value })} required />
              </div>
              <div className="mb-2">
                <label className="form-label small fw-semibold">Name *</label>
                <input className="form-control form-control-sm" value={newDept.name} onChange={(e) => setNewDept({ ...newDept, name: e.target.value })} required />
              </div>
              <div className="mb-3">
                <label className="form-label small fw-semibold">HOD Name</label>
                <input className="form-control form-control-sm" value={newDept.hodName} onChange={(e) => setNewDept({ ...newDept, hodName: e.target.value })} />
              </div>
              <button type="submit" className="btn btn-brand btn-sm w-100">
                <FaPlus className="me-1" /> Add Department
              </button>
            </form>
          </div>
          <div className="col-lg-8">
            <div className="portal-card p-3 p-md-4">
              <h6 className="fw-bold mb-3">Engineering Departments</h6>
              <div className="table-responsive">
                <table className="table table-modern mb-0">
                  <thead>
                    <tr>
                      <th>Code</th>
                      <th>Name</th>
                      <th>HOD</th>
                      <th className="text-end">Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {departments.map((d) => (
                      <tr key={d.id}>
                        <td className="fw-bold text-primary">{d.code}</td>
                        <td>{d.name}</td>
                        <td className="small text-muted">{d.hodName || '-'}</td>
                        <td className="text-end">
                          <button className="btn btn-sm btn-outline-danger" onClick={() => setDeleteDept(d)}>
                            <FaTrash />
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      )}

      <ConfirmModal
        show={Boolean(deleteDept)}
        title="Delete Department"
        message={`Delete department ${deleteDept?.code} - ${deleteDept?.name}?`}
        onConfirm={handleDeleteDept}
        onCancel={() => setDeleteDept(null)}
      />
    </div>
  );
}
