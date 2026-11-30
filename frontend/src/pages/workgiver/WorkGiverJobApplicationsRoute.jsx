import { useParams } from 'react-router-dom';
import WorkGiverJobApplicationsPage from './WorkGiverJobApplicationsPage';

export default function WorkGiverJobApplicationsRoute() {
  const { id } = useParams();
  return <WorkGiverJobApplicationsPage jobId={id} />;
}
