import { useParams } from 'react-router-dom';
import WorkerJobDetailPage from './WorkerJobDetailPage';

export default function WorkerJobDetailRoute() {
  const { id } = useParams();
  return <WorkerJobDetailPage jobId={id} />;
}
