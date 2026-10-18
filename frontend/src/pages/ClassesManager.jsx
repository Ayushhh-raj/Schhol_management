import React, { useState, useEffect } from 'react';
import api from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { 
  Plus, 
  Edit, 
  Trash2, 
  BookOpen, 
  Layers, 
  X, 
  Search, 
  CheckCircle, 
  AlertCircle,
  Columns
} from 'lucide-react';

const ClassesManager = () => {
  const [activeTab, setActiveTab] = useState('classes'); // 'classes', 'sections', 'subjects'
  
  // Shared loading & alert states
  const [loading, setLoading] = useState(false);
  const [alert, setAlert] = useState(null);

  // States for Classes
  const [classes, setClasses] = useState([]);
  const [classTeachers, setClassTeachers] = useState([]);
  const [classSearch, setClassSearch] = useState('');
  const [isClassModalOpen, setIsClassModalOpen] = useState(false);
  const [editingClass, setEditingClass] = useState(null);
  const [classForm, setClassForm] = useState({
    name: '',
    code: '',
    academicYear: '2026-2027',
    classTeacherId: ''
  });
  
  // Assign Subjects modal
  const [isAssignModalOpen, setIsAssignModalOpen] = useState(false);
  const [selectedClassForSubjects, setSelectedClassForSubjects] = useState(null);
  const [assignedSubjectIds, setAssignedSubjectIds] = useState([]);

  // States for Sections
  const [sections, setSections] = useState([]);
  const [sectionSearch, setSectionSearch] = useState('');
  const [isSectionModalOpen, setIsSectionModalOpen] = useState(false);
  const [editingSection, setEditingSection] = useState(null);
  const [sectionForm, setSectionForm] = useState({
    name: '',
    code: '',
    classId: '',
    sectionTeacherId: ''
  });

  // States for Subjects
  const [subjects, setSubjects] = useState([]);
  const [subjectSearch, setSubjectSearch] = useState('');
  const [isSubjectModalOpen, setIsSubjectModalOpen] = useState(false);
  const [editingSubject, setEditingSubject] = useState(null);
  const [subjectForm, setSubjectForm] = useState({
    name: '',
    code: '',
    description: ''
  });

  const showAlert = (type, message) => {
    setAlert({ type, message });
    setTimeout(() => setAlert(null), 4000);
  };

  // Fetch Classes
  const fetchClasses = async () => {
    try {
      const response = await api.get('/classes?size=100');
      setClasses(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to fetch classes', e);
    }
  };

  // Fetch Sections
  const fetchSections = async () => {
    try {
      const response = await api.get('/sections');
      setSections(response.data.data || []);
    } catch (e) {
      console.error('Failed to fetch sections', e);
    }
  };

  // Fetch Subjects
  const fetchSubjects = async () => {
    try {
      const response = await api.get('/subjects?size=100');
      setSubjects(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to fetch subjects', e);
    }
  };

  // Fetch Teachers (for class/section teachers)
  const fetchTeachers = async () => {
    try {
      const response = await api.get('/teachers?size=100');
      setClassTeachers(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to fetch teachers', e);
    }
  };

  useEffect(() => {
    setLoading(true);
    const loadInitialData = async () => {
      await Promise.all([fetchClasses(), fetchSections(), fetchSubjects(), fetchTeachers()]);
      setLoading(false);
    };
    loadInitialData();
  }, []);

  // Class Form Handlers
  const handleClassSubmit = async (e) => {
    e.preventDefault();
    if (!classForm.name || !classForm.code || !classForm.academicYear) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      const payload = {
        name: classForm.name,
        code: classForm.code,
        academicYear: classForm.academicYear,
        classTeacherId: classForm.classTeacherId ? Number(classForm.classTeacherId) : null
      };

      if (editingClass) {
        await api.put(`/classes/${editingClass.id}`, payload);
        showAlert('success', 'Class updated successfully.');
      } else {
        await api.post('/classes', payload);
        showAlert('success', 'Class created successfully.');
      }
      setIsClassModalOpen(false);
      fetchClasses();
      setClassForm({ name: '', code: '', academicYear: '2026-2027', classTeacherId: '' });
      setEditingClass(null);
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save class.');
    }
  };

  const handleEditClass = (cls) => {
    setEditingClass(cls);
    setClassForm({
      name: cls.name,
      code: cls.code,
      academicYear: cls.academicYear,
      classTeacherId: cls.classTeacher?.id || ''
    });
    setIsClassModalOpen(true);
  };

  const handleDeleteClass = async (id) => {
    if (!window.confirm('Are you sure you want to delete this class? All associated records will be affected.')) return;
    try {
      await api.delete(`/classes/${id}`);
      showAlert('success', 'Class deleted successfully.');
      fetchClasses();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to delete class.');
    }
  };

  // Open Subject Assignment
  const handleOpenAssignSubjects = async (cls) => {
    setSelectedClassForSubjects(cls);
    try {
      const response = await api.get(`/classes/${cls.id}/subjects`);
      setAssignedSubjectIds(response.data.data.map(s => s.id) || []);
      setIsAssignModalOpen(true);
    } catch (err) {
      showAlert('error', 'Failed to fetch currently assigned subjects.');
    }
  };

  const handleAssignSubjectsSubmit = async () => {
    try {
      await api.post(`/classes/${selectedClassForSubjects.id}/subjects`, assignedSubjectIds);
      showAlert('success', 'Subjects successfully assigned to class.');
      setIsAssignModalOpen(false);
      fetchClasses();
    } catch (err) {
      showAlert('error', 'Failed to assign subjects to class.');
    }
  };

  // Section Form Handlers
  const handleSectionSubmit = async (e) => {
    e.preventDefault();
    if (!sectionForm.name || !sectionForm.code || !sectionForm.classId) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      const payload = {
        name: sectionForm.name,
        code: sectionForm.code,
        classId: Number(sectionForm.classId),
        sectionTeacherId: sectionForm.sectionTeacherId ? Number(sectionForm.sectionTeacherId) : null
      };

      if (editingSection) {
        await api.put(`/sections/${editingSection.id}`, payload);
        showAlert('success', 'Section updated successfully.');
      } else {
        await api.post('/sections', payload);
        showAlert('success', 'Section created successfully.');
      }
      setIsSectionModalOpen(false);
      fetchSections();
      setSectionForm({ name: '', code: '', classId: '', sectionTeacherId: '' });
      setEditingSection(null);
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save section.');
    }
  };

  const handleEditSection = (sec) => {
    setEditingSection(sec);
    setSectionForm({
      name: sec.name,
      code: sec.code,
      classId: sec.schoolClass?.id || '',
      sectionTeacherId: sec.sectionTeacher?.id || ''
    });
    setIsSectionModalOpen(true);
  };

  const handleDeleteSection = async (id) => {
    if (!window.confirm('Are you sure you want to delete this section?')) return;
    try {
      await api.delete(`/sections/${id}`);
      showAlert('success', 'Section deleted successfully.');
      fetchSections();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to delete section.');
    }
  };

  // Subject Form Handlers
  const handleSubjectSubmit = async (e) => {
    e.preventDefault();
    if (!subjectForm.name || !subjectForm.code) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      if (editingSubject) {
        await api.put(`/subjects/${editingSubject.id}`, subjectForm);
        showAlert('success', 'Subject updated successfully.');
      } else {
        await api.post('/subjects', subjectForm);
        showAlert('success', 'Subject created successfully.');
      }
      setIsSubjectModalOpen(false);
      fetchSubjects();
      setSubjectForm({ name: '', code: '', description: '' });
      setEditingSubject(null);
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save subject.');
    }
  };

  const handleEditSubject = (sub) => {
    setEditingSubject(sub);
    setSubjectForm({
      name: sub.name,
      code: sub.code,
      description: sub.description || ''
    });
    setIsSubjectModalOpen(true);
  };

  const handleDeleteSubject = async (id) => {
    if (!window.confirm('Are you sure you want to delete this subject?')) return;
    try {
      await api.delete(`/subjects/${id}`);
      showAlert('success', 'Subject deleted successfully.');
      fetchSubjects();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to delete subject.');
    }
  };

  const toggleSubjectSelection = (subId) => {
    if (assignedSubjectIds.includes(subId)) {
      setAssignedSubjectIds(assignedSubjectIds.filter(id => id !== subId));
    } else {
      setAssignedSubjectIds([...assignedSubjectIds, subId]);
    }
  };

  const filteredClasses = classes.filter(cls => 
    cls.name.toLowerCase().includes(classSearch.toLowerCase()) ||
    cls.code.toLowerCase().includes(classSearch.toLowerCase())
  );

  const filteredSections = sections.filter(sec => 
    sec.name.toLowerCase().includes(sectionSearch.toLowerCase()) ||
    sec.code.toLowerCase().includes(sectionSearch.toLowerCase()) ||
    sec.schoolClass?.name.toLowerCase().includes(sectionSearch.toLowerCase())
  );

  const filteredSubjects = subjects.filter(sub => 
    sub.name.toLowerCase().includes(subjectSearch.toLowerCase()) ||
    sub.code.toLowerCase().includes(subjectSearch.toLowerCase())
  );

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Academic Infrastructure Manager" />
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

          {/* Module Tabs */}
          <div style={{ display: 'flex', gap: '1rem', marginBottom: '2rem', borderBottom: '1px solid rgba(255,255,255,0.08)', paddingBottom: '1px' }}>
            <button 
              onClick={() => setActiveTab('classes')}
              style={{
                padding: '0.75rem 1.5rem',
                backgroundColor: 'transparent',
                border: 'none',
                color: activeTab === 'classes' ? 'var(--primary)' : 'var(--text-secondary)',
                borderBottom: activeTab === 'classes' ? '2px solid var(--primary)' : '2px solid transparent',
                cursor: 'pointer',
                fontWeight: 600,
                fontSize: '1rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem'
              }}
            >
              <Layers size={18} />
              Manage Classes
            </button>
            <button 
              onClick={() => setActiveTab('sections')}
              style={{
                padding: '0.75rem 1.5rem',
                backgroundColor: 'transparent',
                border: 'none',
                color: activeTab === 'sections' ? 'var(--primary)' : 'var(--text-secondary)',
                borderBottom: activeTab === 'sections' ? '2px solid var(--primary)' : '2px solid transparent',
                cursor: 'pointer',
                fontWeight: 600,
                fontSize: '1rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem'
              }}
            >
              <Columns size={18} />
              Manage Sections
            </button>
            <button 
              onClick={() => setActiveTab('subjects')}
              style={{
                padding: '0.75rem 1.5rem',
                backgroundColor: 'transparent',
                border: 'none',
                color: activeTab === 'subjects' ? 'var(--primary)' : 'var(--text-secondary)',
                borderBottom: activeTab === 'subjects' ? '2px solid var(--primary)' : '2px solid transparent',
                cursor: 'pointer',
                fontWeight: 600,
                fontSize: '1rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem'
              }}
            >
              <BookOpen size={18} />
              Manage Subjects
            </button>
          </div>

          {activeTab === 'classes' && (
            /* ==================== CLASSES SUB-MODULE ==================== */
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                <div style={{ position: 'relative', width: '300px' }}>
                  <Search style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} size={16} />
                  <input 
                    type="text"
                    placeholder="Search classes..."
                    value={classSearch}
                    onChange={(e) => setClassSearch(e.target.value)}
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
                    setEditingClass(null);
                    setClassForm({ name: '', code: '', academicYear: '2026-2027', classTeacherId: '' });
                    setIsClassModalOpen(true);
                  }}
                  className="btn btn-primary"
                  style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
                >
                  <Plus size={16} /> Add Class
                </button>
              </div>

              {loading ? (
                <p style={{ textAlign: 'center', padding: '2rem' }}>Loading Classes...</p>
              ) : filteredClasses.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No classes found.</p>
              ) : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Class Name</th>
                        <th>Class Code</th>
                        <th>Academic Year</th>
                        <th>Class Teacher</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredClasses.map(cls => (
                        <tr key={cls.id}>
                          <td style={{ fontWeight: 600 }}>{cls.name}</td>
                          <td><span className="badge" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>{cls.code}</span></td>
                          <td>{cls.academicYear}</td>
                          <td>
                            {cls.classTeacher ? (
                              `${cls.classTeacher.firstName} ${cls.classTeacher.lastName}`
                            ) : (
                              <span style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>Not Assigned</span>
                            )}
                          </td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.75rem' }}>
                              <button 
                                onClick={() => handleOpenAssignSubjects(cls)}
                                className="btn"
                                style={{
                                  padding: '0.4rem 0.8rem',
                                  fontSize: '0.85rem',
                                  backgroundColor: 'rgba(245, 158, 11, 0.15)',
                                  color: 'var(--accent-amber)',
                                  border: 'none',
                                  borderRadius: '6px',
                                  cursor: 'pointer'
                                }}
                              >
                                Assign Subjects
                              </button>
                              <button 
                                onClick={() => handleEditClass(cls)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                title="Edit Class"
                              >
                                <Edit size={16} />
                              </button>
                              <button 
                                onClick={() => handleDeleteClass(cls.id)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                title="Delete Class"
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

          {activeTab === 'sections' && (
            /* ==================== SECTIONS SUB-MODULE ==================== */
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                <div style={{ position: 'relative', width: '300px' }}>
                  <Search style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} size={16} />
                  <input 
                    type="text"
                    placeholder="Search sections..."
                    value={sectionSearch}
                    onChange={(e) => setSectionSearch(e.target.value)}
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
                    setEditingSection(null);
                    setSectionForm({ name: '', code: '', classId: '', sectionTeacherId: '' });
                    setIsSectionModalOpen(true);
                  }}
                  className="btn btn-primary"
                  style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
                >
                  <Plus size={16} /> Add Section
                </button>
              </div>

              {loading ? (
                <p style={{ textAlign: 'center', padding: '2rem' }}>Loading Sections...</p>
              ) : filteredSections.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No sections defined.</p>
              ) : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Section Name</th>
                        <th>Section Code</th>
                        <th>Class Room</th>
                        <th>Section Teacher</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredSections.map(sec => (
                        <tr key={sec.id}>
                          <td style={{ fontWeight: 600 }}>{sec.name}</td>
                          <td><span className="badge" style={{ backgroundColor: 'rgba(6, 182, 212, 0.15)', color: 'var(--accent-cyan)' }}>{sec.code}</span></td>
                          <td>{sec.schoolClass?.name}</td>
                          <td>
                            {sec.sectionTeacher ? (
                              `${sec.sectionTeacher.firstName} ${sec.sectionTeacher.lastName}`
                            ) : (
                              <span style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>Not Assigned</span>
                            )}
                          </td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.75rem' }}>
                              <button 
                                onClick={() => handleEditSection(sec)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                title="Edit Section"
                              >
                                <Edit size={16} />
                              </button>
                              <button 
                                onClick={() => handleDeleteSection(sec.id)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                title="Delete Section"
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

          {activeTab === 'subjects' && (
            /* ==================== SUBJECTS SUB-MODULE ==================== */
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                <div style={{ position: 'relative', width: '300px' }}>
                  <Search style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} size={16} />
                  <input 
                    type="text"
                    placeholder="Search subjects..."
                    value={subjectSearch}
                    onChange={(e) => setSubjectSearch(e.target.value)}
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
                    setEditingSubject(null);
                    setSubjectForm({ name: '', code: '', description: '' });
                    setIsSubjectModalOpen(true);
                  }}
                  className="btn btn-primary"
                  style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
                >
                  <Plus size={16} /> Add Subject
                </button>
              </div>

              {loading ? (
                <p style={{ textAlign: 'center', padding: '2rem' }}>Loading Subjects...</p>
              ) : filteredSubjects.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No subjects found.</p>
              ) : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Subject Name</th>
                        <th>Subject Code</th>
                        <th>Description</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredSubjects.map(sub => (
                        <tr key={sub.id}>
                          <td style={{ fontWeight: 600 }}>{sub.name}</td>
                          <td><span className="badge" style={{ backgroundColor: 'rgba(6, 182, 212, 0.15)', color: 'var(--accent-cyan)' }}>{sub.code}</span></td>
                          <td>{sub.description || <span style={{ color: 'var(--text-muted)' }}>No description</span>}</td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.75rem' }}>
                              <button 
                                onClick={() => handleEditSubject(sub)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                title="Edit Subject"
                              >
                                <Edit size={16} />
                              </button>
                              <button 
                                onClick={() => handleDeleteSubject(sub.id)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                title="Delete Subject"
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

      {/* Class Modal */}
      {isClassModalOpen && (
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
              onClick={() => setIsClassModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem' }}>
              {editingClass ? 'Edit Class Parameters' : 'Register New Class'}
            </h3>
            
            <form onSubmit={handleClassSubmit}>
              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Class Name *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. Class 10 - Section A"
                  value={classForm.name}
                  onChange={(e) => setClassForm({ ...classForm, name: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Class Code *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. C10-A"
                  value={classForm.code}
                  onChange={(e) => setClassForm({ ...classForm, code: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Academic Year *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. 2026-2027"
                  value={classForm.academicYear}
                  onChange={(e) => setClassForm({ ...classForm, academicYear: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.75rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Class Teacher</label>
                <select 
                  className="form-control"
                  value={classForm.classTeacherId}
                  onChange={(e) => setClassForm({ ...classForm, classTeacherId: e.target.value })}
                >
                  <option value="">Select Class Teacher (Optional)</option>
                  {classTeachers.map(t => (
                    <option key={t.id} value={t.id}>{t.firstName} {t.lastName} ({t.employeeId})</option>
                  ))}
                </select>
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsClassModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Class</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Section Modal */}
      {isSectionModalOpen && (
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
              onClick={() => setIsSectionModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem' }}>
              {editingSection ? 'Edit Section Details' : 'Create New Section'}
            </h3>
            
            <form onSubmit={handleSectionSubmit}>
              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Section Name *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. Section A"
                  value={sectionForm.name}
                  onChange={(e) => setSectionForm({ ...sectionForm, name: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Section Code *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. A"
                  value={sectionForm.code}
                  onChange={(e) => setSectionForm({ ...sectionForm, code: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Associated Class Room *</label>
                <select 
                  className="form-control"
                  value={sectionForm.classId}
                  onChange={(e) => setSectionForm({ ...sectionForm, classId: e.target.value })}
                  required
                >
                  <option value="">Select Associated Class</option>
                  {classes.map(c => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </div>

              <div className="form-group" style={{ marginBottom: '1.75rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Section Tutor/Teacher</label>
                <select 
                  className="form-control"
                  value={sectionForm.sectionTeacherId}
                  onChange={(e) => setSectionForm({ ...sectionForm, sectionTeacherId: e.target.value })}
                >
                  <option value="">Select Tutor (Optional)</option>
                  {classTeachers.map(t => (
                    <option key={t.id} value={t.id}>{t.firstName} {t.lastName}</option>
                  ))}
                </select>
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsSectionModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Section</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Subject Modal */}
      {isSubjectModalOpen && (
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
              onClick={() => setIsSubjectModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem' }}>
              {editingSubject ? 'Edit Subject Parameters' : 'Create New Subject'}
            </h3>
            
            <form onSubmit={handleSubjectSubmit}>
              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Subject Name *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. Mathematics"
                  value={subjectForm.name}
                  onChange={(e) => setSubjectForm({ ...subjectForm, name: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Subject Code *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. MATH-10"
                  value={subjectForm.code}
                  onChange={(e) => setSubjectForm({ ...subjectForm, code: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.75rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Description</label>
                <textarea 
                  className="form-control"
                  placeholder="Enter optional description..."
                  value={subjectForm.description}
                  onChange={(e) => setSubjectForm({ ...subjectForm, description: e.target.value })}
                  style={{ minHeight: '80px', resize: 'vertical' }}
                />
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsSubjectModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Subject</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Assign Subjects Modal */}
      {isAssignModalOpen && (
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
          <div className="glass-card" style={{ width: '500px', padding: '2rem', position: 'relative' }}>
            <button 
              onClick={() => setIsAssignModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '0.5rem' }}>
              Assign Subjects
            </h3>
            <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: '1.5rem' }}>
              Select the subjects taught in **{selectedClassForSubjects?.name}**
            </p>
            
            <div style={{ 
              maxHeight: '280px', 
              overflowY: 'auto', 
              border: '1px solid rgba(255,255,255,0.08)', 
              borderRadius: '8px', 
              padding: '1rem', 
              backgroundColor: 'rgba(0,0,0,0.15)',
              marginBottom: '1.75rem'
            }}>
              {subjects.length === 0 ? (
                <p style={{ color: 'var(--text-muted)', textAlign: 'center' }}>No subjects available. Please create subjects first.</p>
              ) : (
                <div style={{ display: 'grid', gap: '0.75rem' }}>
                  {subjects.map(sub => (
                    <label key={sub.id} style={{ 
                      display: 'flex', 
                      alignItems: 'center', 
                      gap: '0.75rem', 
                      cursor: 'pointer',
                      padding: '0.5rem',
                      borderRadius: '6px',
                      backgroundColor: assignedSubjectIds.includes(sub.id) ? 'rgba(99, 102, 241, 0.08)' : 'transparent',
                      transition: 'background-color 0.2s'
                    }}>
                      <input 
                        type="checkbox" 
                        checked={assignedSubjectIds.includes(sub.id)}
                        onChange={() => toggleSubjectSelection(sub.id)}
                        style={{ cursor: 'pointer' }}
                      />
                      <div>
                        <span style={{ fontWeight: 600, display: 'block', fontSize: '0.95rem' }}>{sub.name}</span>
                        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Code: {sub.code}</span>
                      </div>
                    </label>
                  ))}
                </div>
              )}
            </div>

            <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
              <button type="button" onClick={() => setIsAssignModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
              <button 
                type="button" 
                onClick={handleAssignSubjectsSubmit} 
                className="btn btn-primary" 
                style={{ padding: '0.6rem 1.2rem' }}
                disabled={subjects.length === 0}
              >
                Save Assignment
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ClassesManager;
