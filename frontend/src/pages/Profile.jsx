import React, { useState, useEffect } from 'react';
import { useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import api from '../services/api';
import { logout } from '../store/authSlice';

const Profile = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();

  // Profile Data State
  const [profile, setProfile] = useState({
    name: '',
    email: '',
    phone: '',
    gender: '',
    address: ''
  });

  const [isEditing, setIsEditing] = useState(false);
  const [loading, setLoading] = useState(true);

  // Password State
  const [showPasswordForm, setShowPasswordForm] = useState(false);
  const [passwords, setPasswords] = useState({
    oldPassword: '',
    newPassword: ''
  });
  const [passLoading, setPassLoading] = useState(false);

  useEffect(() => {
    const fetchProfileData = async () => {
      try {
        setLoading(true);
        // Fetch user data
        const userRes = await api.get('/auth/me');
        const userData = userRes.data.data;

        setProfile(prev => ({
          ...prev,
          name: userData.name || '',
          email: userData.email || '',
          phone: userData.phone || '',
          gender: userData.gender || '',
          address: userData.address || ''
        }));
      } catch (err) {
        console.error('Failed to fetch profile', err);
      } finally {
        setLoading(false);
      }
    };
    fetchProfileData();
  }, []);

  const handleProfileChange = (e) => {
    setProfile({ ...profile, [e.target.name]: e.target.value });
  };

  const handleSaveProfile = async () => {
    try {
      const { name, phone, gender, address } = profile;
      await api.put('/auth/me', { name, phone, gender, address });
      alert('Profile updated successfully!');
      setIsEditing(false);
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update profile');
    }
  };

  const handlePasswordChange = (e) => {
    setPasswords({ ...passwords, [e.target.name]: e.target.value });
  };

  const handlePasswordSubmit = async (e) => {
    e.preventDefault();
    if (!passwords.oldPassword || !passwords.newPassword) {
      alert('Please fill out all fields');
      return;
    }
    setPassLoading(true);
    try {
      await api.post('/auth/changepassword', {
        oldPassword: passwords.oldPassword,
        newPassword: passwords.newPassword
      });
      alert('Password changed successfully!');
      setShowPasswordForm(false);
      setPasswords({ oldPassword: '', newPassword: '' });
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to change password');
    } finally {
      setPassLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="page-container">
        <Navbar />
        <main className="main-content" style={{ textAlign: 'center' }}>
          <h2>Loading Profile...</h2>
        </main>
      </div>
    );
  }

  return (
    <div className="page-container">
      <Navbar />

      <main className="main-content">
        <h1 className="home-title">My Profile</h1>

        <div className="profile-layout">
          {/* Profile Info Section */}
          <section className="profile-section">
            <div className="profile-header">
              <h2>Profile Information</h2>
              {!isEditing ? (
                <button className="btn-outline btn-edit" onClick={() => setIsEditing(true)}>
                  Edit
                </button>
              ) : (
                <div className="edit-actions">
                  <button className="btn btn-save" onClick={handleSaveProfile}>Save</button>
                  <button className="btn-outline btn-cancel" onClick={() => setIsEditing(false)}>Cancel</button>
                </div>
              )}
            </div>

            <div className="profile-details">
              <div className="form-group">
                <label className="form-label">Name</label>
                {isEditing ? (
                  <input type="text" name="name" className="form-input" value={profile.name} onChange={handleProfileChange} />
                ) : (
                  <div className="profile-value">{profile.name || 'Not provided'}</div>
                )}
              </div>

              <div className="form-group">
                <label className="form-label">Email</label>
                {isEditing ? (
                  <input type="email" name="email" className="form-input" value={profile.email} onChange={handleProfileChange} disabled title="Email cannot be changed" />
                ) : (
                  <div className="profile-value">{profile.email}</div>
                )}
              </div>

              <div className="form-group">
                <label className="form-label">Phone Number</label>
                {isEditing ? (
                  <input type="text" name="phone" className="form-input" value={profile.phone} onChange={handleProfileChange} />
                ) : (
                  <div className="profile-value">{profile.phone || 'Not provided'}</div>
                )}
              </div>

              <div className="form-group">
                <label className="form-label">Gender</label>
                {isEditing ? (
                  <select name="gender" className="form-input" value={profile.gender} onChange={handleProfileChange}>
                    <option value="">Select Gender</option>
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                  </select>
                ) : (
                  <div className="profile-value">{profile.gender || 'Not provided'}</div>
                )}
              </div>

              <div className="form-group">
                <label className="form-label">Address</label>
                {isEditing ? (
                  <textarea name="address" className="form-input" rows="3" value={profile.address} onChange={handleProfileChange} />
                ) : (
                  <div className="profile-value">{profile.address || 'No primary address'}</div>
                )}
              </div>
            </div>
          </section>

          {/* Change Password Section */}
          <section className="profile-section">
            <h2>Security Settings</h2>

            {!showPasswordForm ? (
              <button
                className="btn-outline"
                style={{ marginTop: '1.5rem', padding: '0.75rem 1.5rem', fontSize: '1.05rem', fontWeight: '500', borderRadius: '0.375rem' }}
                onClick={() => setShowPasswordForm(true)}
              >
                Change Password
              </button>
            ) : (
              <form onSubmit={handlePasswordSubmit} className="password-form">
                <div className="form-group">
                  <label className="form-label">Current Password</label>
                  <input
                    type="password"
                    name="oldPassword"
                    className="form-input"
                    value={passwords.oldPassword}
                    onChange={handlePasswordChange}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">New Password</label>
                  <input
                    type="password"
                    name="newPassword"
                    className="form-input"
                    value={passwords.newPassword}
                    onChange={handlePasswordChange}
                    required
                    minLength={6}
                  />
                </div>

                <div className="edit-actions" style={{ marginTop: '1.5rem', display: 'flex', gap: '1rem' }}>
                  <button type="submit" className="btn" disabled={passLoading} style={{ padding: '0.75rem 1.5rem', fontSize: '1.05rem', borderRadius: '0.375rem' }}>
                    {passLoading ? 'Updating...' : 'Update Password'}
                  </button>
                  <button type="button" className="btn-outline" onClick={() => setShowPasswordForm(false)} style={{ padding: '0.75rem 1.5rem', fontSize: '1.05rem', borderRadius: '0.375rem' }}>
                    Cancel
                  </button>
                </div>
              </form>
            )}
          </section>
        </div>
      </main>
    </div>
  );
};

export default Profile;
