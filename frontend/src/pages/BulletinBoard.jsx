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
  BellRing,
  Calendar,
  Layers,
  AlertTriangle
} from 'lucide-react';

const BulletinBoard = () => {
  const [notices, setNotices] = useState([]);
  const [classes, setClasses] = useState([]);
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingNotice, setEditingNotice] = useState(null);

  const [form, setForm] = useState({
    title: '',
    description: '',
    expiryDate: '',
    priority: 'MEDIUM',
    targetAudience: 'ALL',
    classId: ''
  });

  const [alert, setAlert] = useState(null);

  const showAlert = (type, message) => {
    setAlert({ type, message });
    setTimeout(() => setAlert(null), 4000);
  };

  const fetchNotices = async () => {
    setLoading(true);
    try {
      const response = await api.get('/notices?size=100');
      setNotices(response.data.data.content || []);
    } catch (e) {
      console.error('Failed to load notices', e);
      showAlert('error', 'Failed to retrieve bulletins.');
    } finally {
      setLoading(false);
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

  useEffect(() => {
    fetchNotices();
    fetchClasses();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!form.title || !form.description || !form.expiryDate || !form.priority || !form.targetAudience) {
      showAlert('error', 'Please fill in all required fields.');
      return;
    }

    try {
      const payload = {
        ...form,
        classId: form.classId ? Number(form.classId) : null
      };

      if (editingNotice) {
        await api.put(`/notices/${editingNotice.id}`, payload);
        showAlert('success', 'Notice bulletin updated successfully.');
      } else {
        await api.post('/notices', payload);
        showAlert('success', 'Notice published successfully.');
      }
      setIsModalOpen(false);
      fetchNotices();
      resetForm();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to publish notice.');
    }
  };

  const handleEdit = (notice) => {
    setEditingNotice(notice);
    setForm({
      title: notice.title,
      description: notice.description,
      expiryDate: notice.expiryDate,
      priority: notice.priority,
      targetAudience: notice.targetAudience,
      classId: notice.schoolClass?.id || ''
    });
    setIsModalOpen(true);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this bulletin notice?')) return;
    try {
      await api.delete(`/notices/${id}`);
      showAlert('success', 'Bulletin notice removed.');
      fetchNotices();
    } catch (err) {
      showAlert('error', err.response?.data?.message || 'Failed to remove bulletin.');
    }
  };

  const resetForm = () => {
    setForm({
      title: '',
      description: '',
      expiryDate: '',
      priority: 'MEDIUM',
      targetAudience: 'ALL',
      classId: ''
    });
    setEditingNotice(null);
  };

  const getPriorityColor = (prio) => {
    switch (prio) {
      case 'CRITICAL': return { bg: 'rgba(239, 68, 68, 0.15)', text: 'var(--accent-rose)' };
      case 'HIGH': return { bg: 'rgba(245, 158, 11, 0.15)', text: 'var(--accent-amber)' };
      case 'MEDIUM': return { bg: 'rgba(59, 130, 246, 0.15)', text: 'var(--primary)' };
      default: return { bg: 'rgba(16, 185, 129, 0.15)', text: 'var(--accent-emerald)' };
    }
  };

  const filteredNotices = notices.filter(n => 
    n.title.toLowerCase().includes(search.toLowerCase()) ||
    n.description.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Bulletin Board & Notices" />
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
                  placeholder="Search bulletins..."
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
                <Plus size={16} /> Publish Notice
              </button>
            </div>

            {loading ? (
              <p style={{ textAlign: 'center', padding: '2rem' }}>Loading bulletins...</p>
            ) : filteredNotices.length === 0 ? (
              <p style={{ textAlign: 'center', color: 'var(--text-secondary)', padding: '2rem' }}>No notice announcements published yet.</p>
            ) : (
              <div className="table-responsive">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Title</th>
                      <th>Audience</th>
                      <th>Priority</th>
                      <th>Publish Date</th>
                      <th>Expiry Date</th>
                      <th>Class Target</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredNotices.map(n => {
                      const colors = getPriorityColor(n.priority);
                      return (
                        <tr key={n.id}>
                          <td style={{ fontWeight: 600, maxWidth: '200px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }} title={n.description}>
                            {n.title}
                          </td>
                          <td>
                            <span className="badge" style={{ backgroundColor: 'rgba(255,255,255,0.05)', color: 'var(--text-primary)' }}>
                              {n.targetAudience}
                            </span>
                          </td>
                          <td>
                            <span className="badge" style={{ backgroundColor: colors.bg, color: colors.text }}>
                              {n.priority}
                            </span>
                          </td>
                          <td>{n.noticeDate}</td>
                          <td>{n.expiryDate}</td>
                          <td>{n.schoolClass?.name || <span style={{ color: 'var(--text-muted)' }}>All Classes</span>}</td>
                          <td>
                            <div style={{ display: 'flex', gap: '0.75rem' }}>
                              <button 
                                onClick={() => handleEdit(n)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-cyan)', cursor: 'pointer' }}
                                title="Edit Bulletin"
                              >
                                <Edit size={16} />
                              </button>
                              <button 
                                onClick={() => handleDelete(n.id)}
                                style={{ background: 'none', border: 'none', color: 'var(--accent-rose)', cursor: 'pointer' }}
                                title="Delete Bulletin"
                              >
                                <Trash2 size={16} />
                              </button>
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Notice Modal */}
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
            <h3 style={{ fontSize: '1.25rem', fontWeight: 600, marginBottom: '1.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <BellRing size={22} className="text-primary" />
              {editingNotice ? 'Edit Published Bulletin' : 'Publish Bulletin Announcement'}
            </h3>
            
            <form onSubmit={handleSubmit}>
              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Bulletin Title *</label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="e.g. Midterm Examination Schedule Announcement"
                  value={form.title}
                  onChange={(e) => setForm({ ...form, title: e.target.value })}
                  required
                />
              </div>

              <div className="form-group" style={{ marginBottom: '1.25rem' }}>
                <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Notice Body/Description *</label>
                <textarea 
                  className="form-control"
                  placeholder="Write the full announcement context..."
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  required
                  style={{ minHeight: '100px', resize: 'vertical' }}
                />
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.25rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Priority Level *</label>
                  <select 
                    className="form-control"
                    value={form.priority}
                    onChange={(e) => setForm({ ...form, priority: e.target.value })}
                    required
                  >
                    <option value="LOW">Low</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="HIGH">High</option>
                    <option value="CRITICAL">Critical</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Expiry Date *</label>
                  <input 
                    type="date"
                    className="form-control"
                    value={form.expiryDate}
                    onChange={(e) => setForm({ ...form, expiryDate: e.target.value })}
                    required
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.75rem' }}>
                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Target Audience *</label>
                  <select 
                    className="form-control"
                    value={form.targetAudience}
                    onChange={(e) => setForm({ ...form, targetAudience: e.target.value })}
                    required
                  >
                    <option value="ALL">All Users</option>
                    <option value="TEACHERS">Teachers Only</option>
                    <option value="STUDENTS">Students Only</option>
                    <option value="PARENTS">Parents Only</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem', color: 'var(--text-secondary)', fontSize: '0.9rem' }}>Specific Class Target</label>
                  <select 
                    className="form-control"
                    value={form.classId}
                    onChange={(e) => setForm({ ...form, classId: e.target.value })}
                  >
                    <option value="">All Classes</option>
                    {classes.map(c => (
                      <option key={c.id} value={c.id}>{c.name}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div style={{ display: 'flex', justifySelf: 'end', gap: '0.75rem' }}>
                <button type="button" onClick={() => setIsModalOpen(false)} className="btn btn-secondary" style={{ padding: '0.6rem 1.2rem' }}>Cancel</button>
                <button type="submit" className="btn btn-primary" style={{ padding: '0.6rem 1.2rem' }}>Publish Bulletin</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default BulletinBoard;
