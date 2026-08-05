import React, { useState } from 'react';
import { Lock } from 'lucide-react';
import { apiFetch } from '../lib/api';

interface TransactionsProps {
  showToast: (msg: string, type?: 'success' | 'error') => void;
  role: 'ADMIN' | 'TELLER';
}

export const Transactions: React.FC<TransactionsProps> = ({ showToast, role }) => {
  // Deposit States
  const [depAccNum, setDepAccNum] = useState('');
  const [depAmount, setDepAmount] = useState('');

  // Withdraw States
  const [wthAccNum, setWthAccNum] = useState('');
  const [wthAmount, setWthAmount] = useState('');

  // Transfer States
  const [txSender, setTxSender] = useState('');
  const [txReceiver, setTxReceiver] = useState('');
  const [txAmount, setTxAmount] = useState('');

  const handleDeposit = async (e: React.FormEvent) => {
    e.preventDefault();
    const amount = parseFloat(depAmount);
    if (!depAccNum.trim() || isNaN(amount) || amount <= 0) {
      showToast('Please enter a valid account number and deposit amount.', 'error');
      return;
    }

    try {
      const res = await apiFetch('/api/transactions/deposit', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Role': role
        },
        body: JSON.stringify({ accountNumber: depAccNum.trim(), amount }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Deposit transaction failed');

      showToast(`Deposited $${amount.toFixed(2)} to account ${depAccNum} successfully!`);
      setDepAccNum('');
      setDepAmount('');
    } catch (err: any) {
      showToast(err.message, 'error');
    }
  };

  const handleWithdraw = async (e: React.FormEvent) => {
    e.preventDefault();
    const amount = parseFloat(wthAmount);
    if (!wthAccNum.trim() || isNaN(amount) || amount <= 0) {
      showToast('Please enter a valid account number and withdrawal amount.', 'error');
      return;
    }

    try {
      const res = await apiFetch('/api/transactions/withdraw', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Role': role
        },
        body: JSON.stringify({ accountNumber: wthAccNum.trim(), amount }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Withdrawal transaction failed');

      showToast(`Withdrew $${amount.toFixed(2)} from account ${wthAccNum} successfully!`);
      setWthAccNum('');
      setWthAmount('');
    } catch (err: any) {
      showToast(err.message, 'error');
    }
  };

  const handleTransfer = async (e: React.FormEvent) => {
    e.preventDefault();
    const amount = parseFloat(txAmount);
    if (!txSender.trim() || !txReceiver.trim() || isNaN(amount) || amount <= 0) {
      showToast('Please enter valid account numbers and transfer amount.', 'error');
      return;
    }
    if (txSender.trim() === txReceiver.trim()) {
      showToast('Sender and receiver accounts must be different.', 'error');
      return;
    }

    try {
      const res = await apiFetch('/api/transactions/transfer', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Role': role
        },
        body: JSON.stringify({
          senderAccountNumber: txSender.trim(),
          receiverAccountNumber: txReceiver.trim(),
          amount,
        }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Transfer transaction failed');

      showToast(
        `Transferred $${amount.toFixed(2)} from ${txSender} to ${txReceiver} atomically!`
      );
      setTxSender('');
      setTxReceiver('');
      setTxAmount('');
    } catch (err: any) {
      showToast(err.message, 'error');
    }
  };

  const isTeller = role === 'TELLER';

  return (
    <section className="content-panel active-panel">
      <div className="transactions-layout">
        {/* Deposit Form */}
        <div className="card form-card">
          <h3>Deposit Funds</h3>
          <form onSubmit={handleDeposit}>
            <div className="form-group">
              <label htmlFor="deposit-acc-num">Account Number</label>
              <input
                type="text"
                placeholder="12-digit account number"
                value={depAccNum}
                onChange={(e) => setDepAccNum(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="deposit-amount">Amount ($)</label>
              <input
                type="number"
                placeholder="0.00"
                min="0.01"
                step="0.01"
                value={depAmount}
                onChange={(e) => setDepAmount(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-success">
              Deposit Money
            </button>
          </form>
        </div>

        {/* Withdraw Form */}
        <div className="card form-card">
          <h3>Withdraw Funds</h3>
          <form onSubmit={handleWithdraw}>
            <div className="form-group">
              <label htmlFor="withdraw-acc-num">Account Number</label>
              <input
                type="text"
                placeholder="12-digit account number"
                value={wthAccNum}
                onChange={(e) => setWthAccNum(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="withdraw-amount">Amount ($)</label>
              <input
                type="number"
                placeholder="0.00"
                min="0.01"
                step="0.01"
                value={wthAmount}
                onChange={(e) => setWthAmount(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-danger">
              Withdraw Money
            </button>
          </form>
        </div>

        {/* Transfer Form */}
        <div className="card form-card full-width-card" style={{ position: 'relative' }}>
          <h3>Transfer Funds (Atomic Transaction)</h3>
          
          {isTeller && (
            <div style={{
              display: 'flex',
              alignItems: 'center',
              gap: '10px',
              backgroundColor: 'var(--danger-glow)',
              color: 'var(--danger)',
              padding: '12px 16px',
              borderRadius: '8px',
              border: '1px solid rgba(239, 68, 68, 0.2)',
              marginBottom: '20px',
              fontSize: '13px',
              fontWeight: 500
            }}>
              <Lock size={16} />
              <span>Requires Admin privileges. Tellers are not authorized to perform account-to-account money transfers.</span>
            </div>
          )}

          <form onSubmit={handleTransfer}>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="transfer-sender">Sender Account Number</label>
                <input
                  type="text"
                  placeholder="Source account number"
                  value={txSender}
                  onChange={(e) => setTxSender(e.target.value)}
                  disabled={isTeller}
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="transfer-receiver">Receiver Account Number</label>
                <input
                  type="text"
                  placeholder="Destination account number"
                  value={txReceiver}
                  onChange={(e) => setTxReceiver(e.target.value)}
                  disabled={isTeller}
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="transfer-amount">Amount to Transfer ($)</label>
                <input
                  type="number"
                  placeholder="0.00"
                  min="0.01"
                  step="0.01"
                  value={txAmount}
                  onChange={(e) => setTxAmount(e.target.value)}
                  disabled={isTeller}
                  required
                />
              </div>
            </div>
            <button
              type="submit"
              className={`btn btn-primary btn-block`}
              disabled={isTeller}
              style={isTeller ? { opacity: 0.5, cursor: 'not-allowed' } : {}}
            >
              Execute Atomic Transfer
            </button>
          </form>
        </div>
      </div>
    </section>
  );
};
