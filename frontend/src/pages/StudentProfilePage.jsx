import React, { useCallback, useEffect, useState } from 'react';
import { FaCamera, FaDownload, FaSave, FaStar, FaTrash, FaUpload } from 'react-icons/fa';
import api, { downloadAuthorizedFile, extractErrorMessage } from '../services/api';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { StatusBadge } from '../components/StatusBadge';

export function StudentProfilePage() {
  const [profile, setProfile] = useState(null);
  const [phone, setPhone] = useState('');
  const [skills, setSkills] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const loadProfile = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get('/students/me');
      setProfile(res.data);
      setPhone(res.data.phone || '');
      setSkills(res.data.skills || '');
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load profile'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadProfile();
  }, [loadProfile]);

  const handleSavePermitted = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setNotice('');
    try {
      const res = await api.put('/students/me', { phone, skills });
      setProfile(res.data);
      setNotice('Profile contact & skills updated successfully.');
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to update profile'));
    } finally {
      setSaving(false);
    }
  };

  const handlePhotoUpload = async (file) => {
    if (!file || !profile) return;
    const fd = new FormData();
    fd.append('file', file);
    try {
      const res = await api.post(`/students/${profile.id}/photo`, fd);
      setProfile(res.data);
      setNotice('Profile photograph updated.');
    } catch (err) {
      setError(extractErrorMessage(err, 'Photo upload failed'));
    }
  };

  const handleResumeUpload = async (file) => {
    if (!file || !profile) return;
    const fd = new FormData();
    fd.append('file', file);
    fd.append('makePrimary', 'true');
    try {
      await api.post(`/students/${profile.id}/resumes`, fd);
      setNotice('Resume uploaded and set as primary.');
      await loadProfile();
    } catch (err) {
      setError(extractErrorMessage(err, 'Resume upload failed'));
    }
  };

  const handleSetPrimary = async (resumeId) => {
    try {
      await api.patch(`/students/${profile.id}/resumes/${resumeId}/primary`);
      setNotice('Primary resume updated.');
      await loadProfile();
    } catch (err) {
      setError(extractErrorMessage(err, 'Action failed'));
    }
  };

  const handleDeleteResume = async (resumeId) => {
    try {
      await api.delete(`/students/${profile.id}/resumes/${resumeId}`);
      setNotice('Resume removed.');
      await loadProfile();
    } catch (err) {
      setError(extractErrorMessage(err, 'Delete failed'));
    }
  };

  if (loading) return <LoadingSpinner />;
  if (!profile) return <div className="alert alert-danger">{error || 'Profile unavailable'}</div>;

  return (
    <div className="d-flex flex-column gap-4">
      <div>
        <h4 className="fw-bold mb-0">My Academic Profile &amp; Resumes</h4>
        <small className="text-muted">View verified academic records, update contact/skills &amp; manage resumes</small>
      </div>

      {notice && (
        <div className="alert alert-success alert-dismissible py-2 mb-0">
          {notice}
          <button type="button" className="btn-close" onClick={() => setNotice('')} />
        </div>
      )}
      {error && <div className="alert alert-danger py-2 mb-0">{error}</div>}

      <div className="row g-4">
        <div className="col-lg-5">
          <div className="portal-card p-4 h-100">
            <div className="text-center mb-4">
              {profile.photoUrl ? (
                <img
                  src={profile.photoUrl}
                  alt={profile.name}
                  className="avatar-circle mx-auto mb-3"
                  style={{ width: 96, height: 96 }}
                />
              ) : (
                <div className="avatar-circle fs-1 mx-auto mb-3" style={{ width: 96, height: 96 }}>
                  {profile.name[0]}
                </div>
              )}
              <h5 className="fw-bold mb-1">{profile.name}</h5>
              <div className="text-muted small mb-2">
                {profile.registerNumber} • {profile.departmentName}
              </div>
              <StatusBadge value={profile.placementStatus} />
              <div className="mt-3">
                <label className="btn btn-outline-primary btn-sm">
                  <FaCamera className="me-1" /> Change Photograph
                  <input
                    type="file"
                    hidden
                    accept="image/*"
                    onChange={(e) => handlePhotoUpload(e.target.files?.[0])}
                  />
                </label>
              </div>
            </div>

            <div className="border-top pt-3 small d-flex flex-column gap-2">
              <div className="d-flex justify-content-between">
                <span className="text-muted">Email</span>
                <strong>{profile.email}</strong>
              </div>
              <div className="d-flex justify-content-between">
                <span className="text-muted">Year of Study</span>
                <strong>Year {profile.yearOfStudy}</strong>
              </div>
              <div className="d-flex justify-content-between">
                <span className="text-muted">Graduation Batch</span>
                <strong>{profile.graduationYear}</strong>
              </div>
              <div className="d-flex justify-content-between">
                <span className="text-muted">CGPA</span>
                <strong className="text-primary">{profile.cgpa}</strong>
              </div>
              <div className="d-flex justify-content-between">
                <span className="text-muted">10th / 12th %</span>
                <strong>
                  {profile.tenthPercentage}% / {profile.twelfthPercentage}%
                </strong>
              </div>
              <div className="d-flex justify-content-between">
                <span className="text-muted">Active Backlogs</span>
                <strong>{profile.backlogCount}</strong>
              </div>
            </div>
          </div>
        </div>

        <div className="col-lg-7 d-flex flex-column gap-4">
          <form className="portal-card p-4" onSubmit={handleSavePermitted}>
            <h5 className="fw-bold mb-3">Update Permitted Details</h5>
            <div className="mb-3">
              <label className="form-label small fw-semibold">Phone Number</label>
              <input
                className="form-control"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                required
              />
            </div>
            <div className="mb-3">
              <label className="form-label small fw-semibold">Technical Skills (Comma separated)</label>
              <textarea
                className="form-control"
                rows={3}
                value={skills}
                onChange={(e) => setSkills(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-brand" disabled={saving}>
              <FaSave className="me-1" /> {saving ? 'Saving...' : 'Update Profile'}
            </button>
          </form>

          <div className="portal-card p-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h5 className="fw-bold mb-0">My Resumes</h5>
              <label className="btn btn-brand btn-sm mb-0">
                <FaUpload className="me-1" /> Upload Resume (PDF/DOCX)
                <input
                  type="file"
                  hidden
                  accept=".pdf,.doc,.docx"
                  onChange={(e) => handleResumeUpload(e.target.files?.[0])}
                />
              </label>
            </div>

            {profile.resumes?.length ? (
              <div className="list-group">
                {profile.resumes.map((r) => (
                  <div key={r.id} className="list-group-item d-flex flex-wrap justify-content-between align-items-center gap-2">
                    <div>
                      <div className="fw-semibold small">{r.originalFileName}</div>
                      <small className="text-muted">
                        {(r.fileSize / 1024).toFixed(1)} KB {r.isPrimary && <span className="badge bg-primary ms-1">Primary</span>}
                      </small>
                    </div>
                    <div className="btn-group btn-group-sm">
                      {!r.isPrimary && (
                        <button
                          type="button"
                          className="btn btn-outline-primary"
                          onClick={() => handleSetPrimary(r.id)}
                          title="Set as Primary"
                        >
                          <FaStar /> Primary
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn btn-outline-secondary"
                        onClick={() => downloadAuthorizedFile(r.downloadUrl, r.originalFileName)}
                      >
                        <FaDownload />
                      </button>
                      <button
                        type="button"
                        className="btn btn-outline-danger"
                        onClick={() => handleDeleteResume(r.id)}
                      >
                        <FaTrash />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="text-muted small">No resumes uploaded yet. Upload your latest resume to attach it when applying to drives.</div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
