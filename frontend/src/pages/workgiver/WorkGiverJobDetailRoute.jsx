import { useParams } from 'react-router-dom';
import WorkGiverJobDetailPage from './WorkGiverJobDetailPage';

export default function WorkGiverJobDetailRoute() {
  const { id } = useParams();
  return <WorkGiverJobDetailPage jobId={id} />;
}
