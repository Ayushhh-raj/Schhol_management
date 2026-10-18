import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { 
  LayoutDashboard, 
  CalendarDays, 
  BookOpen, 
  Users, 
  UserSquare2, 
  CreditCard, 
  FileSpreadsheet, 
  ClipboardList, 
  GraduationCap, 
  BellRing, 
  LogOut,
  FolderOpen
} from 'lucide-react';

const Sidebar = () => {
  const { role, logout } = useAuth();

  const getLinks = () => {
    switch (role) {
      case 'ROLE_ADMIN':
        return [
          { name: 'Dashboard', path: '/admin', icon: LayoutDashboard },
          { name: 'Classes & Subjects', path: '/classes', icon: BookOpen },
          { name: 'Teachers', path: '/teachers', icon: UserSquare2 },
          { name: 'Students', path: '/students', icon: Users },
          { name: 'Timetable', path: '/timetable', icon: CalendarDays },
          { name: 'Fee Manager', path: '/fees', icon: CreditCard },
          { name: 'Exams & Schedules', path: '/exams', icon: ClipboardList },
          { name: 'Report Cards', path: '/reports', icon: GraduationCap },
          { name: 'Bulletin Board', path: '/notices', icon: BellRing },
        ];
      case 'ROLE_TEACHER':
        return [
          { name: 'Dashboard', path: '/teacher', icon: LayoutDashboard },
          { name: 'Students', path: '/students', icon: Users },
          { name: 'Attendance', path: '/attendance', icon: ClipboardList },
          { name: 'Marks Entry', path: '/marks', icon: GraduationCap },
          { name: 'Assignments', path: '/assignments', icon: FolderOpen },
          { name: 'Timetable', path: '/timetable-view', icon: CalendarDays },
          { name: 'Bulletin Board', path: '/notices-view', icon: BellRing },
        ];
      case 'ROLE_STUDENT':
        return [
          { name: 'Dashboard', path: '/student', icon: LayoutDashboard },
          { name: 'Timetable', path: '/timetable-view', icon: CalendarDays },
          { name: 'Attendance', path: '/attendance-view', icon: ClipboardList },
          { name: 'Assignments', path: '/assignments-view', icon: FolderOpen },
          { name: 'Exam Marks', path: '/marks-view', icon: GraduationCap },
          { name: 'Bulletin Board', path: '/notices-view', icon: BellRing },
        ];
      case 'ROLE_PARENT':
        return [
          { name: 'Dashboard', path: '/parent', icon: LayoutDashboard },
          { name: 'Children Attendance', path: '/attendance-view', icon: ClipboardList },
          { name: 'Exam Marks', path: '/marks-view', icon: GraduationCap },
          { name: 'Fee Bills', path: '/fees-view', icon: CreditCard },
          { name: 'Bulletin Board', path: '/notices-view', icon: BellRing },
        ];
      default:
        return [];
    }
  };

  const links = getLinks();

  return (
    <div style={{
      width: '260px',
      backgroundColor: 'var(--bg-sidebar)',
      borderRight: '1px solid var(--border-glass)',
      display: 'flex',
      flexDirection: 'column',
      height: '100vh',
      flexShrink: 0
    }}>
      {/* Brand logo */}
      <div style={{
        padding: '2rem 1.5rem',
        borderBottom: '1px solid var(--border-glass)',
        display: 'flex',
        alignItems: 'center',
        gap: '0.75rem'
      }}>
        <div style={{
          width: '36px',
          height: '36px',
          borderRadius: '8px',
          background: 'linear-gradient(135deg, var(--primary) 0%, var(--accent-cyan) 100%)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontWeight: 'bold',
          fontSize: '1.2rem',
          color: '#fff'
        }}>R</div>
        <span style={{ fontSize: '1.2rem', fontWeight: 800, tracking: '0.05em', color: '#fff' }}>RESONANCE</span>
      </div>

      {/* Navigation links */}
      <div style={{ flex: 1, overflowY: 'auto', padding: '1.5rem 1rem' }}>
        {links.map((link) => {
          const IconComponent = link.icon;
          return (
            <NavLink
              key={link.name}
              to={link.path}
              style={({ isActive }) => ({
                display: 'flex',
                alignItems: 'center',
                gap: '1rem',
                padding: '0.75rem 1rem',
                borderRadius: '10px',
                color: isActive ? '#fff' : 'var(--text-secondary)',
                backgroundColor: isActive ? 'rgba(99, 102, 241, 0.15)' : 'transparent',
                border: isActive ? '1px solid rgba(99, 102, 241, 0.3)' : '1px solid transparent',
                textDecoration: 'none',
                fontWeight: 500,
                fontSize: '0.95rem',
                marginBottom: '0.5rem',
                transition: 'all 0.2s ease'
              })}
            >
              <IconComponent size={20} />
              <span>{link.name}</span>
            </NavLink>
          );
        })}
      </div>

      {/* Footer logout */}
      <div style={{ padding: '1.5rem', borderTop: '1px solid var(--border-glass)' }}>
        <button
          onClick={logout}
          style={{
            width: '100%',
            display: 'flex',
            alignItems: 'center',
            gap: '1rem',
            padding: '0.75rem 1rem',
            borderRadius: '10px',
            backgroundColor: 'rgba(239, 68, 68, 0.1)',
            border: '1px solid rgba(239, 68, 68, 0.2)',
            color: 'var(--accent-rose)',
            fontWeight: 600,
            fontSize: '0.95rem',
            textAlign: 'left'
          }}
        >
          <LogOut size={20} />
          <span>Sign Out</span>
        </button>
      </div>
    </div>
  );
};

export default Sidebar;
