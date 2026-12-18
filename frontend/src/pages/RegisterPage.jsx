import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { FaGraduationCap, FaUserPlus } from 'react-icons/fa';
import { useAuth } from '../context/AuthContext';
import api, { extractErrorMessage } from '../services/api';

export function RegisterPage() {
  const { registerStudent } = useAuth();
  const navigate = useNavigate();
  const [departments, setDepartments] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const [form, setForm] = useState({
    registerNumber: '',
    name: '',
    email: '',
    password: '',
    phone: '',
    departmentId: '',
    yearOfStudy: 4,
    cgpa: '8.00',
    tenthPercentage: '90.00',
    twelfthPercentage: '88.00',
    backlogCount: 0,
    graduationYear: 2027,
    skills: '',
  });

  useEffect(() => {
    api.get('/departments').then((res) => {
      setDepartments(res.data);
      if (res.data.length > 0) {
        setForm((prev) => ({ ...prev, departmentId: res.data[0].id }));
      }
    });
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await registerStudent({
        ...form,
        departmentId: Number(form.departmentId),
        yearOfStudy: Number(form.yearOfStudy),
        cgpa: Number(form.cgpa),
        tenthPercentage: Number(form.tenthPercentage),
        twelfthPercentage: Number(form.twelfthPercentage),
        backlogCount: Number(form.backlogCount),
        graduationYear: Number(form.graduationYear),
      });
      navigate('/dashboard');
    } catch (err) {
      setError(extractErrorMessage(err, 'Registration failed'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-vh-100 d-flex align-items-center justify-content-center p-3 gradient-brand">
      <div className="container" style={{ maxWidth: 860 }}>
        <div className="bg-white rounded-4 shadow-lg p-4 p-md-5">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <div className="d-flex align-items-center gap-2">
              <div className="p-2 rounded-3 gradient-brand text-white">
                <FaGraduationCap size={22} />
              </div>
              <div>
                <h4 className="fw-bold mb-0">Student Placement Registration</h4>
                <small className="text-muted">Register with your college register number</small>
              </div>
            </div>
            <Link to="/login" className="btn btn-outline-primary btn-sm">
              Back to Login
            </Link>
          </div>

          {error && <div className="alert alert-danger py-2">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="row g-3">
              <div className="col-md-4">
                <label className="form-label fw-semibold small">Register Number *</label>
                <input
                  name="registerNumber"
                  className="form-control"
                  placeholder="e.g. 24CSR045"
                  value={form.registerNumber}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-4">
                <label className="form-label fw-semibold small">Full Name *</label>
                <input
                  name="name"
                  className="form-control"
                  value={form.name}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-4">
                <label className="form-label fw-semibold small">College Email *</label>
                <input
                  name="email"
                  type="email"
                  className="form-control"
                  value={form.email}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="col-md-4">
                <label className="form-label fw-semibold small">Password *</label>
                <input
                  name="password"
                  type="password"
                  minLength={6}
                  className="form-control"
                  value={form.password}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-4">
                <label className="form-label fw-semibold small">Phone Number *</label>
                <input
                  name="phone"
                  className="form-control"
                  value={form.phone}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-4">
                <label className="form-label fw-semibold small">Department *</label>
                <select
                  name="departmentId"
                  className="form-select"
                  value={form.departmentId}
                  onChange={handleChange}
                  required
                >
                  {departments.map((d) => (
                    <option key={d.id} value={d.id}>
                      {d.code} - {d.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="col-md-2">
                <label className="form-label fw-semibold small">Year *</label>
                <input
                  name="yearOfStudy"
                  type="number"
                  min={1}
                  max={5}
                  className="form-control"
                  value={form.yearOfStudy}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-2">
                <label className="form-label fw-semibold small">CGPA *</label>
                <input
                  name="cgpa"
                  type="number"
                  step="0.01"
                  min={0}
                  max={10}
                  className="form-control"
                  value={form.cgpa}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-2">
                <label className="form-label fw-semibold small">10th % *</label>
                <input
                  name="tenthPercentage"
                  type="number"
                  step="0.01"
                  min={0}
                  max={100}
                  className="form-control"
                  value={form.tenthPercentage}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-2">
                <label className="form-label fw-semibold small">12th % *</label>
                <input
                  name="twelfthPercentage"
                  type="number"
                  step="0.01"
                  min={0}
                  max={100}
                  className="form-control"
                  value={form.twelfthPercentage}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-2">
                <label className="form-label fw-semibold small">Backlogs *</label>
                <input
                  name="backlogCount"
                  type="number"
                  min={0}
                  max={30}
                  className="form-control"
                  value={form.backlogCount}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="col-md-2">
                <label className="form-label fw-semibold small">Batch Year *</label>
                <input
                  name="graduationYear"
                  type="number"
                  min={2020}
                  max={2035}
                  className="form-control"
                  value={form.graduationYear}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="col-12">
                <label className="form-label fw-semibold small">Technical Skills</label>
                <input
                  name="skills"
                  className="form-control"
                  placeholder="e.g. Java, Spring Boot, React, MySQL, Python"
                  value={form.skills}
                  onChange={handleChange}
                />
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-brand w-100 mt-4 py-2 d-flex align-items-center justify-content-center gap-2"
              disabled={loading}
            >
              <FaUserPlus /> {loading ? 'Creating Account...' : 'Register & Sign In'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
