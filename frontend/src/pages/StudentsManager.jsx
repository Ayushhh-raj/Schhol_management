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
  Users,
  Contact,
  ShieldAlert
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const StudentsManager = () => {
  const { role } = useAuth();
  const isAdmin = role === 'ROLE_ADMIN';

  const [activeTab, setActiveTab] = useState('students'); // 'students' or 'parents'
  const [loading, setLoading] = useState(false);
  const [alert, setAlert] = useState(null);

  // Metadata options
  const [classes, setClasses] = useState([]);
  const [parents, setParents] = useState([]);
  
  // Student States
  const [students, setStudents] = useState([]);
  const [studentSearch, setStudentSearch] = useState('');
  const [isStudentModalOpen, setIsStudentModalOpen] = useState(false);
  const [editingStudent, setEditingStudent] = useState(null);
  const [studentForm, setStudentForm] = useState({
    admissionNumber: '',
    rollNumber: '',
    firstName: '',
    lastName: '',
    dob: '',
    gender: 'MALE',
    email: '',
    mobileNumber: '',
    address: '',
    admissionDate: '',
    classId: '',
    sectionId: '',
    parentId: '',
    username: '',
    password: ''
  });

  // Parent States
  const [parentSearch, setParentSearch] = useState('');
  const [isParentModalOpen, setIsParentModalOpen] = useState(false);
  const [editingParent, setEditingParent] = useState(null);
  const [parentForm, setParentForm] = useState({
    fatherName: '',
    motherName: '',
    guardianName: '',
    email: '',
    mobileNumber: '',
    address: '',
    occupation: '',
    username: '',
    password: ''
  });

  const showAlert = (type, message) => {
    setAlert({ type, message });
    setTimeout(() => setAlert(null), 4000);
  };

  const fetchStudents = async () => {
    try {
      const response = await api.get('/students?size=100');
      setStudents(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to load students', e);
    }
  };

  const fetchClasses = async () => {
    try {
      const response = await api.get('/classes?size=100');
      setClasses(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to load classes', e);
    }
  };

  const fetchParents = async () => {
    try {
      const response = await api.get('/parents?size=100');
      setParents(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to load parents', e);
    }
  };

  const loadAllData = async () => {
    setLoading(true);
    await Promise.all([fetchStudents(), fetchClasses(), fetchParents()]);
    setLoading(false);
  };

  useEffect(() => {
    loadAllData();
  }, []);

  // Student Form Submit
  const handleStudentSubmit = async (e) => {
    e.preventDefault();
    if (!studentForm.admissionNumber || !studentForm.rollNumber || !studentForm.firstName || !studentForm.lastName || !studentForm.dob || !studentForm.gender || !studentForm.email || !studentForm.admissionDate || !studentForm.classId) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      const payload = {
        ...studentForm,
        classId: Number(studentForm.classId),
        sectionId: studentForm.sectionId ? Number(studentForm.sectionId) : null,
        parentId: studentForm.parentId ? Number(studentForm.parentId) : null
      };

      if (editingStudent) {
        await api.put(`/students/${editingStudent.id}`, payload);
        showAlert('success', 'Student record updated successfully.');
      } else {
        await api.post('/students', payload);
        showAlert('success', 'Student successfully registered.');
      }
      setIsStudentModalOpen(false);
      fetchStudents();
      resetStudentForm();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save student record.');
    }
  };

  const handleEditStudent = (student) => {
    setEditingStudent(student);
    setFormStudentValue(student);
    setIsStudentModalOpen(true);
  };

  const setFormStudentValue = (student) => {
    setStudentForm({
      admissionNumber: student.admissionNumber,
      rollNumber: student.rollNumber,
      firstName: student.firstName,
      lastName: student.lastName,
      dob: student.dob,
      gender: student.gender,
      email: student.email,
      mobileNumber: student.mobileNumber || '',
      address: student.address || '',
      admissionDate: student.admissionDate,
      classId: student.schoolClass?.id || '',
      sectionId: student.section?.id || '',
      parentId: student.parent?.id || '',
      username: student.username || '',
      password: ''
    });
  };

  const handleDeleteStudent = async (id) => {
    if (!window.confirm('Are you sure you want to delete this student record? This will suspend their associated login account.')) return;
    try {
      await api.delete(`/students/${id}`);
      showAlert('success', 'Student record deleted successfully.');
      fetchStudents();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to delete student.');
    }
  };

  const resetStudentForm = () => {
    setStudentForm({
      admissionNumber: '',
      rollNumber: '',
      firstName: '',
      lastName: '',
      dob: '',
      gender: 'MALE',
      email: '',
      mobileNumber: '',
      address: '',
      admissionDate: '',
      classId: '',
      sectionId: '',
      parentId: '',
      username: '',
      password: ''
    });
    setEditingStudent(null);
  };

  // Parent Form Submit
  const handleParentSubmit = async (e) => {
    e.preventDefault();
    if (!parentForm.fatherName || !parentForm.motherName || !parentForm.email || !parentForm.mobileNumber) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      if (editingParent) {
        await api.put(`/parents/${editingParent.id}`, parentForm);
        showAlert('success', 'Parent profile updated successfully.');
      } else {
        await api.post('/parents', parentForm);
        showAlert('success', 'Parent account successfully registered.');
      }
      setIsParentModalOpen(false);
      fetchParents();
      resetParentForm();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save parent profile.');
    }
  };

  const handleEditParent = (parent) => {
    setEditingParent(parent);
    setParentForm({
      fatherName: parent.fatherName,
      motherName: parent.motherName,
      guardianName: parent.guardianName || '',
      email: parent.email,
      mobileNumber: parent.mobileNumber,
      address: parent.address || '',
      occupation: parent.occupation || '',
      username: parent.username || '',
      password: ''
    });
    setIsParentModalOpen(true);
  };

  const handleDeleteParent = async (id) => {
    if (!window.confirm('Are you sure you want to delete this parent account? Students linked to this parent will be orphaned.')) return;
    try {
      await api.delete(`/parents/${id}`);
      showAlert('success', 'Parent profile deleted successfully.');
      fetchParents();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to delete parent account.');
    }
  };

  const resetParentForm = () => {
    setParentForm({
      fatherName: '',
      motherName: '',
      guardianName: '',
      email: '',
      mobileNumber: '',
      address: '',
      occupation: '',
      username: '',
      password: ''
    });
    setEditingParent(null);
  };

  const filteredStudents = students.filter(s => 
    `${s.firstName} ${s.lastName}`.toLowerCase().includes(studentSearch.toLowerCase()) ||
    s.admissionNumber.toLowerCase().includes(studentSearch.toLowerCase()) ||
    s.rollNumber.toLowerCase().includes(studentSearch.toLowerCase())
  );

  const filteredParents = parents.filter(p => 
    `${p.fatherName} ${p.motherName}`.toLowerCase().includes(parentSearch.toLowerCase()) ||
    p.email.toLowerCase().includes(parentSearch.toLowerCase()) ||
    p.mobileNumber.toLowerCase().includes(parentSearch.toLowerCase())
  );

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Student & Guardian Profiles" />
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

          {/* Tabs */}
          <div style={{ display: 'flex', gap: '1rem', marginBottom: '2rem', borderBottom: '1px solid rgba(255,255,255,0.08)', paddingBottom: '1px' }}>
            <button 
              onClick={() => setActiveTab('students')}
              style={{
                padding: '0.75rem 1.5rem',
                backgroundColor: 'transparent',
                border: 'none',
                color: activeTab === 'students' ? 'var(--primary)' : 'var(--text-secondary)',
                borderBottom: activeTab === 'students' ? '2px solid var(--primary)' : '2px solid transparent',
                cursor: 'pointer',
                fontWeight: 600,
                fontSize: '1rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem'
              }}
            >
              <Users size={18} />
              Students Directory
            </button>
            <button 
              onClick={() => setActiveTab('parents')}
              style={{
                padding: '0.75rem 1.5rem',
                backgroundColor: 'transparent',
                border: 'none',
                color: activeTab === 'parents' ? 'var(--primary)' : 'var(--text-secondary)',
                borderBottom: activeTab === 'parents' ? '2px solid var(--primary)' : '2px solid transparent',
                cursor: 'pointer',
                fontWeight: 600,
                fontSize: '1rem',
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem'
              }}
            >
              <Contact size={18} />
              Parents / Guardians Directory
            </button>
          </div>

          {activeTab === 'students' ? (
            /* ==================== STUDENTS DIRECTORY ==================== */
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                <div style={{ position: 'relative', width: '300px' }}>
                  <Search style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} size={16} />
                  <input 
                    type="text"
                    placeholder="Search students..."
                    value={studentSearch}
                    onChange={(e) => setStudentSearch(e.target.value)}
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
                    resetStudentForm();
                    setIsStudentModalOpen(true);
                  }}
                  className="btn btn-primary"
                  style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
                >
                  <Plus size={16} /> Add Student
                </button>
              </div>

              {loading ? (
                <p style={{ textAlign: 'center', padding: '2rem' }}>Loading Students...</p>
              ) : filteredStudents.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No students registered.</p>
              ) : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Admission No.</th>
                        <th>Roll No.</th>
                        <th>Name</th>
                        <th>Class</th>
                        <th>Email</th>
                        <th>Admission Date</th>
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredStudents.map(s => (
                        <tr key={s.id}>
                          <td><span className="badge" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>{s.admissionNumber}</span></td>
                          <td>{s.rollNumber}</td>
                          <td style={{ fontWeight: 600 }}>{s.firstName} {s.lastName}</td>
                          <td>{s.schoolClass?.name || <span style={{ color: 'var(--text-muted)' }}>-</span>}</td>
                          <td>{s.email}</td>
                          <td>{s.admissionDate}</td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.75rem' }}>
                              <button 
                                onClick={() => handleEditStudent(s)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                title="Edit Student"
                              >
                                <Edit size={16} />
                              </button>
                              {isAdmin && (
                                <button 
                                  onClick={() => handleDeleteStudent(s.id)}
                                  style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                  title="Delete Student"
                                >
                                  <Trash2 size={16} />
                                </button>
                              )}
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
            /* ==================== PARENTS DIRECTORY ==================== */
            <div className="glass-card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
                <div style={{ position: 'relative', width: '300px' }}>
                  <Search style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} size={16} />
                  <input 
                    type="text"
                    placeholder="Search parents..."
                    value={parentSearch}
                    onChange={(e) => setParentSearch(e.target.value)}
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
                {isAdmin ? (
                  <button 
                    onClick={() => {
                      resetParentForm();
                      setIsParentModalOpen(true);
                    }}
                    className="btn btn-primary"
                    style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
                  >
                    <Plus size={16} /> Add Parent
                  </button>
                ) : (
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.85rem' }}>
                    <ShieldAlert size={16} />
                    Only Admin can create Parent accounts
                  </div>
                )}
              </div>

              {loading ? (
                <p style={{ textAlign: 'center', padding: '2rem' }}>Loading Parents...</p>
              ) : filteredParents.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No parent records registered.</p>
              ) : (
                <div className="table-responsive">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Username</th>
                        <th>Father's Name</th>
                        <th>Mother's Name</th>
                        <th>Guardian</th>
                        <th>Email</th>
                        <th>Mobile</th>
                        <th>Occupation</th>
                        {isAdmin && <th>Actions</th>}
                      </tr>
                    </thead>
                    <tbody>
                      {filteredParents.map(p => (
                        <tr key={p.id}>
                          <td><span className="badge" style={{ backgroundColor: 'rgba(6, 182, 212, 0.15)', color: 'var(--accent-cyan)' }}>{p.username}</span></td>
                          <td style={{ fontWeight: 600 }}>{p.fatherName}</td>
                          <td>{p.motherName}</td>
                          <td>{p.guardianName || <span style={{ color: 'var(--text-muted)' }}>-</span>}</td>
                          <td>{p.email}</td>
                          <td>{p.mobileNumber}</td>
                          <td>{p.occupation || <span style={{ color: 'var(--text-muted)' }}>-</span>}</td>
                          {isAdmin && (
                            <td>
                              <div style={{ display: 'flex', gap: '0.75rem' }}>
                                <button 
                                  onClick={() => handleEditParent(p)}
                                  style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                  title="Edit Parent"
                                >
                                  <Edit size={16} />
                                </button>
                                <button 
                                  onClick={() => handleDeleteParent(p.id)}
                                  style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                  title="Delete Parent"
                                >
                                  <Trash2 size={16} />
                                </button>
                              </div>
                            </td>
                          )}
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

      {/* Student Modal */}
      {isStudentModalOpen && (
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
          <div className="glass-card" style={{ width: '650px', maxHeight: '90vh', overflowY: 'auto', padding: '2rem', position: 'relative' }}>
            <button 
              onClick={() => setIsStudentModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Users size={22} className="text-primary" />
              {editingStudent ? 'Edit Student Details' : 'Register New Student'}
            </h3>
            
            <form onSubmit={handleStudentSubmit}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Admission Number *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. ADM-001"
                    value={studentForm.admissionNumber}
                    onChange={(e) => setStudentForm({ ...studentForm, admissionNumber: e.target.value })}
                    required
                    disabled={!!editingStudent}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Roll Number *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. 10"
                    value={studentForm.rollNumber}
                    onChange={(e) => setStudentForm({ ...studentForm, rollNumber: e.target.value })}
                    required
                  />
                </div>
              </div>

              {/* Credentials Fields */}
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Login Username</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Leave blank to use Admission Number"
                    value={studentForm.username}
                    onChange={(e) => setStudentForm({ ...studentForm, username: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
                    {editingStudent ? 'Reset Password' : 'Login Password'}
                  </label>
                  <input 
                    type="password"
                    className="form-control"
                    placeholder={editingStudent ? 'Leave blank to keep unchanged' : 'Leave blank to use "password"'}
                    value={studentForm.password}
                    onChange={(e) => setStudentForm({ ...studentForm, password: e.target.value })}
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>First Name *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="First Name"
                    value={studentForm.firstName}
                    onChange={(e) => setStudentForm({ ...studentForm, firstName: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Last Name *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Last Name"
                    value={studentForm.lastName}
                    onChange={(e) => setStudentForm({ ...studentForm, lastName: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Email Address *</label>
                  <input 
                    type="email"
                    className="form-control"
                    placeholder="e.g. student@school.com"
                    value={studentForm.email}
                    onChange={(e) => setStudentForm({ ...studentForm, email: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Mobile Number</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="10-15 digits"
                    value={studentForm.mobileNumber}
                    onChange={(e) => setStudentForm({ ...studentForm, mobileNumber: e.target.value })}
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Gender *</label>
                  <select 
                    className="form-control"
                    value={studentForm.gender}
                    onChange={(e) => setStudentForm({ ...studentForm, gender: e.target.value })}
                    required
                  >
                    <option value="MALE">Male</option>
                    <option value="FEMALE">Female</option>
                    <option value="OTHER">Other</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Date of Birth *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={studentForm.dob}
                    onChange={(e) => setStudentForm({ ...studentForm, dob: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Admission Date *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={studentForm.admissionDate}
                    onChange={(e) => setStudentForm({ ...studentForm, admissionDate: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Class Room *</label>
                  <select 
                    className="form-control"
                    value={studentForm.classId}
                    onChange={(e) => setStudentForm({ ...studentForm, classId: e.target.value })}
                    required
                  >
                    <option value="">Select Class Room</option>
                    {classes.map(c => (
                      <option key={c.id} value={c.id}>{c.name} ({c.code})</option>
                    ))}
                  </select>
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Section/Wing</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Enter Section ID or label (Optional)"
                    value={studentForm.sectionId}
                    onChange={(e) => setStudentForm({ ...studentForm, sectionId: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Associated Parent account</label>
                  <select 
                    className="form-control"
                    value={studentForm.parentId}
                    onChange={(e) => setStudentForm({ ...studentForm, parentId: e.target.value })}
                  >
                    <option value="">Select Parent (Optional)</option>
                    {parents.map(p => (
                      <option key={p.id} value={p.id}>{p.fatherName} & {p.motherName}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="form-group" style={{ marginBottom: '1.75rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Residential Address</label>
                <textarea 
                  className="form-control"
                  placeholder="Enter full address..."
                  value={studentForm.address}
                  onChange={(e) => setStudentForm({ ...studentForm, address: e.target.value })}
                  style={{ minHeight: '60px', resize: 'vertical' }}
                />
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsStudentModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Student Profile</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Parent Modal */}
      {isParentModalOpen && (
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
          <div className="glass-card" style={{ width: '600px', maxHeight: '90vh', overflowY: 'auto', padding: '2rem', position: 'relative' }}>
            <button 
              onClick={() => setIsParentModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Contact size={22} className="text-primary" />
              {editingParent ? 'Edit Parent Profile' : 'Register New Parent / Guardian'}
            </h3>
            
            <form onSubmit={handleParentSubmit}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Login Username *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Enter custom username"
                    value={parentForm.username}
                    onChange={(e) => setParentForm({ ...parentForm, username: e.target.value })}
                    required={!editingParent}
                    disabled={!!editingParent}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
                    {editingParent ? 'Reset Password' : 'Login Password *'}
                  </label>
                  <input 
                    type="password"
                    className="form-control"
                    placeholder={editingParent ? 'Leave blank to keep unchanged' : 'At least 6 characters'}
                    value={parentForm.password}
                    onChange={(e) => setParentForm({ ...parentForm, password: e.target.value })}
                    required={!editingParent}
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Father's Full Name *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Father's Name"
                    value={parentForm.fatherName}
                    onChange={(e) => setParentForm({ ...parentForm, fatherName: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Mother's Full Name *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Mother's Name"
                    value={parentForm.motherName}
                    onChange={(e) => setParentForm({ ...parentForm, motherName: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Email Address *</label>
                  <input 
                    type="email"
                    className="form-control"
                    placeholder="e.g. parent@school.com"
                    value={parentForm.email}
                    onChange={(e) => setParentForm({ ...parentForm, email: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Mobile Number *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. 10-15 digits"
                    value={parentForm.mobileNumber}
                    onChange={(e) => setParentForm({ ...parentForm, mobileNumber: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Guardian Name</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. uncle or relative (Optional)"
                    value={parentForm.guardianName}
                    onChange={(e) => setParentForm({ ...parentForm, guardianName: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Occupation</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. Business Analyst"
                    value={parentForm.occupation}
                    onChange={(e) => setParentForm({ ...parentForm, occupation: e.target.value })}
                  />
                </div>
              </div>

              <div className="form-group" style={{ marginBottom: '1.75rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Residential Address</label>
                <textarea 
                  className="form-control"
                  placeholder="Enter full address..."
                  value={parentForm.address}
                  onChange={(e) => setParentForm({ ...parentForm, address: e.target.value })}
                  style={{ minHeight: '60px', resize: 'vertical' }}
                />
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsParentModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Parent Profile</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default StudentsManager;
