import { useState, useEffect, useCallback } from 'react';
import { recurringPaymentApi } from '../api/recurringPaymentApi';
import { Edit2, Trash2 } from 'lucide-react';

export default function RecurringPayments() {
  const [recurringPayments, setRecurringPayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingRecurringPayment, setEditingRecurringPayment] = useState(null);
  const [deleteConfirm, setDeleteConfirm] = useState(null);

  const fetchRecurringPayments = useCallback(async () => {
    try {
      setLoading(true);
      const response = await recurringPaymentApi.list({ page, pageSize });
      const data = response.data.data;
      setRecurringPayments(data.content);
      setTotalElements(data.totalElements);
      setTotalPages(data.totalPages);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load recurring payments');
    } finally {
      setLoading(false);
    }
  }, [page, pageSize]);

  useEffect(() => {
    fetchRecurringPayments();
  }, [fetchRecurringPayments]);

  const handleCreate = async (formData) => {
    try {
      await recurringPaymentApi.create(formData);
      setIsModalOpen(false);
      setEditingRecurringPayment(null);
      fetchRecurringPayments();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create recurring payment');
    }
  };

  const handleUpdate = async (id, formData) => {
    try {
      await recurringPaymentApi.update(id, formData);
      setIsModalOpen(false);
      setEditingRecurringPayment(null);
      fetchRecurringPayments();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update recurring payment');
    }
  };

  const handleDelete = async (id) => {
    try {
      await recurringPaymentApi.delete(id);
      setDeleteConfirm(null);
      fetchRecurringPayments();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete recurring payment');
    }
  };

  const openCreateModal = () => {
    setEditingRecurringPayment(null);
    setIsModalOpen(true);
  };

  const openEditModal = (recurringPayment) => {
    setEditingRecurringPayment(recurringPayment);
    setIsModalOpen(true);
  };

  const confirmDelete = (id) => {
    setDeleteConfirm(id);
  };

  const formatCurrency = (amount) => {
    if (!amount) return '₹0.00';
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(amount);
  };

  const renderForm = (recurringPayment) => {
    const isEdit = !!recurringPayment;
    return (
      <div className="modal-overlay">
        <div className="modal">
          <div className="modal-header">
            <h3 className="modal-title">{isEdit ? 'Edit Recurring Payment' : 'Add Recurring Payment'}</h3>
            <button type="button" onClick={() => { setIsModalOpen(false); setEditingRecurringPayment(null); }} className="btn btn--icon">
              <span className="close-icon">×</span>
            </button>
          </div>
          <form onSubmit={(e) => {
            e.preventDefault();
            const formData = new FormData(e.target);
            const data = {
              description: formData.get('description'),
              amount: parseFloat(formData.get('amount')),
              currency: formData.get('currency'),
              frequency: formData.get('frequency'),
              nextPaymentDate: formData.get('nextPaymentDate'),
              status: formData.get('status'),
            };
            if (isEdit) {
              handleUpdate(recurringPayment.id, data);
            } else {
              handleCreate(data);
            }
          }}
          className="modal-body"
          >
            <div className="form-grid">
              <div className="form-group">
                <label className="field-label">Description</label>
                <input name="description" type="text" defaultValue={recurringPayment?.description || ''} required className="form-input" />
              </div>
              <div className="form-group">
                <label className="field-label">Amount</label>
                <input name="amount" type="number" step="0.01" min="0" defaultValue={recurringPayment?.amount || ''} required className="form-input" />
              </div>
              <div className="form-group">
                <label className="field-label">Currency</label>
                <input name="currency" type="text" defaultValue={recurringPayment?.currency || 'INR'} className="form-input" />
              </div>
              <div className="form-group">
                <label className="field-label">Frequency</label>
                <select name="frequency" className="form-input">
                  <option value="DAILY">Daily</option>
                  <option value="WEEKLY">Weekly</option>
                  <option value="MONTHLY">Monthly</option>
                  <option value="QUARTERLY">Quarterly</option>
                  <option value="YEARLY">Yearly</option>
                </select>
              </div>
              <div className="form-group">
                <label className="field-label">Next Payment Date</label>
                <input name="nextPaymentDate" type="date" defaultValue={recurringPayment?.nextPaymentDate || ''} className="form-input" />
              </div>
              <div className="form-group">
                <label className="field-label">Status</label>
                <select name="status" className="form-input">
                  <option value="ACTIVE">Active</option>
                  <option value="PAUSED">Paused</option>
                </select>
              </div>
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn--primary">{isEdit ? 'Update Recurring Payment' : 'Add Recurring Payment'}</button>
            </div>
          </form>
        </div>
      </div>
    );
    };

    return (
      <>
        <div className="page">
        <div className="page-header">
          <div className="page-header-content">
            <h1 className="page-title">Recurring Payments</h1>
          </div>
          <div className="page-header-actions">
            <button onClick={openCreateModal} className="btn btn--primary">
              <svg className="nav-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 4v16m8-8H4" /></svg>
              Add Recurring Payment
            </button>
          </div>
        </div>

        {error && (
          <div className="error-banner">{error}</div>
        )}

        <div className="table-container">
          <table className="data-table">
            <thead>
              <tr>
                <th>Description</th>
                <th>Amount</th>
                <th>Currency</th>
                <th>Frequency</th>
                <th>Next Payment Date</th>
                <th>Status</th>
                <th className="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {recurringPayments.map((rp) => (
                <tr key={rp.id} className="table-row">
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                    {rp.description
                      ? rp.description.charAt(0).toUpperCase() + rp.description.slice(1)
                      : '-'}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{formatCurrency(rp.amount || 0)}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rp.currency || 'INR'}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rp.frequency || '-'}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rp.nextPaymentDate || '-'}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rp.status || 'ACTIVE'}</td>
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                    <div className="flex items-center gap-1">
                      <button
                        onClick={() => openEditModal(rp)}
                        className="btn btn--icon"
                        title="Edit"
                        aria-label="Edit recurring payment"
                      >
                        <Edit2 size={16} strokeWidth={2} />
                      </button>
                      <button
                        onClick={() => confirmDelete(rp.id)}
                        className="btn btn--icon"
                        style={{ color: 'var(--color-expense)', borderColor: 'rgba(224, 82, 82, 0.3)' }}
                        title="Delete"
                        aria-label="Delete recurring payment"
                      >
                        <Trash2 size={16} strokeWidth={2} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {recurringPayments.length === 0 && (
                <tr><td colSpan="7" className="px-6 py-4 text-center text-gray-500">No recurring payments found.</td></tr>
              )}
            </tbody>
          </table>
        </div>
          <div className="pagination">
            <div className="pagination-info">
              Showing <span className="font-medium">{page * pageSize + 1}</span> to <span className="font-medium">{Math.min((page + 1) * pageSize, totalElements)}</span> of <span className="font-medium">{totalElements}</span> results
            </div>
            <div className="button-group">
              <button onClick={() => setPage(page - 1)} disabled={page === 0 || totalPages <= 1} className="btn btn--secondary" aria-label="Previous page">
                ‹
              </button>
              <button onClick={() => setPage(page + 1)} disabled={page >= totalPages - 1 || totalPages <= 1} className="btn btn--primary" aria-label="Next page">
                ›
              </button>
            </div>
          </div>
      </div>

      {deleteConfirm !== null && (
        <div className="modal-overlay">
          <div className="modal">
            <div className="modal-header modal-header--danger">
              <h3 className="modal-title">Delete Recurring Payment</h3>
              <button
                type="button"
                onClick={() => setDeleteConfirm(null)}
                className="btn btn--icon"
                aria-label="Close"
              >
                <span className="close-icon">×</span>
              </button>
            </div>
            <div className="modal-body">
              <div className="confirm-icon">🗑️</div>
              <p className="modal-text">Are you sure you want to delete this recurring payment? This action cannot be undone.</p>
            </div>
            <div className="modal-actions modal-actions--confirm">
              <button onClick={() => handleDelete(deleteConfirm)} className="btn btn--primary btn--danger">Delete</button>
            </div>
          </div>
        </div>
      )}
      {isModalOpen && (
        <div className="modal-overlay">{renderForm(editingRecurringPayment)}</div>
      )}
    </>
  );
}