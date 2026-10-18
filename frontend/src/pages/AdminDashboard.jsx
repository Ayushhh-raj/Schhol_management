import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { 
  Users, 
  GraduationCap, 
  BookOpen, 
  CreditCard, 
  Calendar,
  AlertTriangle,
  FileText
} from 'lucide-react';
import { AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [notices, setNotices] = useState([]);

  // Mock trend data for UI visuals
  const chartData = [
    { name: 'Jan', Collections: 4000, Outstanding: 2400 },
    { name: 'Feb', Collections: 3000, Outstanding: 1398 },
    { name: 'Mar', Collections: 2000, Outstanding: 9800 },
    { name: 'Apr', Collections: 2780, Outstanding: 3908 },
    { name: 'May', Collections: 1890, Outstanding: 4800 },
    { name: 'Jun', Collections: 2390, Outstanding: 3800 },
    { name: 'Jul', Collections: 3490, Outstanding: 4300 },
  ];

  useEffect(() => {
    const loadDashboardData = async () => {
      try {
        const response = await api.get('/dashboard/admin');
        setStats(response.data.data);

        // Fetch active notices
        const noticesResponse = await api.get('/notices/active');
        setNotices(noticesResponse.data.data);
      } catch (e) {
        console.error("Failed to load dashboard metrics", e);
      } finally {
        setLoading(false);
      }
    };
    loadDashboardData();
  }, []);

  if (loading) {
    return (
      <div className="app-container" style={{ justifyContent: 'center', alignItems: 'center' }}>
        <p style={{ fontSize: '1.2rem' }}>Loading Dashboard Metrics...</p>
      </div>
    );
  }

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Administrative Dashboard" />
        <div className="page-container">
          {/* Quick Metrics Grid */}
          <div className="dashboard-grid">
            {/* Students */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>
                <GraduationCap size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Total Students</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{stats?.totalStudents}</h3>
              </div>
            </div>

            {/* Teachers */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(6, 182, 212, 0.15)', color: 'var(--accent-cyan)' }}>
                <Users size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Total Teachers</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{stats?.totalTeachers}</h3>
              </div>
            </div>

            {/* Classes */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(245, 158, 11, 0.15)', color: 'var(--accent-amber)' }}>
                <BookOpen size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Total Classes</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{stats?.totalClasses}</h3>
              </div>
            </div>

            {/* Total Collected */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(16, 185, 129, 0.15)', color: 'var(--accent-emerald)' }}>
                <CreditCard size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Collections</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>${stats?.totalFeeCollected?.toLocaleString()}</h3>
              </div>
            </div>
          </div>

          {/* Aggregates Section */}
          <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '1.5rem', marginBottom: '2rem' }}>
            {/* Financial chart */}
            <div className="glass-card">
              <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1.5rem' }}>Financial Performance & Collections</h3>
              <div style={{ width: '100%', height: '300px' }}>
                <ResponsiveContainer width="100%" height="100%">
                  <AreaChart data={chartData} margin={{ top: 10, right: 30, left: 0, bottom: 0 }}>
                    <defs>
                      <linearGradient id="colorColl" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor="var(--accent-emerald)" stopOpacity={0.3}/>
                        <stop offset="95%" stopColor="var(--accent-emerald)" stopOpacity={0}/>
                      </linearGradient>
                      <linearGradient id="colorOut" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="5%" stopColor="var(--accent-rose)" stopOpacity={0.3}/>
                        <stop offset="95%" stopColor="var(--accent-rose)" stopOpacity={0}/>
                      </linearGradient>
                    </defs>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.05)" />
                    <XAxis dataKey="name" stroke="var(--text-muted)" />
                    <YAxis stroke="var(--text-muted)" />
                    <Tooltip contentStyle={{ backgroundColor: '#111827', border: '1px solid var(--border-glass)', borderRadius: '8px' }} />
                    <Area type="monotone" dataKey="Collections" stroke="var(--accent-emerald)" fillOpacity={1} fill="url(#colorColl)" />
                    <Area type="monotone" dataKey="Outstanding" stroke="var(--accent-rose)" fillOpacity={1} fill="url(#colorOut)" />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            </div>

            {/* Attendance metrics */}
            <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              <h3 style={{ fontSize: '1.1rem', fontWeight: 600 }}>Daily Attendance Summary</h3>
              
              {/* Student Attendance */}
              <div style={{ flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                  <span style={{ fontSize: '0.9rem', color: 'var(--text-secondary)' }}>Student Attendance</span>
                  <span style={{ fontSize: '0.9rem', fontWeight: 700, color: 'var(--accent-emerald)' }}>
                    {stats?.todayStudentAttendancePercentage}%
                  </span>
                </div>
                <div style={{ width: '100%', height: '8px', backgroundColor: 'rgba(255,255,255,0.05)', borderRadius: '4px', overflow: 'hidden' }}>
                  <div style={{ width: `${stats?.todayStudentAttendancePercentage}%`, height: '100%', backgroundColor: 'var(--accent-emerald)', borderRadius: '4px' }} />
                </div>
              </div>

              {/* Teacher Attendance */}
              <div style={{ flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                  <span style={{ fontSize: '0.9rem', color: 'var(--text-secondary)' }}>Teacher Attendance</span>
                  <span style={{ fontSize: '0.9rem', fontWeight: 700, color: 'var(--primary)' }}>
                    {stats?.todayTeacherAttendancePercentage}%
                  </span>
                </div>
                <div style={{ width: '100%', height: '8px', backgroundColor: 'rgba(255,255,255,0.05)', borderRadius: '4px', overflow: 'hidden' }}>
                  <div style={{ width: `${stats?.todayTeacherAttendancePercentage}%`, height: '100%', backgroundColor: 'var(--primary)', borderRadius: '4px' }} />
                </div>
              </div>

              {/* Outstanding Balance */}
              <div style={{ padding: '1rem', borderRadius: '10px', backgroundColor: 'rgba(239, 68, 68, 0.05)', border: '1px solid rgba(239, 68, 68, 0.1)', display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                <AlertTriangle color="var(--accent-rose)" size={20} />
                <div>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', display: 'block' }}>Outstanding Dues</span>
                  <span style={{ fontSize: '1.1rem', fontWeight: 700, color: 'var(--accent-rose)' }}>
                    ${stats?.totalOutstandingFee?.toLocaleString()}
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Bulletin Board Widget */}
          <div className="glass-card">
            <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1.25rem' }}>Recent Board Announcements</h3>
            {notices.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>No announcements published.</p>
            ) : (
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1rem' }}>
                {notices.slice(0, 3).map((notice) => (
                  <div 
                    key={notice.id} 
                    style={{
                      padding: '1rem',
                      borderRadius: '10px',
                      border: '1px solid var(--border-glass)',
                      backgroundColor: 'rgba(255,255,255,0.02)'
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                      <span className="badge badge-info">{notice.priority}</span>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{notice.noticeDate}</span>
                    </div>
                    <h4 style={{ fontSize: '0.95rem', fontWeight: 600, color: '#fff', marginBottom: '0.25rem' }}>{notice.title}</h4>
                    <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>{notice.description}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
export { AdminDashboard };
