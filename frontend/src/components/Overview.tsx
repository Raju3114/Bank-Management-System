import React, { useEffect, useState, useCallback } from 'react';
import { Users, CreditCard, DollarSign, Activity, Lock } from 'lucide-react';
import { apiFetch } from '../lib/api';

interface OverviewProps {
  showToast: (msg: string, type?: 'success' | 'error') => void;
  role: 'ADMIN' | 'TELLER';
}

interface ReportData {
  totalCustomers: number;
  totalAccounts: number;
  totalDepositsAmount: number;
  totalTransactionsCount: number;
}

interface TransactionData {
  transactionId: number;
  accountNumber: string;
  transactionType: string;
  amount: number;
  description: string;
  dateTime: string;
}

export const Overview: React.FC<OverviewProps> = ({ showToast, role }) => {
  const [report, setReport] = useState<ReportData>({
    totalCustomers: 0,
    totalAccounts: 0,
    totalDepositsAmount: 0.0,
    totalTransactionsCount: 0,
  });
  const [transactions, setTransactions] = useState<TransactionData[]>([]);
  const [loading, setLoading] = useState(true);
  const [isAuthorized, setIsAuthorized] = useState(true);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      // Fetch report aggregates with role header
      const repRes = await apiFetch('/api/reports', {
        headers: { 'X-User-Role': role }
      });
      
      if (repRes.status === 403) {
        setIsAuthorized(false);
        setLoading(false);
        return;
      }
      
      if (!repRes.ok) throw new Error('Failed to load system reports');
      const repData = await repRes.json();
      setReport(repData);
      setIsAuthorized(true);

      // Fetch global transaction ledger
      const txRes = await apiFetch('/api/transactions/history', {
        headers: { 'X-User-Role': role }
      });
      if (txRes.ok) {
        const txData = await txRes.json();
        setTransactions(txData);
      }
    } catch (err: any) {
      showToast('Error loading system metrics: ' + err.message, 'error');
    } finally {
      setLoading(false);
    }
  }, [showToast, role]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  if (!isAuthorized) {
    return (
      <section className="content-panel active-panel">
        <div className="card text-center" style={{ padding: '60px 40px', border: '1px dashed var(--border-color)', display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '15px' }}>
          <div style={{
            width: '64px',
            height: '64px',
            borderRadius: '50%',
            backgroundColor: 'var(--danger-glow)',
            color: 'var(--danger)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            marginBottom: '10px'
          }}>
            <Lock size={30} />
          </div>
          <h2 style={{ fontSize: '24px', fontWeight: 600, color: 'var(--text-main)' }}>
            Access Denied
          </h2>
          <p style={{ color: 'var(--text-muted)', maxWidth: '500px', margin: '0 auto', fontSize: '14px', lineHeight: '1.5' }}>
            The System Dashboard aggregates financial statistics, balance volumes, and global transaction counts. These metrics require **Admin (Branch Manager)** clearance.
          </p>
          <div style={{ color: 'var(--primary)', fontWeight: 600, fontSize: '13px', marginTop: '10px' }}>
            Switch your active role to "Admin (Branch Manager)" in the header to view this panel.
          </div>
        </div>
      </section>
    );
  }

  return (
    <section className="content-panel active-panel">
      {/* Stats Cards Grid */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-header">
            <span className="stat-title">Registered Customers</span>
            <span className="stat-icon" style={{ color: 'var(--primary)' }}>
              <Users size={20} />
            </span>
          </div>
          <h2 className="stat-value">{report.totalCustomers}</h2>
          <small>Total active profiles</small>
        </div>

        <div className="stat-card">
          <div className="stat-header">
            <span className="stat-title">Total Open Accounts</span>
            <span className="stat-icon" style={{ color: 'var(--info)' }}>
              <CreditCard size={20} />
            </span>
          </div>
          <h2 className="stat-value">{report.totalAccounts}</h2>
          <small>Savings & Current</small>
        </div>

        <div className="stat-card">
          <div className="stat-header">
            <span className="stat-title">Deposit Volume</span>
            <span className="stat-icon" style={{ color: 'var(--success)' }}>
              <DollarSign size={20} />
            </span>
          </div>
          <h2 className="stat-value">
            ${report.totalDepositsAmount.toLocaleString(undefined, {
              minimumFractionDigits: 2,
              maximumFractionDigits: 2,
            })}
          </h2>
          <small>Cumulative balance sum</small>
        </div>

        <div className="stat-card">
          <div className="stat-header">
            <span className="stat-title">Processed Transactions</span>
            <span className="stat-icon" style={{ color: 'var(--warning)' }}>
              <Activity size={20} />
            </span>
          </div>
          <h2 className="stat-value">{report.totalTransactionsCount}</h2>
          <small>Ledger log count</small>
        </div>
      </div>

      {/* Recent Transactions table */}
      <div className="card table-card">
        <div className="card-header">
          <h3>Global System Transactions</h3>
          <button className="btn btn-sm btn-secondary" onClick={loadData} disabled={loading}>
            {loading ? 'Refreshing...' : 'Refresh'}
          </button>
        </div>
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>Txn ID</th>
                <th>Account Number</th>
                <th>Type</th>
                <th>Amount</th>
                <th>Description</th>
                <th>Date Time</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={6} className="text-center">
                    Loading system ledger logs...
                  </td>
                </tr>
              ) : transactions.length === 0 ? (
                <tr>
                  <td colSpan={6} className="text-center">
                    No transaction logs in the system yet.
                  </td>
                </tr>
              ) : (
                transactions.slice(0, 10).map((tx) => (
                  <tr key={tx.transactionId}>
                    <td>
                      <strong>{tx.transactionId}</strong>
                    </td>
                    <td>
                      <code>{tx.accountNumber}</code>
                    </td>
                    <td>
                      <span className={`badge badge-${tx.transactionType.toLowerCase()}`}>
                        {tx.transactionType}
                      </span>
                    </td>
                    <td>${tx.amount.toFixed(2)}</td>
                    <td>{tx.description}</td>
                    <td>
                      <small>{tx.dateTime}</small>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  );
};
