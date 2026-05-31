import { useAuth } from './state/AuthContext.jsx';
import AuthPage from './pages/AuthPage.jsx';
import Dashboard from './pages/Dashboard.jsx';

export default function App() {
  const { user, bootstrapping } = useAuth();
  if (bootstrapping) return <div className="center-screen">Loading FindMy...</div>;
  return user ? <Dashboard /> : <AuthPage />;
}
