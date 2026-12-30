import React, { useState } from 'react';

interface Tenant {
  id: string;
  name: string;
  owner: string;
  phone: string;
  plan: string;
  devices: number;
  status: 'ACTIVE' | 'SUSPENDED';
}

export default function App() {
  const [tenants, setTenants] = useState<Tenant[]>([
    { id: 'tenant_1', name: 'Smart Resto Main Branch', owner: 'Raju Kumar', phone: '9876543210', plan: 'Resto Pro Plan (₹3,999/yr)', devices: 3, status: 'ACTIVE' },
    { id: 'tenant_2', name: 'Royal Hotel & Banquet', owner: 'Rohan Sharma', phone: '9988776655', plan: 'Resto Max Plan (₹6,999/yr)', devices: 8, status: 'ACTIVE' },
    { id: 'tenant_3', name: 'Bake & Shake Cafe', owner: 'Priya Verma', phone: '9776655443', plan: 'Resto Lite Plan (₹2,999/yr)', devices: 1, status: 'ACTIVE' }
  ]);

  const [newRestoName, setNewRestoName] = useState('');
  const [newOwnerName, setNewOwnerName] = useState('');
  const [newPhone, setNewPhone] = useState('');

  const toggleStatus = (id: string) => {
    setTenants(prev => prev.map(t => t.id === id ? { ...t, status: t.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE' } : t));
  };

  const handleAddTenant = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newRestoName) return;
    const newTenant: Tenant = {
      id: `tenant_${Date.now()}`,
      name: newRestoName,
      owner: newOwnerName || 'Owner',
      phone: newPhone || '9876543210',
      plan: 'Resto Pro Plan (₹3,999/yr)',
      devices: 3,
      status: 'ACTIVE'
    };
    setTenants([newTenant, ...tenants]);
    setNewRestoName('');
    setNewOwnerName('');
    setNewPhone('');
  };

  return (
    <div style={{ padding: '30px', maxWidth: '1200px', margin: '0 auto' }}>
      <header style={{ borderBottom: '1px solid #334155', paddingBottom: '20px', marginBottom: '30px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h1 style={{ margin: 0, fontSize: '28px', color: '#38bdf8' }}>SmartResto SaaS Super Admin Portal 👑</h1>
          <p style={{ margin: '5px 0 0', color: '#94a3b8' }}>Centralized Multi-Tenant Restaurant Onboarding &amp; Subscription Platform</p>
        </div>
        <div style={{ background: '#1e293b', padding: '8px 16px', borderRadius: '8px', fontSize: '14px', border: '1px solid #475569' }}>
          Platform Server: <span style={{ color: '#4ade80', fontWeight: 'bold' }}>ONLINE (v1.0.0)</span>
        </div>
      </header>

      {/* Metrics Row */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '20px', marginBottom: '30px' }}>
        <div style={{ background: '#1e293b', padding: '20px', borderRadius: '12px', border: '1px solid #334155' }}>
          <div style={{ fontSize: '13px', color: '#94a3b8' }}>Total Active Tenants</div>
          <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#38bdf8', marginTop: '5px' }}>{tenants.filter(t => t.status === 'ACTIVE').length}</div>
        </div>
        <div style={{ background: '#1e293b', padding: '20px', borderRadius: '12px', border: '1px solid #334155' }}>
          <div style={{ fontSize: '13px', color: '#94a3b8' }}>Total Active POS/KDS Devices</div>
          <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#4ade80', marginTop: '5px' }}>{tenants.reduce((acc, t) => acc + t.devices, 0)}</div>
        </div>
        <div style={{ background: '#1e293b', padding: '20px', borderRadius: '12px', border: '1px solid #334155' }}>
          <div style={{ fontSize: '13px', color: '#94a3b8' }}>Annual SaaS ARR</div>
          <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#f59e0b', marginTop: '5px' }}>₹ 14,997</div>
        </div>
        <div style={{ background: '#1e293b', padding: '20px', borderRadius: '12px', border: '1px solid #334155' }}>
          <div style={{ fontSize: '13px', color: '#94a3b8' }}>Cloud Database Sync Rate</div>
          <div style={{ fontSize: '32px', fontWeight: 'bold', color: '#a855f7', marginTop: '5px' }}>99.98%</div>
        </div>
      </div>

      {/* Add Tenant Form */}
      <div style={{ background: '#1e293b', padding: '24px', borderRadius: '12px', marginBottom: '30px', border: '1px solid #334155' }}>
        <h3 style={{ margin: '0 0 15px', color: '#f1f5f9' }}>➕ Onboard New Restaurant Tenant</h3>
        <form onSubmit={handleAddTenant} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr auto', gap: '15px' }}>
          <input type="text" placeholder="Restaurant Name" value={newRestoName} onChange={e => setNewRestoName(e.target.value)} style={{ padding: '10px 14px', borderRadius: '8px', border: '1px solid #475569', background: '#0f172a', color: '#fff' }} />
          <input type="text" placeholder="Owner Name" value={newOwnerName} onChange={e => setNewOwnerName(e.target.value)} style={{ padding: '10px 14px', borderRadius: '8px', border: '1px solid #475569', background: '#0f172a', color: '#fff' }} />
          <input type="text" placeholder="Phone Number" value={newPhone} onChange={e => setNewPhone(e.target.value)} style={{ padding: '10px 14px', borderRadius: '8px', border: '1px solid #475569', background: '#0f172a', color: '#fff' }} />
          <button type="submit" style={{ background: '#0284c7', color: '#fff', padding: '10px 24px', borderRadius: '8px', border: 'none', fontWeight: 'bold', cursor: 'pointer' }}>Onboard Tenant</button>
        </form>
      </div>

      {/* Tenants Table */}
      <div style={{ background: '#1e293b', padding: '24px', borderRadius: '12px', border: '1px solid #334155' }}>
        <h3 style={{ margin: '0 0 20px', color: '#f1f5f9' }}>🏪 Registered Restaurant Tenants</h3>
        <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left' }}>
          <thead>
            <tr style={{ borderBottom: '2px solid #334155', color: '#94a3b8', fontSize: '14px' }}>
              <th style={{ padding: '12px' }}>Restaurant Name</th>
              <th style={{ padding: '12px' }}>Owner</th>
              <th style={{ padding: '12px' }}>Phone</th>
              <th style={{ padding: '12px' }}>Subscription Plan</th>
              <th style={{ padding: '12px' }}>Devices</th>
              <th style={{ padding: '12px' }}>Status</th>
              <th style={{ padding: '12px' }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {tenants.map(t => (
              <tr key={t.id} style={{ borderBottom: '1px solid #334155', fontSize: '14px' }}>
                <td style={{ padding: '12px', fontWeight: 'bold', color: '#f8fafc' }}>{t.name}</td>
                <td style={{ padding: '12px', color: '#cbd5e1' }}>{t.owner}</td>
                <td style={{ padding: '12px', color: '#cbd5e1' }}>{t.phone}</td>
                <td style={{ padding: '12px', color: '#38bdf8' }}>{t.plan}</td>
                <td style={{ padding: '12px', color: '#cbd5e1' }}>{t.devices}</td>
                <td style={{ padding: '12px' }}>
                  <span style={{ padding: '4px 10px', borderRadius: '12px', fontSize: '12px', fontWeight: 'bold', background: t.status === 'ACTIVE' ? '#166534' : '#991b1b', color: t.status === 'ACTIVE' ? '#4ade80' : '#fca5a5' }}>
                    {t.status}
                  </span>
                </td>
                <td style={{ padding: '12px' }}>
                  <button onClick={() => toggleStatus(t.id)} style={{ padding: '6px 14px', borderRadius: '6px', border: 'none', cursor: 'pointer', background: t.status === 'ACTIVE' ? '#dc2626' : '#16a34a', color: '#fff', fontWeight: 'bold', fontSize: '12px' }}>
                    {t.status === 'ACTIVE' ? 'Suspend License' : 'Activate License'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}