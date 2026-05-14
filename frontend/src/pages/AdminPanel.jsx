import React, { useEffect, useMemo, useState } from 'react';
import api from '../api/axios';
import { Users, Shield, CreditCard, Landmark, Activity, Search, RefreshCw } from 'lucide-react';

const ROLE_OPTIONS = ['ROLE_USER', 'ROLE_SUPER_ADMIN'];

const AdminPanel = () => {
  const [tab, setTab] = useState('overview');
  const [overview, setOverview] = useState(null);
  const [users, setUsers] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [savingUserId, setSavingUserId] = useState(null);

  const [userSearch, setUserSearch] = useState('');
  const [selectedUser, setSelectedUser] = useState(null);
  const [selectedUserAccounts, setSelectedUserAccounts] = useState([]);
  const [selectedUserCards, setSelectedUserCards] = useState([]);
  const [selectedUserTransactions, setSelectedUserTransactions] = useState([]);
  const [loadingUserDetails, setLoadingUserDetails] = useState(false);

  const loadAll = async () => {
    setError('');
    setLoading(true);
    try {
      const [ovRes, usersRes, txRes] = await Promise.all([
        api.get('/admin/overview'),
        api.get('/admin/users'),
        api.get('/admin/transactions')
      ]);
      setOverview(ovRes.data);
      setUsers(usersRes.data);
      setTransactions(txRes.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load admin data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const openUserDetails = async (user) => {
    setSelectedUser(user);
    setSelectedUserAccounts([]);
    setSelectedUserCards([]);
    setSelectedUserTransactions([]);
    setError('');
    setLoadingUserDetails(true);
    try {
      const [accRes, cardRes, txRes] = await Promise.all([
        api.get(`/admin/users/${user.uid}/accounts`),
        api.get(`/admin/users/${user.uid}/cards`),
        api.get(`/admin/users/${user.uid}/transactions`)
      ]);
      setSelectedUserAccounts(accRes.data);
      setSelectedUserCards(cardRes.data);
      setSelectedUserTransactions(txRes.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load user details');
    } finally {
      setLoadingUserDetails(false);
    }
  };

  const toggleRole = async (user, role) => {
    const hasRole = user.roles?.includes(role);
    const updatedRoles = hasRole
      ? user.roles.filter((r) => r !== role)
      : [...(user.roles || []), role];

    if (updatedRoles.length === 0) {
      setError('User must keep at least one role.');
      return;
    }

    setSavingUserId(user.uid);
    setError('');
    try {
      const response = await api.patch(`/admin/users/${user.uid}/roles`, { roles: updatedRoles });
      setUsers((prev) => prev.map((u) => (u.uid === user.uid ? response.data : u)));
      if (selectedUser?.uid === user.uid) {
        setSelectedUser(response.data);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update roles');
    } finally {
      setSavingUserId(null);
    }
  };

  const filteredUsers = useMemo(() => {
    const q = userSearch.trim().toLowerCase();
    if (!q) return users;
    return users.filter((u) => {
      const fullName = `${u.firstname || ''} ${u.lastname || ''}`.trim().toLowerCase();
      return (
        (u.username || '').toLowerCase().includes(q) ||
        fullName.includes(q) ||
        (u.uid || '').toLowerCase().includes(q)
      );
    });
  }, [users, userSearch]);

  if (loading) {
    return <div className="p-8 text-center">Loading bank admin...</div>;
  }

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      <div className="flex items-start justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-2">
            <Shield className="text-blue-600" />
            Bank Control Center
          </h1>
          <p className="text-gray-500">Full visibility and control over users and operations.</p>
        </div>
        <button
          onClick={loadAll}
          className="flex items-center gap-2 px-4 py-2 rounded-lg border border-gray-200 text-gray-700 hover:bg-gray-50"
        >
          <RefreshCw size={18} />
          Refresh
        </button>
      </div>

      {error && (
        <div className="bg-red-100 border border-red-300 text-red-700 px-4 py-3 rounded-lg text-sm">
          {error}
        </div>
      )}

      <div className="flex gap-2">
        <TabButton active={tab === 'overview'} onClick={() => setTab('overview')} icon={<Activity size={18} />} label="Overview" />
        <TabButton active={tab === 'users'} onClick={() => setTab('users')} icon={<Users size={18} />} label="Users" />
        <TabButton active={tab === 'transactions'} onClick={() => setTab('transactions')} icon={<Landmark size={18} />} label="Transactions" />
      </div>

      {tab === 'overview' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard title="Users" value={overview?.users ?? 0} icon={<Users className="text-blue-600" />} />
          <StatCard title="Accounts" value={overview?.accounts ?? 0} icon={<Landmark className="text-green-600" />} />
          <StatCard title="Cards" value={overview?.cards ?? 0} icon={<CreditCard className="text-purple-600" />} />
          <StatCard title="Transactions" value={overview?.transactions ?? 0} icon={<Activity className="text-orange-600" />} />
        </div>
      )}

      {tab === 'users' && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-4">
            <div className="bg-white border border-gray-200 rounded-xl p-4 flex items-center gap-3">
              <div className="text-gray-400"><Search size={18} /></div>
              <input
                value={userSearch}
                onChange={(e) => setUserSearch(e.target.value)}
                placeholder="Search by name, username, or uid..."
                className="w-full outline-none"
              />
            </div>

            <div className="bg-white border border-gray-200 rounded-xl overflow-hidden">
              <div className="grid grid-cols-12 gap-4 p-4 bg-gray-50 text-xs font-semibold text-gray-600 uppercase tracking-wide">
                <div className="col-span-4">User</div>
                <div className="col-span-4">Username</div>
                <div className="col-span-4">Actions</div>
              </div>

              {filteredUsers.map((user) => (
                <div key={user.uid} className="grid grid-cols-12 gap-4 p-4 border-t border-gray-100 items-center">
                  <div className="col-span-4">
                    <div className="font-medium text-gray-900">{user.firstname} {user.lastname}</div>
                    <div className="text-xs text-gray-500">{user.uid}</div>
                  </div>
                  <div className="col-span-4 text-gray-700">{user.username}</div>
                  <div className="col-span-4 flex flex-wrap gap-2 justify-end">
                    <button
                      onClick={() => openUserDetails(user)}
                      className="px-3 py-1.5 rounded-lg text-xs font-semibold border border-gray-300 text-gray-700 hover:bg-gray-50"
                    >
                      View
                    </button>
                    {ROLE_OPTIONS.map((role) => (
                      <button
                        key={role}
                        onClick={() => toggleRole(user, role)}
                        disabled={savingUserId === user.uid}
                        className={`px-3 py-1.5 rounded-lg text-xs font-semibold border transition-colors ${
                          user.roles?.includes(role)
                            ? 'bg-blue-600 text-white border-blue-600'
                            : 'bg-white text-gray-700 border-gray-300 hover:border-blue-400'
                        } disabled:opacity-50`}
                      >
                        {role === 'ROLE_SUPER_ADMIN' ? 'Super Admin' : 'User'}
                      </button>
                    ))}
                  </div>
                </div>
              ))}

              {filteredUsers.length === 0 && (
                <div className="p-8 text-center text-gray-500">No users found.</div>
              )}
            </div>
          </div>

          <div className="lg:col-span-1">
            <div className="bg-white border border-gray-200 rounded-xl p-4 space-y-4">
              <div className="flex items-center justify-between">
                <div className="font-bold text-gray-900">User Details</div>
                {selectedUser && (
                  <button
                    onClick={() => setSelectedUser(null)}
                    className="text-sm font-medium text-gray-500 hover:text-gray-800"
                  >
                    Close
                  </button>
                )}
              </div>

              {!selectedUser && (
                <div className="text-sm text-gray-500">
                  Select a user to inspect their accounts, cards, and transactions.
                </div>
              )}

              {selectedUser && (
                <div className="space-y-4">
                  <div className="bg-gray-50 border border-gray-200 rounded-xl p-4">
                    <div className="font-semibold text-gray-900">{selectedUser.firstname} {selectedUser.lastname}</div>
                    <div className="text-sm text-gray-600">{selectedUser.username}</div>
                    <div className="text-xs text-gray-500 mt-2">{selectedUser.uid}</div>
                    <div className="flex flex-wrap gap-2 mt-3">
                      {(selectedUser.roles || []).map((r) => (
                        <span key={r} className="px-2 py-1 rounded-full text-xs bg-blue-100 text-blue-700 font-semibold">
                          {r}
                        </span>
                      ))}
                    </div>
                  </div>

                  {loadingUserDetails && (
                    <div className="text-center text-sm text-gray-500">Loading user data...</div>
                  )}

                  {!loadingUserDetails && (
                    <div className="space-y-4">
                      <MiniSection title="Accounts" rows={selectedUserAccounts} emptyText="No accounts">
                        {(acc) => (
                          <div className="flex items-center justify-between">
                            <div>
                              <div className="font-semibold text-gray-900">{acc.label}</div>
                              <div className="text-xs text-gray-500 font-mono">{acc.accountNumber}</div>
                            </div>
                            <div className="font-bold text-gray-900">{acc.symbol} {Number(acc.balance || 0).toLocaleString()}</div>
                          </div>
                        )}
                      </MiniSection>

                      <MiniSection title="Cards" rows={selectedUserCards} emptyText="No cards">
                        {(c) => (
                          <div className="flex items-center justify-between">
                            <div>
                              <div className="font-semibold text-gray-900">**** {c.last4}</div>
                              <div className="text-xs text-gray-500">{c.cardHolder}</div>
                            </div>
                            <div className="font-bold text-gray-900">{Number(c.balance || 0).toLocaleString()}</div>
                          </div>
                        )}
                      </MiniSection>

                      <MiniSection title="Transactions" rows={selectedUserTransactions.slice(0, 10)} emptyText="No transactions">
                        {(tx) => (
                          <div className="flex items-center justify-between">
                            <div>
                              <div className="font-semibold text-gray-900">{tx.type}</div>
                              <div className="text-xs text-gray-500">{new Date(tx.createdAt).toLocaleString()}</div>
                            </div>
                            <div className="font-bold text-gray-900">{Number(tx.amount || 0).toLocaleString()}</div>
                          </div>
                        )}
                      </MiniSection>
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {tab === 'transactions' && (
        <div className="bg-white border border-gray-200 rounded-xl overflow-hidden">
          <div className="grid grid-cols-12 gap-4 p-4 bg-gray-50 text-xs font-semibold text-gray-600 uppercase tracking-wide">
            <div className="col-span-3">Type</div>
            <div className="col-span-3">Status</div>
            <div className="col-span-3">Amount</div>
            <div className="col-span-3">Created</div>
          </div>
          {transactions.slice(0, 200).map((tx) => (
            <div key={tx.txid} className="grid grid-cols-12 gap-4 p-4 border-t border-gray-100 items-center">
              <div className="col-span-3 font-semibold text-gray-900">{tx.type}</div>
              <div className="col-span-3 text-gray-700">{tx.status}</div>
              <div className="col-span-3 font-bold text-gray-900">{Number(tx.amount || 0).toLocaleString()}</div>
              <div className="col-span-3 text-gray-600 text-sm">{new Date(tx.createdAt).toLocaleString()}</div>
            </div>
          ))}
          {transactions.length === 0 && (
            <div className="p-8 text-center text-gray-500">No transactions found.</div>
          )}
        </div>
      )}
    </div>
  );
};

const TabButton = ({ active, onClick, icon, label }) => (
  <button
    onClick={onClick}
    className={`px-4 py-2 rounded-lg border text-sm font-semibold flex items-center gap-2 ${
      active ? 'bg-blue-600 text-white border-blue-600' : 'bg-white text-gray-700 border-gray-200 hover:bg-gray-50'
    }`}
  >
    {icon}
    {label}
  </button>
);

const StatCard = ({ title, value, icon }) => (
  <div className="bg-white border border-gray-200 rounded-xl p-5 flex items-center justify-between">
    <div>
      <div className="text-sm text-gray-500">{title}</div>
      <div className="text-3xl font-bold text-gray-900 mt-1">{Number(value).toLocaleString()}</div>
    </div>
    <div className="p-3 rounded-xl bg-gray-50 border border-gray-200">
      {icon}
    </div>
  </div>
);

const MiniSection = ({ title, rows, emptyText, children }) => (
  <div className="space-y-2">
    <div className="flex items-center justify-between">
      <div className="font-bold text-gray-900">{title}</div>
      <div className="text-xs text-gray-500">{rows.length}</div>
    </div>
    <div className="space-y-2">
      {rows.map((r, idx) => (
        <div key={r?.id || r?.uid || r?.txid || r?.accountId || r?.cardid || idx} className="p-3 rounded-xl border border-gray-200 bg-white">
          {children(r)}
        </div>
      ))}
      {rows.length === 0 && (
        <div className="p-3 rounded-xl border border-gray-200 bg-gray-50 text-sm text-gray-500">
          {emptyText}
        </div>
      )}
    </div>
  </div>
);

export default AdminPanel;
