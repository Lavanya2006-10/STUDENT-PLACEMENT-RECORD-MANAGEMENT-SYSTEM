import React, { useCallback, useEffect, useState } from 'react';
import { FaBell, FaCheck, FaCheckDouble, FaEnvelope } from 'react-icons/fa';
import api, { extractErrorMessage } from '../services/api';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { PaginationBar } from '../components/PaginationBar';

export function NotificationsPage() {
  const [pageData, setPageData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, size: 15 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadNotifications = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get('/notifications', { params: { page, size: 15 } });
      setPageData(res.data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load notifications'));
    } finally {
      setLoading(false);
    }
  }, [page]);

  useEffect(() => {
    loadNotifications();
  }, [loadNotifications]);

  const markRead = async (id) => {
    await api.patch(`/notifications/${id}/read`);
    await loadNotifications();
  };

  const markAllRead = async () => {
    await api.patch('/notifications/read-all');
    await loadNotifications();
  };

  return (
    <div className="d-flex flex-column gap-3">
      <div className="d-flex justify-content-between align-items-center">
        <div>
          <h4 className="fw-bold mb-0">Notifications Center</h4>
          <small className="text-muted">Placement drive alerts, interview schedules &amp; offer updates</small>
        </div>
        <button className="btn btn-outline-primary btn-sm d-flex align-items-center gap-1" onClick={markAllRead}>
          <FaCheckDouble /> Mark All Read
        </button>
      </div>

      {error && <div className="alert alert-danger py-2">{error}</div>}

      <div className="portal-card p-3 p-md-4">
        {loading ? (
          <LoadingSpinner />
        ) : pageData.content.length === 0 ? (
          <div className="text-center py-5 text-muted">
            <FaBell size={32} className="mb-2 opacity-50" />
            <div>You are all caught up!</div>
          </div>
        ) : (
          <div className="d-flex flex-column gap-2">
            {pageData.content.map((n) => (
              <div
                key={n.id}
                className={`p-3 rounded-3 border d-flex justify-content-between align-items-start gap-3 ${
                  n.isRead ? 'bg-white' : 'bg-primary-subtle bg-opacity-25 border-primary-subtle'
                }`}
              >
                <div>
                  <div className="d-flex align-items-center gap-2 mb-1">
                    <span className="badge bg-light text-dark border">{n.type}</span>
                    <strong className="text-dark">{n.title}</strong>
                    {n.emailSent && (
                      <span className="badge bg-success-subtle text-success" title="Email notification sent">
                        <FaEnvelope className="me-1" /> Emailed
                      </span>
                    )}
                  </div>
                  <p className="mb-1 small text-secondary">{n.message}</p>
                  <small className="text-muted">{n.createdAt?.replace('T', ' ').slice(0, 19)}</small>
                </div>
                {!n.isRead && (
                  <button className="btn btn-sm btn-outline-primary" onClick={() => markRead(n.id)}>
                    <FaCheck /> Read
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
        <PaginationBar
          page={pageData.page}
          totalPages={pageData.totalPages}
          totalElements={pageData.totalElements}
          size={pageData.size}
          onPageChange={setPage}
        />
      </div>
    </div>
  );
}
