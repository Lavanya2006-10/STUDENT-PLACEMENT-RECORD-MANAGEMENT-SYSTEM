import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  PointElement,
  LineElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler,
} from 'chart.js';
import { Bar, Doughnut, Line } from 'react-chartjs-2';
import {
  FaAward,
  FaBriefcase,
  FaBuilding,
  FaCalendarCheck,
  FaCheckCircle,
  FaClock,
  FaFilePdf,
  FaPercentage,
  FaUserCheck,
  FaUserGraduate,
  FaUsers,
} from 'react-icons/fa';
import { useAuth } from '../context/AuthContext';
import api, { extractErrorMessage } from '../services/api';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { StatusBadge } from '../components/StatusBadge';

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  PointElement,
  LineElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

export function DashboardPage() {
  const { isStaff, isStudent } = useAuth();
  const [summary, setSummary] = useState(null);
  const [studentData, setStudentData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError('');
      try {
        const dashRes = await api.get('/analytics/dashboard');
        setSummary(dashRes.data);

        if (isStudent) {
          const [profileRes, drivesRes, appsRes, interviewsRes, resultsRes, notifRes] = await Promise.all([
            api.get('/students/me'),
            api.get('/drives?size=50'),
            api.get('/applications/my'),
            api.get('/interviews/my'),
            api.get('/results/my'),
            api.get('/notifications?size=5'),
          ]);
          setStudentData({
            profile: profileRes.data,
            drives: drivesRes.data.content || [],
            applications: appsRes.data || [],
            interviews: interviewsRes.data || [],
            results: resultsRes.data || [],
            notifications: notifRes.data.content || [],
          });
        }
      } catch (err) {
        setError(extractErrorMessage(err, 'Failed to load dashboard data'));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [isStudent]);

  if (loading) return <LoadingSpinner label="Loading placement analytics..." />;
  if (error) return <div className="alert alert-danger">{error}</div>;

  if (isStudent && studentData) {
    const { profile, drives, applications, interviews, results, notifications } = studentData;
    const eligibleDrives = drives.filter((d) => d.eligible);
    const upcomingInterviews = interviews.filter((i) => i.result === 'PENDING');

    return (
      <div className="d-flex flex-column gap-4">
        <div className="gradient-brand text-white rounded-4 p-4 shadow-sm d-flex flex-wrap justify-content-between align-items-center gap-3">
          <div>
            <span
              className="badge mb-2"
              style={{ backgroundColor: 'rgba(255, 255, 255, 0.2)' }}
            >
              {profile.registerNumber} • {profile.departmentCode} • Batch {profile.graduationYear}
            </span>
            <h3 className="fw-bold mb-1">Welcome, {profile.name}</h3>
            <p className="mb-0 text-white-50">
              CGPA: <strong className="text-white">{profile.cgpa}</strong> | Backlogs:{' '}
              <strong className="text-white">{profile.backlogCount}</strong> | Status:{' '}
              <strong className="text-white">{profile.placementStatus}</strong>
            </p>
          </div>
          <div className="d-flex gap-2 flex-wrap">
            <Link to="/drives" className="btn btn-light fw-semibold">
              Explore Eligible Drives
            </Link>
            <Link to="/student/profile" className="btn btn-outline-light fw-semibold">
              Manage Resume
            </Link>
          </div>
        </div>

        <div className="row g-3">
          <div className="col-sm-6 col-xl-3">
            <div className="kpi-card d-flex align-items-center gap-3">
              <div className="kpi-icon-box bg-primary-subtle text-primary">
                <FaBriefcase />
              </div>
              <div>
                <div className="text-muted small">Eligible Drives</div>
                <div className="fs-4 fw-bold">{eligibleDrives.length}</div>
              </div>
            </div>
          </div>
          <div className="col-sm-6 col-xl-3">
            <div className="kpi-card d-flex align-items-center gap-3">
              <div className="kpi-icon-box bg-info-subtle text-info">
                <FaCheckCircle />
              </div>
              <div>
                <div className="text-muted small">My Applications</div>
                <div className="fs-4 fw-bold">{applications.length}</div>
              </div>
            </div>
          </div>
          <div className="col-sm-6 col-xl-3">
            <div className="kpi-card d-flex align-items-center gap-3">
              <div className="kpi-icon-box bg-warning-subtle text-warning-emphasis">
                <FaCalendarCheck />
              </div>
              <div>
                <div className="text-muted small">Pending Interviews</div>
                <div className="fs-4 fw-bold">{upcomingInterviews.length}</div>
              </div>
            </div>
          </div>
          <div className="col-sm-6 col-xl-3">
            <div className="kpi-card d-flex align-items-center gap-3">
              <div className="kpi-icon-box bg-success-subtle text-success">
                <FaAward />
              </div>
              <div>
                <div className="text-muted small">Job Offers</div>
                <div className="fs-4 fw-bold">{results.length}</div>
              </div>
            </div>
          </div>
        </div>

        <div className="row g-4">
          <div className="col-lg-7">
            <div className="portal-card p-3 p-md-4 h-100">
              <div className="d-flex justify-content-between align-items-center mb-3">
                <h5 className="fw-bold mb-0">Eligible Placement Opportunities</h5>
                <Link to="/drives" className="btn btn-sm btn-outline-primary">
                  View All
                </Link>
              </div>
              {eligibleDrives.length === 0 ? (
                <p className="text-muted mb-0">No eligible active drives at this time.</p>
              ) : (
                <div className="table-responsive">
                  <table className="table table-modern mb-0">
                    <thead>
                      <tr>
                        <th>Company &amp; Role</th>
                        <th>Package</th>
                        <th>Drive Date</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {eligibleDrives.slice(0, 5).map((d) => (
                        <tr key={d.id}>
                          <td>
                            <div className="fw-semibold">{d.company.name}</div>
                            <small className="text-muted">{d.company.jobRole}</small>
                          </td>
                          <td className="fw-semibold text-primary">{d.company.salaryPackageLpa} LPA</td>
                          <td>{d.driveDate}</td>
                          <td>
                            {d.alreadyApplied ? (
                              <StatusBadge value={d.myApplicationStatus} />
                            ) : (
                              <span className="badge bg-success-subtle text-success">Eligible to Apply</span>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>

          <div className="col-lg-5">
            <div className="portal-card p-3 p-md-4 h-100">
              <div className="d-flex justify-content-between align-items-center mb-3">
                <h5 className="fw-bold mb-0">Recent Notifications</h5>
                <Link to="/notifications" className="btn btn-sm btn-outline-primary">
                  All
                </Link>
              </div>
              {notifications.length === 0 ? (
                <p className="text-muted mb-0">No notifications yet.</p>
              ) : (
                <div className="d-flex flex-column gap-2">
                  {notifications.map((n) => (
                    <div key={n.id} className="p-2 rounded-3 border bg-light-subtle">
                      <div className="d-flex justify-content-between">
                        <strong className="small">{n.title}</strong>
                        {!n.isRead && <span className="badge bg-primary">New</span>}
                      </div>
                      <div className="text-muted small">{n.message}</div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Admin & Placement Officer Dashboard
  if (!isStaff || !summary) return null;

  const deptLabels = summary.departmentStats.map((d) => d.departmentCode);
  const deptChartData = {
    labels: deptLabels,
    datasets: [
      {
        label: 'Total Students',
        data: summary.departmentStats.map((d) => d.totalStudents),
        backgroundColor: 'rgba(37, 99, 235, 0.78)',
        borderRadius: 6,
      },
      {
        label: 'Placed Students',
        data: summary.departmentStats.map((d) => d.placedStudents),
        backgroundColor: 'rgba(124, 58, 237, 0.85)',
        borderRadius: 6,
      },
    ],
  };

  const yearlyChartData = {
    labels: summary.yearlyStats.map((y) => y.academicYear),
    datasets: [
      {
        label: 'Total Offers',
        data: summary.yearlyStats.map((y) => y.offersCount),
        borderColor: '#2563eb',
        backgroundColor: 'rgba(37, 99, 235, 0.16)',
        fill: true,
        tension: 0.35,
      },
      {
        label: 'Highest Package (LPA)',
        data: summary.yearlyStats.map((y) => Number(y.highestPackageLpa)),
        borderColor: '#7c3aed',
        backgroundColor: 'rgba(124, 58, 237, 0.14)',
        fill: false,
        tension: 0.35,
      },
    ],
  };

  const pipelineEntries = Object.entries(summary.applicationPipeline || {});
  const pipelineChartData = {
    labels: pipelineEntries.map(([k]) => k.replace(/_/g, ' ')),
    datasets: [
      {
        data: pipelineEntries.map(([, v]) => v),
        backgroundColor: ['#3b82f6', '#06b6d4', '#6366f1', '#8b5cf6', '#a855f7', '#10b981', '#ef4444'],
        borderWidth: 1,
      },
    ],
  };

  const kpis = [
    { label: 'Total Registered Students', value: summary.totalStudents, icon: <FaUsers />, color: 'primary' },
    { label: 'Eligible Students', value: summary.eligibleStudents, icon: <FaUserCheck />, color: 'info' },
    { label: 'Placed Students', value: summary.placedStudents, icon: <FaUserGraduate />, color: 'success' },
    { label: 'Unplaced Students', value: summary.unplacedStudents, icon: <FaClock />, color: 'warning' },
    { label: 'Total Companies', value: summary.totalCompanies, icon: <FaBuilding />, color: 'secondary' },
    { label: 'Total Job Offers', value: summary.totalOffers, icon: <FaAward />, color: 'primary' },
    { label: 'Placement Rate', value: `${summary.placementPercentage}%`, icon: <FaPercentage />, color: 'success' },
    { label: 'Highest / Avg Package', value: `${summary.highestPackageLpa} / ${summary.averagePackageLpa} LPA`, icon: <FaFilePdf />, color: 'info' },
  ];

  return (
    <div className="d-flex flex-column gap-4">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
          <h4 className="fw-bold mb-0">Placement Analytics Overview</h4>
          <small className="text-muted">Real-time campus recruitment KPIs, department trends &amp; drive activity</small>
        </div>
        <div className="d-flex gap-2">
          <Link to="/reports" className="btn btn-outline-primary btn-sm">
            Detailed Reports &amp; Exports
          </Link>
          <Link to="/drives" className="btn btn-brand btn-sm">
            + Manage Drives
          </Link>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="row g-3">
        {kpis.map((k) => (
          <div className="col-sm-6 col-lg-3" key={k.label}>
            <div className="kpi-card d-flex align-items-center gap-3 h-100">
              <div className={`kpi-icon-box bg-${k.color}-subtle text-${k.color}`}>{k.icon}</div>
              <div className="min-w-0">
                <div className="text-muted small text-truncate">{k.label}</div>
                <div className="fs-5 fw-bold text-dark">{k.value}</div>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Charts */}
      <div className="row g-4">
        <div className="col-lg-7">
          <div className="portal-card p-3 p-md-4 h-100">
            <h6 className="fw-bold mb-3">Department-wise Placement Statistics</h6>
            <div style={{ height: 290 }}>
              <Bar
                data={deptChartData}
                options={{ responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'top' } } }}
              />
            </div>
          </div>
        </div>
        <div className="col-lg-5">
          <div className="portal-card p-3 p-md-4 h-100">
            <h6 className="fw-bold mb-3">Application Pipeline Breakdown</h6>
            <div style={{ height: 290 }}>
              <Doughnut
                data={pipelineChartData}
                options={{ responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'right' } } }}
              />
            </div>
          </div>
        </div>
      </div>

      <div className="row g-4">
        <div className="col-lg-6">
          <div className="portal-card p-3 p-md-4 h-100">
            <h6 className="fw-bold mb-3">Academic Year-wise Placement Trend</h6>
            <div style={{ height: 260 }}>
              <Line
                data={yearlyChartData}
                options={{ responsive: true, maintainAspectRatio: false }}
              />
            </div>
          </div>
        </div>

        <div className="col-lg-6">
          <div className="portal-card p-3 p-md-4 h-100">
            <h6 className="fw-bold mb-3">Recent Placement Activities</h6>
            <div className="d-flex flex-column gap-2" style={{ maxHeight: 260, overflowY: 'auto' }}>
              {summary.recentActivities.map((act, idx) => (
                <div key={idx} className="d-flex justify-content-between align-items-start p-2 rounded-3 bg-light">
                  <div>
                    <div className="fw-semibold small">{act.title}</div>
                    <div className="text-muted" style={{ fontSize: '0.78rem' }}>
                      {act.subtitle}
                    </div>
                  </div>
                  <StatusBadge value={act.status} />
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Department-wise Summary Table */}
      <div className="portal-card p-3 p-md-4">
        <h6 className="fw-bold mb-3">Department-wise Placement Summary</h6>
        <div className="table-responsive">
          <table className="table table-modern table-hover mb-0">
            <thead>
              <tr>
                <th>Department</th>
                <th>Total</th>
                <th>Eligible</th>
                <th>Placed</th>
                <th>Unplaced</th>
                <th>Placement %</th>
                <th>Offers</th>
                <th>Avg LPA</th>
                <th>Highest LPA</th>
              </tr>
            </thead>
            <tbody>
              {summary.departmentStats.map((d) => (
                <tr key={d.departmentId}>
                  <td>
                    <span className="fw-semibold text-primary">{d.departmentCode}</span>{' '}
                    <small className="text-muted">({d.departmentName})</small>
                  </td>
                  <td>{d.totalStudents}</td>
                  <td>{d.eligibleStudents}</td>
                  <td className="text-success fw-semibold">{d.placedStudents}</td>
                  <td className="text-warning-emphasis">{d.unplacedStudents}</td>
                  <td>
                    <span className="badge bg-primary-subtle text-primary">{d.placementPercentage}%</span>
                  </td>
                  <td>{d.totalOffers}</td>
                  <td>{d.averagePackageLpa}</td>
                  <td className="fw-semibold">{d.highestPackageLpa}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
