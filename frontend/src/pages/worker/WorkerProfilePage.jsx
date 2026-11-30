import { useEffect, useState } from 'react';
import Navbar from '../../components/Navbar';
import LoadingSpinner from '../../components/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage';
import StatusBadge from '../../components/StatusBadge';
import EmptyState from '../../components/EmptyState';
import {
  addWorkerSkill,
  getWorkerProfile,
  getWorkerSkills,
  removeWorkerSkill,
  updateWorkerProfile,
} from '../../api/profiles';

const availabilityOptions = ['AVAILABLE', 'UNAVAILABLE', 'BUSY'];

export default function WorkerProfilePage() {
  const [profile, setProfile] = useState(null);
  const [skills, setSkills] = useState([]);
  const [form, setForm] = useState({
    bio: '',
    experienceYears: '',
    hourlyRate: '',
    availabilityStatus: 'AVAILABLE',
  });
  const [selectedSkillId, setSelectedSkillId] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [isNewProfile, setIsNewProfile] = useState(true);

  const loadData = async () => {
    setLoading(true);
    setError('');
    try {
      const skillsRes = await getWorkerSkills();
      setSkills(skillsRes.data);

      try {
        const profileRes = await getWorkerProfile();
        setProfile(profileRes.data);
        setIsNewProfile(false);
        setForm({
          bio: profileRes.data.bio || '',
          experienceYears: profileRes.data.experienceYears ?? '',
          hourlyRate: profileRes.data.hourlyRate ?? '',
          availabilityStatus: profileRes.data.availabilityStatus || 'AVAILABLE',
        });
      } catch (err) {
        if (err.response?.status === 404) {
          setIsNewProfile(true);
          setProfile(null);
        } else {
          throw err;
        }
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load profile');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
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
      const payload = {
        bio: form.bio,
        experienceYears: form.experienceYears === '' ? null : Number(form.experienceYears),
        hourlyRate: form.hourlyRate === '' ? null : Number(form.hourlyRate),
        availabilityStatus: form.availabilityStatus,
      };
      const { data } = await updateWorkerProfile(payload);
      setProfile(data);
      setIsNewProfile(false);
      setSuccess('Profile saved successfully');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save profile');
    } finally {
      setSaving(false);
    }
  };

  const handleAddSkill = async () => {
    if (!selectedSkillId) return;
    setError('');
    try {
      const { data } = await addWorkerSkill(Number(selectedSkillId));
      setProfile(data);
      setSelectedSkillId('');
      setSuccess('Skill added');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add skill');
    }
  };

  const handleRemoveSkill = async (skillId) => {
    setError('');
    try {
      const { data } = await removeWorkerSkill(skillId);
      setProfile(data);
      setSuccess('Skill removed');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to remove skill');
    }
  };

  const profileSkills = profile?.skills || [];
  const availableToAdd = skills.filter(
    (skill) => !profileSkills.some((existing) => existing.id === skill.id)
  );

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content">
        <div className="page-header">
          <h1>Worker Profile</h1>
          <p>Manage your bio, rate, availability, and skills</p>
          {profile?.averageRating != null && (
            <p className="rating-summary">
              <span className="rating-stars-display">★ {profile.averageRating}</span>
              <span className="rating-count"> average rating</span>
            </p>
          )}
        </div>

        {loading && <LoadingSpinner label="Loading profile..." />}
        {error && <ErrorMessage message={error} />}
        {success && <div className="success-message">{success}</div>}

        {!loading && (
          <>
            {isNewProfile && (
              <EmptyState
                title="Create your profile"
                message="Add your experience and hourly rate so work givers can find you."
              />
            )}

            <form className="profile-form" onSubmit={handleSave}>
              <label>
                Bio
                <textarea
                  name="bio"
                  value={form.bio}
                  onChange={handleChange}
                  rows={4}
                  placeholder="Tell work givers about your experience..."
                />
              </label>

              <div className="form-row">
                <label>
                  Experience (years)
                  <input
                    type="number"
                    name="experienceYears"
                    min="0"
                    value={form.experienceYears}
                    onChange={handleChange}
                  />
                </label>

                <label>
                  Hourly rate (₹)
                  <input
                    type="number"
                    name="hourlyRate"
                    min="1"
                    step="0.01"
                    value={form.hourlyRate}
                    onChange={handleChange}
                  />
                </label>
              </div>

              <label>
                Availability
                <select
                  name="availabilityStatus"
                  value={form.availabilityStatus}
                  onChange={handleChange}
                >
                  {availabilityOptions.map((option) => (
                    <option key={option} value={option}>
                      {option.replace(/_/g, ' ')}
                    </option>
                  ))}
                </select>
              </label>

              {profile?.availabilityStatus && (
                <div>
                  Current status: <StatusBadge status={profile.availabilityStatus} />
                </div>
              )}

              <button type="submit" className="btn-primary" disabled={saving}>
                {saving ? 'Saving...' : isNewProfile ? 'Create profile' : 'Save changes'}
              </button>
            </form>

            {!isNewProfile && (
              <section className="profile-section">
                <h2>Skills</h2>
                {profileSkills.length === 0 ? (
                  <EmptyState title="No skills yet" message="Add skills to stand out to work givers." />
                ) : (
                  <div className="skill-list">
                    {profileSkills.map((skill) => (
                      <div key={skill.id} className="skill-chip">
                        <span>{skill.name}</span>
                        <button type="button" onClick={() => handleRemoveSkill(skill.id)}>
                          Remove
                        </button>
                      </div>
                    ))}
                  </div>
                )}

                {availableToAdd.length > 0 && (
                  <div className="skill-add-row">
                    <select
                      value={selectedSkillId}
                      onChange={(e) => setSelectedSkillId(e.target.value)}
                    >
                      <option value="">Select a skill</option>
                      {availableToAdd.map((skill) => (
                        <option key={skill.id} value={skill.id}>
                          {skill.name}
                        </option>
                      ))}
                    </select>
                    <button type="button" className="btn-secondary" onClick={handleAddSkill}>
                      Add skill
                    </button>
                  </div>
                )}
              </section>
            )}
          </>
        )}
      </main>
    </div>
  );
}
