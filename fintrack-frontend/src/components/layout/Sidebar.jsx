import { Link, useLocation } from 'react-router-dom';
import { useState } from 'react';
import {
  Home,
  CreditCard,
  Briefcase,
  Wallet,
  FileText,
  Settings,
  BarChart3,
  Folder,
  User,
  ChevronLeft,
  ChevronRight,
} from 'lucide-react';
import './Sidebar.css';

const NAV_GROUPS = [
  {
    label: 'Main',
    items: [
      { path: '/dashboard', label: 'Dashboard', icon: Home },
      { path: '/transactions', label: 'Transactions', icon: CreditCard },
      { path: '/categories', label: 'Categories', icon: Briefcase },
      { path: '/budgets', label: 'Budgets', icon: Wallet },
      { path: '/recurring-payments', label: 'Recurring Payments', icon: FileText },
      { path: '/currency', label: 'Currency', icon: Settings },
    ],
  },
  {
    label: 'Reports & Files',
    items: [
      { path: '/reports', label: 'Reports', icon: BarChart3 },
      { path: '/files', label: 'Files', icon: Folder },
    ],
  },
  {
    label: 'Profile',
    items: [{ path: '/profile', label: 'Profile', icon: User }],
  },
];

export function Sidebar({ collapsed: collapsedProp }) {
  const [collapsed, setCollapsed] = useState(collapsedProp ?? false);
  const location = useLocation();

  const isActive = (path) => location.pathname === path;

  const handleToggle = () => setCollapsed((prev) => !prev);

  return (
    <aside className={`sidebar ${collapsed ? 'sidebar--collapsed' : ''}`}>
      <div className="sidebar__header">
        {!collapsed && (
          <div className="sidebar__brand">
            
          </div>
        )}
        <button
          className="sidebar__toggle"
          onClick={handleToggle}
          aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
          title={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
        >
          {collapsed ? <ChevronLeft className="toggle-icon" /> : <ChevronRight className="toggle-icon" />}
        </button>
      </div>

      <nav className="sidebar__nav" aria-label="Main navigation">
        {NAV_GROUPS.map((group, groupIndex) => (
          <section key={group.label} className="nav-group">
            {!collapsed && (
              <h3 className="nav-group__label">{group.label}</h3>
            )}
            <ul className="nav-group__list">
              {group.items.map((item) => {
                const active = isActive(item.path);
                return (
                  <li key={item.path} className="nav-group__list-item">
                    <Link
                      to={item.path}
                      className={`nav-item ${active ? 'nav-item--active' : ''}`}
                      onClick={() => setCollapsed(false)}
                      title={collapsed ? item.label : undefined}
                    >
                      <item.icon className={`nav-icon ${active ? 'nav-icon--active' : ''}`} />
                      {!collapsed && <span className="nav-text">{item.label}</span>}
                    </Link>
                  </li>
                );
              })}
            </ul>
            {!collapsed &&
              groupIndex < NAV_GROUPS.length - 1 && (
                <hr className="nav-group__divider" />
              )}
          </section>
        ))}
      </nav>
    </aside>
  );
}
