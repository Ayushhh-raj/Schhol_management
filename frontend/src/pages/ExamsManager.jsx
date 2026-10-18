import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { 
  Plus, 
  Edit, 
  Trash2, 
  Search, 
  X, 
  CheckCircle, 
  AlertCircle,
  ClipboardList,
  Calendar,
  Clock,
  BookOpen
} from 'lucide-react';

const ExamsManager = () => {
  const [activeTab, setActiveTab] = useState('exams'); // 'exams' or 'schedules'
  
  // Shared metadata states
  const [loading, setLoading] = useState(false);
  const [alert, setAlert] = useState(null);
  
  // Metadata options
  const [classes, setClasses] = useState([]);
  const [subjects, setSubjects] = useState([]);

  // States for Exams
  const [exams, setExams] = useState([]);
  const [examSearch, setExamSearch] = useState('');
  const [isExamModalOpen, setIsExamModalOpen] = useState(false);
  const [editingExam, setEditingExam] = useState(null);
  const [examForm, setExamForm] = useState({
    name: '',
    type: 'MID_TERM',
    startDate: '',
    endDate: '',
    academicYear: '2026-2027',
    status: 'DRAFT'
  });

  // States for Schedules
  const [schedules, setSchedules] = useState([]);
  const [selectedFilterExam, setSelectedFilterExam] = useState('');
  const [isScheduleModalOpen, setIsScheduleModalOpen] = useState(false);
  const [editingSchedule, setEditingSchedule] = useState(null);
  const [scheduleForm, setScheduleForm] = useState({
    examId: '',
    classId: '',
    subjectId: '',
    examDate: '',
    startTime: '09:00',
    endTime: '12:00',
    maxMarks: '100',
    passingMarks: '35',
    roomNumber: ''
  });

  const showAlert = (type, message) => {
    setAlert({ type, message });
    setTimeout(() => setAlert(null), 4000);
  };

  const fetchExams = async () => {
    try {
      const response = await api.get('/exams?size=100');
      setExams(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to fetch exams', e);
    }
  };

  const fetchSchedules = async () => {
    if (!selectedFilterExam) {
      setSchedules([]);
      return;
    }
    setLoading(true);
    try {
      const response = await api.get(`/exams/${selectedFilterExam}/schedules`);
      setSchedules(response.data.data || []);
    } catch (e) {
      console.error('Failed to fetch schedules', e);
      showAlert('error', 'Failed to retrieve schedules.');
    } finally {
      setLoading(false);
    }
  };

  const fetchMetadata = async () => {
    try {
      const [classesRes, subjectsRes] = await Promise.all([
        api.get('/classes?size=100'),
        api.get('/subjects?size=100')
      ]);
      setClasses(classesRes.data.data.content || []);
      setSubjects(subjectsRes.data.data.content || []);
    } catch (e) {
      console.error('Failed to load classes/subjects metadata', e);
    }
  };

  useEffect(() => {
    fetchExams();
    fetchMetadata();
  }, []);

  useEffect(() => {
    fetchSchedules();
  }, [selectedFilterExam]);

  // Exam CRUD handlers
  const handleExamSubmit = async (e) => {
    e.preventDefault();
    if (!examForm.name || !examForm.type || !examForm.startDate || !examForm.endDate || !examForm.academicYear) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      if (editingExam) {
        await api.put(`/exams/${editingExam.id}`, examForm);
        showAlert('success', 'Exam updated successfully.');
      } else {
        await api.post('/exams', examForm);
        showAlert('success', 'Exam created successfully.');
      }
      setIsExamModalOpen(false);
      fetchExams();
      setExamForm({ name: '', type: 'MID_TERM', startDate: '', endDate: '', academicYear: '2026-2027', status: 'DRAFT' });
      setEditingExam(null);
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save exam details.');
    }
  };

  const handleEditExam = (ex) => {
    setEditingExam(ex);
    setExamForm({
      name: ex.name,
      type: ex.type,
      startDate: ex.startDate,
      endDate: ex.endDate,
      academicYear: ex.academicYear,
      status: ex.status
    });
    setIsExamModalOpen(true);
  };

  const handleDeleteExam = async (id) => {
    if (!window.confirm('Are you sure you want to delete this exam? All associated schedule listings will be permanently deleted.')) return;
    try {
      await api.delete(`/exams/${id}`);
      showAlert('success', 'Exam deleted successfully.');
      fetchExams();
      if (selectedFilterExam === id.toString()) {
        setSelectedFilterExam('');
      }
    } catch (err) {
      showAlert('error', 'Failed to delete exam.');
    }
  };

  // Schedule CRUD handlers
  const handleScheduleSubmit = async (e) => {
    e.preventDefault();
    if (!scheduleForm.examId || !scheduleForm.classId || !scheduleForm.subjectId || !scheduleForm.examDate || !scheduleForm.startTime || !scheduleForm.endTime || !scheduleForm.maxMarks || !scheduleForm.passingMarks) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      const formatTime = (timeStr) => timeStr.length === 5 ? `${timeStr}:00` : timeStr;

      const payload = {
        examId: Number(scheduleForm.examId),
        classId: Number(scheduleForm.classId),
        subjectId: Number(scheduleForm.subjectId),
        examDate: scheduleForm.examDate,
        startTime: formatTime(scheduleForm.startTime),
        endTime: formatTime(scheduleForm.endTime),
        maxMarks: Number(scheduleForm.maxMarks),
        passingMarks: Number(scheduleForm.passingMarks),
        roomNumber: scheduleForm.roomNumber || ''
      };

      if (editingSchedule) {
        await api.put(`/exams/schedules/${editingSchedule.id}`, payload);
        showAlert('success', 'Exam schedule modified successfully.');
      } else {
        await api.post('/exams/schedules', payload);
        showAlert('success', 'Exam schedule created successfully.');
      }
      setIsScheduleModalOpen(false);
      fetchSchedules();
      resetScheduleForm();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save exam schedule.');
    }
  };

  const handleEditSchedule = (sched) => {
    setEditingSchedule(sched);
    const trimTime = (t) => t ? t.substring(0, 5) : '';

    setScheduleForm({
      examId: sched.exam?.id || selectedFilterExam,
      classId: sched.schoolClass?.id || '',
      subjectId: sched.subject?.id || '',
      examDate: sched.examDate,
      startTime: trimTime(sched.startTime),
      endTime: trimTime(sched.endTime),
      maxMarks: sched.maxMarks.toString(),
      passingMarks: sched.passingMarks.toString(),
      roomNumber: sched.roomNumber || ''
    });
    setIsScheduleModalOpen(true);
  };

  const handleDeleteSchedule = async (id) => {
    if (!window.confirm('Are you sure you want to delete this exam schedule?')) return;
    try {
      await api.delete(`/exams/schedules/${id}`);
      showAlert('success', 'Schedule listing deleted.');
      fetchSchedules();
    } catch (err) {
      showAlert('error', 'Failed to delete schedule.');
    }
  };

  const resetScheduleForm = () => {
    setScheduleForm({
      examId: selectedFilterExam,
      classId: '',
      subjectId: '',
      examDate: '',
      startTime: '09:00',
      endTime: '12:00',
      maxMarks: '100',
      passingMarks: '35',
      roomNumber: ''
    });
    setEditingSchedule(null);
  };

  const filteredExams = exams.filter(ex => 
    ex.name.toLowerCase().includes(examSearch.toLowerCase()) ||
    ex.type.toLowerCase().includes(examSearch.toLowerCase())
  );

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Examination Schedules & Planners" />
        <div className="page-container">
          
          {/* Alerts */}
          {alert && (
            <div className={`alert-banner ${alert.type}`} style={{
              display: 'flex',
              alignItems: 'center',
              gap: '0.75rem',
              padding: '1rem',
              borderRadius: '10px',
              marginBottom: '1.5rem',
              backgroundColor: alert.type === 'success' ? 'rgba(16, 185, 129, 0.1)' : 'rgba(239, 68, 68, 0.1)',
              border: alert.type === 'success' ? '1px solid rgba(16, 185, 129, 0.2)' : '1px solid rgba(239, 68, 68, 0.2)',
              color: alert.type === 'success' ? 'var(--accent-emerald)' : 'var(--accent-rose)'
            }}>
              {alert.type === 'success' ? <CheckCircle size={20} /> : <AlertCircle size={20} />}
              <span>{alert.message}</span>
            </div>
          )}

          {/* Tab Selection */}
          <div style={{ display: 'flex', gap: '1rem', marginBottom: '2rem', borderBottom: '1px solid rgba(255,255,255,0.08)', paddingBottom: '1px' }}>
            <button 
              onClick={() => setActiveTab('exams')}
              style={{
                padding: '0.75rem 1.5rem',
                backgroundColor: 'transparent',
                border: 'none',
                color: activeTab === 'exams' ? 'var(--primary)' : 'var(--text-secondary)',
                borderBottom: activeTab === 'exams' ? '2px solid var(--primary)' : '2px solid transparent',
                cursor: 'pointer',
                fontWeight: 600,
                fontSize: '1rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem'
              }}
            >
              <ClipboardList size={18} />
              Manage Exams
            </button>
            <button 
              onClick={() => setActiveTab('schedules')}
              style={{
                padding: '0.75rem 1.5rem',
                backgroundColor: 'transparent',
                border: 'none',
                color: activeTab === 'schedules' ? 'var(--primary)' : 'var(--text-secondary)',
                borderBottom: activeTab === 'schedules' ? '2px solid var(--primary)' : '2px solid transparent',
                cursor: 'pointer',
                fontWeight: 600,
                fontSize: '1rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem'
              }}
            >
              <Calendar size={18} />
              Manage Schedules
            </button>
          </div>

          {activeTab === 'exams' ? (
            /* ==================== EXAMS GRID / TABLE ==================== */
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                <div style={{ position: 'relative', width: '300px' }}>
                  <Search style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} size={16} />
                  <input 
                    type="text"
                    placeholder="Search exams..."
                    value={examSearch}
                    onChange={(e) => setExamSearch(e.target.value)}
                    style={{
                      width: '100%',
                      padding: '0.6rem 1rem 0.6rem 2.5rem',
                      borderRadius: '8px',
                      border: '1px solid rgba(255,255,255,0.08)',
                      backgroundColor: 'rgba(255,255,255,0.03)',
                      color: 'var(--text-primary)'
                    }}
                  />
                </div>
                <button 
                  onClick={() => {
                    setEditingExam(null);
                    setExamForm({ name: '', type: 'MID_TERM', startDate: '', endDate: '', academicYear: '2026-2027', status: 'DRAFT' });
                    setIsExamModalOpen(true);
                  }}
                  className="btn btn-primary"
                  style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
                >
                  <Plus size={16} /> Create Exam
                </button>
              </div>

              {filteredExams.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No exams created yet.</p>
              ) : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Exam Term</th>
                        <th>Academic Session</th>
                        <th>Exam Type</th>
                        <th>Start Date</th>
                        <th>End Date</th>
                        <th>Status</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredExams.map(ex => (
                        <tr key={ex.id}>
                          <td style={{ fontWeight: 600 }}>{ex.name}</td>
                          <td>{ex.academicYear}</td>
                          <td>
                            <span className="badge" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>
                              {ex.type}
                            </span>
                          </td>
                          <td>{ex.startDate}</td>
                          <td>{ex.endDate}</td>
                          <td>
                            <span className="badge" style={{
                              backgroundColor: ex.status === 'PUBLISHED' ? 'rgba(16, 185, 129, 0.15)' : 'rgba(255,255,255,0.05)',
                              color: ex.status === 'PUBLISHED' ? 'var(--accent-emerald)' : 'var(--text-secondary)'
                            }}>
                              {ex.status}
                            </span>
                          </td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.75rem' }}>
                              <button 
                                onClick={() => handleEditExam(ex)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                title="Edit Exam"
                              >
                                <Edit size={16} />
                              </button>
                              <button 
                                onClick={() => handleDeleteExam(ex.id)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                title="Delete Exam"
                              >
                                <Trash2 size={16} />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          ) : (
            /* ==================== SCHEDULES MANAGEMENT ==================== */
            <div>
              <div className="glass-card" style={{ marginBottom: '1.5rem', display: 'flex', gap: '1.5rem', alignItems: 'center' }}>
                <div className="form-group" style={{ margin: 0, minWidth: '300px' }}>
                  <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--text-secondary)', marginBottom: '0.4rem' }}>Select Exam Term *</label>
                  <select 
                    className="form-control"
                    value={selectedFilterExam}
                    onChange={(e) => setSelectedFilterExam(e.target.value)}
                  >
                    <option value="">Select an Exam to display schedules...</option>
                    {exams.map(e => (
                      <option key={e.id} value={e.id}>{e.name} ({e.academicYear})</option>
                    ))}
                  </select>
                </div>
                {selectedFilterExam && (
                  <button 
                    onClick={() => {
                      resetScheduleForm();
                      setIsScheduleModalOpen(true);
                    }}
                    className="btn btn-primary"
                    style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginLeft: 'auto', alignSelf: 'end' }}
                  >
                    <Plus size={16} /> Create Schedule Listing
                  </button>
                )}
              </div>

              {selectedFilterExam ? (
                <div className="glass-card">
                  {loading ? (
                    <p style={{ textAlign: 'center', padding: '2rem' }}>Loading schedules...</p>
                  ) : schedules.length === 0 ? (
                    <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No exam schedule listings created for this term.</p>
                  ) : (
                    <div className="table-responsive">
                      <table className="data-table">
                        <thead>
                          <tr>
                            <th>Class</th>
                            <th>Subject</th>
                            <th>Exam Date</th>
                            <th>Time Slot</th>
                            <th>Max Marks</th>
                            <th>Passing Marks</th>
                            <th>Room No.</th>
                            <th>Actions</th>
                          </tr>
                        </thead>
                        <tbody>
                          {schedules.map(s => (
                            <tr key={s.id}>
                              <td style={{ fontWeight: 600 }}>{s.schoolClass?.name}</td>
                              <td>{s.subject?.name}</td>
                              <td>{s.examDate}</td>
                              <td>
                                <span style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', fontSize: '0.9rem' }}>
                                  <Clock size={14} className="text-secondary" />
                                  {s.startTime.substring(0, 5)} - {s.endTime.substring(0, 5)}
                                </span>
                              </td>
                              <td style={{ fontWeight: 700 }}>{s.maxMarks}</td>
                              <td style={{ color: 'var(--accent-rose)', fontWeight: 600 }}>{s.passingMarks}</td>
                              <td>{s.roomNumber || <span style={{ color: 'var(--text-muted)' }}>-</span>}</td>
                              <td>
                                <div style={{ display: 'flex', gap: '0.75rem' }}>
                                  <button 
                                    onClick={() => handleEditSchedule(s)}
                                    style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                  >
                                    <Edit size={16} />
                                  </button>
                                  <button 
                                    onClick={() => handleDeleteSchedule(s.id)}
                                    style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                  >
                                    <Trash2 size={16} />
                                  </button>
                                </div>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              ) : (
                <div className="glass-card" style={{ padding: '2.5rem', textAlign: 'center' }}>
                  <p style={{ color: 'var(--text-secondary)' }}>Please select an exam term from the dropdown to edit schedule listings.</p>
                </div>
              )}
            </div>
          )}
        </div>
      </div>

      {/* Exam Modal */}
      {isExamModalOpen && (
        <div className="modal-overlay" style={{
          position: 'fixed',
          top: 0, left: 0, right: 0, bottom: 0,
          backgroundColor: 'rgba(0,0,0,0.6)',
          backdropFilter: 'blur(4px)',
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          zIndex: 1000
        }}>
          <div className="glass-card" style={{ width: '450px', padding: '2rem', position: 'relative' }}>
            <button 
              onClick={() => setIsExamModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem' }}>
              {editingExam ? 'Edit Exam Terms' : 'Create Exam Term'}
            </h3>
            
            <form onSubmit={handleExamSubmit}>
              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Exam Name *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. Mid-Term Examination 2026"
                  value={examForm.name}
                  onChange={(e) => setExamForm({ ...examForm, name: e.target.value })}
                  required
                />
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Exam Type *</label>
                  <select 
                    className="form-control"
                    value={examForm.type}
                    onChange={(e) => setExamForm({ ...examForm, type: e.target.value })}
                    required
                  >
                    <option value="MID_TERM">Mid Term</option>
                    <option value="FINAL">Final Exam</option>
                    <option value="UNIT_TEST">Unit Test</option>
                    <option value="SLIP_TEST">Slip Test</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Academic Session *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. 2026-2027"
                    value={examForm.academicYear}
                    onChange={(e) => setExamForm({ ...examForm, academicYear: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Start Date *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={examForm.startDate}
                    onChange={(e) => setExamForm({ ...examForm, startDate: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>End Date *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={examForm.endDate}
                    onChange={(e) => setExamForm({ ...examForm, endDate: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div className="form-group" style={{ marginBottom: '1.75rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Publication Status *</label>
                <select 
                  className="form-control"
                  value={examForm.status}
                  onChange={(e) => setExamForm({ ...examForm, status: e.target.value })}
                  required
                >
                  <option value="DRAFT">Draft</option>
                  <option value="PUBLISHED">Published</option>
                  <option value="ONGOING">Ongoing</option>
                  <option value="COMPLETED">Completed</option>
                </select>
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsExamModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Exam</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Schedule Modal */}
      {isScheduleModalOpen && (
        <div className="modal-overlay" style={{
          position: 'fixed',
          top: 0, left: 0, right: 0, bottom: 0,
          backgroundColor: 'rgba(0,0,0,0.6)',
          backdropFilter: 'blur(4px)',
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          zIndex: 1000
        }}>
          <div className="glass-card" style={{ width: '550px', padding: '2rem', position: 'relative' }}>
            <button 
              onClick={() => setIsScheduleModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem' }}>
              {editingSchedule ? 'Modify Schedule Listing' : 'Add Schedule Listing'}
            </h3>
            
            <form onSubmit={handleScheduleSubmit}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Associated Class Room *</label>
                  <select 
                    className="form-control"
                    value={scheduleForm.classId}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, classId: e.target.value })}
                    required
                  >
                    <option value="">Select Class Room</option>
                    {classes.map(c => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Subject Name *</label>
                  <select 
                    className="form-control"
                    value={scheduleForm.subjectId}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, subjectId: e.target.value })}
                    required
                  >
                    <option value="">Select Subject</option>
                    {subjects.map(s => (
                      <option key={s.id} value={s.id}>{s.name} ({s.code})</option>
                    ))}
                  </select>
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Exam Date *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={scheduleForm.examDate}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, examDate: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Class Room Hall No.</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. Hall 4B"
                    value={scheduleForm.roomNumber}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, roomNumber: e.target.value })}
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Start Time *</label>
                  <input 
                    type="time"
                    className="form-control"
                    value={scheduleForm.startTime}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, startTime: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>End Time *</label>
                  <input 
                    type="time"
                    className="form-control"
                    value={scheduleForm.endTime}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, endTime: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.75rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Max Marks *</label>
                  <input 
                    type="number"
                    className="form-control"
                    value={scheduleForm.maxMarks}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, maxMarks: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Passing Marks *</label>
                  <input 
                    type="number"
                    className="form-control"
                    value={scheduleForm.passingMarks}
                    onChange={(e) => setScheduleForm({ ...scheduleForm, passingMarks: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsScheduleModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Schedule</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ExamsManager;
