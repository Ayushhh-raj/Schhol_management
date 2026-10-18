import React, { useState, useEffect } from 'react';
import api, { API_BASE_URL } from '../services/api';
import Sidebar from '../components/Sidebar';
import Header from '../components/Header';
import { CreditCard, DollarSign, Download, Plus, Receipt } from 'lucide-react';

const FeeManager = () => {
  const [students, setStudents] = useState([]);
  const [selectedStudent, setSelectedStudent] = useState('');
  const [fees, setFees] = useState([]);
  const [payments, setPayments] = useState([]);
  
  const [selectedFee, setSelectedFee] = useState('');
  const [payAmount, setPayAmount] = useState('');
  const [payMode, setPayMode] = useState('UPI');
  const [txnId, setTxnId] = useState('');
  const [remarks, setRemarks] = useState('');
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    const loadStudents = async () => {
      try {
        const response = await api.get('/students?size=100');
        setStudents(response.data.data.content);
      } catch (e) {
        console.error("Failed to load students roster", e);
      }
    };
    loadStudents();
  }, []);

  const handleStudentChange = async (studentId) => {
    setSelectedStudent(studentId);
    setFees([]);
    setPayments([]);
    setSelectedFee('');
    setPayAmount('');
    if (!studentId) return;

    loadStudentFinances(studentId);
  };

  const loadStudentFinances = async (studentId) => {
    try {
      // 1. Fetch assigned fees
      const feesResponse = await api.get(`/fees/student/${studentId}`);
      setFees(feesResponse.data.data);

      // 2. Fetch payments history
      const paymentsResponse = await api.get(`/fees/payments/student/${studentId}`);
      setPayments(paymentsResponse.data.data);
    } catch (e) {
      console.error("Failed to load student finances", e);
    }
  };

  const handleFeeSelect = (feeId) => {
    setSelectedFee(feeId);
    const fee = fees.find(f => f.id === parseInt(feeId));
    if (fee) {
      setPayAmount(fee.pendingAmount.toString());
    } else {
      setPayAmount('');
    }
  };

  const handlePaymentSubmit = async (e) => {
    e.preventDefault();
    if (!selectedFee || !payAmount) {
      setError('Please select an invoice and enter amount.');
      return;
    }
    setLoading(true);
    setError('');
    setSuccess('');

    try {
      await api.post('/fees/payments', {
        studentFeeId: parseInt(selectedFee),
        amount: parseFloat(payAmount),
        paymentMode: payMode,
        transactionId: txnId,
        remarks: remarks
      });

      setSuccess('Payment transaction recorded successfully.');
      setPayAmount('');
      setSelectedFee('');
      setTxnId('');
      setRemarks('');
      
      // Reload student data
      loadStudentFinances(selectedStudent);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit payment.');
    } finally {
      setLoading(false);
    }
  };

  const handleDownloadReceipt = (paymentId, receiptNo) => {
    const token = localStorage.getItem('access_token');
    const url = `${API_BASE_URL}/fees/payments/${paymentId}/receipt`;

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
      a.download = `receipt-${receiptNo}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
    })
    .catch(err => {
      console.error("Failed to download receipt", err);
    });
  };

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header title="Finance & Fee Management System" />
        <div className="page-container">
          {/* Student Selector */}
          <div className="glass-card" style={{ marginBottom: '1.5rem' }}>
            <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Select Student</label>
            <select value={selectedStudent} onChange={(e) => handleStudentChange(e.target.value)} style={{ maxWidth: '360px' }}>
              <option value="">Choose Student</option>
              {students.map(s => <option key={s.id} value={s.id}>{s.firstName} {s.lastName} ({s.admissionNumber})</option>)}
            </select>
          </div>

          {error && <div style={{ backgroundColor: 'rgba(239, 68, 68, 0.1)', color: 'var(--accent-rose)', border: '1px solid rgba(239, 68, 68, 0.2)', padding: '0.75rem', borderRadius: '10px', marginBottom: '1.5rem', textAlign: 'center' }}>{error}</div>}
          {success && <div style={{ backgroundColor: 'rgba(16, 185, 129, 0.1)', color: 'var(--accent-emerald)', border: '1px solid rgba(16, 185, 129, 0.2)', padding: '0.75rem', borderRadius: '10px', marginBottom: '1.5rem', textAlign: 'center' }}>{success}</div>}

          {selectedStudent && (
            <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '1.5rem' }}>
              
              {/* Financial statements */}
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
                {/* Fee Invoices */}
                <div className="glass-card">
                  <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1rem' }}>Assigned Fee Invoices</h3>
                  {fees.length === 0 ? (
                    <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>No fee structures assigned to student.</p>
                  ) : (
                    <div className="table-container">
                      <table>
                        <thead>
                          <tr>
                            <th>Particulars</th>
                            <th>Total Dues</th>
                            <th>Paid</th>
                            <th>Outstanding</th>
                            <th>Due Date</th>
                            <th>Status</th>
                          </tr>
                        </thead>
                        <tbody>
                          {fees.map((fee) => (
                            <tr key={fee.id}>
                              <td>{fee.feeName}</td>
                              <td>${fee.totalAmount}</td>
                              <td style={{ color: 'var(--accent-emerald)', fontWeight: 600 }}>${fee.paidAmount}</td>
                              <td style={{ color: 'var(--accent-rose)', fontWeight: 600 }}>${fee.pendingAmount}</td>
                              <td>{fee.dueDate}</td>
                              <td>
                                <span className={`badge ${
                                  fee.status === 'PAID' ? 'badge-success' : 
                                  fee.status === 'PARTIALLY_PAID' ? 'badge-info' : 'badge-danger'
                                }`}>
                                  {fee.status.replace('_', ' ')}
                                </span>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>

                {/* Payments log */}
                <div className="glass-card">
                  <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1rem' }}>Receipt Transactions History</h3>
                  {payments.length === 0 ? (
                    <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>No payments logged.</p>
                  ) : (
                    <div className="table-container">
                      <table>
                        <thead>
                          <tr>
                            <th>Receipt No</th>
                            <th>Date</th>
                            <th>Particulars</th>
                            <th>Amount</th>
                            <th>Mode</th>
                            <th>Receipt</th>
                          </tr>
                        </thead>
                        <tbody>
                          {payments.map((p) => (
                            <tr key={p.id}>
                              <td>{p.receiptNumber}</td>
                              <td>{new Date(p.paymentDate).toLocaleDateString()}</td>
                              <td>{p.feeName}</td>
                              <td style={{ fontWeight: 700 }}>${p.amount}</td>
                              <td>{p.paymentMode}</td>
                              <td>
                                <button 
                                  onClick={() => handleDownloadReceipt(p.id, p.receiptNumber)}
                                  style={{ background: 'transparent', color: 'var(--primary)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}
                                >
                                  <Download size={16} />
                                  <span>PDF</span>
                                </button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              </div>

              {/* Record Payment Form */}
              <div className="glass-card" style={{ height: 'fit-content' }}>
                <h3 style={{ fontSize: '1.1rem', fontWeight: 600, marginBottom: '1.5rem' }}>Collect Payment</h3>
                
                <form onSubmit={handlePaymentSubmit}>
                  <div style={{ marginBottom: '1.25rem' }}>
                    <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Invoice Particular</label>
                    <select value={selectedFee} onChange={(e) => handleFeeSelect(e.target.value)}>
                      <option value="">Choose Invoice</option>
                      {fees.filter(f => f.status !== 'PAID').map(f => (
                        <option key={f.id} value={f.id}>{f.feeName} (Bal: ${f.pendingAmount})</option>
                      ))}
                    </select>
                  </div>

                  <div style={{ marginBottom: '1.25rem' }}>
                    <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Amount ($)</label>
                    <input 
                      type="number" 
                      step="0.01" 
                      value={payAmount}
                      onChange={(e) => setPayAmount(e.target.value)} 
                      placeholder="0.00"
                    />
                  </div>

                  <div style={{ marginBottom: '1.25rem' }}>
                    <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Payment Mode</label>
                    <select value={payMode} onChange={(e) => setPayMode(e.target.value)}>
                      <option value="UPI">UPI</option>
                      <option value="CASH">CASH</option>
                      <option value="CARD">CARD</option>
                      <option value="BANK_TRANSFER">BANK TRANSFER</option>
                      <option value="CHEQUE">CHEQUE</option>
                    </select>
                  </div>

                  <div style={{ marginBottom: '1.25rem' }}>
                    <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Transaction ID / Ref No</label>
                    <input 
                      type="text" 
                      value={txnId} 
                      onChange={(e) => setTxnId(e.target.value)} 
                      placeholder="TXN..."
                    />
                  </div>

                  <div style={{ marginBottom: '1.5rem' }}>
                    <label style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Remarks</label>
                    <input 
                      type="text" 
                      value={remarks} 
                      onChange={(e) => setRemarks(e.target.value)} 
                      placeholder="Add payment notes"
                    />
                  </div>

                  <button type="submit" className="btn-primary" disabled={loading} style={{ width: '100%', display: 'flex', alignItems: 'center', gap: '0.5rem', justifyContent: 'center' }}>
                    <CreditCard size={18} />
                    <span>{loading ? 'Processing...' : 'Record Transaction'}</span>
                  </button>
                </form>
              </div>

            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default FeeManager;
export { FeeManager };
