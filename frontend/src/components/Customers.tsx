import React, { useEffect, useState } from 'react';
import { apiFetch } from '../lib/api';

interface CustomersProps {
  showToast: (msg: string, type?: 'success' | 'error') => void;
  role: 'ADMIN' | 'TELLER';
}

interface Customer {
  id: number;
  fullName: string;
  email: string;
  phoneNumber: string;
  address: string;
  dateCreated: string;
}

export const Customers: React.FC<CustomersProps> = ({ showToast, role }) => {
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [loading, setLoading] = useState(false);

  // Form Fields
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [address, setAddress] = useState('');

  const loadCustomers = async (query = '') => {
    setLoading(true);
    try {
      let url = '/api/customers';
      if (query) {
        url += `?name=${encodeURIComponent(query)}`;
      }
      const res = await apiFetch(url, {
        headers: { 'X-User-Role': role }
      });
      if (!res.ok) throw new Error('Failed to load customer list');
      const data = await res.json();
      setCustomers(data);
    } catch (err: any) {
      showToast('Error fetching customers: ' + err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCustomers(searchQuery);
  }, [searchQuery, role]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!fullName.trim() || !email.trim() || !phoneNumber.trim() || !address.trim()) {
      showToast('All fields are required', 'error');
      return;
    }

    try {
      const res = await apiFetch('/api/customers', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-User-Role': role
        },
        body: JSON.stringify({ fullName, email, phoneNumber, address }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Failed to register customer');

      showToast(`Registered Customer Profile! Generated Customer ID: ${data.id}`);
      
      // Reset form fields
      setFullName('');
      setEmail('');
      setPhoneNumber('');
      setAddress('');
      
      // Reload list
      loadCustomers(searchQuery);
    } catch (err: any) {
      showToast(err.message, 'error');
    }
  };

  return (
    <section className="content-panel active-panel">
      <div className="panel-layout">
        {/* Create Customer Form */}
        <div className="card form-card">
          <h3>Register Customer Profile</h3>
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="cust-name">Full Name</label>
              <input
                type="text"
                id="cust-name"
                placeholder="E.g., Aarav Sharma"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="cust-email">Email Address</label>
              <input
                type="email"
                id="cust-email"
                placeholder="E.g., aarav@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="cust-phone">Phone Number</label>
              <input
                type="text"
                id="cust-phone"
                placeholder="E.g., 9876543210"
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
                required
              />
            </div>
            <div className="form-group">
              <label htmlFor="cust-address">Physical Address</label>
              <textarea
                id="cust-address"
                placeholder="Enter physical street address..."
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                required
              ></textarea>
            </div>
            <button type="submit" className="btn btn-primary">
              Create Profile
            </button>
          </form>
        </div>

        {/* Customer Search and List Table */}
        <div className="card list-card">
          <div className="card-header">
            <h3>Registered Bank Customers</h3>
            <div className="search-box">
              <input
                type="text"
                placeholder="Search by name..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
              />
            </div>
          </div>
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Full Name</th>
                  <th>Email</th>
                  <th>Phone Number</th>
                  <th>Created Date</th>
                </tr>
              </thead>
              <tbody>
                {loading && customers.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="text-center">
                      Loading customers...
                    </td>
                  </tr>
                ) : customers.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="text-center">
                      No customer profiles found.
                    </td>
                  </tr>
                ) : (
                  customers.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <strong>{c.id}</strong>
                      </td>
                      <td>{c.fullName}</td>
                      <td>
                        <code>{c.email}</code>
                      </td>
                      <td>{c.phoneNumber}</td>
                      <td>
                        <small>{c.dateCreated}</small>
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
