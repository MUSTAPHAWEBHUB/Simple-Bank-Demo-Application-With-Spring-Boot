import React, { useState } from 'react';
import api from '../api/axios';
import { X, Trash2, Copy } from 'lucide-react';

const CardDetailsModal = ({ isOpen, onClose, card, onDeleted }) => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showFullNumber, setShowFullNumber] = useState(false);

  if (!isOpen || !card) return null;

  const maskedNumber = () => {
    const last4 = card.last4 || card.cardNumber?.slice(-4) || '0000';
    return `**** **** **** ${last4}`;
  };

  const copyToClipboard = async (value) => {
    try {
      await navigator.clipboard.writeText(value);
    } catch (e) {
    }
  };

  const handleDelete = async () => {
    const last4 = card.last4 || card.cardNumber?.slice(-4) || '';
    const ok = window.confirm(`Delete this card (**** ${last4})?`);
    if (!ok) return;
    setLoading(true);
    setError('');
    try {
      await api.delete(`/cards/${card.cardid}`);
      onDeleted();
      onClose();
    } catch (err) {
      const msg = err.response?.data?.message || err.response?.data?.error || err.message;
      setError(msg || 'Failed to delete card');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-[100] p-4">
      <div className="bg-white rounded-2xl w-full max-w-md shadow-2xl">
        <div className="flex justify-between items-center p-6 border-b">
          <h3 className="text-xl font-bold text-gray-800">Card Details</h3>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600 transition-colors">
            <X size={24} />
          </button>
        </div>

        <div className="p-6 space-y-4">
          {error && (
            <div className="bg-red-50 text-red-600 p-3 rounded-lg text-sm border border-red-100">
              {error}
            </div>
          )}

          <div className="bg-gray-50 border border-gray-200 rounded-xl p-4 space-y-2">
            <Row label="Card ID" value={card.cardid} onCopy={() => copyToClipboard(card.cardid)} />
            <Row
              label="Card Number"
              value={showFullNumber ? card.cardNumber : maskedNumber()}
              onCopy={() => copyToClipboard(card.cardNumber)}
            />
            <div className="flex justify-end">
              <button
                onClick={() => setShowFullNumber((v) => !v)}
                className="text-sm font-semibold text-blue-600 hover:text-blue-700"
              >
                {showFullNumber ? 'Hide number' : 'Show number'}
              </button>
            </div>
            <Row label="Holder" value={card.cardHolder} />
            <Row label="Issued" value={String(card.iss)} />
            <Row label="Expires" value={String(card.exp)} />
            <Row label="Balance" value={Number(card.balance || 0).toLocaleString()} />
          </div>

          <button
            onClick={handleDelete}
            disabled={loading}
            className="w-full bg-red-600 hover:bg-red-700 text-white font-bold py-4 rounded-xl shadow-lg shadow-red-200 transition-all flex items-center justify-center gap-2 disabled:opacity-50"
          >
            <Trash2 size={18} />
            {loading ? 'Deleting...' : 'Delete Card'}
          </button>
        </div>
      </div>
    </div>
  );
};

const Row = ({ label, value, onCopy }) => (
  <div className="flex items-center justify-between gap-3">
    <div className="text-xs text-gray-500">{label}</div>
    <div className="flex items-center gap-2 min-w-0">
      <div className="text-sm font-semibold text-gray-900 truncate max-w-[240px]">{value}</div>
      {onCopy && (
        <button
          onClick={onCopy}
          className="p-1 rounded-md border border-gray-200 text-gray-600 hover:bg-gray-100"
          title="Copy"
        >
          <Copy size={14} />
        </button>
      )}
    </div>
  </div>
);

export default CardDetailsModal;
