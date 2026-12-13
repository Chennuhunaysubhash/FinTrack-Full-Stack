import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import {
  Menu,
  X,
  LogOut,
  Home,
  CreditCard,
  Briefcase,
  Wallet,
  BarChart3,
  FileText,
  Folder,
  Settings,
  User,
} from 'lucide-react';
import './Navbar.css';

const MOBILE_MENU_ITEMS = [
  { path: '/dashboard', label: 'Dashboard', icon: Home },
  { path: '/transactions', label: 'Transactions', icon: CreditCard },
  { path: '/categories', label: 'Categories', icon: Briefcase },
  { path: '/budgets', label: 'Budgets', icon: Wallet },
  { path: '/recurring-payments', label: 'Recurring Payments', icon: FileText },
  { path: '/currency', label: 'Currency', icon: Settings },
  { path: '/reports', label: 'Reports', icon: BarChart3 },
  { path: '/files', label: 'Files', icon: Folder },
  { path: '/profile', label: 'Profile', icon: User },
];

export function Navbar() {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar__container">
        <div className="navbar__brand">
          <Link to="/dashboard" className="navbar__logo-link">
            <div className="navbar__logo-mark">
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
            <span className="navbar__brand-name">FinTrack</span>
          </Link>
        </div>

        <div className="navbar__desktop">
          <button
            onClick={handleLogout}
            className="btn btn--secondary btn--logout"
          >
            <LogOut className="btn-icon" />
            <span className="btn-text">Logout</span>
          </button>
        </div>

        <div className="navbar__mobile">
          <button
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            className="btn btn--icon btn--menu-toggle"
            aria-label={mobileMenuOpen ? 'Close menu' : 'Open menu'}
            aria-expanded={mobileMenuOpen}
          >
            <Menu className="nav-icon" />
          </button>
        </div>
      </div>

      {mobileMenuOpen && (
        <div className="navbar__mobile-menu">
          <div className="navbar__mobile-header">
            <span className="navbar__mobile-title">Menu</span>
            <button
              onClick={() => setMobileMenuOpen(false)}
              className="btn btn--icon btn--menu-close"
              aria-label="Close menu"
            >
              <X className="nav-icon" />
            </button>
          </div>
          <nav className="navbar__mobile-nav" aria-label="Mobile navigation">
            {MOBILE_MENU_ITEMS.map((item) => (
              <Link
                key={item.path}
                to={item.path}
                className="menu-item"
                onClick={() => setMobileMenuOpen(false)}
              >
                <item.icon className="nav-icon" />
                <span className="menu-item-label">{item.label}</span>
              </Link>
            ))}
          </nav>
          <div className="navbar__mobile-divider" />
          <button
            onClick={handleLogout}
            className="menu-item menu-item--logout"
          >
            <LogOut className="nav-icon" />
            <span className="menu-item-label">Logout</span>
          </button>
        </div>
      )}
    </nav>
  );
}
