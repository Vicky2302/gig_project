export default function JobForm({ form, onChange, onSubmit, submitting, submitLabel }) {
  return (
    <form className="profile-form" onSubmit={onSubmit}>
      <label>
        Job title
        <input name="title" value={form.title} onChange={onChange} required maxLength={200} />
      </label>

      <label>
        Category
        <input name="category" value={form.category} onChange={onChange} required maxLength={100} />
      </label>

      <label>
        Location
        <input name="location" value={form.location} onChange={onChange} required maxLength={200} />
      </label>

      <div className="form-row">
        <label>
          Budget (₹)
          <input
            type="number"
            name="budget"
            min="1"
            step="0.01"
            value={form.budget}
            onChange={onChange}
            required
          />
        </label>

        <label>
          Duration (hours)
          <input
            type="number"
            name="durationHours"
            min="1"
            value={form.durationHours}
            onChange={onChange}
            required
          />
        </label>
      </div>

      <label>
        Description
        <textarea
          name="description"
          rows={5}
          value={form.description}
          onChange={onChange}
          required
          maxLength={5000}
        />
      </label>

      <button type="submit" className="btn-primary" disabled={submitting}>
        {submitting ? 'Saving...' : submitLabel}
      </button>
    </form>
  );
}
