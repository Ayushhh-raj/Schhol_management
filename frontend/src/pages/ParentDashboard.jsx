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
  Download,
  Users
} from 'lucide-react';

const ParentDashboard = () => {
  const [parentProfile, setParentProfile] = useState(null);
  const [children, setChildren] = useState([]);
  const [selectedChildId, setSelectedChildId] = useState('');
  
  // Selected child states
  const [childProfile, setChildProfile] = useState(null);
  const [attendanceStats, setAttendanceStats] = useState(null);
  const [assignments, setAssignments] = useState([]);
  const [fees, setFees] = useState([]);
  const [reportCards, setReportCards] = useState([]);
  
  const [notices, setNotices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [childLoading, setChildLoading] = useState(false);

  useEffect(() => {
    const fetchParentData = async () => {
      try {
        // 1. Fetch Parent profile details
        const response = await api.get('/parents/profile');
        const parent = response.data.data;
        setParentProfile(parent);
        
        // Children array is inside the parent profile payload
        const kids = parent.children || [];
        setChildren(kids);

        // Pre-select first child if available
        if (kids.length > 0) {
          setSelectedChildId(kids[0].id.toString());
        }

        // Fetch active notices
        const noticesResponse = await api.get('/notices/active');
        setNotices(noticesResponse.data.data || []);
      } catch (e) {
        console.error("Failed to load parent workspace details", e);
      } finally {
        setLoading(false);
      }
    };
    fetchParentData();
  }, []);

  useEffect(() => {
    const fetchChildData = async () => {
      if (!selectedChildId) {
        setChildProfile(null);
        setAttendanceStats(null);
        setAssignments([]);
        setFees([]);
        setReportCards([]);
        return;
      }

      setChildLoading(true);
      try {
        const cid = parseInt(selectedChildId);
        
        // 1. Fetch child profile
        const profileResp = await api.get(`/students/${cid}`);
        const student = profileResp.data.data;
        setChildProfile(student);

        // 2. Fetch child attendance percentage
        const attResp = await api.get(`/attendance/student/${cid}/percentage`);
        setAttendanceStats(attResp.data.data);

        // 3. Fetch child fee invoices
        const feesResp = await api.get(`/fees/student/${cid}`);
        setFees(feesResp.data.data || []);

        // 4. Fetch child report cards
        const reportsResp = await api.get(`/report-cards/student/${cid}`);
        setReportCards(reportsResp.data.data || []);

        // 5. Fetch child homework / assignments
        if (student.schoolClass?.id && student.section?.id) {
          const assignResp = await api.get(`/assignments/class/${student.schoolClass.id}/section/${student.section.id}`);
          setAssignments(assignResp.data.data || []);
        } else {
          setAssignments([]);
        }
      } catch (e) {
        console.error("Failed to load child metrics", e);
      } finally {
        setChildLoading(false);
      }
    };

    fetchChildData();
  }, [selectedChildId]);

  const handleDownloadPdf = (reportCardId) => {
    window.open(`http://localhost:8080/api/v1/report-cards/${reportCardId}/pdf`, '_blank');
  };

  const handleDownloadAssignment = (filePath) => {
    if (!filePath) return;
    window.open(`http://localhost:8080/${filePath}`, '_blank');
  };

  if (loading) {
    return (
      <div className="app-container" style={{ justifyContent: 'center', alignItems: 'center' }}>
        <p style={{ fontSize: '1.2rem', color: 'var(--text-secondary)' }}>Loading Parent Account Workspace...</p>
      </div>
    );
  }

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Parent Portal Dashboard" />
        <div className="page-container" style={{ overflowY: 'auto' }}>
          
          {/* Welcome and child selection header */}
          <div className="glass-card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '2rem', padding: '2rem' }}>
            <div>
              <h2 style={{ fontSize: '1.75rem', fontWeight: 800, color: '#fff', marginBottom: '0.25rem' }}>
                Father: {parentProfile?.fatherName} | Mother: {parentProfile?.motherName}
              </h2>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem' }}>
                Contact Number: {parentProfile?.mobileNumber} | Linked Pupils: {children.length}
              </p>
            </div>
            {children.length > 0 && (
              <div style={{ width: '250px' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Select Child Profile</label>
                <select value={selectedChildId} onChange={(e) => setSelectedChildId(e.target.value)}>
                  {children.map(k => (
                    <option key={k.id} value={k.id}>{k.name}</option>
                  ))}
                </select>
              </div>
            )}
          </div>

          {/* If child profile is loaded, render child details */}
          {selectedChildId && childProfile ? (
            <>
              {childLoading ? (
                <div className="glass-card" style={{ textAlign: 'center', padding: '3rem', marginBottom: '2rem' }}>
                  <p style={{ fontSize: '1.1rem', color: 'var(--text-secondary)' }}>Fetching child academic statistics...</p>
                </div>
              ) : (
                <>
                  {/* Quick Stats Grid */}
                  <div className="dashboard-grid">
                    {/* Attendance */}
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

                    {/* Pending Fees */}
                    <div className="glass-card stats-card">
                      <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(239, 68, 68, 0.15)', color: 'var(--accent-rose)' }}>
                        <CreditCard size={24} />
                      </div>
                      <div>
                        <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Outstanding Balance</p>
                        <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>
                          ${fees.filter(f => f.status !== 'PAID').reduce((acc, curr) => acc + curr.pendingAmount, 0).toFixed(2)}
                        </h3>
                      </div>
                    </div>

                    {/* Homework Items */}
                    <div className="glass-card stats-card">
                      <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>
                        <BookOpen size={24} />
                      </div>
                      <div>
                        <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Homework Assigned</p>
                        <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{assignments.length}</h3>
                      </div>
                    </div>

                    {/* Latest GPA */}
                    <div className="glass-card stats-card">
                      <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(245, 158, 11, 0.15)', color: 'var(--accent-amber)' }}>
                        <Award size={24} />
                      </div>
                      <div>
                        <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Latest CGPA</p>
                        <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>
                          {reportCards.length > 0 ? reportCards[0].cgpa.toFixed(2) : 'N/A'}
                        </h3>
                      </div>
                    </div>
                  </div>

                  {/* Section Row 1 */}
                  <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '1.5rem', marginBottom: '2rem' }}>
                    
                    {/* Child details card & Notices */}
                    <div className="glass-card">
                      <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Pupil Details Profile</h3>
                      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', fontSize: '0.95rem' }}>
                        <div><span style={{ color: 'var(--text-secondary)' }}>FullName:</span> <strong>{childProfile.firstName} {childProfile.lastName}</strong></div>
                        <div><span style={{ color: 'var(--text-secondary)' }}>Admission Number:</span> <strong>{childProfile.admissionNumber}</strong></div>
                        <div><span style={{ color: 'var(--text-secondary)' }}>Roll Number:</span> <strong>{childProfile.rollNumber}</strong></div>
                        <div><span style={{ color: 'var(--text-secondary)' }}>Class Section:</span> <strong>{childProfile.schoolClass?.name} - {childProfile.section?.name}</strong></div>
                        <div><span style={{ color: 'var(--text-secondary)' }}>Email:</span> <strong>{childProfile.email}</strong></div>
                        <div><span style={{ color: 'var(--text-secondary)' }}>Date of Birth:</span> <strong>{childProfile.dob}</strong></div>
                      </div>
                    </div>

                    {/* Report Cards */}
                    <div className="glass-card">
                      <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Report Cards & Class Ranks</h3>
                      <div className="table-container">
                        <table>
                          <thead>
                            <tr>
                              <th>Exam</th>
                              <th>Percentage</th>
                              <th>Rank</th>
                              <th>Result</th>
                              <th>Action</th>
                            </tr>
                          </thead>
                          <tbody>
                            {reportCards.map(rc => (
                              <tr key={rc.id}>
                                <td>{rc.examName}</td>
                                <td>{rc.percentage}%</td>
                                <td><strong>{rc.rank || '-'}</strong></td>
                                <td>
                                  <span className={`badge ${rc.passStatus === 'PASS' ? 'badge-success' : 'badge-danger'}`}>
                                    {rc.passStatus}
                                  </span>
                                </td>
                                <td>
                                  <button 
                                    className="btn-primary" 
                                    onClick={() => handleDownloadPdf(rc.id)}
                                    style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem', display: 'flex', alignItems: 'center', gap: '0.25rem' }}
                                  >
                                    <FileText size={14} />
                                    <span>Download</span>
                                  </button>
                                </td>
                              </tr>
                            ))}
                            {reportCards.length === 0 && (
                              <tr>
                                <td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2.5rem' }}>No academic reports compiled yet.</td>
                              </tr>
                            )}
                          </tbody>
                        </table>
                      </div>
                    </div>

                  </div>

                  {/* Section Row 2 */}
                  <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '1.5rem', marginBottom: '2rem' }}>
                    
                    {/* Assignments */}
                    <div className="glass-card">
                      <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Child's Homework Assigned</h3>
                      <div className="table-container">
                        <table>
                          <thead>
                            <tr>
                              <th>Title</th>
                              <th>Subject</th>
                              <th>Due Date</th>
                              <th>Attachment</th>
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
                                      style={{ padding: '0.35rem 0.7rem', fontSize: '0.8rem' }}
                                    >
                                      Download
                                    </button>
                                  ) : (
                                    <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>None</span>
                                  )}
                                </td>
                              </tr>
                            ))}
                            {assignments.length === 0 && (
                              <tr>
                                <td colSpan="4" style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No homework assigned.</td>
                              </tr>
                            )}
                          </tbody>
                        </table>
                      </div>
                    </div>

                    {/* Fees list */}
                    <div className="glass-card">
                      <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Outstanding Invoices</h3>
                      <div className="table-container">
                        <table>
                          <thead>
                            <tr>
                              <th>Category</th>
                              <th>Total Amount</th>
                              <th>Outstanding</th>
                              <th>Due Date</th>
                              <th>Status</th>
                            </tr>
                          </thead>
                          <tbody>
                            {fees.map(f => (
                              <tr key={f.id}>
                                <td>{f.feeName}</td>
                                <td>${f.totalAmount.toFixed(2)}</td>
                                <td>${f.pendingAmount.toFixed(2)}</td>
                                <td>{f.dueDate}</td>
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
                                <td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No invoices found.</td>
                              </tr>
                            )}
                          </tbody>
                        </table>
                      </div>
                    </div>

                  </div>

                  {/* Teacher Remarks Card */}
                  {reportCards.length > 0 && (
                    <div className="glass-card" style={{ marginBottom: '2rem' }}>
                      <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1rem' }}>Academic Advisor & Teacher Feedback Remarks</h3>
                      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', fontSize: '0.95rem' }}>
                        <div><span style={{ color: 'var(--text-secondary)' }}>Class Teacher Remarks:</span> <strong style={{ color: '#fff' }}>"{reportCards[0].teacherRemarks}"</strong></div>
                        <div><span style={{ color: 'var(--text-secondary)' }}>Principal Remarks:</span> <strong style={{ color: '#fff' }}>"{reportCards[0].principalRemarks}"</strong></div>
                      </div>
                    </div>
                  )}
                </>
              )}
            </>
          ) : (
            <div className="glass-card" style={{ textAlign: 'center', padding: '3rem', color: 'var(--text-secondary)' }}>
              No children linked to this parent account. Please contact administrative office to register child profiles.
            </div>
          )}

          {/* Bulletin Notices (Global) */}
          <div className="glass-card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
              <Bell size={20} color="var(--accent-amber)" />
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700 }}>School notices bulletin board</h3>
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
                <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', textAlign: 'center' }}>No active notice board announcements.</p>
              )}
            </div>
          </div>

        </div>
      </div>
    </div>
  );
};

export default ParentDashboard;
export { ParentDashboard };
