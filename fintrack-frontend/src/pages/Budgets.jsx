import { useState, useEffect, useCallback, useMemo } from 'react';
import { budgetApi } from '../api/budgetApi';
import { categoryApi } from '../api/categoryApi';
import api from '../api/axiosInstance';
import { useToast } from '../hooks/useToast.jsx';
import {
  Plus,
  Edit2,
  Trash2,
  ShieldAlert,
  CreditCard,
  PieChart,
  ArrowRight,
  Activity,
  Sparkles,
} from 'lucide-react';

import './Budgets.css';

const TYPE_COLORS = {
  INCOME: { bg: 'var(--color-primary-soft)', text: 'var(--color-primary)', border: 'rgba(22, 163, 106, 0.2)' },
  EXPENSE: { bg: 'var(--color-danger-soft)', text: 'var(--color-expense)', border: 'rgba(224, 82, 82, 0.2)' },
};

const STATUS_CONFIG = {
  ON_TRACK: { label: 'On Track', class: 'status-on-track', fill: 'progress-on-track', color: 'var(--color-primary)' },
  APPROACHING: { label: 'Approaching', class: 'status-approaching', fill: 'progress-approaching', color: 'var(--color-warning)' },
  WARNING: { label: 'Warning', class: 'status-warning', fill: 'progress-warning', color: 'var(--color-warning)' },
  EXCEEDED: { label: 'Exceeded', class: 'status-exceeded', fill: 'progress-exceeded', color: 'var(--color-expense)' },
};

