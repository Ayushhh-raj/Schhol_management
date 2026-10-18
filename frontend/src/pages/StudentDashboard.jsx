import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { 
  User, 
  BookOpen, 
  Calendar, 
  CreditCard, 
  FileText, 
  Bell,
  Award,
  Download
} from 'lucide-react';

const StudentDashboard = () => {
  const [profile, setProfile] = useState(null);
  const [attendanceStats, setAttendanceStats] = useState(null);
  const [attendanceReport, setAttendanceReport] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [fees, setFees] = useState([]);
  const [reportCards, setReportCards] = useState([]);
  const [notices, setNotices] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchStudentData = async () => {
      try {
        // 1. Fetch Student Profile
        const profileResponse = await api.get('/students/profile');
        const student = profileResponse.data.data;
        setProfile(student);

        if (student) {
          const studentId = student.id;

          // 2. Fetch Attendance Statistics
          const attStatsResponse = await api.get(`/attendance/student/${studentId}/percentage`);
          setAttendanceStats(attStatsResponse.data.data);

          // 3. Fetch Attendance Report (last 30 days)
          const todayStr = new Date().toISOString().split('T')[0];
          const pastDate = new Date();
          pastDate.setDate(pastDate.getDate() - 30);
          const pastDateStr = pastDate.toISOString().split('T')[0];
          
          const attReportResponse = await api.get(`/attendance/student/${studentId}/report?startDate=${pastDateStr}&endDate=${todayStr}`);
          setAttendanceReport(attReportResponse.data.data || []);

          // 4. Fetch Homework / Assignments
          if (student.schoolClass?.id && student.section?.id) {
            const assignResponse = await api.get(`/assignments/class/${student.schoolClass.id}/section/${student.section.id}`);
            setAssignments(assignResponse.data.data || []);
          }

          // 5. Fetch Fees Invoices
          const feesResponse = await api.get(`/fees/student/${studentId}`);
          setFees(feesResponse.data.data || []);

          // 6. Fetch Exam Report Cards
          const reportCardsResponse = await api.get(`/report-cards/student/${studentId}`);
          setReportCards(reportCardsResponse.data.data || []);
        }

        // 7. Fetch active announcements
        const noticesResponse = await api.get('/notices/active');
        setNotices(noticesResponse.data.data || []);

      } catch (e) {
        console.error("Failed to load student dashboard info", e);
      } finally {
        setLoading(false);
      }
    };
    fetchStudentData();
  }, []);

  const handleDownloadPdf = (reportCardId, examName) => {
    window.open(`http://localhost:8080/api/v1/report-cards/${reportCardId}/pdf`, '_blank');
  };

  const handleDownloadAssignment = (filePath) => {
    if (!filePath) return;
    window.open(`http://localhost:8080/${filePath}`, '_blank');
  };

  if (loading) {
    return (
      <div className="app-container" style={{ justifyContent: 'center', alignItems: 'center' }}>
        <p style={{ fontSize: '1.2rem', color: 'var(--text-secondary)' }}>Loading Student Profile & Metrics...</p>
      </div>
    );
  }

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Student Portal Dashboard" />
        <div className="page-container" style={{ overflowY: 'auto' }}>
          
          {/* Hero Profile Summary */}
          <div className="glass-card" style={{ display: 'flex', alignItems: 'center', gap: '2rem', marginBottom: '2rem', padding: '2rem' }}>
            <div style={{
              width: '80px',
              height: '80px',
              borderRadius: '50%',
              background: 'linear-gradient(135deg, var(--primary) 0%, var(--accent-cyan) 100%)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              color: '#fff',
              fontSize: '2rem',
              fontWeight: 700,
              boxShadow: '0 8px 24px rgba(99, 102, 241, 0.4)'
            }}>
              {profile?.firstName?.charAt(0)}{profile?.lastName?.charAt(0)}
            </div>
            <div>
              <h2 style={{ fontSize: '1.75rem', fontWeight: 800, color: '#fff', marginBottom: '0.25rem' }}>
                {profile?.firstName} {profile?.lastName}
              </h2>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem' }}>
                Class: <strong style={{ color: '#fff' }}>{profile?.className || 'N/A'}</strong> | Section: <strong style={{ color: '#fff' }}>{profile?.sectionName || 'N/A'}</strong> | Roll Number: {profile?.rollNumber}
              </p>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem', marginTop: '0.25rem' }}>
                Admission Number: {profile?.admissionNumber} | Email: {profile?.email}
              </p>
            </div>
          </div>

          {/* Quick Stats Grid */}
          <div className="dashboard-grid">
            {/* Attendance percentage */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(16, 185, 129, 0.15)', color: 'var(--accent-emerald)' }}>
                <Calendar size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Attendance Rate</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>
                  {attendanceStats?.attendancePercentage != null ? `${attendanceStats.attendancePercentage}%` : '100%'}
                </h3>
              </div>
            </div>

            {/* Outstanding Fees count */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(239, 68, 68, 0.15)', color: 'var(--accent-rose)' }}>
                <CreditCard size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Pending Dues</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>
                  ${fees.filter(f => f.status !== 'PAID').reduce((acc, curr) => acc + curr.pendingAmount, 0).toFixed(2)}
                </h3>
              </div>
            </div>

            {/* Total homework items */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>
                <BookOpen size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Homework Assigned</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{assignments.length}</h3>
              </div>
            </div>

            {/* Latest Grade */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(245, 158, 11, 0.15)', color: 'var(--accent-amber)' }}>
                <Award size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Latest Grade</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>
                  {reportCards.length > 0 ? reportCards[0].grade : 'N/A'}
                </h3>
              </div>
            </div>
          </div>

          {/* Section Row 1 */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '1.5rem', marginBottom: '2rem' }}>
            
            {/* Homework / Assignments */}
            <div className="glass-card">
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Active Assignments & Homework</h3>
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Title</th>
                      <th>Subject</th>
                      <th>Due Date</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {assignments.map(asg => (
                      <tr key={asg.id}>
                        <td>{asg.title}</td>
                        <td>{asg.subjectName}</td>
                        <td>{asg.submissionDate}</td>
                        <td>
                          {asg.filePath ? (
                            <button 
                              className="btn-secondary" 
                              onClick={() => handleDownloadAssignment(asg.filePath)} 
                              style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem', display: 'flex', alignItems: 'center', gap: '0.25rem' }}
                            >
                              <Download size={14} />
                              <span>Download</span>
                            </button>
                          ) : (
                            <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>No file attachment</span>
                          )}
                        </td>
                      </tr>
                    ))}
                    {assignments.length === 0 && (
                      <tr>
                        <td colSpan="4" style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No homework assigned yet.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Exam Results & Report Cards */}
            <div className="glass-card">
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Exam Results & Academic Performance</h3>
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Exam</th>
                      <th>Percentage</th>
                      <th>Grade</th>
                      <th>Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reportCards.map(rc => (
                      <tr key={rc.id}>
                        <td>{rc.examName}</td>
                        <td>{rc.percentage}%</td>
                        <td>{rc.grade}</td>
                        <td>
                          <span className={`badge ${rc.passStatus === 'PASS' ? 'badge-success' : 'badge-danger'}`}>
                            {rc.passStatus}
                          </span>
                        </td>
                        <td>
                          <button 
                            className="btn-primary" 
                            onClick={() => handleDownloadPdf(rc.id, rc.examName)}
                            style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem', display: 'flex', alignItems: 'center', gap: '0.25rem' }}
                          >
                            <FileText size={14} />
                            <span>PDF Report</span>
                          </button>
                        </td>
                      </tr>
                    ))}
                    {reportCards.length === 0 && (
                      <tr>
                        <td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No report cards generated yet.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>

          </div>

          {/* Section Row 2 */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '1.5rem', marginBottom: '2rem' }}>
            
            {/* Fees Invoices Table */}
            <div className="glass-card">
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Fees & Payment Invoices</h3>
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Invoice Name</th>
                      <th>Due Date</th>
                      <th>Total Amount</th>
                      <th>Pending</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {fees.map(f => (
                      <tr key={f.id}>
                        <td>{f.feeName}</td>
                        <td>{f.dueDate}</td>
                        <td>${f.totalAmount.toFixed(2)}</td>
                        <td>${f.pendingAmount.toFixed(2)}</td>
                        <td>
                          <span className={`badge ${
                            f.status === 'PAID' ? 'badge-success' : 
                            f.status === 'PARTIALLY_PAID' ? 'badge-info' : 'badge-danger'
                          }`}>
                            {f.status}
                          </span>
                        </td>
                      </tr>
                    ))}
                    {fees.length === 0 && (
                      <tr>
                        <td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No fee structure assigned.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Announcements and School Notices */}
            <div className="glass-card">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
                <Bell size={20} color="var(--accent-amber)" />
                <h3 style={{ fontSize: '1.2rem', fontWeight: 700 }}>Noticeboard Announcements</h3>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', maxHeight: '300px', overflowY: 'auto' }}>
                {notices.map((notice) => (
                  <div key={notice.id} style={{ borderBottom: '1px solid rgba(255, 255, 255, 0.05)', paddingBottom: '0.75rem' }}>
                    <h4 style={{ fontSize: '0.95rem', fontWeight: 600, color: 'var(--text-primary)' }}>{notice.title}</h4>
                    <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginTop: '0.25rem' }}>{notice.description}</p>
                    <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Date: {notice.noticeDate}</span>
                  </div>
                ))}
                {notices.length === 0 && (
                  <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', textAlign: 'center', padding: '2rem' }}>No announcements listed.</p>
                )}
              </div>
            </div>

          </div>

        </div>
      </div>
    </div>
  );
};

export default StudentDashboard;
export { StudentDashboard };
