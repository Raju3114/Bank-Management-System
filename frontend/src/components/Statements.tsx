import React, { useState } from 'react';
import { apiFetch } from '../lib/api';

interface StatementsProps {
  showToast: (msg: string, type?: 'success' | 'error') => void;
  role: 'ADMIN' | 'TELLER';
}

interface StatementTx {
  transactionId: number;
  transactionType: string;
  amount: number;
  description: string;
  dateTime: string;
}

export const Statements: React.FC<StatementsProps> = ({ showToast, role }) => {
  const [accNum, setAccNum] = useState('');
  const [statement, setStatement] = useState<StatementTx[]>([]);
  const [queriedAcc, setQueriedAcc] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    const queryAcc = accNum.trim();
    if (!queryAcc) {
      showToast('Please enter an account number', 'error');
      return;
    }

    setLoading(true);
    setErrorMessage(null);
    setQueriedAcc(queryAcc);

    try {
      const res = await apiFetch(
        `/api/transactions/history?accountNumber=${encodeURIComponent(queryAcc)}`,
        {
          headers: { 'X-User-Role': role }
        }
      );
      
      if (!res.ok) {
        const errData = await res.json();
        const msg = errData.error || 'Failed to fetch statement';
        setErrorMessage(msg);
        setStatement([]);
        showToast('Failed to fetch statement: ' + msg, 'error');
        return;
      }

      const data = await res.json();
      setStatement(data);
      showToast(`Generated statement statement for ${queryAcc}.`);
    } catch (err: any) {
      setErrorMessage(err.message);
      setStatement([]);
      showToast('Error loading statement: ' + err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="content-panel active-panel">
      <div className="card query-card">
        <form onSubmit={handleSearch} className="statement-query-box">
          <label htmlFor="statement-acc-num">Enter Account Number for Statements:</label>
          <input
            type="text"
            id="statement-acc-num"
            placeholder="E.g., 100100000001"
            value={accNum}
            onChange={(e) => setAccNum(e.target.value)}
            required
          />
          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Generating...' : 'Generate Statement'}
          </button>
        </form>
      </div>

      {/* Statements Table */}
      <div className="card table-card">
        <div className="card-header">
          <h3>Transaction Statements Log {queriedAcc && `for ${queriedAcc}`}</h3>
        </div>
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>Txn ID</th>
                <th>Transaction Type</th>
                <th>Amount</th>
                <th>Description</th>
                <th>Date & Time</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={5} className="text-center">
                    Loading statement history...
                  </td>
                </tr>
              ) : errorMessage ? (
                <tr>
                  <td colSpan={5} className="text-center" style={{ color: 'var(--danger)' }}>
                    Error: {errorMessage}
                  </td>
                </tr>
              ) : !queriedAcc ? (
                <tr>
                  <td colSpan={5} className="text-center">
                    Enter an account number above and click Generate Statement.
                  </td>
                </tr>
              ) : statement.length === 0 ? (
                <tr>
                  <td colSpan={5} className="text-center">
                    No transactions have occurred on account {queriedAcc}.
                  </td>
                </tr>
              ) : (
                statement.map((tx) => (
                  <tr key={tx.transactionId}>
                    <td>
                      <strong>{tx.transactionId}</strong>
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
