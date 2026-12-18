import React, { useEffect, useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  FaBars,
  FaBell,
  FaBriefcase,
  FaBuilding,
  FaChartBar,
  FaClipboardList,
  FaGraduationCap,
  FaHistory,
  FaSignOutAlt,
  FaTachometerAlt,
  FaUserCircle,
  FaUserGraduate,
  FaUserShield,
} from 'react-icons/fa';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

export function AppLayout() {
  const { user, isAdmin, isStaff, isStudent, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  const loadUnread = () => {
    api
      .get('/notifications/unread-count')
      .then((res) => setUnreadCount(res.data.unreadCount || 0))
      .catch(() => {});
  };

  useEffect(() => {
    loadUnread();
    const timer = setInterval(loadUnread, 30000);
    return () => clearInterval(timer);
  }, []);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const navItems = isStaff
    ? [
        { to: '/dashboard', label: 'Dashboard', icon: <FaTachometerAlt /> },
        { to: '/students', label: 'Students', icon: <FaUserGraduate /> },
        { to: '/companies', label: 'Companies', icon: <FaBuilding /> },
        { to: '/drives', label: 'Placement Drives', icon: <FaBriefcase /> },
        { to: '/applications', label: 'Applications & Rounds', icon: <FaClipboardList /> },
        { to: '/reports', label: 'Reports & Offers', icon: <FaChartBar /> },
        ...(isAdmin ? [{ to: '/admin', label: 'Users & Audit Logs', icon: <FaUserShield /> }] : []),
        { to: '/notifications', label: 'Notifications', icon: <FaBell /> },
      ]
    : [
        { to: '/dashboard', label: 'Student Dashboard', icon: <FaTachometerAlt /> },
        { to: '/student/profile', label: 'My Profile & Resume', icon: <FaUserCircle /> },
        { to: '/drives', label: 'Placement Drives', icon: <FaBriefcase /> },
        { to: '/companies', label: 'Companies & Eligibility', icon: <FaBuilding /> },
        { to: '/student/applications', label: 'Applications & Offers', icon: <FaHistory /> },
        { to: '/notifications', label: 'Notifications', icon: <FaBell /> },
      ];

  const roleLabel =
    user?.role === 'ADMIN'
      ? 'Administrator'
      : user?.role === 'PLACEMENT_OFFICER'
      ? 'Placement Officer'
      : 'Student';

  return (
    <div className="app-shell">
      <div
        className={`sidebar-backdrop ${sidebarOpen ? 'show' : ''}`}
        onClick={() => setSidebarOpen(false)}
      />
      <aside className={`app-sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="p-3 border-bottom border-white border-opacity-10 d-flex align-items-center gap-2">
          <div className="p-2 rounded-3 bg-white bg-opacity-10 text-white">
            <FaGraduationCap size={22} />
          </div>
          <div>
            <div className="fw-bold text-white brand-font" style={{ lineHeight: 1.1 }}>
              CampusPlace Pro
            </div>
            <small className="text-white-50" style={{ fontSize: '0.72rem' }}>
              Placement Cell Portal
            </small>
          </div>
        </div>

        <nav className="flex-grow-1 py-3 overflow-auto">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={() => setSidebarOpen(false)}
              className={({ isActive }) => `nav-link-item ${isActive ? 'active' : ''}`}
            >
              <span className="fs-6">{item.icon}</span>
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="p-3 border-top border-white border-opacity-10">
          <div className="d-flex align-items-center gap-2 mb-3">
            <div className="avatar-circle" style={{ width: 36, height: 36 }}>
              {(user?.fullName || 'U')[0].toUpperCase()}
            </div>
            <div className="overflow-hidden">
              <div className="text-white fw-semibold text-truncate" style={{ fontSize: '0.85rem' }}>
                {user?.fullName}
              </div>
              <span className="badge bg-light text-dark" style={{ fontSize: '0.68rem' }}>
                {roleLabel}
              </span>
            </div>
          </div>
          <button
            className="btn btn-outline-light btn-sm w-100 d-flex align-items-center justify-content-center gap-2"
            onClick={handleLogout}
          >
            <FaSignOutAlt /> Sign Out
          </button>
        </div>
      </aside>

      <div className="app-main">
        <header className="app-topbar d-flex align-items-center justify-content-between gap-3">
          <div className="d-flex align-items-center gap-2">
            <button
              className="btn btn-light d-lg-none border"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open navigation"
            >
              <FaBars />
            </button>
            <div>
              <h6 className="mb-0 fw-bold text-dark">
                Engineering College Training &amp; Placement Portal
              </h6>
              <small className="text-muted d-none d-sm-inline">
                {isStudent ? 'Track eligibility, drives, interviews & offers' : 'Manage students, recruiters, drives & analytics'}
              </small>
            </div>
          </div>

          <div className="d-flex align-items-center gap-2">
            <button
              className="btn btn-light position-relative border rounded-pill px-3"
              onClick={() => navigate('/notifications')}
              title="Notifications"
            >
              <FaBell className="text-primary" />
              {unreadCount > 0 && (
                <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                  {unreadCount}
                </span>
              )}
            </button>
            <span className="badge rounded-pill text-bg-primary px-3 py-2 d-none d-md-inline-flex align-items-center gap-1">
              {roleLabel}
            </span>
          </div>
        </header>

        <main className="p-3 p-md-4 flex-grow-1">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
