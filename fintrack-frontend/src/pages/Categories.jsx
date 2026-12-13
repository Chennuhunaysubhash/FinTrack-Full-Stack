import { useState, useEffect, useCallback, useMemo } from 'react';
import api from '../api/axiosInstance';
import { categoryApi } from '../api/categoryApi';
import { useToast } from '../hooks/useToast.jsx';
import {
  Plus,
  Edit2,
  Trash2,
  ShieldAlert,
  PieChart,
  CreditCard,
  ArrowRight,
} from 'lucide-react';

import './Categories.css';

const TYPE_COLORS = {
  INCOME: { bg: 'var(--color-primary-soft)', text: 'var(--color-primary)', border: 'rgba(22, 163, 106, 0.2)' },
  EXPENSE: { bg: 'var(--color-danger-soft)', text: 'var(--color-expense)', border: 'rgba(224, 82, 82, 0.2)' },
};

const TYPE_ICONS = {
  INCOME: CreditCard,
  EXPENSE: PieChart,
};

export default function Categories() {
  const { addToast } = useToast();
  const [categories, setCategories] = useState([]);
  const [systemCategories, setSystemCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filterType, setFilterType] = useState('');
  const [searchKeyword, setSearchKeyword] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCategory, setEditingCategory] = useState(null);
  const [deleteConfirm, setDeleteConfirm] = useState(null);
  const [showSeedDialog, setShowSeedDialog] = useState(false);

  const fetchCategories = useCallback(async () => {
    try {
      setLoading(true);
      const response = await categoryApi.list({ page: 0, size: 100 });
      const data = response.data.data;
      setCategories(data.content || data);
      addToast('Categories loaded', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to load categories', 'error');
    } finally {
      setLoading(false);
    }
  }, [addToast]);

  const fetchSystemCategories = useCallback(async () => {
    try {
      const response = await api.get('/api/categories/system/all');
      setSystemCategories(response.data.data || []);
    } catch (err) {
      console.error('Failed to load system categories', err);
    }
  }, []);

  useEffect(() => {
    fetchCategories();
    fetchSystemCategories();
  }, [fetchCategories, fetchSystemCategories]);

  const allCategories = useMemo(() => {
    const systemWithFlag = systemCategories.map((c) => ({ ...c, isSystem: true }));
    const userWithFlag = categories.map((c) => ({ ...c, isSystem: c.isSystem === true }));
    return [...systemWithFlag, ...userWithFlag];
  }, [systemCategories, categories]);

  const filteredSystemCategories = useMemo(() => {
    return allCategories.filter((cat) => {
      if (!cat.isSystem) return false;
      if (filterType && cat.type !== filterType) return false;
      if (searchKeyword && !cat.name.toLowerCase().includes(searchKeyword.toLowerCase())) return false;
      return true;
    });
  }, [allCategories, filterType, searchKeyword]);

  const filteredUserCategories = useMemo(() => {
    return allCategories.filter((cat) => {
      if (cat.isSystem) return false;
      if (filterType && cat.type !== filterType) return false;
      if (searchKeyword && !cat.name.toLowerCase().includes(searchKeyword.toLowerCase())) return false;
      return true;
    });
  }, [allCategories, filterType, searchKeyword]);

  const incomeCount = useMemo(() => filteredUserCategories.filter((c) => c.type === 'INCOME').length, [filteredUserCategories]);
  const expenseCount = useMemo(() => filteredUserCategories.filter((c) => c.type === 'EXPENSE').length, [filteredUserCategories]);

  const handleCreate = async (formData) => {
    try {
      await categoryApi.create(formData);
      setIsModalOpen(false);
      setEditingCategory(null);
      fetchCategories();
      addToast('Category created', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to create category', 'error');
    }
  };

  const handleUpdate = async (id, formData) => {
    try {
      await categoryApi.update(id, formData);
      setIsModalOpen(false);
      setEditingCategory(null);
      fetchCategories();
      addToast('Category updated', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to update category', 'error');
    }
  };

  const handleDelete = async (id) => {
    try {
      await categoryApi.delete(id);
      setDeleteConfirm(null);
      fetchCategories();
      addToast('Category deleted', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to delete category', 'error');
    }
  };

  const openCreateModal = () => {
    setEditingCategory(null);
    setIsModalOpen(true);
  };

  const openEditModal = (category) => {
    if (category.isSystem) {
      addToast('System categories cannot be modified', 'error');
      return;
    }
    setEditingCategory(category);
    setIsModalOpen(true);
  };

  const confirmDelete = (id) => {
    setDeleteConfirm(id);
  };

  const cancelDelete = () => {
    setDeleteConfirm(null);
  };

  const handleSeed = async () => {
    try {
      await api.post('/api/categories/seed');
      setShowSeedDialog(false);
      fetchCategories();
      fetchSystemCategories();
      addToast('Default categories seeded', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to seed categories', 'error');
    }
  };

  const TypeBadge = ({ type }) => {
    const style = TYPE_COLORS[type] || TYPE_COLORS.EXPENSE;
    return (
      <span
        className="type-badge"
        style={{
          backgroundColor: style.bg,
          color: style.text,
          border: `1px solid ${style.border}`,
        }}
      >
        {type}
      </span>
    );
  };

  const CategoryAvatar = ({ name, type }) => {
    const Icon = TYPE_ICONS[type] || CreditCard;
    const style = TYPE_COLORS[type] || TYPE_COLORS.EXPENSE;
    const initial = (name || 'C')[0].toUpperCase();
    return (
      <div className="category-avatar" style={{ backgroundColor: style.bg, color: style.text }}>
        <Icon size={16} strokeWidth={2} />
        <span className="category-initial">{initial}</span>
      </div>
    );
  };

  const renderForm = (category) => {
    const isEdit = !!category;
    return (
      <div className="modal-overlay">
        <div className="modal modal--form">
          <div className="modal-header">
            <h3 className="modal-title">{isEdit ? 'Edit Category' : 'Add Category'}</h3>
            <button
              type="button"
              onClick={() => {
                setIsModalOpen(false);
                setEditingCategory(null);
              }}
              className="btn btn--icon"
              aria-label="Close"
            >
              <span className="close-icon">×</span>
            </button>
          </div>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              const formData = new FormData(e.target);
              const data = {
                name: formData.get('name'),
                type: formData.get('type'),
                description: formData.get('description') || '',
              };
              if (isEdit) {
                handleUpdate(category.id, data);
              } else {
                handleCreate(data);
              }
            }}
            className="modal-body"
          >
            <div className="form-group">
              <label className="field-label">Category Name</label>
              <input
                name="name"
                type="text"
                defaultValue={category?.name || ''}
                required
                className="form-input"
                placeholder="e.g. Groceries"
              />
            </div>
            <div className="form-group">
              <label className="field-label">Type</label>
              <select name="type" className="form-input">
                <option value="INCOME">Income</option>
                <option value="EXPENSE">Expense</option>
              </select>
            </div>
            <div className="form-group">
              <label className="field-label">Description</label>
              <input
                name="description"
                type="text"
                defaultValue={category?.description || ''}
                className="form-input"
                placeholder="Optional description"
              />
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn--primary">
                {isEdit ? 'Update Category' : 'Create Category'}
              </button>
            </div>
          </form>
        </div>
      </div>
    );
  };

  if (loading) {
    return (
      <div className="page page--loading">
        <div className="page-header">
          <div className="page-header-content">
            <h1 className="page-title">Categories</h1>
            <p className="page-subtitle">Organize your income and expenses</p>
          </div>
        </div>
        <div className="empty-state">
          <div className="empty-state-icon">⏳</div>
          <p className="empty-state-title">Loading categories…</p>
        </div>
      </div>
    );
  }

  return (
    <div className="page">
      <div className="page-header">
        <div className="page-header-content">
          <div>
            <h1 className="page-title">Categories</h1>
            <p className="page-subtitle">Organize your income and expenses</p>
          </div>
        </div>
        <div className="page-header-actions">
          <button onClick={() => setShowSeedDialog(true)} className="btn btn--outline btn--sm">
            🌱 Seed Defaults
          </button>
          <button onClick={openCreateModal} className="btn btn--primary">
            <Plus size={16} strokeWidth={2} /> Add Category
          </button>
        </div>
      </div>

      <div className="stats-row">
        <div className="stat-card">
          <div className="stat-label">Total Categories</div>
          <div className="stat-value">{filteredSystemCategories.length + filteredUserCategories.length}</div>
          <div className="stat-trend"><ArrowRight size={12} strokeWidth={2} /> all types</div>
        </div>
        <div className="stat-card stat-card--income">
          <div className="stat-label">Income Categories</div>
          <div className="stat-value">{incomeCount}</div>
          <div className="stat-trend" style={{ color: 'var(--color-primary)' }}><Plus size={12} strokeWidth={2} /> income</div>
        </div>
        <div className="stat-card stat-card--expense">
          <div className="stat-label">Expense Categories</div>
          <div className="stat-value">{expenseCount}</div>
          <div className="stat-trend" style={{ color: 'var(--color-expense)' }}><Trash2 size={12} strokeWidth={2} /> expense</div>
        </div>
        <div className="stat-card stat-card--system">
          <div className="stat-label">System (Read-only)</div>
          <div className="stat-value">{filteredSystemCategories.length}</div>
          <div className="stat-trend"><ShieldAlert size={12} strokeWidth={2} /> default</div>
        </div>
      </div>

      <div className="filter-card">
        <div className="filter-group">
          <label className="field-label">Search</label>
          <input
            type="text"
            placeholder="Search by name…"
            value={searchKeyword}
            onChange={(e) => setSearchKeyword(e.target.value)}
            className="form-input"
          />
        </div>
        <div className="filter-group">
          <label className="field-label">Type</label>
          <select
            value={filterType}
            onChange={(e) => setFilterType(e.target.value)}
            className="form-input"
          >
            <option value="">All Types</option>
            <option value="INCOME">Income</option>
            <option value="EXPENSE">Expense</option>
          </select>
        </div>
      </div>

      {filteredSystemCategories.length > 0 && (
        <section className="category-section">
          <div className="section-header">
            <div className="section-badge">System</div>
            <h3 className="section-title">System Categories</h3>
            <span className="section-subtitle">Default categories — read-only</span>
          </div>
          <div className="category-list">
            {filteredSystemCategories.map((cat) => (
              <div key={cat.id} className="category-row category-row--system">
                <div className="category-avatar">
                  <CategoryAvatar name={cat.name} type={cat.type} />
                </div>
                <div className="category-main">
                  <div className="category-header-row">
                    <div className="category-name">{cat.name}</div>
                    <TypeBadge type={cat.type} />
                  </div>
                  <div className="category-description">{cat.description || '—'}</div>
                </div>
                <div className="category-status">
                  <span className="badge badge--system">Read-only</span>
                </div>
              </div>
            ))}
          </div>
        </section>
      )}

      {filteredUserCategories.length > 0 && (
        <section className="category-section">
          <div className="section-header">
            <div className="section-badge">Yours</div>
            <h3 className="section-title">Your Categories</h3>
            <span className="section-subtitle">Your custom categories — edit or delete anytime</span>
          </div>
          <div className="category-list">
            {filteredUserCategories.map((cat) => (
              <div key={cat.id} className="category-row">
                <div className="category-avatar">
                  <CategoryAvatar name={cat.name} type={cat.type} />
                </div>
                <div className="category-main">
                  <div className="category-header-row">
                    <div className="category-name">{cat.name}</div>
                    <TypeBadge type={cat.type} />
                  </div>
                  <div className="category-description">{cat.description || '—'}</div>
                </div>
                <div className="category-status">
                  <span className="badge badge--custom">Custom</span>
                </div>
                <div className="category-actions">
                  <button
                    onClick={() => openEditModal(cat)}
                    className="action-btn action-btn--edit"
                    title="Edit"
                    aria-label="Edit category"
                  >
                    <Edit2 size={16} strokeWidth={2} />
                  </button>
                  <button
                    onClick={() => confirmDelete(cat.id)}
                    className="action-btn action-btn--delete"
                    title="Delete"
                    aria-label="Delete category"
                  >
                    <Trash2 size={16} strokeWidth={2} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>
      )}

      {filteredSystemCategories.length === 0 && filteredUserCategories.length === 0 && (
        <div className="empty-state">
          <div className="empty-state-icon">
            <ShieldAlert size={48} strokeWidth={2} />
          </div>
          <h3 className="empty-state-title">No categories found</h3>
          <p className="empty-state-desc">
            Start by adding your first category or seed the default set.
          </p>
          <div className="empty-state-actions">
            <button onClick={openCreateModal} className="btn btn--primary">
              <Plus size={16} strokeWidth={2} /> Add Category
            </button>
            <button onClick={() => setShowSeedDialog(true)} className="btn btn--outline btn--sm">
              🌱 Seed Defaults
            </button>
          </div>
        </div>
      )}

      {deleteConfirm !== null && (
        <div className="modal-overlay">
          <div className="modal modal--confirm">
            <div className="modal-header modal-header--danger">
              <h3 className="modal-title">Delete Category</h3>
              <button
                type="button"
                onClick={cancelDelete}
                className="btn btn--icon"
                aria-label="Close"
              >
                <span className="close-icon">×</span>
              </button>
            </div>
            <div className="modal-body">
              <div className="confirm-icon">🗑️</div>
              <p className="modal-text">Are you sure you want to delete this category? This action cannot be undone.</p>
            </div>
            <div className="modal-actions modal-actions--confirm">
              <button onClick={() => handleDelete(deleteConfirm)} className="btn btn--danger">
                Delete Category
              </button>
            </div>
          </div>
        </div>
      )}

      {showSeedDialog && (
        <div className="modal-overlay">
          <div className="modal modal--confirm">
            <div className="modal-header">
              <h3 className="modal-title">Seed Default Categories</h3>
              <button
                type="button"
                onClick={() => setShowSeedDialog(false)}
                className="btn btn--icon"
                aria-label="Close"
              >
                <span className="close-icon">×</span>
              </button>
            </div>
            <div className="modal-body">
              <div className="confirm-icon">🌱</div>
              <p className="modal-text">
                This will add default income and expense categories. This action cannot be undone.
              </p>
            </div>
            <div className="modal-actions modal-actions--confirm">
              <button onClick={handleSeed} className="btn btn--primary">Seed Categories</button>
            </div>
          </div>
        </div>
      )}

      {isModalOpen && (
        <div className="modal-overlay">
          {renderForm(editingCategory)}
        </div>
      )}
    </div>
  );
}