export default function Budgets() {
  const { addToast } = useToast();
  const [budgets, setBudgets] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingBudget, setEditingBudget] = useState(null);
  const [deleteConfirm, setDeleteConfirm] = useState(null);

  const fetchBudgets = useCallback(async () => {
    try {
      setLoading(true);
      const response = await budgetApi.list({ page, pageSize });
      const data = response.data.data;
      setBudgets(data.content);
      setTotalElements(data.totalElements);
      setTotalPages(data.totalPages);
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to load budgets', 'error');
    } finally {
      setLoading(false);
    }
  }, [page, pageSize, addToast]);

  useEffect(() => {
    fetchBudgets();
  }, [fetchBudgets]);

  const fetchCategories = async () => {
    try {
      const [userRes, systemRes] = await Promise.all([
        categoryApi.list({ page: 0, size: 100 }),
        api.get('/api/categories/system/all'),
      ]);
      const userCats = userRes.data?.data?.content || [];
      const systemCats = systemRes.data?.data || [];
      setCategories([...userCats, ...systemCats]);
    } catch (err) {
      console.error('Failed to load categories', err);
    }
  };

  useEffect(() => {
    fetchCategories();
  }, []);

  const handleCreate = async (formData) => {
    try {
      await budgetApi.create(formData);
      setIsModalOpen(false);
      setEditingBudget(null);
      fetchBudgets();
      addToast('Budget created', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to create budget', 'error');
    }
  };

  const handleUpdate = async (id, formData) => {
    try {
      await budgetApi.update(id, formData);
      setIsModalOpen(false);
      setEditingBudget(null);
      fetchBudgets();
      addToast('Budget updated', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to update budget', 'error');
    }
  };

  const handleDelete = async (id) => {
    try {
      await budgetApi.delete(id);
      setDeleteConfirm(null);
      fetchBudgets();
      addToast('Budget deleted', 'success');
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to delete budget', 'error');
    }
  };

  const openCreateModal = () => {
    setEditingBudget(null);
    setIsModalOpen(true);
  };

  const openEditModal = (budget) => {
    setEditingBudget(budget);
    setIsModalOpen(true);
  };

  const confirmDelete = (id) => {
    setDeleteConfirm(id);
  };

  const cancelDelete = () => {
    setDeleteConfirm(null);
  };

  const formatCurrency = (amount) => {
    if (!amount) return '₹0.00';
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(amount);
  };

  const formatPeriod = (period) => {
    if (!period) return '-';
    const d = new Date(period);
    return d.toLocaleDateString(undefined, { year: 'numeric', month: 'short' });
  };

  const getStatusConfig = (utilization) => {
    if (utilization >= 100) return STATUS_CONFIG.EXCEEDED;
    if (utilization >= 90) return STATUS_CONFIG.WARNING;
    if (utilization >= 80) return STATUS_CONFIG.APPROACHING;
    return STATUS_CONFIG.ON_TRACK;
  };

  const categoryName = (categoryId) => {
    if (!categoryId) return 'Overall Budget';
    return categories.find((c) => c.id === categoryId)?.name || categoryId;
  };

  const stats = useMemo(() => {
    const totalBudget = budgets.reduce((sum, b) => sum + (b.amount || 0), 0);
    const totalSpent = budgets.reduce((sum, b) => sum + (b.spentAmount || 0), 0);
    const totalRemaining = budgets.reduce((sum, b) => sum + (b.remainingAmount || 0), 0);
    const avgUtilization = budgets.length > 0
      ? Math.round(budgets.reduce((sum, b) => sum + (b.utilizationPercentage || 0), 0) / budgets.length)
      : 0;
    return { totalBudget, totalSpent, totalRemaining, avgUtilization };
  }, [budgets]);

  const renderForm = (budget) => {
    const isEdit = !!budget;
    return (
      <div className="modal-overlay">
        <div className="modal modal--form">
          <div className="modal-header">
            <h3 className="modal-title">{isEdit ? 'Edit Budget' : 'Add Budget'}</h3>
            <button
              type="button"
              onClick={() => { setIsModalOpen(false); setEditingBudget(null); }}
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
                amount: parseFloat(formData.get('amount')),
                categoryId: formData.get('categoryId') || null,
                period: formData.get('period')
                  ? String(formData.get('period')) + '-01'
                  : null,
              };
              if (isEdit) {
                handleUpdate(budget.id, data);
              } else {
                handleCreate(data);
              }
            }}
            className="modal-body"
          >
            <div className="form-grid">
              <div className="form-group">
                <label className="field-label">Amount</label>
                <input
                  name="amount"
                  type="number"
                  step="0.01"
                  min="0"
                  defaultValue={budget?.amount || ''}
                  required
                  className="form-input"
                  placeholder="₹0.00"
                />
              </div>
              <div className="form-group">
                <label className="field-label">Category</label>
                <select
                  name="categoryId"
                  defaultValue={budget?.categoryId || ''}
                  className="form-input"
                >
                  <option value="">Select category</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="field-label">Period</label>
                <input name="period" type="month" defaultValue={budget?.period || ''} className="form-input" />
              </div>
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn--primary">
                {isEdit ? 'Update Budget' : 'Create Budget'}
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
            <h1 className="page-title">Budgets</h1>
          </div>
        </div>
        <div className="empty-state">
          <Activity size={32} strokeWidth={2} />
          <h3 className="empty-state-title">Loading budgets…</h3>
        </div>
      </div>
    );
  }

  return (
      <div className="page">
        <div className="page-header">
          <div className="page-header-content">
            <h1 className="page-title">Budgets</h1>
          </div>
          <div className="page-header-actions">
            <button onClick={openCreateModal} className="btn btn--primary btn--lg">
              <Plus size={18} strokeWidth={2} /> Add Budget
            </button>
          </div>
        </div>
        <p className="page-subtitle">Track your spending against monthly limits</p>

        {error && <div className="error-banner">{error}</div>}

        <div className="stats-row">
          <div className="stat-card stat-card--budget">
            <div className="stat-label">Total Budget</div>
            <div className="stat-value">{formatCurrency(stats.totalBudget)}</div>
            <div className="stat-trend"><Activity size={12} strokeWidth={2} /> total limit</div>
          </div>
          <div className="stat-card stat-card--spent">
            <div className="stat-label">Total Spent</div>
            <div className="stat-value">{formatCurrency(stats.totalSpent)}</div>
            <div className="stat-trend" style={{ color: 'var(--color-expense)' }}>
              <PieChart size={12} strokeWidth={2} /> utilized
            </div>
          </div>
          <div className="stat-card stat-card--remaining">
            <div className="stat-label">Remaining</div>
            <div className="stat-value">{formatCurrency(stats.totalRemaining)}</div>
            <div className="stat-trend" style={{ color: 'var(--color-primary)' }}>
              <ArrowRight size={12} strokeWidth={2} /> across all
            </div>
          </div>
          <div className="stat-card stat-card--utilization">
            <div className="stat-label">Avg. Utilization</div>
            <div className="stat-value">{stats.avgUtilization}%</div>
            <div className="stat-trend"><ShieldAlert size={12} strokeWidth={2} /> average</div>
          </div>
        </div>

        <h2 className="section-title">Your Budgets</h2>
        <div className="budget-cards">
          {budgets.map((budget) => {
            const status = getStatusConfig(budget.utilizationPercentage || 0);
            const name = categoryName(budget.categoryId);
            return (
              <div key={budget.id} className="budget-card">
                <div className="budget-header">
                  <div className="budget-category">
                  <span className="budget-category-name">{name.charAt(0).toUpperCase() + name.slice(1)}</span>
                </div>
                  <span className={`badge ${status.class}`}>{status.label}</span>
                </div>
                <div className="budget-body">
                  <div className="budget-amount">
                    <span className="budget-label">Remaining</span>
                    <span className="budget-value">{formatCurrency(budget.remainingAmount || 0)}</span>
                  </div>
                  <div className="budget-divider" />
                  <div className="budget-meta-row">
                    <div className="budget-meta-item">
                      <span className="budget-meta-label">Spent</span>
                      <span className="budget-meta-value">{formatCurrency(budget.spentAmount || 0)}</span>
                    </div>
                    <div className="budget-meta-item">
                      <span className="budget-meta-label">Period</span>
                      <span className="budget-meta-value">{formatPeriod(budget.period)}</span>
                    </div>
                    <div className="budget-meta-item">
                      <span className="budget-meta-label">Utilization</span>
                      <span className="budget-meta-value">{budget.utilizationPercentage || 0}%</span>
                    </div>
                  </div>
                  <div className="budget-divider" />
                  <div className="budget-progress">
                    <div className="progress-bar">
                      <div
                        className={`progress-fill ${status.fill}`}
                        style={{ width: `${Math.min(budget.utilizationPercentage || 0, 100)}%` }}
                      ></div>
                    </div>
                    <div className="progress-text">
                      <span>{budget.utilizationPercentage || 0}% utilized</span>
                    </div>
                  </div>
                  <div className="budget-divider" />
                  <div className="budget-actions">
                    <button
                      onClick={() => openEditModal(budget)}
                      className="action-btn action-btn--edit"
                      title="Edit"
                      aria-label="Edit budget"
                    >
                      <Edit2 size={16} strokeWidth={2} />
                    </button>
                    <button
                      onClick={() => confirmDelete(budget.id)}
                      className="action-btn action-btn--delete"
                      title="Delete"
                      aria-label="Delete budget"
                    >
                      <Trash2 size={16} strokeWidth={2} />
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
          {budgets.length === 0 && (
            <div className="empty-state">
              <div className="empty-state-icon">
                <ShieldAlert size={48} strokeWidth={2} />
              </div>
              <h3 className="empty-state-title">No budgets yet</h3>
              <p className="empty-state-desc">Start by setting your first monthly budget limit.</p>
              <button onClick={openCreateModal} className="btn btn--primary">
                <Plus size={16} strokeWidth={2} /> Add Budget
              </button>
            </div>
          )}
        </div>

      {deleteConfirm !== null && (
        <div className="modal-overlay">
          <div className="modal modal--confirm">
            <div className="modal-header modal-header--danger">
              <h3 className="modal-title">Delete Budget</h3>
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
              <p className="modal-text">Are you sure you want to delete this budget? This action cannot be undone.</p>
            </div>
            <div className="modal-actions modal-actions--confirm">
              <button onClick={() => handleDelete(deleteConfirm)} className="btn btn--danger">
                Delete Budget
              </button>
            </div>
          </div>
        </div>
      )}

      {isModalOpen && (
        <div className="modal-overlay">
          {renderForm(editingBudget)}
        </div>
      )}
    </div>
  );
}
