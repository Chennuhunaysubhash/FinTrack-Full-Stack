import { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import api from '../api/axiosInstance';
import { currencyApi } from '../api/currencyApi';
import './Profile.css';

export default function Profile() {
  const { user: authUser } = useAuth();
  const [user, setUser] = useState(null);
  const [preferredCurrency, setPreferredCurrency] = useState('INR');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  const [currencies, setCurrencies] = useState([]);

  // Change password modal state
  const [changePasswordOpen, setChangePasswordOpen] = useState(false);
  const [changingPassword, setChangingPassword] = useState(false);
  const [cpError, setCpError] = useState(null);
  const [cpSuccess, setCpSuccess] = useState(null);
  const [cpForm, setCpForm] = useState({
    currentPassword: '',
    newPassword: '',
    confirmPassword: '',
  });

  // Delete account modal state
  const [deleteAccountOpen, setDeleteAccountOpen] = useState(false);
  const [deletingAccount, setDeletingAccount] = useState(false);
  const [daError, setDaError] = useState(null);
  const [daPassword, setDaPassword] = useState('');

  // Two-factor auth state
  const [toggling2FA, setToggling2FA] = useState(false);

  const [formData, setFormData] = useState({
    name: '',
    email: '',
    preferredCurrency: 'INR',
    timezone: 'Asia/Kolkata',
  });

  const fetchUser = async () => {
    try {
      const response = await api.get('/api/users/me');
      const userData = response.data.data;
      setUser(userData);
      setFormData(prev => ({
        ...prev,
        name: userData.name || '',
        email: userData.email || '',
        preferredCurrency: userData.preferredCurrency || 'INR',
        timezone: userData.timezone || 'Asia/Kolkata',
      }));
      setPreferredCurrency(userData.preferredCurrency || 'INR');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load profile');
    } finally {
      setLoading(false);
    }
  };

  const fetchCurrencies = async () => {
    try {
      const response = await currencyApi.list();
      const rates = response.data?.data?.rates || [];
      const seen = new Set();
      const uniqueRates = rates.filter((r) => {
        if (seen.has(r.targetCurrency)) return false;
        seen.add(r.targetCurrency);
        return true;
      });
      setCurrencies(uniqueRates.map((r) => ({
        code: r.targetCurrency,
        name: r.targetCurrency,
      })));
    } catch {
      // ignore
    }
  };

  useEffect(() => {
    fetchUser();
    fetchCurrencies();
  }, []);

  const handleChange = (e) => {
    setFormData(prev => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setSuccess(null);
    try {
      await api.put('/api/users/me', {
        name: formData.name,
        preferredCurrency: formData.preferredCurrency,
        timezone: formData.timezone,
      });
      setSuccess('Profile updated successfully');
      const response = await api.get('/api/users/me');
      const userData = response.data.data;
      setUser(userData);
      setFormData(prev => ({
        ...prev,
        name: userData.name || '',
        email: userData.email || '',
        preferredCurrency: userData.preferredCurrency || 'INR',
        timezone: userData.timezone || 'Asia/Kolkata',
      }));
      setPreferredCurrency(userData.preferredCurrency || 'INR');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update profile');
    } finally {
      setSaving(false);
    }
  };

  // Change password handlers
  const handleCpChange = (e) => {
    setCpForm(prev => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleCpSubmit = async (e) => {
    e.preventDefault();
    setChangingPassword(true);
    setCpError(null);
    setCpSuccess(null);
    if (cpForm.newPassword !== cpForm.confirmPassword) {
      setCpError('New password and confirm password do not match');
      setChangingPassword(false);
      return;
    }
    try {
      await api.put('/api/users/me/password', {
        currentPassword: cpForm.currentPassword,
        newPassword: cpForm.newPassword,
      });
      setCpSuccess('Password changed successfully');
      setCpForm({ currentPassword: '', newPassword: '', confirmPassword: '' });
    } catch (err) {
      setCpError(err.response?.data?.message || 'Failed to change password');
    } finally {
      setChangingPassword(false);
    }
  };

  const closeCpModal = () => {
    setChangePasswordOpen(false);
    setCpError(null);
    setCpSuccess(null);
    setCpForm({ currentPassword: '', newPassword: '', confirmPassword: '' });
  };

  // Delete account handlers
  const handleDaChange = (e) => {
    setDaPassword(e.target.value);
  };

  const handleDaSubmit = async (e) => {
    e.preventDefault();
    setDeletingAccount(true);
    setDaError(null);
    try {
      await api.delete('/api/users/me', {
        data: { password: daPassword },
      });
      setDaError(null);
      // Clear auth and redirect to login
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
      window.location.href = '/login';
    } catch (err) {
      setDaError(err.response?.data?.message || 'Failed to delete account');
    } finally {
      setDeletingAccount(false);
    }
  };

  const closeDaModal = () => {
    setDeleteAccountOpen(false);
    setDaError(null);
    setDaPassword('');
  };

  // Two-factor auth handler
  const handleToggle2FA = async () => {
    if (!user) return;
    setToggling2FA(true);
    try {
      const response = await api.put('/api/users/me/two-factor', null, {
        params: { enabled: !user.twoFactorEnabled },
      });
      setUser(prev => prev ? { ...prev, twoFactorEnabled: response.data.data } : prev);
      setFormData(prev => ({
        ...prev,
        // twoFactorEnabled not in formData, just update user state
      }));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update two-factor authentication');
    } finally {
      setToggling2FA(false);
    }
  };

  if (loading) return <div className="page loading-state">Loading profile...</div>;

  return (
    <div className="page">
      <div className="page-header">
        <div className="page-header-content">
          <h1 className="page-title">Profile</h1>
          <p className="page-subtitle">Manage your account settings</p>
        </div>
      </div>

      {error && <div className="error-banner">{error}</div>}
      {success && <div className="success-banner">{success}</div>}

      <div className="card">
        <div className="card-header"><h3 className="card-title">Personal Information</h3></div>
        <div className="card-body">
          <form onSubmit={handleSubmit}>
            <div className="form-grid">
              <div className="form-group">
                <label className="field-label">Full Name</label>
                <input
                  type="text"
                  name="name"
                  value={formData.name}
                  onChange={handleChange}
                  className="form-input"
                  required
                />
              </div>
              <div className="form-group">
                <label className="field-label">Email</label>
                <input
                  type="email"
                  name="email"
                  value={formData.email}
                  className="form-input"
                  disabled
                />
                <span className="field-hint">Email cannot be changed</span>
              </div>
              <div className="form-group">
                <label className="field-label">Preferred Currency</label>
                <select
                  name="preferredCurrency"
                  value={formData.preferredCurrency}
                  onChange={handleChange}
                  className="form-input"
                >
                  {currencies.map((c) => (
                    <option key={c.code} value={c.code}>{c.code} - {c.name}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="field-label">Timezone</label>
                <select
                  name="timezone"
                  value={formData.timezone}
                  onChange={handleChange}
                  className="form-input"
                >
                  <option value="Asia/Kolkata">Asia/Kolkata (UTC+5:30)</option>
                  <option value="America/New_York">America/New_York (UTC-5)</option>
                  <option value="America/Los_Angeles">America/Los_Angeles (UTC-8)</option>
                  <option value="Europe/London">Europe/London (UTC+0)</option>
                  <option value="Europe/Paris">Europe/Paris (UTC+1)</option>
                  <option value="Asia/Tokyo">Asia/Tokyo (UTC+9)</option>
                  <option value="Australia/Sydney">Australia/Sydney (UTC+10)</option>
                </select>
              </div>
            </div>
            <div className="form-actions">
              <button type="submit" disabled={saving} className="btn btn--primary">
                {saving ? 'Saving...' : 'Save Changes'}
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="card">
        <div className="card-header"><h3 className="card-title">Account Security</h3></div>
        <div className="card-body">
          <div className="security-item">
            <div className="security-info">
              <h4>Change Password</h4>
              <p>Update your password to keep your account secure.</p>
            </div>
            <button
              className="btn btn--secondary"
              onClick={() => setChangePasswordOpen(true)}
              disabled={changingPassword}
            >
              {changingPassword ? 'Changing...' : 'Change Password'}
            </button>
          </div>
          <hr style={{ margin: 'var(--space-4) 0', borderColor: 'var(--color-border)' }} />
          <div className="security-item">
            <div className="security-info">
              <h4>Active Sessions</h4>
              <p>Your account uses stateless JWT sessions. Tokens expire automatically.</p>
            </div>
            <button className="btn btn--secondary" disabled>Manage Sessions</button>
          </div>
          <hr style={{ margin: 'var(--space-4) 0', borderColor: 'var(--color-border)' }} />
          <div className="security-item">
            <div className="security-info">
              <h4>Two-Factor Authentication</h4>
              <p>Add an extra layer of security to your account.</p>
            </div>
            <label style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-2)', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={user?.twoFactorEnabled === true}
                onChange={handleToggle2FA}
                disabled={toggling2FA}
              />
              <span>{user?.twoFactorEnabled === true ? 'Enabled' : 'Disabled'}</span>
            </label>
            {toggling2FA && <span style={{ fontSize: 'var(--font-size-helper)', color: 'var(--color-text-muted)' }}>Updating...</span>}
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header"><h3 className="card-title">Danger Zone</h3></div>
        <div className="card-body">
          <div className="danger-item">
            <div className="danger-info">
              <h4>Delete Account</h4>
              <p>Permanently delete your account and all associated data. This action cannot be undone.</p>
            </div>
            <button
              className="btn btn--danger"
              onClick={() => setDeleteAccountOpen(true)}
              disabled={deletingAccount}
            >
              {deletingAccount ? 'Deleting...' : 'Delete Account'}
            </button>
          </div>
        </div>
      </div>

      {/* Change Password Modal */}
      {changePasswordOpen && (
        <div className="modal-overlay" onClick={closeCpModal}>
          <div className="modal" onClick={e => e.stopPropagation()}>
            <div className="modal-header">
              <h3 className="modal-title">Change Password</h3>
              <button
                type="button"
                className="btn btn--icon"
                onClick={closeCpModal}
              >
                <span className="close-icon">×</span>
              </button>
            </div>
            <div className="modal-body">
              {cpError && <div className="error-banner">{cpError}</div>}
              {cpSuccess && <div className="success-banner">{cpSuccess}</div>}
              <form onSubmit={handleCpSubmit}>
                <div className="form-group">
                  <label className="field-label">Current Password</label>
                  <input
                    type="password"
                    name="currentPassword"
                    value={cpForm.currentPassword}
                    onChange={handleCpChange}
                    className="form-input"
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="field-label">New Password</label>
                  <input
                    type="password"
                    name="newPassword"
                    value={cpForm.newPassword}
                    onChange={handleCpChange}
                    className="form-input"
                    required
                  />
                </div>
                <div className="form-group">
                  <label className="field-label">Confirm New Password</label>
                  <input
                    type="password"
                    name="confirmPassword"
                    value={cpForm.confirmPassword}
                    onChange={handleCpChange}
                    className="form-input"
                    required
                  />
                </div>
                <div className="form-actions">
                  
                  <button
                    type="submit"
                    disabled={changingPassword}
                    className="btn btn--primary"
                  >
                    {changingPassword ? 'Changing...' : 'Change Password'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      {/* Delete Account Modal */}
      {deleteAccountOpen && (
        <div className="modal-overlay" onClick={closeDaModal}>
          <div className="modal" onClick={e => e.stopPropagation()}>
            <div className="modal-header">
              <h3 className="modal-title">Delete Account</h3>
              <button
                type="button"
                className="btn btn--icon"
                onClick={closeDaModal}
              >
                <span className="close-icon">×</span>
              </button>
            </div>
            <div className="modal-body">
              {daError && <div className="error-banner">{daError}</div>}
              <p>Enter your password to confirm permanent deletion of your account.</p>
              <form onSubmit={handleDaSubmit}>
                <div className="form-group">
                  <label className="field-label">Password</label>
                  <input
                    type="password"
                    value={daPassword}
                    onChange={handleDaChange}
                    className="form-input"
                    required
                  />
                </div>
                <div className="form-actions">
                  <button
                    type="button"
                    className="btn btn--secondary"
                    onClick={closeDaModal}
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    disabled={deletingAccount}
                    className="btn btn--danger"
                  >
                    {deletingAccount ? 'Deleting...' : 'Delete Account'}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
