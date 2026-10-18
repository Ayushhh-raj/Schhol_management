import React, { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Lock, ShieldAlert, RefreshCw } from 'lucide-react';

const OtpVerification = () => {
  const [otp, setOtp] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const [resendCooldown, setResendCooldown] = useState(30);
  
  const { verifyOtp, resendOtp } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  // Get username from location state or sessionStorage
  const username = location.state?.username || sessionStorage.getItem('otp_username') || '';

  useEffect(() => {
    if (!username) {
      navigate('/login');
    }
  }, [username, navigate]);

  useEffect(() => {
    let timer;
    if (resendCooldown > 0) {
      timer = setInterval(() => {
        setResendCooldown((prev) => prev - 1);
      }, 1000);
    }
    return () => clearInterval(timer);
  }, [resendCooldown]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (otp.length !== 6 || isNaN(Number(otp))) {
      setError('Please enter a valid 6-digit verification code.');
      return;
    }

    setLoading(true);
    setError('');
    setSuccess('');

    const result = await verifyOtp(username, otp);
    if (result.success) {
      sessionStorage.removeItem('otp_username');
      setSuccess('Verification successful! Accessing portal...');
      setTimeout(() => {
        const userRole = result.role;
        if (userRole === 'ROLE_ADMIN') window.location.href = '/admin';
        else if (userRole === 'ROLE_TEACHER') window.location.href = '/teacher';
        else if (userRole === 'ROLE_STUDENT') window.location.href = '/student';
        else if (userRole === 'ROLE_PARENT') window.location.href = '/parent';
        else window.location.href = '/';
      }, 1000);
    } else {
      setError(result.error);
    }
    setLoading(false);
  };

  const handleResend = async () => {
    if (resendCooldown > 0) return;
    setError('');
    setSuccess('');

    const result = await resendOtp(username);
    if (result.success) {
      setSuccess('A new verification code has been dispatched to your email and phone.');
      setResendCooldown(30);
    } else {
      setError(result.error);
    }
  };

  return (
    <div style={{
      display: 'flex',
      minHeight: '100vh',
      width: '100vw',
      alignItems: 'center',
      justifyContent: 'center',
      backgroundColor: '#0B0F19',
      background: 'radial-gradient(circle at center, rgba(99, 102, 241, 0.15) 0%, transparent 60%)'
    }}>
      <div style={{
        width: '420px',
        padding: '2.5rem',
        borderRadius: '20px',
        backgroundColor: 'rgba(17, 24, 39, 0.85)',
        backdropFilter: 'blur(16px)',
        border: '1px solid rgba(255, 255, 255, 0.08)',
        boxShadow: '0 20px 50px rgba(0, 0, 0, 0.5)'
      }}>
        {/* Header */}
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div style={{
            display: 'inline-flex',
            width: '56px',
            height: '56px',
            borderRadius: '16px',
            background: 'linear-gradient(135deg, var(--primary) 0%, var(--accent-cyan) 100%)',
            alignItems: 'center',
            justifyContent: 'center',
            marginBottom: '1rem',
            boxShadow: '0 8px 24px rgba(99, 102, 241, 0.4)'
          }}>
            <Lock size={28} color="#fff" />
          </div>
          <h2 style={{ fontSize: '1.75rem', fontWeight: 800, color: '#fff', marginBottom: '0.25rem' }}>2-Step Verification</h2>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', padding: '0 1rem' }}>
            We've sent a 6-digit verification code to your registered email and mobile number.
          </p>
        </div>

        {/* Notifications */}
        {error && (
          <div style={{
            backgroundColor: 'rgba(239, 68, 68, 0.1)',
            border: '1px solid rgba(239, 68, 68, 0.2)',
            color: 'var(--accent-rose)',
            padding: '0.75rem 1rem',
            borderRadius: '10px',
            fontSize: '0.85rem',
            marginBottom: '1.5rem',
            textAlign: 'center',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '0.5rem'
          }}>
            <ShieldAlert size={16} />
            <span>{error}</span>
          </div>
        )}

        {success && (
          <div style={{
            backgroundColor: 'rgba(16, 185, 129, 0.1)',
            border: '1px solid rgba(16, 185, 129, 0.2)',
            color: 'var(--accent-emerald)',
            padding: '0.75rem 1rem',
            borderRadius: '10px',
            fontSize: '0.85rem',
            marginBottom: '1.5rem',
            textAlign: 'center'
          }}>
            {success}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {/* OTP Code */}
          <div style={{ marginBottom: '1.5rem' }}>
            <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '0.5rem', textAlign: 'center' }}>
              Verification Code (OTP)
            </label>
            <input 
              type="text"
              maxLength="6"
              placeholder="0 0 0 0 0 0"
              value={otp}
              onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
              style={{
                textAlign: 'center',
                fontSize: '1.5rem',
                letterSpacing: '0.5rem',
                fontWeight: 700,
                padding: '0.75rem'
              }}
              required
              disabled={loading}
              autoComplete="one-time-code"
            />
          </div>

          <button 
            type="submit" 
            className="btn-primary" 
            style={{ width: '100%', padding: '0.85rem', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', marginBottom: '1rem' }}
            disabled={loading}
          >
            {loading ? (
              <span>Verifying...</span>
            ) : (
              <span>Confirm & Log In</span>
            )}
          </button>
        </form>

        {/* Resend details */}
        <div style={{ textAlign: 'center', marginTop: '1.5rem' }}>
          {resendCooldown > 0 ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>
              Resend code in <strong style={{ color: 'var(--primary)' }}>{resendCooldown}s</strong>
            </p>
          ) : (
            <button 
              onClick={handleResend}
              style={{
                background: 'none',
                color: 'var(--primary)',
                fontWeight: 600,
                fontSize: '0.85rem',
                display: 'inline-flex',
                alignItems: 'center',
                gap: '0.25rem',
                border: 'none',
                cursor: 'pointer'
              }}
            >
              <RefreshCw size={14} />
              <span>Resend Verification Code</span>
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default OtpVerification;
export { OtpVerification };
