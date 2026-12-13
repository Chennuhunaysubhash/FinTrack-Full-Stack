import { useState, useEffect, useCallback } from 'react';
import { transactionApi } from '../api/transactionApi';
import { categoryApi } from '../api/categoryApi';
import api from '../api/axiosInstance';
import { Plus } from 'lucide-react';

export default function Transactions() {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [filterType, setFilterType] = useState('');
  const [filterCategory, setFilterCategory] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingTransaction, setEditingTransaction] = useState(null);
  const [deleteConfirm, setDeleteConfirm] = useState(null);
  const [categories, setCategories] = useState([]);
  const [formType, setFormType] = useState('EXPENSE');

  const fetchCategories = useCallback(async () => {
    try {
      const [userRes, systemRes] = await Promise.all([
        categoryApi.list({ page: 0, size: 100 }),
        api.get('/api/categories/system/all')
      ]);
      const userCats = userRes.data?.data?.content || [];
      const systemCats = systemRes.data?.data || [];
      const merged = [...userCats, ...systemCats];
      setCategories(merged);
    } catch (err) {
      console.error('Failed to load categories', err);
    }
  }, []);

  useEffect(() => {
    fetchCategories();
  }, [fetchCategories]);

  const fetchTransactions = useCallback(async () => {
    try {
      setLoading(true);
      const params = {
        page: page,
        size: pageSize,
      };
      if (searchKeyword) params.q = searchKeyword;
      if (filterType) params.type = filterType;
      if (filterCategory) params.categoryId = filterCategory;
      if (startDate) params.startDate = startDate;
      if (endDate) params.endDate = endDate;

      let response;
      if (searchKeyword) {
        response = await transactionApi.search(searchKeyword, {
          page: page,
          size: pageSize,
        });
      } else if (filterType || filterCategory || startDate || endDate) {
        response = await transactionApi.filter({
          type: filterType || undefined,
          categoryId: filterCategory || undefined,
          startDate: startDate || undefined,
          endDate: endDate || undefined,
          page: page,
          size: pageSize,
        });
      } else {
        response = await transactionApi.list(params);
      }
      const data = response.data.data;
      setTransactions(data.content);
      setTotalElements(data.totalElements);
      setTotalPages(data.totalPages);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load transactions');
    } finally {
      setLoading(false);
    }
  }, [page, pageSize, searchKeyword, filterType, filterCategory, startDate, endDate]);

  useEffect(() => {
    fetchTransactions();
  }, [fetchTransactions]);

  const handleCreate = async (formData) => {
    try {
      setError(null);
      await transactionApi.create(formData);
      setIsModalOpen(false);
      setEditingTransaction(null);
      fetchTransactions();
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Failed to create transaction';
      setError(msg);
    }
  };

  const handleUpdate = async (id, formData) => {
    try {
      await transactionApi.update(id, formData);
      setIsModalOpen(false);
      setEditingTransaction(null);
      fetchTransactions();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update transaction');
    }
  };

  const handleDelete = async (id) => {
    try {
      await transactionApi.delete(id);
      setDeleteConfirm(null);
      fetchTransactions();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete transaction');
    }
  };

  const handleSearch = (e) => {
    setSearchKeyword(e.target.value);
    setPage(0);
  };

  const handleFilterChange = (field, value) => {
    if (field === 'type') setFilterType(value);
    if (field === 'category') setFilterCategory(value);
    if (field === 'startDate') setStartDate(value);
    if (field === 'endDate') setEndDate(value);
    setPage(0);
  };

  const handleResetFilters = () => {
    setSearchKeyword('');
    setFilterType('');
    setFilterCategory('');
    setStartDate('');
    setEndDate('');
    setPage(0);
  };

  const openCreateModal = () => {
    setFormType('EXPENSE');
    setEditingTransaction(null);
    setIsModalOpen(true);
    if (categories.length === 0) fetchCategories();
  };

  const openEditModal = (transaction) => {
    setFormType(transaction?.type || 'EXPENSE');
    setEditingTransaction(transaction);
    setIsModalOpen(true);
    if (categories.length === 0) fetchCategories();
  };

  const confirmDelete = (id) => {
    setDeleteConfirm(id);
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return '-';
    return new Date(dateStr).toLocaleDateString();
  };

  const formatAmount = (amount) => {
    if (!amount) return '₹0.00';
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
    }).format(amount);
  };

  const renderForm = (transaction) => {
    const isEdit = !!transaction;
    const filteredCategories = categories.filter(c => c.type === formType);
    return (
      <div className="modal-overlay">
        <div className="modal">
          <div className="modal-header">
            <h3 className="modal-title">{isEdit ? 'Edit Transaction' : 'Add Transaction'}</h3>
            <button
              type="button"
              onClick={() => {
                setIsModalOpen(false);
                setEditingTransaction(null);
              }}
              className="btn btn--icon"
            >
              <span className="close-icon">×</span>
            </button>
          </div>
          <div className="modal-body">
            {error && (
              <div className="error-banner" style={{ marginBottom: 'var(--space-4)' }}>
                {error}
              </div>
            )}
            <form
              onSubmit={(e) => {
                e.preventDefault();
                const formData = new FormData(e.target);
                const amountVal = formData.get('amount');
                const currencyVal = formData.get('currency');
                const dateVal = formData.get('transactionDate');

                if (!amountVal || parseFloat(amountVal) <= 0) {
                  setError('Please enter a valid amount');
                  return;
                }
                if (!currencyVal) {
                  setError('Please select a currency');
                  return;
                }
                if (!dateVal) {
                  setError('Please select a transaction date');
                  return;
                }

                const data = {
                  type: formType,
                  amount: parseFloat(amountVal),
                  currency: currencyVal,
                  categoryId: formData.get('categoryId') || null,
                  description: formData.get('description'),
                  paymentMethod: formData.get('paymentMethod'),
                  transactionDate: dateVal,
                };

                if (isEdit) {
                  handleUpdate(transaction.id, data);
                } else {
                  handleCreate(data);
                }
              }}
              className="modal-body"
            >
              <div className="modal-form-section">
                <h4 className="section-title">Transaction Details</h4>
                <div className="form-grid">
                  <div className="form-group">
                    <label className="field-label">Type</label>
                    <select
                      name="type"
                      value={formType}
                      onChange={(e) => setFormType(e.target.value)}
                      className="form-input"
                    >
                      <option value="INCOME">Income</option>
                      <option value="EXPENSE">Expense</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="field-label">Amount</label>
                    <input
                      name="amount"
                      type="number"
                      step="0.01"
                      min="0"
                      defaultValue={transaction?.amount || ''}
                      required
                      className="form-input"
                    />
                  </div>
                  <div className="form-group">
                    <label className="field-label">Currency</label>
                    <input
                      name="currency"
                      type="text"
                      defaultValue={transaction?.currency || 'INR'}
                      className="form-input"
                    />
                  </div>
                  <div className="form-group">
                    <label className="field-label">Category</label>
                    <select
                      name="categoryId"
                      defaultValue={transaction?.categoryId || ''}
                      className="form-input"
                    >
                      <option value="">Select category</option>
                      {filteredCategories.map(cat => (
                        <option key={cat.id} value={cat.id}>{cat.name}</option>
                      ))}
                    </select>
                  </div>
                </div>
              </div>

              <div className="modal-form-section">
                <h4 className="section-title">Details</h4>
                <div className="form-grid">
                  <div className="form-group">
                    <label className="field-label">Description</label>
                    <input
                      name="description"
                      type="text"
                      defaultValue={transaction?.description || ''}
                      className="form-input"
                    />
                  </div>
                  <div className="form-group">
                    <label className="field-label">Payment Method</label>
                    <select
                      name="paymentMethod"
                      defaultValue={transaction?.paymentMethod || ''}
                      className="form-input"
                    >
                      <option value="">Select payment method</option>
                      <option value="UPI">UPI</option>
                      <option value="Cash">Cash</option>
                      <option value="Card">Card</option>
                      <option value="Online">Online</option>
                      <option value="Wallet">Wallet</option>
                      <option value="Bank Transfer">Bank Transfer</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="field-label">Transaction Date</label>
                    <input
                      name="transactionDate"
                      type="date"
                      defaultValue={transaction?.transactionDate || ''}
                      className="form-input"
                    />
                  </div>
                </div>
              </div>

              <div className="modal-actions">
                <button
                  type="submit"
                  className="btn btn--primary"
                >
                  {isEdit ? 'Update Transaction' : 'Create Transaction'}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    );
  };

  return (
    <>
      <div className="page">
        <div className="page-header">
          <div className="page-header-content">
            <h1 className="page-title">Transactions</h1>
          </div>
          <div className="page-header-actions">
            <button
              onClick={openCreateModal}
              className="btn btn--primary btn--add-transaction"
              style={{
                whiteSpace: 'nowrap',
                overflow: 'visible',
                flexShrink: 0,
              }}
            >
              <svg className="nav-icon" width="20" height="20" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 4v16m8-8H4" />
              </svg>
              Add Transaction
            </button>
          </div>
        </div>
        <p className="page-subtitle">Track and manage your income and expenses</p>

        {error && (
          <div className="error-banner">{error}</div>
        )}

        <div className="card">
          <div className="card-body">
            <div className="form-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))' }}>
              <div className="form-group">
                <label className="field-label">Search</label>
                <input
                  type="text"
                  placeholder="Search by description..."
                  value={searchKeyword}
                  onChange={handleSearch}
                  className="form-input"
                />
              </div>
              <div className="form-group">
                <label className="field-label">Type</label>
                <select
                  value={filterType}
                  onChange={(e) => handleFilterChange('type', e.target.value)}
                  className="form-input"
                >
                  <option value="">All Types</option>
                  <option value="INCOME">Income</option>
                  <option value="EXPENSE">Expense</option>
                </select>
              </div>
              <div className="form-group">
                <label className="field-label">Start Date</label>
                <input
                  type="date"
                  value={startDate}
                  onChange={(e) => handleFilterChange('startDate', e.target.value)}
                  className="form-input"
                />
              </div>
              <div className="form-group">
                <label className="field-label">End Date</label>
                <input
                  type="date"
                  value={endDate}
                  onChange={(e) => handleFilterChange('endDate', e.target.value)}
                  className="form-input"
                />
              </div>
              <div className="form-group">
                <label className="field-label">Category</label>
                <select
                  value={filterCategory}
                  onChange={(e) => handleFilterChange('category', e.target.value)}
                  className="form-input"
                >
                  <option value="">All Categories</option>
                  {categories.map(cat => (
                    <option key={cat.id} value={cat.id}>{cat.name}</option>
                  ))}
                </select>
              </div>
            </div>
            <div className="filter-actions">
              <button
                type="button"
                onClick={handleResetFilters}
                className="btn btn--secondary btn--sm"
              >
                Reset Filters
              </button>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-body">
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Description</th>
                    <th>Type</th>
                    <th>Category</th>
                    <th className="text-right">Amount</th>
                    <th className="text-right">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {transactions.map((txn) => {
                    const category = categories.find(c => c.id === txn.categoryId);
                    const categoryName = category ? category.name : (txn.categoryId || '-');
                    return (
                      <tr key={txn.id} className="table-row">
                        <td className="text-sm text-gray-900">{formatDate(txn.transactionDate)}</td>
                        <td className="text-sm text-gray-900">{txn.description || '-'}</td>
                        <td className="text-sm text-gray-900">
                          <span className={`type-badge ${txn.type === 'INCOME' ? 'type-income' : 'type-expense'}`}>
                            {txn.type}
                          </span>
                        </td>
                        <td className="text-sm text-gray-900">{categoryName}</td>
                      <td className="text-right text-sm font-medium text-gray-900">
                        <span className={txn.type === 'INCOME' ? 'text-green-600' : 'text-red-600'}>
                          {txn.type === 'INCOME' ? '+' : '-'}{formatAmount(txn.amount)}
                        </span>
                      </td>
                      <td className="text-right text-sm font-medium">
                        <button onClick={() => openEditModal(txn)} className="btn btn--icon" title="Edit">
                          <svg className="nav-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                          </svg>
                        </button>
                        <button onClick={() => confirmDelete(txn.id)} className="btn btn--icon btn--danger" title="Delete">
                          <svg className="nav-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                          </svg>
                        </button>
                      </td>
                    </tr>
                  )})}
                  {transactions.length === 0 && (
                    <tr>
                      <td colSpan="6" className="empty-state">No transactions found.</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
            <div className="pagination">
              <div className="pagination-info">
                Showing <span className="font-medium">{page * pageSize + 1}</span> to{' '}
                <span className="font-medium">{Math.min((page + 1) * pageSize, totalElements)}</span>{' '}
                of <span className="font-medium">{totalElements}</span> results
              </div>
              <div className="button-group">
                <button onClick={() => setPage(page - 1)} disabled={page === 0} className="btn btn--secondary" aria-label="Previous page">
                  ‹
                </button>
                <button onClick={() => setPage(page + 1)} disabled={page >= totalPages - 1} className="btn btn--primary" aria-label="Next page">
                  ›
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

        {deleteConfirm !== null && (
          <div className="modal-overlay">
            <div className="modal">
              <h3 className="modal-title">Delete Transaction</h3>
              <p className="modal-text">
                Are you sure you want to delete this transaction? This action cannot be undone.
              </p>
              <div className="modal-actions">
                <button
                  onClick={() => handleDelete(deleteConfirm)}
                  className="btn btn--primary btn--danger"
                >
                  Delete
                </button>
              </div>
            </div>
          </div>
        )}
        {isModalOpen && (
            <div className="modal-overlay">
              {renderForm(editingTransaction)}
            </div>
          )}
    </>
  );
}