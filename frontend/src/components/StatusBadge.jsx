export default function StatusBadge({ status }) {
  const label = status?.replace(/_/g, ' ') || 'Unknown';
  const className = `status-badge status-${status?.toLowerCase() || 'unknown'}`;

  return <span className={className}>{label}</span>;
}
