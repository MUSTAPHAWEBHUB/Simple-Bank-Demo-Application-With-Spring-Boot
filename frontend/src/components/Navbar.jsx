import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LogOut, User, Landmark } from 'lucide-react';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const isSuperAdmin = user?.roles?.includes('ROLE_SUPER_ADMIN');

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (!user) return null;

  return (
    <nav className="bg-white border-b border-gray-200 sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          <div className="flex items-center">
            <Link to="/dashboard" className="flex items-center gap-2">
              <div className="bg-blue-600 p-1.5 rounded-lg text-white">
                <Landmark size={20} />
              </div>
              <span className="text-xl font-bold text-gray-900 tracking-tight">BANK APP</span>
            </Link>
          </div>
          <div className="flex items-center gap-6">
            {isSuperAdmin && (
              <Link to="/admin" className="text-sm font-medium text-blue-600 hover:text-blue-700">
                Admin
              </Link>
            )}
            <div className="flex items-center gap-2 text-gray-700">
              <User size={18} />
              <span className="text-sm font-medium">{user.firstname} {user.lastname}</span>
            </div>
            <button
              onClick={handleLogout}
              className="flex items-center gap-2 text-gray-500 hover:text-red-600 transition-colors text-sm font-medium"
            >
              <LogOut size={18} />
              <span>Logout</span>
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
