import React, { useState, useEffect } from 'react';
import api, { API_BASE_URL } from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { Download, FileText, RefreshCcw } from 'lucide-react';

const ReportCardGenerator = () => {
  const [exams, setExams] = useState([]);
  const [classes, setClasses] = useState([]);
  const [students, setStudents] = useState([]);
  
  const [selectedExam, setSelectedExam] = useState('');
  const [selectedClass, setSelectedClass] = useState('');
  const [selectedStudent, setSelectedStudent] = useState('');
  
  const [principalRemarks, setPrincipalRemarks] = useState('Excellent progress');
  const [teacherRemarks, setTeacherRemarks] = useState('Consistent efforts');
  
  const [reportCard, setReportCard] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    const loadFilters = async () => {
      try {
        const examsResponse = await api.get('/exams?size=100');
        setExams(examsResponse.data.data.content);

        const classesResponse = await api.get('/classes?size=100');
        setClasses(classesResponse.data.data.content);
      } catch (e) {
        console.error("Failed to load report filters", e);
      }
    };
    loadFilters();
  }, []);

  const handleClassChange = async (classId) => {
    setSelectedClass(classId);
    setSelectedStudent('');
    setReportCard(null);
    if (!classId) {
      setStudents([]);
      return;
    }
    try {
      const response = await api.get(`/students?classId=${classId}&size=100`);
      setStudents(response.data.data.content);
    } catch (e) {
      console.error("Failed to load students", e);
    }
  };

  const handleGenerate = async (e) => {
    e.preventDefault();
    if (!selectedStudent || !selectedExam) {
      setError('Please select both Student and Exam.');
      return;
    }
    setLoading(true);
    setError('');
    setSuccess('');
    setReportCard(null);
    try {
      const response = await api.post('/report-cards', {
        studentId: selectedStudent,
        examId: selectedExam,
        principalRemarks,
        teacherRemarks
      });
      setReportCard(response.data.data);
      setSuccess('Report card generated successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate report card. Ensure all subjects have marks entered.');
    } finally {
      setLoading(false);
    }
  };

  const handleDownloadPdf = () => {
    if (!reportCard) return;
    const token = localStorage.getItem('access_token');
    
    // We can fetch via direct URL link or fetch with authorization headers to trigger standard browser download dialog
    const url = `${API_BASE_URL}/report-cards/${reportCard.id}/pdf`;
    
    // Open in a new window or trigger download via fetch block:
    fetch(url, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    .then(response => response.blob())
    .then(blob => {
      const downloadUrl = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = downloadUrl;
      a.download = `report-card-${reportCard.admissionNumber}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
    })
    .catch(err => {
      console.error("Failed to download PDF report card", err);
    });
  };

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Report Card System Hub" />
        <div className="page-container">
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: '1.5rem' }}>
            
            {/* Generation Form */}
            <div className="glass-card" style={{ height: 'fit-content' }}>
              <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1.5rem' }}>Generate Parameters</h3>
              
              <form onSubmit={handleGenerate}>
                <div style={{ marginBottom: '1.25rem' }}>
                  <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Exam</label>
                  <select value={selectedExam} onChange={(e) => setSelectedExam(e.target.value)}>
                    <option value="">Select Exam</option>
                    {exams.map(ex => <option key={ex.id} value={ex.id}>{ex.name}</option>)}
                  </select>
                </div>

                <div style={{ marginBottom: '1.25rem' }}>
                  <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Class</label>
                  <select value={selectedClass} onChange={(e) => handleClassChange(e.target.value)}>
                    <option value="">Select Class</option>
                    {classes.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                </div>

                <div style={{ marginBottom: '1.25rem' }}>
                  <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Student</label>
                  <select value={selectedStudent} onChange={(e) => setSelectedStudent(e.target.value)} disabled={!selectedClass}>
                    <option value="">Select Student</option>
                    {students.map(s => <option key={s.id} value={s.id}>{s.firstName} {s.lastName}</option>)}
                  </select>
                </div>

                <div style={{ marginBottom: '1.25rem' }}>
                  <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Teacher Remarks</label>
                  <input type="text" value={teacherRemarks} onChange={(e) => setTeacherRemarks(e.target.value)} />
                </div>

                <div style={{ marginBottom: '1.5rem' }}>
                  <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Principal Remarks</label>
                  <input type="text" value={principalRemarks} onChange={(e) => setPrincipalRemarks(e.target.value)} />
                </div>

                <button type="submit" className="btn-primary" disabled={loading} style={{ width: '100%', display: 'flex', alignItems: 'center', gap: '0.5rem', justifyContent: 'center' }}>
                  <RefreshCcw size={18} />
                  <span>{loading ? 'Compiling Dues...' : 'Compile Report Card'}</span>
                </button>
              </form>
            </div>

            {/* View generated details */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              {error && <div style={{ backgroundColor: 'rgba(239, 68, 68, 0.1)', color: 'var(--accent-rose)', border: '1px solid rgba(239, 68, 68, 0.2)', padding: '0.75rem', borderRadius: '10px', textAlign: 'center' }}>{error}</div>}
              {success && <div style={{ backgroundColor: 'rgba(16, 185, 129, 0.1)', color: 'var(--accent-emerald)', border: '1px solid rgba(16, 185, 129, 0.2)', padding: '0.75rem', borderRadius: '10px', textAlign: 'center' }}>{success}</div>}

              {reportCard ? (
                <div className="glass-card">
                  {/* Header sheet */}
                  <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--border-glass)', paddingBottom: '1rem', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                    <div>
                      <h3 style={{ fontSize: '1.25rem', fontWeight: 700 }}>{reportCard.studentName}</h3>
                      <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
                        Admission No: {reportCard.admissionNumber} | Class: {reportCard.className}
                      </p>
                    </div>
                    <button className="btn-primary" onClick={handleDownloadPdf} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <Download size={18} />
                      <span>Download PDF</span>
                    </button>
                  </div>

                  {/* Summary Grid */}
                  <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: '1rem', marginBottom: '1.5rem' }}>
                    <div style={{ padding: '1rem', border: '1px solid var(--border-glass)', borderRadius: '10px', textAlign: 'center' }}>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', display: 'block' }}>Percentage</span>
                      <span style={{ fontSize: '1.25rem', fontWeight: 700, color: 'var(--primary)' }}>{reportCard.percentage}%</span>
                    </div>

                    <div style={{ padding: '1rem', border: '1px solid var(--border-glass)', borderRadius: '10px', textAlign: 'center' }}>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', display: 'block' }}>Grade</span>
                      <span style={{ fontSize: '1.25rem', fontWeight: 700, color: 'var(--accent-cyan)' }}>{reportCard.grade}</span>
                    </div>

                    <div style={{ padding: '1rem', border: '1px solid var(--border-glass)', borderRadius: '10px', textAlign: 'center' }}>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', display: 'block' }}>Result</span>
                      <span className={`badge ${reportCard.passStatus === 'PASS' ? 'badge-success' : 'badge-danger'}`} style={{ marginTop: '0.25rem' }}>
                        {reportCard.passStatus}
                      </span>
                    </div>

                    <div style={{ padding: '1rem', border: '1px solid var(--border-glass)', borderRadius: '10px', textAlign: 'center' }}>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', display: 'block' }}>Attendance Rate</span>
                      <span style={{ fontSize: '1.25rem', fontWeight: 700, color: 'var(--accent-emerald)' }}>{reportCard.attendancePercentage}%</span>
                    </div>
                  </div>

                  {/* Subject Details Table */}
                  <h4 style={{ fontSize: '1rem', fontWeight: 600, marginBottom: '0.75rem' }}>Subject Grades Breakdown</h4>
                  <div className="table-container" style={{ marginBottom: '1.5rem' }}>
                    <table>
                      <thead>
                        <tr>
                          <th>Subject Name</th>
                          <th>Max Marks</th>
                          <th>Passing</th>
                          <th>Marks Obtained</th>
                          <th>Grade</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {reportCard.marksDetails.map((detail, idx) => (
                          <tr key={idx}>
                            <td>{detail.subjectName}</td>
                            <td>{detail.maxMarks}</td>
                            <td>{detail.passingMarks}</td>
                            <td style={{ fontWeight: 700 }}>{detail.obtainedMarks}</td>
                            <td style={{ fontWeight: 700, color: 'var(--primary)' }}>{detail.grade}</td>
                            <td>
                              <span className={`badge ${detail.passStatus === 'PASS' ? 'badge-success' : 'badge-danger'}`}>
                                {detail.passStatus}
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>

                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', borderTop: '1px solid var(--border-glass)', paddingTop: '1.5rem' }}>
                    <div>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', display: 'block' }}>Class Teacher Remarks</span>
                      <p style={{ fontSize: '0.9rem', color: '#fff', fontStyle: 'italic' }}>"{reportCard.teacherRemarks}"</p>
                    </div>
                    <div>
                      <span style={{ fontSize: '0.75rem', color: 'var(--text-secondary)', display: 'block' }}>Principal Remarks</span>
                      <p style={{ fontSize: '0.9rem', color: '#fff', fontStyle: 'italic' }}>"{reportCard.principalRemarks}"</p>
                    </div>
                  </div>

                </div>
              ) : (
                <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', padding: '4rem 0', color: 'var(--text-muted)' }}>
                  <FileText size={48} style={{ marginBottom: '1rem' }} />
                  <p>Choose student and exam parameters to render sheet</p>
                </div>
              )}
            </div>

          </div>
        </div>
      </div>
    </div>
  );
};

export default ReportCardGenerator;
export { ReportCardGenerator };
