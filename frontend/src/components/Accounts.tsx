import React, { useEffect, useState } from 'react';
import { apiFetch } from '../lib/api';

interface AccountsProps {
  showToast: (msg: string, type?: 'success' | 'error') => void;
  role: 'ADMIN' | 'TELLER';
}

interface Account {
  accountNumber: string;
  customerId: number;
  accountType: string;
  balance: number;
  status: string;
  createdDate: string;
}

export const Accounts: React.FC<AccountsProps> = ({ showToast, role }) => {
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [custIdFilter, setCustIdFilter] = useState('');
  const [appliedFilter, setAppliedFilter] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  // Form Fields
  const [customerId, setCustomerId] = useState('');
  const [accountType, setAccountType] = useState('SAVINGS');
  const [initialDeposit, setInitialDeposit] = useState('');

  const loadAccounts = async (filterId: string | null = null) => {
    setLoading(true);
    try {
      let url = '/api/accounts';
      if (filterId) {
        url += `?customerId=${encodeURIComponent(filterId)}`;
      }

      const res = await apiFetch(url, {
        headers: { 'X-User-Role': role }
      });
      
      if (!res.ok) {
        if (res.status === 404 && filterId) {
          setAccounts([]);
          return;
        }
        throw new Error('Failed to load accounts list');
      }

      const data = await res.json();
      setAccounts(data);
    } catch (err: any) {
      showToast('Error fetching accounts: ' + err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAccounts(appliedFilter);
  }, [appliedFilter, role]);

  const handleFilter = (e: React.FormEvent) => {
    e.preventDefault();
    setAppliedFilter(custIdFilter.trim() || null);
  };

  const handleClearFilter = () => {
    setCustIdFilter('');
    setAppliedFilter(null);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const parsedCustId = parseInt(customerId);
    const parsedDeposit = parseFloat(initialDeposit);

    if (isNaN(parsedCustId) || parsedCustId <= 0) {
      showToast('Please enter a valid Customer ID', 'error');
      return;
    }
    if (isNaN(parsedDeposit) || parsedDeposit < 0) {
      showToast('Initial deposit cannot be negative', 'error');
      return;
    }

    try {
      const res = await apiFetch('/api/accounts', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Role': role
        },
        body: JSON.stringify({
          customerId: parsedCustId,
          accountType,
          initialDeposit: parsedDeposit,
        }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Failed to open account');

      showToast(`Opened Account successfully! Account Number: ${data.accountNumber}`);
      
      // Reset form
      setCustomerId('');
      setAccountType('SAVINGS');
      setInitialDeposit('');

      // Reload list
      loadAccounts(appliedFilter);
    } catch (err: any) {
      showToast(err.message, 'error');
    }
  };

  return (
    <section className="content-panel active-panel">
      <div className="panel-layout">
        {/* Open Account Form */}
        <div className="card form-card">
          <h3>Open Bank Account</h3>
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="acc-cust-id">Customer ID</label>
              <input
                type="number"
                id="acc-cust-id"
                placeholder="Enter registered customer ID..."
                value={customerId}
                onChange={(e) => setCustomerId(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="acc-type">Account Type</label>
              <select
                id="acc-type"
                value={accountType}
                onChange={(e) => setAccountType(e.target.value)}
                required
              >
                <option value="SAVINGS">Savings Account (Min Balance $100.00)</option>
                <option value="CURRENT">Current Account (Allows Overdraft $1000.00)</option>
              </select>
            </div>
            <div className="form-group">
              <label htmlFor="acc-deposit">Opening Deposit ($)</label>
              <input
                type="number"
                id="acc-deposit"
                placeholder="E.g., 500"
                min="0"
                step="0.01"
                value={initialDeposit}
                onChange={(e) => setInitialDeposit(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-primary">
              Open Account
            </button>
          </form>
        </div>

        {/* Accounts List */}
        <div className="card list-card">
          <div className="card-header">
            <h3>Opened Accounts</h3>
            <form onSubmit={handleFilter} className="search-box">
              <input
                type="number"
                placeholder="Filter by Customer ID"
                value={custIdFilter}
                onChange={(e) => setCustIdFilter(e.target.value)}
              />
              <button type="submit" className="btn btn-sm btn-secondary">
                Filter
              </button>
              <button type="button" className="btn btn-sm btn-clear" onClick={handleClearFilter}>
                Clear
              </button>
            </form>
          </div>
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Account Number</th>
                  <th>Cust ID</th>
                  <th>Account Type</th>
                  <th>Balance</th>
                  <th>Status</th>
                  <th>Open Date</th>
                </tr>
              </thead>
              <tbody>
                {loading && accounts.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="text-center">
                      Loading opened accounts...
                    </td>
                  </tr>
                ) : accounts.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="text-center">
                      {appliedFilter
                        ? `Customer ID ${appliedFilter} has no accounts or does not exist.`
                        : 'No opened accounts.'}
                    </td>
                  </tr>
                ) : (
                  accounts.map((a) => (
                    <tr key={a.accountNumber}>
                      <td>
                        <code>{a.accountNumber}</code>
                      </td>
                      <td>
                        <strong>{a.customerId}</strong>
                      </td>
                      <td>
                        <span className="badge badge-secondary">{a.accountType}</span>
                      </td>
                      <td>
                        <strong>${a.balance.toFixed(2)}</strong>
                      </td>
                      <td>
                        <span className={`badge badge-${a.status.toLowerCase()}`}>{a.status}</span>
                      </td>
                      <td>
                        <small>{a.createdDate}</small>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </section>
  );
};
