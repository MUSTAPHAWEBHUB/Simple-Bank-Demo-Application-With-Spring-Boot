import React, { useEffect, useState } from 'react';
import api from '../api/axios';
import { useAuth } from '../context/AuthContext';
import TransferModal from '../components/TransferModal';
import CreateAccountModal from '../components/CreateAccountModal';
import CreateCardModal from '../components/CreateCardModal';
import DepositModal from '../components/DepositModal';
import CardTopUpModal from '../components/CardTopUpModal';
import CardPaymentModal from '../components/CardPaymentModal';
import CardDetailsModal from '../components/CardDetailsModal';
import { 
  Wallet, 
  CreditCard, 
  ArrowUpRight, 
  ArrowDownLeft, 
  Plus, 
  RefreshCw,
  History,
  Send,
  ArrowDownCircle,
  ShoppingCart
} from 'lucide-react';

const Dashboard = () => {
  const { user } = useAuth();
  const [accounts, setAccounts] = useState([]);
  const [cards, setCards] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  
  const [isTransferModalOpen, setIsTransferModalOpen] = useState(false);
  const [isAccountModalOpen, setIsAccountModalOpen] = useState(false);
  const [isCardModalOpen, setIsCardModalOpen] = useState(false);
  const [isDepositModalOpen, setIsDepositModalOpen] = useState(false);
  const [isCardTopUpOpen, setIsCardTopUpOpen] = useState(false);
  const [isCardPaymentOpen, setIsCardPaymentOpen] = useState(false);
  const [isCardDetailsOpen, setIsCardDetailsOpen] = useState(false);
  const [selectedCard, setSelectedCard] = useState(null);
  const [showAllTransactions, setShowAllTransactions] = useState(false);

  const fetchData = async () => {
    try {
      const [accRes, cardRes, transRes] = await Promise.all([
        api.get('/accounts'),
        api.get('/cards'),
        api.get('/transactions/user')
      ]);
      setAccounts(accRes.data);
      setCards(cardRes.data);
      setTransactions(transRes.data);
    } catch (err) {
      console.error('Error fetching dashboard data', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  if (loading) return <div className="p-8 text-center">Loading...</div>;

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-8">
      <header className="flex justify-between items-center">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Welcome, {user?.firstname}</h1>
          <p className="text-gray-500">Here's what's happening with your accounts today.</p>
        </div>
        <div className="flex gap-3">
          <button 
            onClick={() => setIsDepositModalOpen(true)}
            className="flex items-center gap-2 bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-lg font-medium transition-all shadow-lg shadow-green-100"
          >
            <ArrowDownCircle size={18} />
            Deposit
          </button>
          <button 
            onClick={() => setIsTransferModalOpen(true)}
            className="flex items-center gap-2 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg font-medium transition-all shadow-lg shadow-blue-100"
          >
            <Send size={18} />
            Transfer
          </button>
          <button 
            onClick={fetchData}
            className="p-2 text-gray-600 hover:bg-gray-100 rounded-full transition-colors border border-gray-200"
          >
            <RefreshCw size={20} />
          </button>
        </div>
      </header>

      {/* Accounts Section */}
      <section>
        <div className="flex justify-between items-center mb-4">
          <h2 className="text-xl font-semibold flex items-center gap-2">
            <Wallet className="text-blue-600" /> My Accounts
          </h2>
          <button
            onClick={() => setIsAccountModalOpen(true)}
            className="text-blue-600 text-sm font-medium hover:underline flex items-center gap-1"
          >
            <Plus size={16} /> Open New Account
          </button>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {accounts.map(account => (
            <div key={account.accountId} className="bg-white p-6 rounded-xl shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
              <div className="flex justify-between items-start mb-4">
                <span className="text-xs font-bold uppercase tracking-wider text-gray-400">{account.label}</span>
                <span className="bg-green-100 text-green-700 text-xs px-2 py-1 rounded-full font-medium">Active</span>
              </div>
              <div className="text-2xl font-bold text-gray-900 mb-1">
                {account.symbol} {account.balance.toLocaleString()}
              </div>
              <div className="text-sm text-gray-500 font-mono">{account.accountNumber}</div>
            </div>
          ))}
          {accounts.length === 0 && (
            <div className="col-span-full py-8 text-center bg-gray-50 rounded-xl border-2 border-dashed border-gray-200 text-gray-500">
              No accounts found. Create your first account to get started.
            </div>
          )}
        </div>
      </section>

      {/* Cards & Transactions Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Cards Section */}
        <div className="lg:col-span-1 space-y-4">
          <div className="flex justify-between items-center">
            <h2 className="text-xl font-semibold flex items-center gap-2">
              <CreditCard className="text-purple-600" /> My Cards
            </h2>
            <button
              onClick={() => setIsCardModalOpen(true)}
              disabled={cards.length >= 2}
              className="text-purple-600 text-sm font-medium hover:underline flex items-center gap-1 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <Plus size={16} /> New Card
            </button>
          </div>
          {cards.length >= 2 && (
            <div className="text-xs text-gray-500">
              You reached the maximum allowed cards (2). Delete a card to create a new one.
            </div>
          )}
          <div className="space-y-4">
            {cards.map(card => (
              <div key={card.cardid} className="bg-gradient-to-br from-gray-800 to-gray-900 text-white p-6 rounded-2xl shadow-lg relative overflow-hidden">
                <div className="relative z-10">
                  <div className="flex justify-between items-start mb-8">
                    <div className="w-10 h-8 bg-yellow-400/80 rounded-md"></div>
                    <span className="text-xs font-medium opacity-70">DEBIT</span>
                  </div>
                  <div className="text-xl font-medium tracking-widest mb-4">
                    **** **** **** {(card.last4 || card.cardNumber?.slice(-4))}
                  </div>
                  <div className="flex justify-between items-end">
                    <div>
                      <div className="text-[10px] uppercase opacity-50 mb-1">Card Holder</div>
                      <div className="text-sm font-medium uppercase tracking-wider">{card.cardHolder}</div>
                    </div>
                    <div>
                      <div className="text-[10px] uppercase opacity-50 mb-1">Expires</div>
                      <div className="text-sm font-medium">{card.exp}</div>
                    </div>
                  </div>
                  <div className="mt-5 flex items-center justify-between">
                    <div>
                      <div className="text-[10px] uppercase opacity-50 mb-1">Balance</div>
                      <div className="text-lg font-bold">{Number(card.balance || 0).toLocaleString()}</div>
                    </div>
                    <div className="flex gap-2">
                      <button
                        onClick={() => { setSelectedCard(card); setIsCardDetailsOpen(true); }}
                        className="px-3 py-2 rounded-lg bg-white/10 hover:bg-white/20 text-sm font-semibold"
                      >
                        Details
                      </button>
                      <button
                        onClick={() => { setSelectedCard(card); setIsCardTopUpOpen(true); }}
                        className="px-3 py-2 rounded-lg bg-white/10 hover:bg-white/20 text-sm font-semibold"
                      >
                        Top-up
                      </button>
                      <button
                        onClick={() => { setSelectedCard(card); setIsCardPaymentOpen(true); }}
                        className="px-3 py-2 rounded-lg bg-red-500/70 hover:bg-red-500/90 text-sm font-semibold flex items-center gap-2"
                      >
                        <ShoppingCart size={16} />
                        Pay
                      </button>
                    </div>
                  </div>
                </div>
                {/* Decoration circles */}
                <div className="absolute -right-4 -top-4 w-24 h-24 bg-white/5 rounded-full"></div>
                <div className="absolute -left-4 -bottom-4 w-32 h-32 bg-white/5 rounded-full"></div>
              </div>
            ))}
            {cards.length === 0 && (
              <div className="py-8 text-center bg-gray-50 rounded-xl border-2 border-dashed border-gray-200 text-gray-500">
                No cards found.
              </div>
            )}
          </div>
        </div>

        {/* Transactions Section */}
        <div className="lg:col-span-2 space-y-4">
          <div className="flex justify-between items-center">
            <h2 className="text-xl font-semibold flex items-center gap-2">
              <History className="text-orange-600" /> Recent Transactions
            </h2>
            <button
              onClick={() => setShowAllTransactions((prev) => !prev)}
              className="text-orange-600 text-sm font-medium hover:underline"
            >
              {showAllTransactions ? 'Show Less' : 'View All'}
            </button>
          </div>
          <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
            <div className="divide-y divide-gray-100">
              {(showAllTransactions ? transactions : transactions.slice(0, 5)).map(tx => (
                <div key={tx.txid} className="p-4 flex items-center justify-between hover:bg-gray-50 transition-colors">
                  <div className="flex items-center gap-4">
                    <div className={`p-2 rounded-full ${tx.type === 'DEPOSIT' || tx.type === 'CREDIT' ? 'bg-green-100 text-green-600' : 'bg-red-100 text-red-600'}`}>
                      {tx.type === 'DEPOSIT' || tx.type === 'CREDIT' ? <ArrowDownLeft size={18} /> : <ArrowUpRight size={18} />}
                    </div>
                    <div>
                      <div className="font-medium text-gray-900">{tx.type}</div>
                      <div className="text-xs text-gray-500">{new Date(tx.createdAt).toLocaleDateString()}</div>
                    </div>
                  </div>
                  <div className={`font-bold ${tx.type === 'DEPOSIT' || tx.type === 'CREDIT' ? 'text-green-600' : 'text-red-600'}`}>
                    {tx.type === 'DEPOSIT' || tx.type === 'CREDIT' ? '+' : '-'}{Number(tx.amount).toLocaleString()}
                  </div>
                </div>
              ))}
              {transactions.length === 0 && (
                <div className="p-8 text-center text-gray-500">No transactions yet.</div>
              )}
            </div>
          </div>
        </div>
      </div>

      <TransferModal 
        isOpen={isTransferModalOpen} 
        onClose={() => setIsTransferModalOpen(false)} 
        accounts={accounts}
        onSuccess={fetchData}
      />
      <CreateAccountModal 
        isOpen={isAccountModalOpen} 
        onClose={() => setIsAccountModalOpen(false)} 
        onSuccess={fetchData}
      />
      <CreateCardModal 
        isOpen={isCardModalOpen} 
        onClose={() => setIsCardModalOpen(false)} 
        onSuccess={fetchData}
      />
      <DepositModal 
        isOpen={isDepositModalOpen} 
        onClose={() => setIsDepositModalOpen(false)} 
        accounts={accounts}
        onSuccess={fetchData}
      />
      <CardTopUpModal
        isOpen={isCardTopUpOpen}
        onClose={() => { setIsCardTopUpOpen(false); setSelectedCard(null); }}
        card={selectedCard}
        onSuccess={fetchData}
      />
      <CardPaymentModal
        isOpen={isCardPaymentOpen}
        onClose={() => { setIsCardPaymentOpen(false); setSelectedCard(null); }}
        card={selectedCard}
        onSuccess={fetchData}
      />
      <CardDetailsModal
        isOpen={isCardDetailsOpen}
        onClose={() => { setIsCardDetailsOpen(false); setSelectedCard(null); }}
        card={selectedCard}
        onDeleted={fetchData}
      />
    </div>
  );
};

export default Dashboard;
