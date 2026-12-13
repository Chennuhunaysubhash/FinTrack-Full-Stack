import { useState } from 'react';
import { reportApi } from '../api/reportApi';
import axiosInstance from '../api/axiosInstance';
import './Reports.css';

export default function Reports() {
  const [startDate, setStartDate] = useState(getDefaultStartDate());
  const [endDate, setEndDate] = useState(getDefaultEndDate());
  const [yearMonth, setYearMonth] = useState(getCurrentYearMonth());
  const [year, setYear] = useState(new Date().getFullYear());
  const [downloading, setDownloading] = useState(null);
  const [error, setError] = useState(null);
  const [formats, setFormats] = useState([]);

  const downloadReport = async (type, params, filename) => {
    setDownloading(type);
    setError(null);
    try {
      const response = await reportApi[type](params);
      // monthly/yearly return JSON with downloadUrl; pdf/csv return blob
      if (response.data && response.data.data && response.data.data.downloadUrl) {
        window.location.href = `${axiosInstance.defaults.baseURL}${response.data.data.downloadUrl}`;
      } else {
        const blob = response.data;
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = filename;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
      }
    } catch (err) {
      setError(err.response?.data?.message || `Failed to download ${type.toUpperCase()} report`);
    } finally {
      setDownloading(null);
    }
  };

  const handlePdfDownload = () => {
    downloadReport('pdf', { startDate, endDate }, `fintrack-report-${startDate}-to-${endDate}.pdf`);
  };

  const handleCsvDownload = () => {
    downloadReport('csv', { startDate, endDate }, `fintrack-report-${startDate}-to-${endDate}.csv`);
  };

  const handleMonthlyDownload = () => {
    downloadReport('monthly', { yearMonth }, `fintrack-monthly-${yearMonth}.pdf`);
  };

  const handleMonthlyCsvDownload = () => {
    const [y, m] = yearMonth.split('-').map(Number);
    const startDate = `${y}-${String(m).padStart(2, '0')}-01`;
    const endDate = new Date(y, m, 0).toISOString().split('T')[0];
    downloadReport('csv', { startDate, endDate }, `fintrack-monthly-${yearMonth}.csv`);
  };

  const handleYearlyDownload = () => {
    downloadReport('yearly', { year }, `fintrack-yearly-${year}.pdf`);
  };

  const handleYearlyCsvDownload = () => {
    const startDate = `${year}-01-01`;
    const endDate = `${year}-12-31`;
    downloadReport('csv', { startDate, endDate }, `fintrack-yearly-${year}.csv`);
  };

  return (
    <div className="page">
      <div className="page-header">
        <div className="page-header-content">
          <h1 className="page-title">Reports</h1>
          <p className="page-subtitle">Generate and download financial reports</p>
        </div>
      </div>

      {error && <div className="error-banner">{error}</div>}

      <div className="reports-grid">
        <div className="card">
          <div className="card-header"><h3 className="card-title">Custom Date Range Report</h3></div>
          <div className="card-body">
            <div className="form-grid">
              <div className="form-group">
                <label className="field-label">Start Date</label>
                <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} className="form-input" max={endDate} />
              </div>
              <div className="form-group">
                <label className="field-label">End Date</label>
                <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} className="form-input" min={startDate} max={getDefaultEndDate()} />
              </div>
            </div>
            <div className="report-actions">
              <button onClick={handlePdfDownload} disabled={downloading === 'pdf'} className="btn btn--primary">
                {downloading === 'pdf' ? 'Generating PDF...' : 'Download PDF'}
              </button>
              <button onClick={handleCsvDownload} disabled={downloading === 'csv'} className="btn btn--secondary">
                {downloading === 'csv' ? 'Generating CSV...' : 'Download CSV'}
              </button>
            </div>
            <p className="report-note">Includes: summary, category breakdown, and transaction details for the selected period.</p>
          </div>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="card-title">Monthly Report</h3></div>
          <div className="card-body">
            <div className="form-group">
              <label className="field-label">Month</label>
              <input type="month" value={yearMonth} onChange={(e) => setYearMonth(e.target.value)} className="form-input" max={getCurrentYearMonth()} />
            </div>
            <button onClick={handleMonthlyDownload} disabled={downloading === 'monthly'} className="btn btn--primary" style={{ marginTop: 'var(--space-4)' }}>
              {downloading === 'monthly' ? 'Generating...' : 'Download Monthly PDF'}
            </button>
            <button onClick={handleMonthlyCsvDownload} disabled={downloading === 'monthly'} className="btn btn--secondary" style={{ marginTop: 'var(--space-2)', marginLeft: 'var(--space-2)' }}>
              {downloading === 'monthly' ? 'Generating...' : 'Download Monthly CSV'}
            </button>
            <p className="report-note">Comprehensive monthly summary with trends and category analysis.</p>
          </div>
        </div>

        <div className="card">
          <div className="card-header"><h3 className="card-title">Yearly Report</h3></div>
          <div className="card-body">
            <div className="form-group">
              <label className="field-label">Year</label>
              <input type="number" value={year} onChange={(e) => setYear(Number(e.target.value))} className="form-input" min={2020} max={new Date().getFullYear()} />
            </div>
            <button onClick={handleYearlyDownload} disabled={downloading === 'yearly'} className="btn btn--primary" style={{ marginTop: 'var(--space-4)' }}>
              {downloading === 'yearly' ? 'Generating...' : 'Download Yearly PDF'}
            </button>
            <button onClick={handleYearlyCsvDownload} disabled={downloading === 'yearly'} className="btn btn--secondary" style={{ marginTop: 'var(--space-2)', marginLeft: 'var(--space-2)' }}>
              {downloading === 'yearly' ? 'Generating...' : 'Download Yearly CSV'}
            </button>
            <p className="report-note">Full year overview with monthly comparisons and annual totals.</p>
          </div>
        </div>
      </div>

      <div className="card">
        <div className="card-header"><h3 className="card-title">Available Report Formats</h3></div>
        <div className="card-body">
          <ul className="format-list">
            <li>PDF - Formatted document with tables and charts (using iText)</li>
            <li>CSV - Raw transaction data for spreadsheet import (formula injection protected)</li>
          </ul>
        </div>
      </div>
    </div>
  );
}

function getDefaultStartDate() {
  const date = new Date();
  date.setMonth(date.getMonth() - 1);
  return date.toISOString().split('T')[0];
}

function getDefaultEndDate() {
  return new Date().toISOString().split('T')[0];
}

function getCurrentYearMonth() {
  const date = new Date();
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
}