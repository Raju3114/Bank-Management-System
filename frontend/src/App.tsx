import React, { useState, useEffect, useRef } from 'react';
import { Sidebar } from './components/Sidebar';
import { Overview } from './components/Overview';
import { Customers } from './components/Customers';
import { Accounts } from './components/Accounts';
import { Transactions } from './components/Transactions';
import { Statements } from './components/Statements';

export const App: React.FC = () => {
  const [activePanel, setActivePanel] = useState('overview-panel');
  const [role, setRole] = useState<'ADMIN' | 'TELLER'>('ADMIN');
  const [toast, setToast] = useState<{ message: string; type: 'success' | 'error'; visible: boolean }>({
    message: '',
    type: 'success',
    visible: false,
  });

  const toastTimerRef = useRef<any>(null);

  const showToast = (message: string, type: 'success' | 'error' = 'success') => {
    // Clear existing timer if any
    if (toastTimerRef.current) {
      clearTimeout(toastTimerRef.current);
    }

    setToast({ message, type, visible: true });

    toastTimerRef.current = setTimeout(() => {
      setToast((prev) => ({ ...prev, visible: false }));
    }, 4000);
  };

  useEffect(() => {
    return () => {
      if (toastTimerRef.current) {
        clearTimeout(toastTimerRef.current);
      }
    };
  }, []);

  // Map activePanel ID to descriptive titles
  const panelTitles: Record<string, string> = {
    'overview-panel': 'Dashboard Overview',
    'customers-panel': 'Customers Management',
    'accounts-panel': 'Accounts Directory',
    'transactions-panel': 'Financial Transactions',
    'statements-panel': 'Account Statement Lookup',
  };

  return (
    <div className="app-container">
      {/* Sidebar Navigation */}
      <Sidebar activePanel={activePanel} setActivePanel={setActivePanel} />

      {/* Main Content Area */}
      <main className="main-content">
        {/* Header */}
        <header className="app-header">
          <h1>{panelTitles[activePanel] || 'NovaBank Bank Portal'}</h1>
          <div style={{ display: 'flex', alignItems: 'center', gap: '15px' }}>
            <div className="form-group" style={{ margin: 0, flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
              <label htmlFor="role-select" style={{ fontSize: '12px', whiteSpace: 'nowrap' }}>Active Role:</label>
              <select
                id="role-select"
                value={role}
                onChange={(e) => setRole(e.target.value as 'ADMIN' | 'TELLER')}
                style={{
                  padding: '6px 12px',
                  fontSize: '12px',
                  width: 'auto',
                  background: 'var(--bg-card)',
                  border: '1px solid var(--border-color)',
                  borderRadius: '6px',
                  color: 'var(--text-main)',
                  cursor: 'pointer'
                }}
              >
                <option value="ADMIN">Admin (Branch Manager)</option>
                <option value="TELLER">Teller (Clerk)</option>
              </select>
            </div>
            <div className="user-profile">
              <span className="status-indicator"></span>
              <span className="profile-name">{role === 'ADMIN' ? 'Branch Manager Portal' : 'Teller/Clerk Portal'}</span>
            </div>
          </div>
        </header>

        {/* Notification Toast */}
        <div className={`toast toast-${toast.type} ${toast.visible ? '' : 'hidden'}`}>
          <span>{toast.type === 'success' ? '✔' : '✘'}</span> {toast.message}
        </div>

        {/* Dynamic Panel Display */}
        {activePanel === 'overview-panel' && <Overview showToast={showToast} role={role} />}
        {activePanel === 'customers-panel' && <Customers showToast={showToast} role={role} />}
        {activePanel === 'accounts-panel' && <Accounts showToast={showToast} role={role} />}
        {activePanel === 'transactions-panel' && <Transactions showToast={showToast} role={role} />}
        {activePanel === 'statements-panel' && <Statements showToast={showToast} role={role} />}
      </main>
    </div>
  );
};

export default App;
