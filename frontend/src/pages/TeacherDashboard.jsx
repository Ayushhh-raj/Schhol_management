import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { 
  User, 
  BookOpen, 
  Users, 
  Calendar, 
  FolderEdit, 
  Bell,
  GraduationCap
} from 'lucide-react';
import { Link } from 'react-router-dom';

const TeacherDashboard = () => {
  const [profile, setProfile] = useState(null);
  const [assignments, setAssignments] = useState([]);
  const [students, setStudents] = useState([]);
  const [selectedClassSection, setSelectedClassSection] = useState('');
  const [notices, setNotices] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        // 1. Fetch Teacher Profile
        const profileResponse = await api.get('/teachers/profile');
        const teacherData = profileResponse.data.data;
        setProfile(teacherData);

        // 2. Fetch Assigned Subjects & Classes
        const assignmentsResponse = await api.get(`/teacher-subjects/teacher/${teacherData.id}`);
        setAssignments(assignmentsResponse.data.data || []);

        // 3. Fetch Active Noticeboard Announcements
        const noticesResponse = await api.get('/notices/active');
        setNotices(noticesResponse.data.data || []);
      } catch (e) {
        console.error("Failed to load teacher dashboard metrics", e);
      } finally {
        setLoading(false);
      }
    };
    fetchDashboardData();
  }, []);

  const handleClassChange = async (classSectionVal) => {
    setSelectedClassSection(classSectionVal);
    setStudents([]);
    if (!classSectionVal) return;

    const [classId, sectionId] = classSectionVal.split('-');
    try {
      const response = await api.get(`/students?classId=${classId}&sectionId=${sectionId}&size=100`);
      setStudents(response.data.data.content || []);
    } catch (e) {
      console.error("Failed to fetch students roster", e);
    }
  };

  // Get unique classes assigned
  const uniqueClasses = [];
  const seenClasses = new Set();
  assignments.forEach(asg => {
    const key = `${asg.classId}-${asg.sectionId}`;
    if (!seenClasses.has(key)) {
      seenClasses.add(key);
      uniqueClasses.push({
        classId: asg.classId,
        sectionId: asg.sectionId,
        className: asg.className,
        sectionName: asg.sectionName
      });
    }
  });

  if (loading) {
    return (
      <div className="app-container" style={{ justifyContent: 'center', alignItems: 'center' }}>
        <p style={{ fontSize: '1.2rem', color: 'var(--text-secondary)' }}>Loading Dashboard Metrics...</p>
      </div>
    );
  }

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Teacher Workspace Portal" />
        <div className="page-container" style={{ overflowY: 'auto' }}>
          
          {/* Welcome Card */}
          <div className="glass-card" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '2rem', padding: '2rem' }}>
            <div>
              <h2 style={{ fontSize: '1.75rem', fontWeight: 800, color: '#fff', marginBottom: '0.5rem' }}>
                Welcome, {profile?.firstName} {profile?.lastName}!
              </h2>
              <p style={{ color: 'var(--text-secondary)', fontSize: '0.95rem' }}>
                Specialization: {profile?.specialization || 'General'} | Employee ID: {profile?.employeeId}
              </p>
            </div>
            <div style={{ display: 'flex', gap: '1rem' }}>
              <Link to="/attendance" className="btn-primary" style={{ textDecoration: 'none', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <Calendar size={18} />
                <span>Mark Attendance</span>
              </Link>
              <Link to="/marks" className="btn-secondary" style={{ textDecoration: 'none', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <FolderEdit size={18} />
                <span>Enter Marks</span>
              </Link>
            </div>
          </div>

          {/* Quick Metrics Grid */}
          <div className="dashboard-grid">
            {/* Subjects assigned */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>
                <BookOpen size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Assigned Subjects</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{assignments.length}</h3>
              </div>
            </div>

            {/* Classes assigned */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(6, 182, 212, 0.15)', color: 'var(--accent-cyan)' }}>
                <Users size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Classes Taught</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{uniqueClasses.length}</h3>
              </div>
            </div>

            {/* Total students in first class */}
            <div className="glass-card stats-card">
              <div className="stats-icon-wrapper" style={{ backgroundColor: 'rgba(16, 185, 129, 0.15)', color: 'var(--accent-emerald)' }}>
                <GraduationCap size={24} />
              </div>
              <div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Portal Status</p>
                <h3 style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--accent-emerald)' }}>Active</h3>
              </div>
            </div>
          </div>

          {/* Dashboard Body Row */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '1.5rem', marginBottom: '2rem' }}>
            
            {/* Left: Assigned Subjects and Class List */}
            <div className="glass-card">
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '1.25rem' }}>Assigned Classes & Subjects</h3>
              <div className="table-container">
                <table style={{ minWidth: '100%' }}>
                  <thead>
                    <tr>
                      <th>Class & Section</th>
                      <th>Subject</th>
                    </tr>
                  </thead>
                  <tbody>
                    {assignments.map((asg) => (
                      <tr key={asg.id}>
                        <td>{asg.className} - {asg.sectionName}</td>
                        <td>{asg.subjectName}</td>
                      </tr>
                    ))}
                    {assignments.length === 0 && (
                      <tr>
                        <td colSpan="2" style={{ textAlign: 'center', color: 'var(--text-secondary)' }}>No classes assigned yet.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>

            {/* Right: Active Noticeboard Announcements */}
            <div className="glass-card">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
                <Bell size={20} color="var(--accent-amber)" />
                <h3 style={{ fontSize: '1.2rem', fontWeight: 700 }}>Recent Notices</h3>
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
                  <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', textAlign: 'center' }}>No active notices.</p>
                )}
              </div>
            </div>

          </div>

          {/* Bottom row: Student List Explorer */}
          <div className="glass-card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700 }}>Student Directory Roster</h3>
              <div style={{ width: '250px' }}>
                <select value={selectedClassSection} onChange={(e) => handleClassChange(e.target.value)}>
                  <option value="">Choose Class & Section</option>
                  {uniqueClasses.map(c => (
                    <option key={`${c.classId}-${c.sectionId}`} value={`${c.classId}-${c.sectionId}`}>
                      {c.className} - {c.sectionName}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {selectedClassSection ? (
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Roll No</th>
                      <th>Name</th>
                      <th>Admission No</th>
                      <th>Email Address</th>
                      <th>Mobile Number</th>
                    </tr>
                  </thead>
                  <tbody>
                    {students.map((stud) => (
                      <tr key={stud.id}>
                        <td>{stud.rollNumber || '-'}</td>
                        <td>{stud.firstName} {stud.lastName}</td>
                        <td>{stud.admissionNumber}</td>
                        <td>{stud.email}</td>
                        <td>{stud.mobileNumber || '-'}</td>
                      </tr>
                    ))}
                    {students.length === 0 && (
                      <tr>
                        <td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-secondary)' }}>No students enrolled in this section.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            ) : (
              <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>
                Select an assigned class and section from the dropdown list to view the student directory roster.
              </p>
            )}
          </div>

        </div>
      </div>
    </div>
  );
};

export default TeacherDashboard;
export { TeacherDashboard };
