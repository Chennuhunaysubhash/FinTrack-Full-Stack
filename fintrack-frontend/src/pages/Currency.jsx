import { useState, useEffect, useCallback } from 'react';
import { currencyApi } from '../api/currencyApi';

export default function Currency() {
  const [rates, setRates] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [baseCurrency, setBaseCurrency] = useState('INR');
  const [converting, setConverting] = useState(false);
  const [conversionResult, setConversionResult] = useState(null);
  const [convertForm, setConvertForm] = useState({
    amount: '',
    fromCurrency: 'INR',
    toCurrency: 'USD',
  });

  const formatCurrency = (amount, currency = 'INR') => {
    if (!amount) return '₹0.00';
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(amount);
  };

  const fetchRates = useCallback(async () => {
    try {
      setLoading(true);
      const response = await currencyApi.rates({ base: baseCurrency });
      const data = response.data.data;
      setRates(data.rates || []);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load exchange rates');
    } finally {
      setLoading(false);
    }
  }, [baseCurrency]);

  useEffect(() => {
    fetchRates();
  }, [fetchRates]);

  const handleConvert = async (e) => {
    e.preventDefault();
    setConverting(true);
    try {
      const formData = new FormData(e.target);
      const amount = parseFloat(formData.get('amount'));
      if (!amount || amount <= 0) {
        setConverting(false);
        setError('Please enter a valid amount');
        return;
      }
      const response = await currencyApi.convert({
        amount,
        fromCurrency: formData.get('fromCurrency'),
        toCurrency: formData.get('toCurrency'),
      });
      setConversionResult(response.data.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Conversion failed');
    } finally {
      setConverting(false);
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1 className="page-title">Currency</h1>
      </div>

      <div className="page-grid">
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Currency Converter</h3>
          </div>
          <div className="card-body">
            <form onSubmit={handleConvert} className="convert-form">
              <div className="form-row">
                <div className="form-group">
                  <label className="field-label">Amount</label>
                  <input name="amount" type="number" step="0.01" min="0" defaultValue={convertForm.amount} required className="form-input" />
                </div>
                <div className="form-group">
                  <label className="field-label">From Currency</label>
                  <select name="fromCurrency" defaultValue={convertForm.fromCurrency} className="form-input">
                    <option value="INR">INR</option>
                    <option value="USD">USD</option>
                    <option value="EUR">EUR</option>
                    <option value="GBP">GBP</option>
                    <option value="AED">AED</option>
                    <option value="JPY">JPY</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="field-label">To Currency</label>
                  <select name="toCurrency" defaultValue={convertForm.toCurrency} className="form-input">
                    <option value="INR">INR</option>
                    <option value="USD">USD</option>
                    <option value="EUR">EUR</option>
                    <option value="GBP">GBP</option>
                    <option value="AED">AED</option>
                    <option value="JPY">JPY</option>
                  </select>
                </div>
                <div className="form-group">
                  <button type="submit" className="btn btn--primary btn--full" disabled={converting}>
                    {converting ? 'Converting...' : 'Convert'}
                  </button>
                </div>
              </div>
            </form>

            {conversionResult && (
              <div className="conversion-result">
                <div className="result-header">Conversion Result</div>
                <div className="result-row">
                  <span className="result-label">Original Amount:</span>
                  <span className="result-value">{formatCurrency(conversionResult.originalAmount || 0, conversionResult.fromCurrency || 'INR')}</span>
                </div>
                <div className="result-row">
                  <span className="result-label">Converted Amount:</span>
                  <span className="result-value">{formatCurrency(conversionResult.convertedAmount || 0, conversionResult.targetCurrency || 'INR')}</span>
                </div>
                <div className="result-row">
                  <span className="result-label">Exchange Rate:</span>
                  <span className="result-value">{conversionResult.exchangeRate || 'N/A'}</span>
                </div>
                <div className="result-row">
                  <span className="result-label">Target Currency:</span>
                  <span className="result-value">{conversionResult.targetCurrency || '-'}</span>
                </div>
              </div>
            )}
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Exchange Rates</h3>
          </div>
          <div className="card-body">
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Base</th>
                    <th>Target</th>
                    <th>Rate</th>
                    <th>Provider</th>
                    <th>Timestamp</th>
                  </tr>
                </thead>
                <tbody>
                  {rates.length > 0 ? (
                    rates.map((rate) => (
                      <tr key={`${rate.baseCurrency}-${rate.targetCurrency}-${rate.timestamp}`} className="table-row">
                        <td className="text-sm text-gray-900">{rate.baseCurrency || '-'}</td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rate.targetCurrency || '-'}</td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rate.rate || '-'}</td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rate.provider || '-'}</td>
                        <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{rate.timestamp || '-'}</td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan="5" className="px-6 py-4 text-center text-gray-500">No exchange rates available.</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}