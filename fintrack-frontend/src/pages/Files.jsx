import { useState, useEffect, useCallback } from 'react';
import { fileApi } from '../api/fileApi';
import { transactionApi } from '../api/transactionApi';
import './Files.css';

const ALLOWED_TYPES = [
  'application/pdf',
  'image/jpeg',
  'image/png',
  'image/gif',
  'image/webp',
  'text/plain',
];
const MAX_SIZE = 10 * 1024 * 1024;

export default function Files() {
  const [files, setFiles] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedFile, setSelectedFile] = useState(null);
  const [selectedTransactionId, setSelectedTransactionId] = useState('');
  const [fileDescription, setFileDescription] = useState('');
  const [dragActive, setDragActive] = useState(false);
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const fetchFiles = useCallback(async () => {
    try {
      const response = await fileApi.list({ page, size: pageSize });
      const data = response.data?.data;
      // Backend returns files as a direct array; normalize to array + map fileId -> id
      const fileList = Array.isArray(data) ? data : Array.isArray(data?.content) ? data.content : [];
      setFiles(fileList.map((f) => ({ ...f, id: f.fileId })));
      setTotalElements(fileList.length);
      setTotalPages(1);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load files');
    } finally {
      setLoading(false);
    }
  }, [page, pageSize]);

  const fetchTransactions = useCallback(async () => {
    try {
      const response = await transactionApi.list({ page: 0, size: 100 });
      setTransactions(response.data.data.content);
    } catch (err) {
      console.error('Failed to load transactions', err);
    }
  }, []);

  useEffect(() => {
    fetchFiles();
    fetchTransactions();
  }, [fetchFiles, fetchTransactions]);

  const validateFile = (file) => {
    if (!ALLOWED_TYPES.includes(file.type)) {
      return 'File type not allowed. Allowed: PDF, JPEG, PNG, GIF, WebP, Text';
    }
    if (file.size > MAX_SIZE) {
      return 'File size exceeds 10 MB limit';
    }
    return null;
  };

  const handleFileSelect = (file) => {
    const error = validateFile(file);
    if (error) {
      setError(error);
      return;
    }
    setSelectedFile(file);
    setError(null);
  };

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setDragActive(true);
    } else if (e.type === 'dragleave') {
      setDragActive(false);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);
    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      handleFileSelect(e.dataTransfer.files[0]);
    }
  };

  const handleUpload = async () => {
    if (!selectedFile) {
      setError('Please select a file first');
      return;
    }
    setUploading(true);
    setError(null);
    try {
      await fileApi.upload(selectedFile, selectedTransactionId || null);
      setSelectedFile(null);
      setSelectedTransactionId('');
      setFileDescription('');
      fetchFiles();
    } catch (err) {
      setError(err.response?.data?.message || 'Upload failed');
    } finally {
      setUploading(false);
    }
  };

  const handleDownload = async (file) => {
    try {
      const response = await fileApi.download(file.id);
      const blob = response.data;
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = file.originalFilename;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    } catch (err) {
      setError(err.response?.data?.message || 'Download failed');
    }
  };

  const handleDelete = async (fileId) => {
    if (!window.confirm('Are you sure you want to delete this file?')) return;
    try {
      await fileApi.delete(fileId);
      fetchFiles();
    } catch (err) {
      setError(err.response?.data?.message || 'Delete failed');
    }
  };

  const formatFileSize = (bytes) => {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  };

  const getFileIcon = (type) => {
    if (type.startsWith('image/')) return '🖼️';
    if (type === 'application/pdf') return '📄';
    if (type === 'text/plain') return '📝';
    return '📎';
  };

  if (loading) return <div className="page">Loading files...</div>;

  return (
    <div className="page">
      <div className="page-header">
        <div className="page-header-content">
          <h1 className="page-title">Documents</h1>
          <p className="page-subtitle">Store receipts and invoices linked to your transactions</p>
        </div>
      </div>

      {error && <div className="error-banner">{error}</div>}

      <div className="card upload-card">
        <div className="card-header"><h3 className="card-title">Upload Document</h3></div>
        <div className="card-body">
          <div
            className={`drop-zone ${dragActive ? 'drop-zone--active' : ''} ${selectedFile ? 'drop-zone--has-file' : ''}`}
            onDragEnter={handleDrag}
            onDragLeave={handleDrag}
            onDragOver={handleDrag}
            onDrop={handleDrop}
          >
            <input
              type="file"
              id="file-upload"
              accept={ALLOWED_TYPES.join(',')}
              onChange={(e) => e.target.files[0] && handleFileSelect(e.target.files[0])}
              style={{ display: 'none' }}
              disabled={uploading}
            />
            <label htmlFor="file-upload" className="drop-zone-label">
              {selectedFile ? (
                <div className="selected-file">
                  <span className="file-icon">{getFileIcon(selectedFile.type)}</span>
                  <div className="file-info">
                    <span className="file-name">{selectedFile.name}</span>
                    <span className="file-size">{formatFileSize(selectedFile.size)}</span>
                  </div>
                  <button type="button" onClick={() => setSelectedFile(null)} className="btn btn--icon btn--remove" aria-label="Remove file">×</button>
                </div>
              ) : (
                <>
                  <span className="upload-icon">⬆</span>
                  <p>Drag & drop a file here, or click to browse</p>
                  <p className="upload-hint">PDF, JPEG, PNG, GIF, WebP, Text • Max 10 MB</p>
                </>
              )}
            </label>
          </div>

          {selectedFile && (
            <div className="upload-options">
              <div className="form-group">
                <label className="field-label">Link to Transaction (optional)</label>
                <select value={selectedTransactionId} onChange={(e) => setSelectedTransactionId(e.target.value)} className="form-input">
                  <option value="">No transaction</option>
                  {transactions.map((txn) => (
                    <option key={txn.id} value={txn.id}>
                      {formatDate(txn.transactionDate)} - {txn.description || 'No description'} ({txn.type === 'INCOME' ? '+' : '-'}{txn.amount})
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="field-label">Description (optional)</label>
                <input
                  type="text"
                  value={fileDescription}
                  onChange={(e) => setFileDescription(e.target.value)}
                  placeholder="e.g., Receipt for dinner"
                  className="form-input"
                />
              </div>
              <button onClick={handleUpload} disabled={uploading} className="btn btn--primary">
                {uploading ? 'Uploading...' : 'Upload Document'}
              </button>
            </div>
          )}
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Your Documents</h3>
        </div>
        <div className="card-body">
          {files.length > 0 ? (
            <>
              <div className="table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>File</th>
                      <th>Type</th>
                      <th>Size</th>
                      <th>Uploaded</th>
                      <th>Transaction</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {files.map((file) => (
                      <tr key={file.id} className="table-row">
                        <td>
                          <div className="file-cell">
                            <span className="file-icon">{getFileIcon(file.contentType)}</span>
                            <span className="file-name">{file.originalFilename}</span>
                          </div>
                        </td>
                        <td className="text-sm text-gray-900">{file.contentType}</td>
                        <td className="text-sm text-gray-900">{formatFileSize(file.fileSize)}</td>
                        <td className="text-sm text-gray-900">{formatDate(file.uploadedAt)}</td>
                        <td className="text-sm text-gray-900">{file.transactionId ? 'Linked' : '-'}</td>
                        <td>
                          <div className="action-buttons">
                            <button onClick={() => handleDownload(file)} className="btn btn--icon btn--secondary" title="Download" aria-label="Download">
                              ⬇
                            </button>
                            <button onClick={() => handleDelete(file.id)} className="btn btn--icon btn--danger" title="Delete" aria-label="Delete">
                              🗑
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <div className="pagination">
                <div className="pagination-info">
                  Showing <span className="font-medium">{page * pageSize + 1}</span> to{' '}
                  <span className="font-medium">{Math.min((page + 1) * pageSize, totalElements)}</span>{' '}
                  of <span className="font-medium">{totalElements}</span> results
                </div>
                <div className="flex gap-2">
                  <button onClick={() => setPage(page - 1)} disabled={page === 0} className="btn btn--secondary btn--sm">Previous</button>
                  <button onClick={() => setPage(page + 1)} disabled={page >= totalPages - 1} className="btn btn--primary btn--sm">Next</button>
                </div>
              </div>
            </>
          ) : (
            <p className="empty-state">No documents uploaded yet. Upload your first receipt or invoice above.</p>
          )}
        </div>
      </div>
    </div>
  );
}

function formatDate(dateStr) {
  if (!dateStr) return '-';
  return new Date(dateStr).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

function formatFileSize(bytes) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}