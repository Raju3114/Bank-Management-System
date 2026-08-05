import React from 'react';
import { BarChart2, Users, CreditCard, ArrowLeftRight, FileText } from 'lucide-react';

interface SidebarProps {
  activePanel: string;
  setActivePanel: (panel: string) => void;
}

export const Sidebar: React.FC<SidebarProps> = ({ activePanel, setActivePanel }) => {
  const menuItems = [
    { id: 'overview-panel', name: 'Overview', icon: BarChart2 },
    { id: 'customers-panel', name: 'Customers', icon: Users },
    { id: 'accounts-panel', name: 'Accounts', icon: CreditCard },
    { id: 'transactions-panel', name: 'Transactions', icon: ArrowLeftRight },
    { id: 'statements-panel', name: 'Statements', icon: FileText },
  ];

  return (
    <aside className="sidebar">
      <div className="brand">
        <span className="logo-icon">🏦</span>
        <h2>NovaBank</h2>
      </div>
      <nav className="nav-menu">
        {menuItems.map((item) => {
          const IconComponent = item.icon;
          return (
            <button
              key={item.id}
              onClick={() => setActivePanel(item.id)}
              className={`nav-item ${activePanel === item.id ? 'active' : ''}`}
            >
              <IconComponent size={18} />
              {item.name}
            </button>
          );
        })}
      </nav>
      <div className="sidebar-footer">
        <p>System Administrator</p>
        <small>Connected to Local MySQL</small>
      </div>
    </aside>
  );
};
