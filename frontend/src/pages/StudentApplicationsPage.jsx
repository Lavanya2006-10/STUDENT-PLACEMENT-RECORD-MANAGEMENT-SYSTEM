import React, { useCallback, useEffect, useState } from 'react';
import { FaAward, FaCalendarAlt, FaCheck, FaDownload, FaTimes } from 'react-icons/fa';
import api, { downloadAuthorizedFile, extractErrorMessage } from '../services/api';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { StatusBadge } from '../components/StatusBadge';

const PIPELINE_STEPS = [
  'APPLIED',
  'SHORTLISTED',
  'APTITUDE_CLEARED',
  'TECHNICAL_CLEARED',
  'HR_CLEARED',
  'SELECTED',
];

export function StudentApplicationsPage() {
  const [applications, setApplications] = useState([]);
  const [interviews, setInterviews] = useState([]);
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [appRes, intRes, resRes] = await Promise.all([
        api.get('/applications/my'),
        api.get('/interviews/my'),
        api.get('/results/my'),
      ]);
      setApplications(appRes.data);
      setInterviews(intRes.data);
      setResults(resRes.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load placement history'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleOfferResponse = async (resultId, offerStatus) => {
    try {
      await api.patch(`/results/${resultId}/offer-status`, { offerStatus });
      setNotice(`Offer marked as ${offerStatus}.`);
      await loadAll();
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not update offer response'));
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="d-flex flex-column gap-4">
      <div>
        <h4 className="fw-bold mb-0">My Applications, Interviews &amp; Placement History</h4>
        <small className="text-muted">Live status across recruitment stages, interview schedules &amp; job offers</small>
      </div>

      {notice && (
        <div className="alert alert-success alert-dismissible py-2 mb-0">
          {notice}
          <button type="button" className="btn-close" onClick={() => setNotice('')} />
        </div>
      )}
      {error && <div className="alert alert-danger py-2 mb-0">{error}</div>}

      {/* Placement Offers */}
      <div className="portal-card p-3 p-md-4">
        <h5 className="fw-bold mb-3 d-flex align-items-center gap-2">
          <FaAward className="text-success" /> Placement Offers &amp; History ({results.length})
        </h5>
        {results.length === 0 ? (
          <p className="text-muted mb-0">No final offers yet. Keep applying to eligible drives!</p>
        ) : (
          <div className="row g-3">
            {results.map((r) => (
              <div className="col-md-6" key={r.id}>
                <div className="p-3 rounded-4 border border-success-subtle bg-success-subtle bg-opacity-25">
                  <div className="d-flex justify-content-between align-items-start mb-2">
                    <div>
                      <h6 className="fw-bold mb-0">{r.companyName}</h6>
                      <div className="small text-muted">{r.jobRole} • {r.academicYear}</div>
                    </div>
                    <StatusBadge value={r.offerStatus} />
                  </div>
                  <div className="fw-bold text-success fs-5 mb-2">{r.packageLpa} LPA</div>
                  <div className="small text-muted mb-3">Selected on: {r.selectedAt}</div>
                  <div className="d-flex flex-wrap gap-2">
                    <button
                      className="btn btn-sm btn-success d-flex align-items-center gap-1"
                      onClick={() => downloadAuthorizedFile(`/api/files/offers/${r.id}`, `Offer_${r.companyName}.pdf`)}
                    >
                      <FaDownload /> Download Offer Letter
                    </button>
                    {r.offerStatus === 'ISSUED' && (
                      <>
                        <button
                          className="btn btn-sm btn-outline-primary"
                          onClick={() => handleOfferResponse(r.id, 'ACCEPTED')}
                        >
                          <FaCheck /> Accept
                        </button>
                        <button
                          className="btn btn-sm btn-outline-danger"
                          onClick={() => handleOfferResponse(r.id, 'DECLINED')}
                        >
                          <FaTimes /> Decline
                        </button>
                      </>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Interview Schedules */}
      <div className="portal-card p-3 p-md-4">
        <h5 className="fw-bold mb-3 d-flex align-items-center gap-2">
          <FaCalendarAlt className="text-primary" /> Interview Schedules &amp; Scores ({interviews.length})
        </h5>
        {interviews.length === 0 ? (
          <p className="text-muted mb-0">No interview rounds scheduled yet.</p>
        ) : (
          <div className="table-responsive">
            <table className="table table-modern mb-0">
              <thead>
                <tr>
                  <th>Round</th>
                  <th>Schedule</th>
                  <th>Venue / Link</th>
                  <th>Score</th>
                  <th>Result</th>
                  <th>Feedback</th>
                </tr>
              </thead>
              <tbody>
                {interviews.map((i) => (
                  <tr key={i.id}>
                    <td>
                      <span className="fw-semibold">{i.roundName}</span>
                      <div className="small text-muted">{i.roundType}</div>
                    </td>
                    <td className="small">{i.scheduledAt ? i.scheduledAt.replace('T', ' ') : 'TBA'}</td>
                    <td className="small">{i.venueOrLink || '-'}</td>
                    <td className="small">{i.score != null ? `${i.score} / ${i.maxScore}` : '-'}</td>
                    <td>
                      <StatusBadge value={i.result} />
                    </td>
                    <td className="small text-muted">{i.feedback || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Applications Pipeline */}
      <div className="portal-card p-3 p-md-4">
        <h5 className="fw-bold mb-3">Application Status Tracker ({applications.length})</h5>
        {applications.length === 0 ? (
          <p className="text-muted mb-0">You have not applied to any placement drive yet.</p>
        ) : (
          <div className="d-flex flex-column gap-3">
            {applications.map((a) => {
              const currentIdx = PIPELINE_STEPS.indexOf(a.status);
              const isRejected = a.status === 'REJECTED';
              return (
                <div key={a.id} className="p-3 rounded-3 border">
                  <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                    <div>
                      <h6 className="fw-bold mb-0">
                        {a.companyName} — <span className="text-primary">{a.jobRole}</span>
                      </h6>
                      <small className="text-muted">
                        {a.driveName} • {a.salaryPackageLpa} LPA • Drive Date: {a.driveDate}
                      </small>
                    </div>
                    <StatusBadge value={a.status} />
                  </div>

                  <div className="pipeline-stepper mt-2">
                    {PIPELINE_STEPS.map((step, idx) => {
                      let cls = '';
                      if (isRejected) cls = idx === 0 ? 'rejected' : '';
                      else if (idx < currentIdx || a.status === 'SELECTED') cls = 'done';
                      else if (idx === currentIdx) cls = 'current';
                      return (
                        <span key={step} className={`pipeline-step ${cls}`}>
                          {step.replace(/_/g, ' ')}
                        </span>
                      );
                    })}
                    {isRejected && <span className="pipeline-step rejected">REJECTED</span>}
                  </div>
                  {a.remarks && <div className="small text-muted mt-2">Remarks: {a.remarks}</div>}
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
