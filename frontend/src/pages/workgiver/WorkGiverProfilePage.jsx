import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import EmptyState from '../../components/EmptyState';
import { getWorkGiverProfile, updateWorkGiverProfile } from '../../api/profiles';

export default function WorkGiverProfilePage() {
  const [profile, setProfile] = useState(null);
  const [form, setForm] = useState({ businessName: '', bio: '' });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [isNewProfile, setIsNewProfile] = useState(true);

  useEffect(() => {
    const loadProfile = async () => {
      setLoading(true);
      setError('');
      try {
        const { data } = await getWorkGiverProfile();
        setProfile(data);
        setIsNewProfile(false);
        setForm({
          businessName: data.businessName || '',
          bio: data.bio || '',
        });
      } catch (err) {
        if (err.response?.status === 404) {
          setIsNewProfile(true);
        } else {
          setError(err.response?.data?.message || 'Failed to load profile');
        }
      } finally {
        setLoading(false);
      }
    };

    loadProfile();
  }, []);

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const { data } = await updateWorkGiverProfile(form);
      setProfile(data);
      setIsNewProfile(false);
      setSuccess('Profile saved successfully');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save profile');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content">
        <div className="page-header">
          <h1>Work Giver Profile</h1>
          <p>Set up your business profile for posting jobs</p>
        </div>

        {loading && <LoadingSpinner label="Loading profile..." />}
        {error && <ErrorMessage message={error} />}
        {success && <div className="success-message">{success}</div>}

        {!loading && (
          <>
            {isNewProfile && (
              <EmptyState
                title="Create your business profile"
                message="Add your business name before posting jobs."
              />
            )}

            <form className="profile-form" onSubmit={handleSave}>
              <label>
                Business name
                <input
                  name="businessName"
                  value={form.businessName}
                  onChange={handleChange}
                  required
                  placeholder="e.g. Annapoorna Restaurant"
                />
              </label>

              <label>
                Bio
                <textarea
                  name="bio"
                  value={form.bio}
                  onChange={handleChange}
                  rows={4}
                  placeholder="Describe your business..."
                />
              </label>

              {profile && (
                <p className="profile-meta">Profile for {profile.userName}</p>
              )}

              <button type="submit" className="btn-primary" disabled={saving}>
                {saving ? 'Saving...' : isNewProfile ? 'Create profile' : 'Save changes'}
              </button>
            </form>
          </>
        )}
      </main>
    </div>
  );
}
