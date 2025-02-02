import { useUser } from '@/lib/userContext';
import { ReactNode } from 'react';
import { Navigate } from 'react-router-dom';

function ProtectedRoute(props: { children: ReactNode }) {
  const [user, _setUser] = useUser();
  return user ? props.children : <Navigate to="/" />;
}

export default ProtectedRoute;
