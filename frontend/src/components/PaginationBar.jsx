import React from 'react';

export function PaginationBar({ page, totalPages, totalElements, size, onPageChange }) {
  if (totalElements === 0) return null;
  const start = page * size + 1;
  const end = Math.min((page + 1) * size, totalElements);

  return (
    <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-3 pt-2 border-top">
      <small className="text-muted">
        Showing <strong>{start}</strong> to <strong>{end}</strong> of <strong>{totalElements}</strong> records
      </small>
      <nav aria-label="Table pagination">
        <ul className="pagination pagination-sm mb-0">
          <li className={`page-item ${page === 0 ? 'disabled' : ''}`}>
            <button className="page-link" onClick={() => onPageChange(page - 1)} disabled={page === 0}>
              Previous
            </button>
          </li>
          {Array.from({ length: totalPages }, (_, idx) => idx)
            .filter((idx) => idx === 0 || idx === totalPages - 1 || Math.abs(idx - page) <= 1)
            .map((idx, arrIdx, arr) => (
              <React.Fragment key={idx}>
                {arrIdx > 0 && idx - arr[arrIdx - 1] > 1 && (
                  <li className="page-item disabled">
                    <span className="page-link">...</span>
                  </li>
                )}
                <li className={`page-item ${idx === page ? 'active' : ''}`}>
                  <button className="page-link" onClick={() => onPageChange(idx)}>
                    {idx + 1}
                  </button>
                </li>
              </React.Fragment>
            ))}
          <li className={`page-item ${page + 1 >= totalPages ? 'disabled' : ''}`}>
            <button
              className="page-link"
              onClick={() => onPageChange(page + 1)}
              disabled={page + 1 >= totalPages}
            >
              Next
            </button>
          </li>
        </ul>
      </nav>
    </div>
  );
}
