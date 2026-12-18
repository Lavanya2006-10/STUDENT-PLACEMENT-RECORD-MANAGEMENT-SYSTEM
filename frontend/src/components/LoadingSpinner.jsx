import React from 'react';

export function LoadingSpinner({ label = 'Loading data...' }) {
  return (
    <div className="d-flex flex-column align-items-center justify-content-center py-5 text-muted">
      <div className="spinner-border text-primary mb-2" role="status" />
      <small className="fw-medium">{label}</small>
    </div>
  );
}
