import React from 'react';

const STATUS_CLASS_MAP = {
  // Placement status
  PLACED: 'bg-success-subtle text-success border border-success-subtle',
  UNPLACED: 'bg-warning-subtle text-warning-emphasis border border-warning-subtle',

  // Application statuses
  APPLIED: 'bg-primary-subtle text-primary border border-primary-subtle',
  SHORTLISTED: 'bg-info-subtle text-info-emphasis border border-info-subtle',
  APTITUDE_CLEARED: 'bg-indigo-subtle text-primary border border-primary-subtle',
  TECHNICAL_CLEARED: 'bg-purple-subtle text-dark border',
  HR_CLEARED: 'bg-info-subtle text-info-emphasis border border-info-subtle',
  SELECTED: 'bg-success text-white',
  REJECTED: 'bg-danger-subtle text-danger border border-danger-subtle',

  // Drive statuses
  UPCOMING: 'bg-primary-subtle text-primary border border-primary-subtle',
  ONGOING: 'bg-warning-subtle text-warning-emphasis border border-warning-subtle',
  COMPLETED: 'bg-success-subtle text-success border border-success-subtle',
  CANCELLED: 'bg-secondary-subtle text-secondary',

  // Round & Offer statuses
  PENDING: 'bg-warning-subtle text-warning-emphasis',
  CLEARED: 'bg-success-subtle text-success',
  FAILED: 'bg-danger-subtle text-danger',
  ISSUED: 'bg-primary-subtle text-primary',
  ACCEPTED: 'bg-success text-white',
  DECLINED: 'bg-danger-subtle text-danger',
};

export function StatusBadge({ value }) {
  if (!value) return null;
  const cls = STATUS_CLASS_MAP[value] || 'bg-secondary-subtle text-secondary';
  const label = String(value).replace(/_/g, ' ');
  return (
    <span className={`badge rounded-pill px-2 py-1 fw-semibold ${cls}`} style={{ fontSize: '0.73rem' }}>
      {label}
    </span>
  );
}
