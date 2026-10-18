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
  UserSquare2
} from 'lucide-react';

const TeachersManager = () => {
  const [teachers, setTeachers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingTeacher, setEditingTeacher] = useState(null);
  
  const [form, setForm] = useState({
    employeeId: '',
    firstName: '',
    lastName: '',
    email: '',
    phoneNumber: '',
    gender: 'MALE',
    dob: '',
    joiningDate: '',
    qualification: '',
    specialization: '',
    address: '',
    username: '',
    password: ''
  });

  const [alert, setAlert] = useState(null);

  const showAlert = (type, message) => {
    setAlert({ type, message });
    setTimeout(() => setAlert(null), 4000);
  };

  const fetchTeachers = async () => {
    setLoading(true);
    try {
      const response = await api.get('/teachers?size=100');
      setTeachers(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to load teachers list', e);
      showAlert('error', 'Failed to retrieve teachers.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTeachers();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.employeeId || !form.firstName || !form.lastName || !form.email || !form.gender || !form.dob || !form.joiningDate) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      if (editingTeacher) {
        await api.put(`/teachers/${editingTeacher.id}`, form);
        showAlert('success', 'Teacher profile updated successfully.');
      } else {
        await api.post('/teachers', form);
        showAlert('success', 'Teacher successfully registered (Default Login password: password).');
      }
      setIsModalOpen(false);
      fetchTeachers();
      resetForm();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to save teacher profile.');
    }
  };

  const handleEdit = (teacher) => {
    setEditingTeacher(teacher);
    setForm({
      employeeId: teacher.employeeId,
      firstName: teacher.firstName,
      lastName: teacher.lastName,
      email: teacher.email,
      phoneNumber: teacher.phoneNumber || '',
      gender: teacher.gender,
      dob: teacher.dob,
      joiningDate: teacher.joiningDate,
      qualification: teacher.qualification || '',
      specialization: teacher.specialization || '',
      address: teacher.address || '',
      username: teacher.username || '',
      password: ''
    });
    setIsModalOpen(true);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this teacher? This will also suspend their associated login account.')) return;
    try {
      await api.delete(`/teachers/${id}`);
      showAlert('success', 'Teacher profile deleted successfully.');
      fetchTeachers();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to delete teacher.');
    }
  };

  const resetForm = () => {
    setForm({
      employeeId: '',
      firstName: '',
      lastName: '',
      email: '',
      phoneNumber: '',
      gender: 'MALE',
      dob: '',
      joiningDate: '',
      qualification: '',
      specialization: '',
      address: '',
      username: '',
      password: ''
    });
    setEditingTeacher(null);
  };

  const filteredTeachers = teachers.filter(t => 
    `${t.firstName} ${t.lastName}`.toLowerCase().includes(search.toLowerCase()) ||
    t.employeeId.toLowerCase().includes(search.toLowerCase()) ||
    t.email.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Teachers Directory" />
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

          {/* Table Container */}
          <div className="glass-card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
              <div style={{ position: 'relative', width: '300px' }}>
                <Search style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} size={16} />
                <input 
                  type="text"
                  placeholder="Search teachers by name or ID..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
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
                  resetForm();
                  setIsModalOpen(true);
                }}
                className="btn btn-primary"
                style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
              >
                <Plus size={16} /> Add Teacher
              </button>
            </div>

            {loading ? (
              <p style={{ textAlign: 'center', padding: '2rem' }}>Loading Teachers...</p>
            ) : filteredTeachers.length === 0 ? (
              <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No teachers registered.</p>
            ) : (
              <div className="table-responsive">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Employee ID</th>
                      <th>Name</th>
                      <th>Email</th>
                      <th>Phone</th>
                      <th>Specialization</th>
                      <th>Joining Date</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredTeachers.map(t => (
                      <tr key={t.id}>
                        <td><span className="badge" style={{ backgroundColor: 'rgba(99, 102, 241, 0.15)', color: 'var(--primary)' }}>{t.employeeId}</span></td>
                        <td style={{ fontWeight: 600 }}>{t.firstName} {t.lastName}</td>
                        <td>{t.email}</td>
                        <td>{t.phoneNumber || <span style={{ color: 'var(--text-muted)' }}>-</span>}</td>
                        <td>{t.specialization || <span style={{ color: 'var(--text-muted)' }}>-</span>}</td>
                        <td>{t.joiningDate}</td>
                        <td>
                          <div style={{ display: 'flex', gap: '0.75rem' }}>
                            <button 
                              onClick={() => handleEdit(t)}
                              style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                              title="Edit Teacher"
                            >
                              <Edit size={16} />
                            </button>
                            <button 
                              onClick={() => handleDelete(t.id)}
                              style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                              title="Delete Teacher"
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
        </div>
      </div>

      {/* Teacher Modal */}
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
          <div className="glass-card" style={{ width: '650px', maxHeight: '90vh', overflowY: 'auto', padding: '2rem', position: 'relative' }}>
            <button 
              onClick={() => setIsModalOpen(false)}
              style={{ position: 'absolute', right: '1.5rem', top: '1.5rem', background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}
            >
              <X size={20} />
            </button>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <UserSquare2 size={22} className="text-primary" />
              {editingTeacher ? 'Edit Teacher Information' : 'Register New Faculty Member'}
            </h3>
            
            <form onSubmit={handleSubmit}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Employee ID *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. TCH-001"
                    value={form.employeeId}
                    onChange={(e) => setForm({ ...form, employeeId: e.target.value })}
                    required
                    disabled={!!editingTeacher}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Email Address *</label>
                  <input 
                    type="email"
                    className="form-control"
                    placeholder="e.g. name@school.com"
                    value={form.email}
                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Login Username</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Leave blank to use Employee ID"
                    value={form.username}
                    onChange={(e) => setForm({ ...form, username: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
                    {editingTeacher ? 'Reset Password' : 'Login Password'}
                  </label>
                  <input 
                    type="password"
                    className="form-control"
                    placeholder={editingTeacher ? 'Leave blank to keep unchanged' : 'Leave blank to use "password"'}
                    value={form.password}
                    onChange={(e) => setForm({ ...form, password: e.target.value })}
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
                    value={form.firstName}
                    onChange={(e) => setForm({ ...form, firstName: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Last Name *</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="Last Name"
                    value={form.lastName}
                    onChange={(e) => setForm({ ...form, lastName: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Phone Number</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="10-15 digits"
                    value={form.phoneNumber}
                    onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Gender *</label>
                  <select 
                    className="form-control"
                    value={form.gender}
                    onChange={(e) => setForm({ ...form, gender: e.target.value })}
                    required
                  >
                    <option value="MALE">Male</option>
                    <option value="FEMALE">Female</option>
                    <option value="OTHER">Other</option>
                  </select>
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Date of Birth *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={form.dob}
                    onChange={(e) => setForm({ ...form, dob: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Joining Date *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={form.joiningDate}
                    onChange={(e) => setForm({ ...form, joiningDate: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Qualification</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. Master of Science (M.Sc.)"
                    value={form.qualification}
                    onChange={(e) => setForm({ ...form, qualification: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Specialization</label>
                  <input 
                    type="text"
                    className="form-control"
                    placeholder="e.g. Mathematics, Physics"
                    value={form.specialization}
                    onChange={(e) => setForm({ ...form, specialization: e.target.value })}
                  />
                </div>
              </div>

              <div className="form-group" style={{ marginBottom: '1.75rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Residential Address</label>
                <textarea 
                  className="form-control"
                  placeholder="Enter full address..."
                  value={form.address}
                  onChange={(e) => setForm({ ...form, address: e.target.value })}
                  style={{ minHeight: '60px', resize: 'vertical' }}
                />
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Save Faculty Profile</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default TeachersManager;
