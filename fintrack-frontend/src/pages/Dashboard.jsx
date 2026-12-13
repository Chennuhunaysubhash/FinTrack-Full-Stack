import { useState, useEffect, useCallback } from 'react';
import { BarChart, Bar, LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';
import { dashboardApi } from '../api/dashboardApi';
import './Dashboard.css';

const INCOME_COLOR = '#16A36A';
const EXPENSE_COLOR = '#E05252';
const NET_COLOR = '#3B82F6';

const COLORS = [
  '#16A36A', '#E05252', '#3B82F6', '#F59E0B',
  '#8B5CF6', '#EC4899', '#06B6D4', '#84CC16',
];

const CustomTooltip = ({ active, payload, label }) => {
  if (active && payload && payload.length) {
    return (
      <div style={{
        backgroundColor: '#fff',
        border: '1px solid #e4e7ec',
        borderRadius: '8px',
        boxShadow: '0 4px 6px -1px rgba(0,0,0,0.1)',
        padding: '8px 12px',
        fontSize: '13px',
      }}>
        <div style={{ fontWeight: 600, marginBottom: '6px', color: '#172033' }}>
          {label ? new Date(label).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' }) : ''}
        </div>
        {payload.map((entry, index) => (
          <div key={index} style={{
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
            marginBottom: '2px',
            color: entry.color,
            fontWeight: 500,
          }}>
            <span style={{
              width: '10px',
              height: '10px',
              borderRadius: '2px',
              backgroundColor: entry.color,
              display: 'inline-block',
            }} />
            <span>{entry.name}: </span>
            <span style={{ fontWeight: 600 }}>
              {entry.payload.type === 'INCOME' || entry.dataKey === 'income' ? '+' : ''}
              {new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', minimumFractionDigits: 2 }).format(entry.value)}
            </span>
          </div>
        ))}
      </div>
    );
  }
  return null;
};

export default function Dashboard() {
  const [summary, setSummary] = useState(null);
  const [monthly, setMonthly] = useState([]);
  const [categoryWise, setCategoryWise] = useState([]);
  const [budgetUtilization, setBudgetUtilization] = useState([]);
  const [recentTransactions, setRecentTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [period, setPeriod] = useState({ months: 6 });

  const fetchDashboard = useCallback(async () => {
    try {
      setLoading(true);
      const [summaryRes, monthlyRes, categoryRes, budgetRes, recentRes] = await Promise.all([
        dashboardApi.summary({ startDate: getStartDate(period.months), endDate: getEndDate() }),
        dashboardApi.monthly({ months: period.months }),
        dashboardApi.categoryWise({ startDate: getStartDate(period.months), endDate: getEndDate() }),
        dashboardApi.budgetUtilization({ period: getPeriodString() }),
        dashboardApi.recentTransactions({ limit: 10 }),
      ]);
      setSummary(summaryRes.data.data);
      setMonthly(monthlyRes.data.data || []);
      setCategoryWise(categoryRes.data.data || []);
      setBudgetUtilization(budgetRes.data.data || []);
      setRecentTransactions(recentRes.data.data || []);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load dashboard');
    } finally {
      setLoading(false);
    }
  }, [period.months]);

  useEffect(() => {
    fetchDashboard();
  }, [fetchDashboard]);

  if (loading) return <div className="page">Loading dashboard...</div>;
  if (error) return <div className="page error-state">Error: {error}</div>;

  const totalIncome = summary?.totalIncome || 0;
  const totalExpenses = summary?.totalExpenses || 0;
  const netCashFlow = summary?.netCashFlow || 0;
  const savingsRate = summary?.savingsRate || 0;

  return (
    <div className="page">
      <div className="page-header">
        <div className="page-header-content">
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Your financial overview</p>
        </div>
        <div className="page-header-actions">
          <select
            value={period.months}
            onChange={(e) => setPeriod({ months: Number(e.target.value) })}
            className="form-input period-select"
          >
            <option value={1}>Last Month</option>
            <option value={3}>Last 3 Months</option>
            <option value={6}>Last 6 Months</option>
            <option value={12}>This Year</option>
          </select>
        </div>
      </div>

      <div className="summary-cards">
        <div className="card">
          <div className="card-header">
            <div className="card-icon card-icon--income">+</div>
            <span className="card-label">Total Income</span>
          </div>
          <div className="card-body">
            <span className="card-value card-value--income">{formatCurrency(totalIncome)}</span>
          </div>
        </div>
        <div className="card">
          <div className="card-header">
            <div className="card-icon card-icon--expense">-</div>
            <span className="card-label">Total Expenses</span>
          </div>
          <div className="card-body">
            <span className="card-value card-value--expense">{formatCurrency(totalExpenses)}</span>
          </div>
        </div>
        <div className="card">
          <div className="card-header">
            <div className="card-icon card-icon--net">±</div>
            <span className="card-label">Net Cash Flow</span>
          </div>
          <div className="card-body">
            <span className={`card-value ${netCashFlow >= 0 ? 'card-value--income' : 'card-value--expense'}`}>{formatCurrency(netCashFlow)}</span>
          </div>
        </div>
        <div className="card">
          <div className="card-header">
            <div className="card-icon card-icon--savings">%</div>
            <span className="card-label">Savings Rate</span>
          </div>
          <div className="card-body">
            <span className="card-value">{savingsRate.toFixed(1)}%</span>
          </div>
        </div>
      </div>

      <div className="charts-grid">
        <div className="chart-card card">
          <div className="card-header"><h3 className="card-title">Income vs Expenses</h3></div>
          <div className="card-body">
            <div className="chart-container">
              {monthly.length > 0 ? (
                <ResponsiveContainer width="100%" height={260}>
                  <BarChart data={monthly}>
                    <CartesianGrid strokeDasharray="3 3" stroke={COLORS[7]} />
                    <XAxis 
                      dataKey="month" 
                      tickLine={false} 
                      axisLine={false}
                      tickFormatter={v => v ? new Date(v).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' }) : ''}
                    />
                    <YAxis type="number" tickFormatter={v => formatCurrencyShort(v)} />
                    <Tooltip content={<CustomTooltip />} />
                    <Bar dataKey="income" fill={INCOME_COLOR} name="Income" radius={[0, 4, 4, 0]} />
                    <Bar dataKey="expenses" fill={EXPENSE_COLOR} name="Expense" radius={[0, 4, 4, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              ) : (
                <p className="empty-state">No income vs expense data for selected period</p>
              )}
            </div>
          </div>
        </div>

        <div className="chart-card card">
          <div className="card-header"><h3 className="card-title">Expenses by Category</h3></div>
          <div className="card-body">
            <div className="chart-container">
              {categoryWise.length > 0 ? (
                <ResponsiveContainer width="100%" height={260}>
                  <PieChart>
                    <Pie
                      data={categoryWise}
                      cx="50%"
                      cy="50%"
                      innerRadius={60}
                      outerRadius={100}
                      paddingAngle={2}
                      dataKey="totalAmount"
                      nameKey="categoryName"
                      label={({ categoryName, percent }) => `${categoryName} ${(percent * 100).toFixed(0)}%`}
                      labelLine={false}
                    >
                      {categoryWise.map((_, i) => (
                        <Cell key={`cell-${i}`} fill={COLORS[i % COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip formatter={(value) => [formatCurrency(value), 'Amount']} />
                  </PieChart>
                </ResponsiveContainer>
              ) : (
                <p className="empty-state">No expense data for selected period</p>
              )}
            </div>
          </div>
        </div>

        <div className="chart-card card" style={{ gridColumn: '1 / -1' }}>
          <div className="card-header"><h3 className="card-title">Cash Flow Trend</h3></div>
          <div className="card-body">
            <div className="chart-container">
              {monthly.length > 0 ? (
                <ResponsiveContainer width="100%" height={240}>
                  <LineChart data={monthly}>
                    <CartesianGrid strokeDasharray="3 3" stroke={COLORS[7]} />
                    <XAxis 
                      dataKey="month" 
                      tickLine={false} 
                      axisLine={false}
                      tickFormatter={v => v ? new Date(v).toLocaleDateString('en-IN', { month: 'short', year: 'numeric' }) : ''}
                    />
                    <YAxis tickFormatter={v => formatCurrencyShort(v)} />
                    <Tooltip content={<CustomTooltip />} />
                    <Line type="monotone" dataKey="income" stroke={INCOME_COLOR} strokeWidth={2} dot={false} name="Income" />
                    <Line type="monotone" dataKey="expenses" stroke={EXPENSE_COLOR} strokeWidth={2} dot={false} name="Expense" />
                    <Line type="monotone" dataKey="netCashFlow" stroke={NET_COLOR} strokeWidth={2} dot={false} name="Net Cash Flow" />
                  </LineChart>
                </ResponsiveContainer>
              ) : (
                <p className="empty-state">No cash flow data for selected period</p>
              )}
            </div>
          </div>
        </div>
      </div>

      {budgetUtilization.length > 0 && (
        <div className="card">
          <div className="card-header"><h3 className="card-title">Budget Utilization</h3></div>
          <div className="card-body">
            <div className="budget-list">
              {budgetUtilization.map((budget, index) => (
                <div key={budget.id || budget.categoryName || `budget-${index}`} className="budget-item">
                  <div className="budget-info">
                    <span className="budget-name">{budget.categoryName || 'Overall Budget'}</span>
                    <span className="budget-period">{budget.period}</span>
                  </div>
                  <div className="budget-progress-wrapper">
                    <div className="budget-progress-bar">
                      <div
                        className={`budget-progress-fill ${getBudgetStatusClass(budget.utilizationPercentage)}`}
                        style={{ width: `${Math.min(budget.utilizationPercentage || 0, 100)}%` }}
                      ></div>
                    </div>
                    <span className="budget-utilization">{budget.utilizationPercentage?.toFixed(1) || 0}%</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      <div className="card">
        <div className="card-header"><h3 className="card-title">Recent Transactions</h3></div>
        <div className="card-body">
          {recentTransactions.length > 0 ? (
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Description</th>
                    <th>Category</th>
                    <th>Type</th>
                    <th className="text-right">Amount</th>
                  </tr>
                </thead>
                <tbody>
                  {recentTransactions.map((txn, index) => (
                    <tr key={txn.id || `txn-${index}`} className="table-row">
                      <td className="table-cell">{formatDate(txn.transactionDate)}</td>
                      <td className="table-cell">{txn.description || '-'}</td>
                      <td className="table-cell">{txn.categoryName || txn.categoryId || '-'}</td>
                      <td className="table-cell">
                        <span className={`type-badge ${txn.type === 'INCOME' ? 'type-income' : 'type-expense'}`}>
                          {txn.type}
                        </span>
                      </td>
                      <td className="table-cell table-cell--amount">
                        <span className={txn.type === 'INCOME' ? 'text-green-600' : 'text-red-600'}>
                          {txn.type === 'INCOME' ? '+' : '-'}{formatCurrency(txn.amount)}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <p className="empty-state">No recent transactions</p>
          )}
        </div>
      </div>
    </div>
  );
}

function formatCurrency(amount) {
  if (!amount && amount !== 0) return '₹0.00';
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', minimumFractionDigits: 2 }).format(amount);
}

function formatCurrencyShort(amount) {
  if (!amount && amount !== 0) return '₹0';
  const abs = Math.abs(amount);
  if (abs >= 100000) return `₹${(abs / 100000).toFixed(1)}L`;
  if (abs >= 1000) return `₹${(abs / 1000).toFixed(1)}K`;
  return `₹${amount}`;
}

function formatDate(dateStr) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

function getStartDate(months) {
  const date = new Date();
  date.setMonth(date.getMonth() - months);
  return date.toISOString().split('T')[0];
}

function getEndDate() {
  return new Date().toISOString().split('T')[0];
}

function getPeriodString() {
  const date = new Date();
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-01`;
}

function getBudgetStatusClass(utilization) {
  if (utilization >= 100) return 'status-exceeded';
  if (utilization >= 90) return 'status-warning';
  if (utilization >= 80) return 'status-approaching';
  return 'status-on-track';
}