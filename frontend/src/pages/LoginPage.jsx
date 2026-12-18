import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FaGraduationCap, FaLock, FaSignInAlt, FaUser } from 'react-icons/fa';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage } from '../services/api';

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(identifier, password);
      navigate('/dashboard');
    } catch (err) {
      setError(extractErrorMessage(err, 'Invalid credentials. Please try again.'));
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (email, pass) => {
    setIdentifier(email);
    setPassword(pass);
    setError('');
  };

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center p-3 gradient-brand">
      <div className="container" style={{ maxWidth: 980 }}>
        <div className="row g-0 bg-white rounded-4 overflow-hidden shadow-lg">
          <div className="col-lg-5 gradient-brand text-white p-4 p-md-5 d-flex flex-column justify-content-between">
            <div>
              <div
                className="d-inline-flex align-items-center gap-2 px-3 py-2 rounded-pill mb-4"
                style={{ backgroundColor: 'rgba(255, 255, 255, 0.18)' }}
              >
                <FaGraduationCap size={20} />
                <span className="fw-semibold small">CampusPlace Pro</span>
              </div>
              <h2 className="fw-bold mb-3">Student Placement Record Management System</h2>
              <p className="text-white-50 mb-4">
                Unified engineering placement platform for administrators, placement officers, and graduating students.
              </p>
            </div>
            <div className="bg-white bg-opacity-10 rounded-3 p-3">
              <div className="small fw-semibold mb-2">1-Click Demo Credentials:</div>
              <div className="d-flex flex-wrap gap-2">
                <button
                  type="button"
                  className="btn btn-sm btn-light fw-semibold"
                  onClick={() => fillDemo('admin@college.edu', 'Admin@123')}
                >
                  Admin
                </button>
                <button
                  type="button"
                  className="btn btn-sm btn-light fw-semibold"
                  onClick={() => fillDemo('officer@college.edu', 'Officer@123')}
                >
                  Placement Officer
                </button>
                <button
                  type="button"
                  className="btn btn-sm btn-light fw-semibold"
                  onClick={() => fillDemo('student3@college.edu', 'Student@123')}
                >
                  Student (Unplaced)
                </button>
                <button
                  type="button"
                  className="btn btn-sm btn-light fw-semibold"
                  onClick={() => fillDemo('student2@college.edu', 'Student@123')}
                >
                  Student (Placed)
                </button>
              </div>
            </div>
          </div>

          <div className="col-lg-7 p-4 p-md-5">
            <h3 className="fw-bold mb-1">Welcome Back</h3>
            <p className="text-muted mb-4">Sign in to access your role-based placement dashboard</p>

            {error && <div className="alert alert-danger py-2">{error}</div>}

            <form onSubmit={handleSubmit}>
              <div className="mb-3">
                <label className="form-label fw-semibold">Email or Username / Register No</label>
                <div className="input-group">
                  <span className="input-group-text bg-light">
                    <FaUser className="text-muted" />
                  </span>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="e.g. admin@college.edu or 24CSR001"
                    value={identifier}
                    onChange={(e) => setIdentifier(e.target.value)}
                    required
                  />
                </div>
              </div>

              <div className="mb-4">
                <label className="form-label fw-semibold">Password</label>
                <div className="input-group">
                  <span className="input-group-text bg-light">
                    <FaLock className="text-muted" />
                  </span>
                  <input
                    type="password"
                    className="form-control"
                    placeholder="Enter your password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                  />
                </div>
              </div>

              <button
                type="submit"
                className="btn btn-brand w-100 py-2 rounded-3 d-flex align-items-center justify-content-center gap-2"
                disabled={loading}
              >
                <FaSignInAlt /> {loading ? 'Signing in...' : 'Sign In'}
              </button>
            </form>

            <div className="text-center mt-4 pt-3 border-top">
              <span className="text-muted small">New engineering student? </span>
              <Link to="/register" className="fw-semibold text-decoration-none">
                Create Student Account
              </Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
