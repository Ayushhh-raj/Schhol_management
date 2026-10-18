import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { Bell, CheckCheck, X } from 'lucide-react';

const NotificationCenter = ({ isOpen, onClose }) => {
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);

  const fetchNotifications = async () => {
    try {
      const response = await api.get('/notifications');
      setNotifications(response.data.data);
      
      const countResponse = await api.get('/notifications/unread-count');
      setUnreadCount(countResponse.data.data);
    } catch (e) {
      console.error("Failed to load in-app notifications log", e);
    }
  };

  useEffect(() => {
    if (isOpen) {
      fetchNotifications();
    }
    
    // Refresh count on load
    const interval = setInterval(() => {
      fetchNotifications();
    }, 15000); // refresh every 15s
    
    fetchNotifications();
    return () => clearInterval(interval);
  }, [isOpen]);

  const markAsRead = async (id) => {
    try {
      await api.post(`/notifications/${id}/read`);
      fetchNotifications();
    } catch (e) {
      console.error("Read mark update failed", e);
    }
  };

  const markAllAsRead = async () => {
    try {
      await api.post('/notifications/read-all');
      fetchNotifications();
    } catch (e) {
      console.error("Read-all update failed", e);
    }
  };

  if (!isOpen) return null;

  return (
    <div style={{
      position: 'fixed',
      top: 0,
      right: 0,
      width: '380px',
      height: '100vh',
      backgroundColor: 'var(--bg-sidebar)',
      borderLeft: '1px solid var(--border-glass)',
      zIndex: 1000,
      boxShadow: '-10px 0 30px rgba(0,0,0,0.5)',
      display: 'flex',
      flexDirection: 'column',
      animation: 'slideIn 0.3s ease-out'
    }}>
      {/* Header */}
      <div style={{
        padding: '1.5rem',
        borderBottom: '1px solid var(--border-glass)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between'
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <Bell size={20} color="var(--primary)" />
          <span style={{ fontSize: '1.1rem', fontWeight: 600 }}>Notifications ({unreadCount})</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          {unreadCount > 0 && (
            <button 
              onClick={markAllAsRead} 
              title="Mark all as read"
              style={{ background: 'transparent', color: 'var(--text-secondary)' }}
            >
              <CheckCheck size={18} />
            </button>
          )}
          <button 
            onClick={onClose} 
            style={{ background: 'transparent', color: 'var(--text-secondary)' }}
          >
            <X size={20} />
          </button>
        </div>
      </div>

      {/* Body */}
      <div style={{ flex: 1, overflowY: 'auto', padding: '1rem' }}>
        {notifications.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
            <p>No notifications logs found.</p>
          </div>
        ) : (
          notifications.map((n) => (
            <div 
              key={n.id} 
              onClick={() => !n.isRead && markAsRead(n.id)}
              style={{
                padding: '1rem',
                borderRadius: '10px',
                backgroundColor: n.isRead ? 'transparent' : 'rgba(99, 102, 241, 0.05)',
                border: '1px solid',
                borderColor: n.isRead ? 'var(--border-glass)' : 'rgba(99, 102, 241, 0.2)',
                marginBottom: '0.75rem',
                cursor: n.isRead ? 'default' : 'pointer',
                transition: 'all 0.2s ease'
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.25rem' }}>
                <span style={{ fontSize: '0.9rem', fontWeight: 600, color: n.isRead ? 'var(--text-primary)' : 'var(--primary)' }}>
                  {n.title}
                </span>
                {!n.isRead && <span style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: 'var(--primary)' }} />}
              </div>
              <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>
                {n.message}
              </p>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                {new Date(n.createdAt).toLocaleDateString()} at {new Date(n.createdAt).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}
              </span>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default NotificationCenter;
export { NotificationCenter };
