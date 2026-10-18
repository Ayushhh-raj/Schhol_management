import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { RefreshCw, Save } from 'lucide-react';

const MarksEntry = () => {
  const [exams, setExams] = useState([]);
  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [students, setStudents] = useState([]);
  
  const [selectedExam, setSelectedExam] = useState('');
  const [selectedClass, setSelectedClass] = useState('');
  const [selectedSection, setSelectedSection] = useState('');
  const [selectedSubject, setSelectedSubject] = useState('');
  
  const [schedule, setSchedule] = useState(null);
  const [marks, setMarks] = useState({});
  const [remarks, setRemarks] = useState({});
  const [attendance, setAttendance] = useState({});
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    const loadFilters = async () => {
      try {
        const examsResponse = await api.get('/exams?size=100');
        setExams(examsResponse.data.data.content || []);

        const classesResponse = await api.get('/classes?size=100');
        setClasses(classesResponse.data.data.content || []);
      } catch (e) {
        console.error("Failed to load marks entry filters", e);
      }
    };
    loadFilters();
  }, []);

  const handleClassChange = async (classId) => {
    setSelectedClass(classId);
    setSelectedSection('');
    setSelectedSubject('');
    setSections([]);
    setSubjects([]);
    setStudents([]);
    setSchedule(null);
    if (!classId) return;

    try {
      // 1. Get class subjects
      const classResponse = await api.get(`/classes/${classId}`);
      setSubjects(classResponse.data.data.subjects || []);

      // 2. Get class sections
      const sectionsResponse = await api.get(`/sections/class/${classId}`);
      setSections(sectionsResponse.data.data || []);
    } catch (e) {
      console.error("Failed to load class subjects or sections", e);
    }
  };

  const loadScheduleAndRoster = async () => {
    if (!selectedExam || !selectedClass || !selectedSection || !selectedSubject) {
      setError('Please select Exam, Class, Section, and Subject.');
      return;
    }
    setLoading(true);
    setError('');
    setSuccess('');
    try {
      // 1. Fetch Exam Schedule
      const scheduleResponse = await api.get(`/exams/${selectedExam}/schedules`);
      const matchedSchedule = scheduleResponse.data.data.find(s => 
        s.classId === parseInt(selectedClass) && s.subjectId === parseInt(selectedSubject)
      );

      if (!matchedSchedule) {
        setError('No exam schedule found for the selected subject and class in this exam. Please schedule the exam first.');
        setStudents([]);
        setSchedule(null);
        return;
      }
      setSchedule(matchedSchedule);

      // 2. Fetch Students
      const studentResponse = await api.get(`/students?classId=${selectedClass}&sectionId=${selectedSection}&size=100`);
      const studentList = studentResponse.data.data.content || [];
      setStudents(studentList);

      // 3. Fetch existing entered marks
      const existingMarksResponse = await api.get(`/marks/schedule/${matchedSchedule.id}`);
      const existingMarks = existingMarksResponse.data.data || [];

      const marksMap = {};
      const remarksMap = {};
      const attendanceMap = {};
      
      studentList.forEach(s => {
        marksMap[s.id] = '';
        remarksMap[s.id] = '';
        attendanceMap[s.id] = 'PRESENT';
      });

      existingMarks.forEach(m => {
        marksMap[m.studentId] = m.obtainedMarks.toString();
        remarksMap[m.studentId] = m.remarks || '';
        attendanceMap[m.studentId] = m.attendance || 'PRESENT';
      });

      setMarks(marksMap);
      setRemarks(remarksMap);
      setAttendance(attendanceMap);
    } catch (err) {
      setError('Error compiling student rosters or schedules.');
    } finally {
      setLoading(false);
    }
  };

  const handleMarksChange = (studentId, value) => {
    setMarks(prev => ({
      ...prev,
      [studentId]: value
    }));
  };

  const handleRemarksChange = (studentId, value) => {
    setRemarks(prev => ({
      ...prev,
      [studentId]: value
    }));
  };

  const handleAttendanceChange = (studentId, value) => {
    setAttendance(prev => ({
      ...prev,
      [studentId]: value
    }));
    // If student is marked ABSENT, clear/set obtained marks to 0
    if (value === 'ABSENT') {
      setMarks(prev => ({
        ...prev,
        [studentId]: '0'
      }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');

    const marksList = [];
    for (const student of students) {
      const scoreStr = marks[student.id];
      const att = attendance[student.id] || 'PRESENT';

      if (att === 'PRESENT' && scoreStr.trim() === '') {
        setError(`Please enter marks for all present students. ${student.firstName} is missing.`);
        setLoading(false);
        return;
      }

      const score = att === 'ABSENT' ? 0 : parseFloat(scoreStr);
      if (isNaN(score) || score < 0) {
        setError(`Invalid marks for student ${student.firstName}. Marks cannot be negative.`);
        setLoading(false);
        return;
      }

      if (score > schedule.maxMarks) {
        setError(`Marks for ${student.firstName} (${score}) cannot exceed maximum marks (${schedule.maxMarks}).`);
        setLoading(false);
        return;
      }

      marksList.push({
        studentId: student.id,
        obtainedMarks: score,
        remarks: remarks[student.id],
        attendance: att
      });
    }

    try {
      await api.post('/marks/bulk', {
        examScheduleId: schedule.id,
        marksList: marksList
      });
      setSuccess('Student marks saved successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit marks.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Student Marks Gradebook Manager" />
        <div className="page-container">
          {/* Filters card */}
          <div className="glass-card" style={{ marginBottom: '1.5rem' }}>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '1rem', alignItems: 'end' }}>
              <div>
                <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Exam</label>
                <select value={selectedExam} onChange={(e) => setSelectedExam(e.target.value)}>
                  <option value="">Select Exam</option>
                  {exams.map(ex => <option key={ex.id} value={ex.id}>{ex.name}</option>)}
                </select>
              </div>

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
                <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Subject</label>
                <select value={selectedSubject} onChange={(e) => setSelectedSubject(e.target.value)} disabled={!selectedClass}>
                  <option value="">Select Subject</option>
                  {subjects.map(sub => <option key={sub.id} value={sub.id}>{sub.name}</option>)}
                </select>
              </div>

              <button className="btn-primary" onClick={loadScheduleAndRoster} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', justifyContent: 'center' }}>
                <RefreshCw size={18} />
                <span>Load Gradebook</span>
              </button>
            </div>
          </div>

          {/* Success / Error Messages */}
          {error && <div style={{ backgroundColor: 'rgba(239, 68, 68, 0.1)', color: 'var(--accent-rose)', border: '1px solid rgba(239, 68, 68, 0.2)', padding: '0.75rem', borderRadius: '10px', marginBottom: '1.5rem', textAlign: 'center' }}>{error}</div>}
          {success && <div style={{ backgroundColor: 'rgba(16, 185, 129, 0.1)', color: 'var(--accent-emerald)', border: '1px solid rgba(16, 185, 129, 0.2)', padding: '0.75rem', borderRadius: '10px', marginBottom: '1.5rem', textAlign: 'center' }}>{success}</div>}

          {/* Roster & Marks entry grid */}
          {students.length > 0 && schedule && (
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--border-glass)', paddingBottom: '1rem', marginBottom: '1.5rem' }}>
                <div>
                  <h3 style={{ fontSize: '1.1rem', fontWeight: 600 }}>Student Roster</h3>
                  <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Exam: {schedule.examName} | Subject: {schedule.subjectName}</p>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <span className="badge badge-info" style={{ marginRight: '0.5rem' }}>Max Marks: {schedule.maxMarks}</span>
                  <span className="badge badge-success">Passing Marks: {schedule.passingMarks}</span>
                </div>
              </div>

              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th style={{ width: '10%' }}>Roll No</th>
                      <th style={{ width: '30%' }}>Student Name</th>
                      <th style={{ width: '20%' }}>Attendance</th>
                      <th style={{ width: '20%' }}>Marks Obtained</th>
                      <th style={{ width: '20%' }}>Remarks</th>
                    </tr>
                  </thead>
                  <tbody>
                    {students.map((student) => {
                      const isAbsent = attendance[student.id] === 'ABSENT';
                      return (
                        <tr key={student.id}>
                          <td>{student.rollNumber || '-'}</td>
                          <td>{student.firstName} {student.lastName}</td>
                          <td>
                            <select 
                              value={attendance[student.id] || 'PRESENT'} 
                              onChange={(e) => handleAttendanceChange(student.id, e.target.value)}
                              style={{ width: '130px' }}
                            >
                              <option value="PRESENT">Present</option>
                              <option value="ABSENT">Absent</option>
                            </select>
                          </td>
                          <td>
                            <input 
                              type="number" 
                              step="0.01"
                              min="0"
                              max={schedule.maxMarks}
                              value={marks[student.id] || ''}
                              onChange={(e) => handleMarksChange(student.id, e.target.value)}
                              placeholder={isAbsent ? 'Absent' : `Max ${schedule.maxMarks}`}
                              style={{ width: '140px' }}
                              disabled={isAbsent}
                            />
                          </td>
                          <td>
                            <input 
                              type="text" 
                              value={remarks[student.id] || ''}
                              onChange={(e) => handleRemarksChange(student.id, e.target.value)}
                              placeholder="Add brief note"
                            />
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>

              <div style={{ marginTop: '2rem', display: 'flex', justifyContent: 'flex-end' }}>
                <button className="btn-primary" onClick={handleSubmit} disabled={loading} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <Save size={18} />
                  <span>{loading ? 'Saving...' : 'Submit Marks'}</span>
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default MarksEntry;
export { MarksEntry };
