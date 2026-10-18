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
  CalendarDays,
  Clock
} from 'lucide-react';

const TimetableManager = () => {
  const [timetableEntries, setTimetableEntries] = useState([]);
  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [teachers, setTeachers] = useState([]);
  
  // Filter state
  const [selectedClass, setSelectedClass] = useState('');
  const [selectedSection, setSelectedSection] = useState('');

  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingEntry, setEditingEntry] = useState(null);

  const [form, setForm] = useState({
    classId: '',
    sectionId: '',
    subjectId: '',
    teacherId: '',
    dayOfWeek: 'MONDAY',
    periodNumber: '1',
    startTime: '09:00',
    endTime: '09:45'
  });

  const [alert, setAlert] = useState(null);

  const showAlert = (type, message) => {
    setAlert({ type, message });
    setTimeout(() => setAlert(null), 4000);
  };

  const fetchTimetable = async () => {
    setLoading(true);
    try {
      if (selectedClass && selectedSection) {
        const response = await api.get(`/timetable/class/${selectedClass}/section/${selectedSection}`);
        setTimetableEntries(response.data.data || []);
      } else {
        const response = await api.get('/timetable');
        setTimetableEntries(response.data.data || []);
      }
    } catch (e) {
      console.error('Failed to fetch timetable entries', e);
      showAlert('error', 'Failed to retrieve timetable database.');
    } finally {
      setLoading(false);
    }
  };

  const fetchFiltersData = async () => {
    try {
      const [classesRes, sectionsRes, subjectsRes, teachersRes] = await Promise.all([
        api.get('/classes?size=100'),
        api.get('/sections'),
        api.get('/subjects?size=100'),
        api.get('/teachers?size=100')
      ]);
      setClasses(classesRes.data.data.content || []);
      setSections(sectionsRes.data.data || []);
      setSubjects(subjectsRes.data.data.content || []);
      setTeachers(teachersRes.data.data.content || []);
    } catch (e) {
      console.error('Failed to load filter metadata options', e);
    }
  };

  useEffect(() => {
    fetchFiltersData();
  }, []);

  useEffect(() => {
    fetchTimetable();
  }, [selectedClass, selectedSection]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.classId || !form.sectionId || !form.subjectId || !form.teacherId || !form.dayOfWeek || !form.periodNumber || !form.startTime || !form.endTime) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      // Ensure time string is in correct LocalTime parseable format e.g. "09:00:00"
      const formatTime = (timeStr) => timeStr.length === 5 ? `${timeStr}:00` : timeStr;

      const payload = {
        classId: Number(form.classId),
        sectionId: Number(form.sectionId),
        subjectId: Number(form.subjectId),
        teacherId: Number(form.teacherId),
        dayOfWeek: form.dayOfWeek,
        periodNumber: Number(form.periodNumber),
        startTime: formatTime(form.startTime),
        endTime: formatTime(form.endTime)
      };

      if (editingEntry) {
        await api.put(`/timetable/${editingEntry.id}`, payload);
        showAlert('success', 'Timetable entry updated successfully.');
      } else {
        await api.post('/timetable', payload);
        showAlert('success', 'Timetable entry created successfully.');
      }
      setIsModalOpen(false);
      fetchTimetable();
      resetForm();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save timetable entry.');
    }
  };

  const handleEdit = (entry) => {
    setEditingEntry(entry);
    
    // Convert e.g. "09:00:00" to "09:00" for HTML time input
    const trimTime = (timeStr) => timeStr ? timeStr.substring(0, 5) : '';

    setForm({
      classId: entry.schoolClass?.id || '',
      sectionId: entry.section?.id || '',
      subjectId: entry.subject?.id || '',
      teacherId: entry.teacher?.id || '',
      dayOfWeek: entry.dayOfWeek,
      periodNumber: entry.periodNumber.toString(),
      startTime: trimTime(entry.startTime),
      endTime: trimTime(entry.endTime)
    });
    setIsModalOpen(true);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this timetable entry?')) return;
    try {
      await api.delete(`/timetable/${id}`);
      showAlert('success', 'Timetable entry deleted.');
      fetchTimetable();
    } catch (err) {
      showAlert('error', 'Failed to delete timetable entry.');
    }
  };

  const resetForm = () => {
    setForm({
      classId: '',
      sectionId: '',
      subjectId: '',
      teacherId: '',
      dayOfWeek: 'MONDAY',
      periodNumber: '1',
      startTime: '09:00',
      endTime: '09:45'
    });
    setEditingEntry(null);
  };

  const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
  const periods = [1, 2, 3, 4, 5, 6, 7, 8];

  // Map entries into visual grid helper
  const getGridEntry = (day, periodNum) => {
    return timetableEntries.find(e => e.dayOfWeek === day && e.periodNumber === periodNum);
  };

  const filteredSections = sections.filter(s => !form.classId || s.schoolClass?.id === Number(form.classId));
  const filterViewSections = sections.filter(s => !selectedClass || s.schoolClass?.id === Number(selectedClass));

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Timetables & Class Schedules" />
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

          {/* Filtering Options */}
          <div className="glass-card" style={{ marginBottom: '1.5rem', display: 'flex', gap: '1.5rem', alignItems: 'center', flexWrap: 'wrap' }}>
            <div className="form-group" style={{ margin: 0, minWidth: '220px' }}>
              <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--text-secondary)', marginBottom: '0.4rem' }}>Filter Class Room</label>
              <select 
                className="form-control"
                value={selectedClass}
                onChange={(e) => {
                  setSelectedClass(e.target.value);
                  setSelectedSection('');
                }}
              >
                <option value="">All Classes (Displaying Database List)</option>
                {classes.map(c => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
            </div>

            {selectedClass && (
              <div className="form-group" style={{ margin: 0, minWidth: '220px' }}>
                <label style={{ display: 'block', fontSize: '0.8rem', color: 'var(--text-secondary)', marginBottom: '0.4rem' }}>Filter Section</label>
                <select 
                  className="form-control"
                  value={selectedSection}
                  onChange={(e) => setSelectedSection(e.target.value)}
                >
                  <option value="">Select Section</option>
                  {filterViewSections.map(s => (
                    <option key={s.id} value={s.id}>{s.name} ({s.code})</option>
                  ))}
                </select>
              </div>
            )}

            <button 
              onClick={() => {
                resetForm();
                setIsModalOpen(true);
              }}
              className="btn btn-primary"
              style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginLeft: 'auto', alignSelf: 'end' }}
            >
              <Plus size={16} /> Add Class Entry
            </button>
          </div>

          {selectedClass && selectedSection ? (
            /* ================= VISUAL WEEK MATRIX GRID ================= */
            <div className="glass-card" style={{ overflowX: 'auto', padding: '1.5rem' }}>
              <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <CalendarDays size={20} className="text-primary" />
                Schedule Matrix: {classes.find(c => c.id === Number(selectedClass))?.name} - {sections.find(s => s.id === Number(selectedSection))?.name}
              </h3>
              
              <table className="timetable-grid" style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'center' }}>
                <thead>
                  <tr>
                    <th style={{ padding: '1rem', border: '1px solid rgba(255,255,255,0.08)', backgroundColor: 'rgba(255,255,255,0.02)', color: 'var(--text-secondary)' }}>Day</th>
                    {periods.map(p => (
                      <th key={p} style={{ padding: '1rem', border: '1px solid rgba(255,255,255,0.08)', backgroundColor: 'rgba(255,255,255,0.02)', color: 'var(--text-secondary)' }}>
                        Period {p}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {days.map(day => (
                    <tr key={day}>
                      <td style={{ 
                        padding: '1rem', 
                        border: '1px solid rgba(255,255,255,0.08)', 
                        fontWeight: 700, 
                        color: 'var(--text-primary)',
                        textAlign: 'left',
                        backgroundColor: 'rgba(255,255,255,0.01)'
                      }}>
                        {day}
                      </td>
                      {periods.map(p => {
                        const entry = getGridEntry(day, p);
                        return (
                          <td key={p} style={{ 
                            padding: '0.75rem', 
                            border: '1px solid rgba(255,255,255,0.08)',
                            height: '90px',
                            verticalAlign: 'middle',
                            position: 'relative'
                          }}>
                            {entry ? (
                              <div className="glass-card" style={{ 
                                padding: '0.5rem', 
                                margin: 0, 
                                fontSize: '0.8rem',
                                border: '1px solid rgba(99, 102, 241, 0.15)',
                                backgroundColor: 'rgba(99, 102, 241, 0.05)',
                                borderRadius: '6px',
                                display: 'flex',
                                flexDirection: 'column',
                                height: '100%',
                                justifyContent: 'space-between',
                                position: 'relative'
                              }}>
                                <span style={{ fontWeight: 700, display: 'block', color: 'var(--text-primary)' }}>{entry.subject?.name}</span>
                                <span style={{ color: 'var(--text-secondary)', display: 'block', fontSize: '0.75rem' }}>
                                  {entry.teacher?.firstName} {entry.teacher?.lastName.substring(0, 1)}.
                                </span>
                                <span style={{ color: 'var(--text-muted)', fontSize: '0.7rem', display: 'flex', alignItems: 'center', gap: '0.2rem', justifyContent: 'center' }}>
                                  <Clock size={10} /> {entry.startTime.substring(0, 5)}-{entry.endTime.substring(0, 5)}
                                </span>
                                <div style={{ display: 'flex', gap: '0.4rem', justifyContent: 'center', marginTop: '0.25rem' }}>
                                  <button onClick={() => handleEdit(entry)} style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer', padding: 0 }} title="Edit"><Edit size={12} /></button>
                                  <button onClick={() => handleDelete(entry.id)} style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer', padding: 0 }} title="Delete"><Trash2 size={12} /></button>
                                </div>
                              </div>
                            ) : (
                              <span style={{ color: 'var(--text-muted)', fontSize: '0.75rem' }}>-</span>
                            )}
                          </td>
                        );
                      })}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            /* ================= GENERAL LIST TABLE VIEW ================= */
            <div className="glass-card">
              <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1.5rem' }}>Timetable Catalog List</h3>
              {loading ? (
                <p style={{ textAlign: 'center', padding: '2rem' }}>Loading catalog...</p>
              ) : timetableEntries.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No timetable entries. Please filter Class and Section to manage scheduling matrix visually.</p>
              ) : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Class Room</th>
                        <th>Section</th>
                        <th>Day of Week</th>
                        <th>Period</th>
                        <th>Subject</th>
                        <th>Teacher</th>
                        <th>Time Interval</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {timetableEntries.map(e => (
                        <tr key={e.id}>
                          <td style={{ fontWeight: 600 }}>{e.schoolClass?.name}</td>
                          <td>{e.section?.name}</td>
                          <td>{e.dayOfWeek}</td>
                          <td>Period {e.periodNumber}</td>
                          <td>{e.subject?.name}</td>
                          <td>{e.teacher?.firstName} {e.teacher?.lastName}</td>
                          <td>{e.startTime.substring(0, 5)} - {e.endTime.substring(0, 5)}</td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.75rem' }}>
                              <button 
                                onClick={() => handleEdit(e)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                              >
                                <Edit size={16} />
                              </button>
                              <button 
                                onClick={() => handleDelete(e.id)}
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
          )}
        </div>
      </div>

      {/* Entry Modal */}
      {isModalOpen && (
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
              onClick={() => setIsModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem' }}>
              {editingEntry ? 'Edit Class Period Entry' : 'Create Class Period Entry'}
            </h3>
            
            <form onSubmit={handleSubmit}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Class Room *</label>
                  <select 
                    className="form-control"
                    value={form.classId}
                    onChange={(e) => setForm({ ...form, classId: e.target.value, sectionId: '' })}
                    required
                  >
                    <option value="">Select Class Room</option>
                    {classes.map(c => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Section/Wing *</label>
                  <select 
                    className="form-control"
                    value={form.sectionId}
                    onChange={(e) => setForm({ ...form, sectionId: e.target.value })}
                    required
                    disabled={!form.classId}
                  >
                    <option value="">Select Section</option>
                    {filteredSections.map(s => (
                      <option key={s.id} value={s.id}>{s.name} ({s.code})</option>
                    ))}
                  </select>
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Subject *</label>
                  <select 
                    className="form-control"
                    value={form.subjectId}
                    onChange={(e) => setForm({ ...form, subjectId: e.target.value })}
                    required
                  >
                    <option value="">Select Subject</option>
                    {subjects.map(s => (
                      <option key={s.id} value={s.id}>{s.name} ({s.code})</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Assigned Instructor *</label>
                  <select 
                    className="form-control"
                    value={form.teacherId}
                    onChange={(e) => setForm({ ...form, teacherId: e.target.value })}
                    required
                  >
                    <option value="">Select Teacher</option>
                    {teachers.map(t => (
                      <option key={t.id} value={t.id}>{t.firstName} {t.lastName} ({t.employeeId})</option>
                    ))}
                  </select>
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Day of Week *</label>
                  <select 
                    className="form-control"
                    value={form.dayOfWeek}
                    onChange={(e) => setForm({ ...form, dayOfWeek: e.target.value })}
                    required
                  >
                    {days.map(d => (
                      <option key={d} value={d}>{d}</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Period Number *</label>
                  <select 
                    className="form-control"
                    value={form.periodNumber}
                    onChange={(e) => setForm({ ...form, periodNumber: e.target.value })}
                    required
                  >
                    {periods.map(p => (
                      <option key={p} value={p}>Period {p}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.75rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Start Time *</label>
                  <input 
                    type="time"
                    className="form-control"
                    value={form.startTime}
                    onChange={(e) => setForm({ ...form, startTime: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>End Time *</label>
                  <input 
                    type="time"
                    className="form-control"
                    value={form.endTime}
                    onChange={(e) => setForm({ ...form, endTime: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Entry</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default TimetableManager;
