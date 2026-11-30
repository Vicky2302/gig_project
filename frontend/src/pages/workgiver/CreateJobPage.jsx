import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Navbar from '../../components/Navbar';
import JobForm from '../../components/JobForm';
import ErrorMessage from '../../components/ErrorMessage';
import { createJob } from '../../api/jobs';

const initialForm = {
  title: '',
  description: '',
  category: '',
  location: '',
  budget: '',
  durationHours: '',
};

export default function CreateJobPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState(initialForm);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');

    try {
      const payload = {
        ...form,
        budget: Number(form.budget),
        durationHours: Number(form.durationHours),
      };
      const { data } = await createJob(payload);
      navigate(`/workgiver/jobs/${data.id}`);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create job');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="app-shell">
      <Navbar />
      <main className="page-content">
        <div className="page-header">
          <h1>Post a Job</h1>
          <p>Describe the gig you need help with</p>
        </div>

        {error && <ErrorMessage message={error} />}

        <JobForm
          form={form}
          onChange={handleChange}
          onSubmit={handleSubmit}
          submitting={submitting}
          submitLabel="Post job"
        />
      </main>
    </div>
  );
}
