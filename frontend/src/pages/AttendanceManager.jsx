import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { Check, ClipboardList, RefreshCw, Save } from 'lucide-react';

const AttendanceManager = () => {
  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [selectedClass, setSelectedClass] = useState('');
  const [selectedSection, setSelectedSection] = useState('');
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0]);
  const [students, setStudents] = useState([]);
  const [attendance, setAttendance] = useState({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    const loadClasses = async () => {
      try {
        const response = await api.get('/classes?size=100');
        setClasses(response.data.data.content);
      } catch (e) {
        console.error("Failed to load classes list", e);
      }
    };
    loadClasses();
  }, []);

  const handleClassChange = async (classId) => {
    setSelectedClass(classId);
    setSelectedSection('');
    setStudents([]);
    if (!classId) {
      setSections([]);
      return;
    }
    try {
      const response = await api.get(`/sections/class/${classId}`);
      setSections(response.data.data);
    } catch (e) {
      console.error("Failed to load sections", e);
    }
  };

  const loadStudents = async () => {
    if (!selectedClass || !selectedSection) {
      setError('Please select both class and section.');
      return;
    }
    setLoading(true);
    setError('');
    setSuccess('');
    try {
      // Fetch students for class and section
      const response = await api.get(`/students?classId=${selectedClass}&sectionId=${selectedSection}&size=100`);
      const studentList = response.data.data.content;
      setStudents(studentList);

      // Fetch existing attendance logs if any for this day
      const existingResponse = await api.get(`/attendance/class/${selectedClass}/section/${selectedSection}/date/${selectedDate}`);
      const existingLogs = existingResponse.data.data;
      
      const attendanceMap = {};
      // Default present
      studentList.forEach(s => {
        attendanceMap[s.id] = 'PRESENT';
      });
      // Override with existing
      existingLogs.forEach(log => {
        attendanceMap[log.studentId] = log.status;
      });

      setAttendance(attendanceMap);
    } catch (e) {
      setError('Failed to retrieve class students list.');
    } finally {
      setLoading(false);
    }
  };

  const handleStatusChange = (studentId, status) => {
    setAttendance(prev => ({
      ...prev,
      [studentId]: status
    }));
  };

  const handleBulkMark = (status) => {
    const updated = {};
    students.forEach(s => {
      updated[s.id] = status;
    });
    setAttendance(updated);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');

    const records = Object.keys(attendance).map(studentId => ({
      studentId: parseInt(studentId),
      date: selectedDate,
      status: attendance[studentId],
      remarks: ''
    }));

    try {
      await api.post('/attendance/bulk', { records });
      setSuccess('Attendance logs saved successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit attendance.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Daily Student Attendance Manager" />
        <div className="page-container">
          {/* Controls Bar */}
          <div className="glass-card" style={{ marginBottom: '1.5rem' }}>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem', alignItems: 'end' }}>
              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Class</label>
                <select value={selectedClass} onChange={(e) => handleClassChange(e.target.value)}>
                  <option value="">Select Class</option>
                  {classes.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>

              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Section</label>
                <select value={selectedSection} onChange={(e) => setSelectedSection(e.target.value)} disabled={!selectedClass}>
                  <option value="">Select Section</option>
                  {sections.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
                </select>
              </div>

              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Date</label>
                <input type="date" value={selectedDate} onChange={(e) => setSelectedDate(e.target.value)} max={new Date().toISOString().split('T')[0]} />
              </div>

              <button className="btn-primary" onClick={loadStudents} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', justifyContent: 'center' }}>
                <RefreshCw size={18} />
                <span>Load Roster</span>
              </button>
            </div>
          </div>

          {/* Success / Error Messages */}
          {error && <div style={{ backgroundColor: 'rgba(239, 68, 68, 0.1)', color: 'var(--accent-rose)', border: '1px solid rgba(239, 68, 68, 0.2)', padding: '0.75rem', borderRadius: '10px', marginBottom: '1.5rem', textAlign: 'center' }}>{error}</div>}
          {success && <div style={{ backgroundColor: 'rgba(16, 185, 129, 0.1)', color: 'var(--accent-emerald)', border: '1px solid rgba(16, 185, 129, 0.2)', padding: '0.75rem', borderRadius: '10px', marginBottom: '1.5rem', textAlign: 'center' }}>{success}</div>}

          {/* Student attendance list */}
          {students.length > 0 && (
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                <h3 style={{ fontSize: '1.1rem', fontWeight: 600 }}>Class Roster ({students.length} students)</h3>
                
                {/* Bulk Actions */}
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  <button className="btn-secondary" onClick={() => handleBulkMark('PRESENT')} style={{ fontSize: '0.85rem', padding: '0.5rem 1rem' }}>Mark All Present</button>
                  <button className="btn-secondary" onClick={() => handleBulkMark('ABSENT')} style={{ fontSize: '0.85rem', padding: '0.5rem 1rem', color: 'var(--accent-rose)' }}>Mark All Absent</button>
                </div>
              </div>

              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th style={{ width: '10%' }}>Roll No</th>
                      <th style={{ width: '40%' }}>Student Name</th>
                      <th style={{ width: '50%', textAlign: 'center' }}>Attendance Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {students.map((student) => (
                      <tr key={student.id}>
                        <td>{student.rollNumber || '-'}</td>
                        <td>{student.firstName} {student.lastName}</td>
                        <td style={{ display: 'flex', justifyContent: 'center', gap: '1rem' }}>
                          {['PRESENT', 'ABSENT', 'LATE', 'HALF_DAY'].map((status) => (
                            <label 
                              key={status} 
                              style={{
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.25rem',
                                cursor: 'pointer',
                                padding: '0.25rem 0.75rem',
                                borderRadius: '6px',
                                border: '1px solid',
                                borderColor: attendance[student.id] === status ? 'var(--primary)' : 'transparent',
                                backgroundColor: attendance[student.id] === status ? 'rgba(99, 102, 241, 0.1)' : 'transparent',
                                transition: 'all 0.2s ease',
                                fontSize: '0.8rem'
                              }}
                            >
                              <input 
                                type="radio" 
                                name={`attendance-${student.id}`} 
                                checked={attendance[student.id] === status}
                                onChange={() => handleStatusChange(student.id, status)}
                                style={{ display: 'none' }}
                              />
                              <span style={{
                                textTransform: 'capitalize',
                                color: attendance[student.id] === status ? 'var(--text-primary)' : 'var(--text-secondary)',
                                fontWeight: attendance[student.id] === status ? 700 : 500
                              }}>{status.toLowerCase().replace('_', ' ')}</span>
                            </label>
                          ))}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div style={{ marginTop: '2rem', display: 'flex', justifyContent: 'flex-end' }}>
                <button className="btn-primary" onClick={handleSubmit} disabled={loading} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <Save size={18} />
                  <span>{loading ? 'Saving...' : 'Submit Attendance'}</span>
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default AttendanceManager;
export { AttendanceManager };
