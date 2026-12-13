import './Register.css';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useToast } from '../hooks/useToast.jsx';

export default function Register() {
  const { register, isLoading, error } = useAuth();
  const { addToast } = useToast();
  const navigate = useNavigate();

  const handleSubmit = (e) => {
    e.preventDefault();
    const formData = new FormData(e.target);
    const data = {
      name: formData.get('name'),
      email: formData.get('email'),
      password: formData.get('password'),
    };
    register(data).then((result) => {
      if (result.success) {
        addToast('Account created! Please sign in.', 'success');
        navigate('/login');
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
          <p className="page-subtitle">Create your account</p>
        </div>

        <form onSubmit={handleSubmit} className="login-form">
          <div className="form-group">
            <label htmlFor="name" className="field-label">Full name</label>
            <div className="field-wrapper">
              <input
                id="name"
                name="name"
                type="text"
                required
                className="form-input"
              />
            </div>
          </div>
          <div className="form-group">
            <label htmlFor="email" className="field-label">Email address</label>
            <div className="field-wrapper">
              <input
                id="email"
                name="email"
                type="email"
                required
                className="form-input"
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
              />
            </div>
          </div>
          <button
            type="submit"
            disabled={isLoading}
            className="btn btn--primary btn--full"
          >
            {isLoading ? 'Creating account...' : 'Create account'}
          </button>
        </form>

        <p className="divider-text">
          Already have an account?{' '}
          <Link to="/login" className="link-primary">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}