import './Login.css';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useToast } from '../hooks/useToast.jsx';

export default function Login() {
  const { login, isLoading, error } = useAuth();
  const { addToast } = useToast();
  const navigate = useNavigate();

  const handleSubmit = (e) => {
    e.preventDefault();
    const formData = new FormData(e.target);
    login(formData.get('email'), formData.get('password')).then((result) => {
      if (result.success) {
        addToast('Welcome back!', 'success');
        navigate('/dashboard');
      } else if (result.error) {
        addToast(result.error, 'error');
      }
    });
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-header">
          <div className="logo-mark" aria-label="FinTrack logo">
            <svg
              width="24"
              height="24"
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <rect width="4" height="8" x="4" y="12" fill="currentColor" rx="1" />
              <rect width="4" height="12" x="10" y="8" fill="currentColor" rx="1" />
              <rect width="4" height="16" x="16" y="4" fill="currentColor" rx="1" />
            </svg>
          </div>
          <h2 className="page-title">FinTrack</h2>
          <p className="page-subtitle">Welcome back</p>
        </div>

        {error && (
          <div className="error-banner" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="login-form">
          <div className="form-group">
            <label htmlFor="email" className="field-label">Email address</label>
            <div className="field-wrapper">
              <input
                id="email"
                name="email"
                type="email"
                required
                className="form-input"
                placeholder="you@email.com"
              />
            </div>
          </div>
          <div className="form-group">
            <label htmlFor="password" className="field-label">Password</label>
            <div className="field-wrapper">
              <input
                id="password"
                name="password"
                type="password"
                required
                minLength={8}
                className="form-input"
                placeholder="••••••••"
              />
            </div>
            <button type="button" className="link-text" onClick={() => navigate('/forgot-password')}>
              Forgot password?
            </button>
          </div>
          <button
            type="submit"
            disabled={isLoading}
            className="btn btn--primary btn--full"
          >
            {isLoading ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <p className="divider-text">
          Don&apos;t have an account?{' '}
          <Link to="/register" className="link-primary">
            Sign up
          </Link>
        </p>
      </div>
    </div>
  );
}
