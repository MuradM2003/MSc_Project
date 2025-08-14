import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { Button, Typography, Avatar } from '@mui/material';

const Header = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const handleNavigation = (path) => {
    navigate(path);
  };

  const handleLogout = () => {
    logout();
  };

  if (!user) return null;

  return (
    <header className="bg-gradient-to-r from-slate-800 to-slate-900 shadow-lg border-b border-slate-700">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          <div className="flex items-center space-x-4">
            <Typography 
              variant="h5" 
              className="font-bold bg-gradient-to-r from-blue-400 to-purple-400 bg-clip-text text-transparent"
            >
              Emotion Film Finder
            </Typography>
          </div>

          <nav className="flex items-center space-x-4">
            <Button
              variant={location.pathname === '/emotion-detection' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/emotion-detection')}
              className={`${
                location.pathname === '/emotion-detection'
                  ? 'bg-blue-600 hover:bg-blue-700 text-white'
                  : 'text-gray-300 hover:text-white hover:bg-slate-700'
              } px-4 py-2 rounded-md transition-colors`}
            >
              Emotion Detection
            </Button>
            
            <Button
              variant={location.pathname === '/recommendations' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/recommendations')}
              className={`${
                location.pathname === '/recommendations'
                  ? 'bg-blue-600 hover:bg-blue-700 text-white'
                  : 'text-gray-300 hover:text-white hover:bg-slate-700'
              } px-4 py-2 rounded-md transition-colors`}
            >
              Recommendations
            </Button>
            
            <Button
              variant={location.pathname === '/discovery' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/discovery')}
              className={`${
                location.pathname === '/discovery'
                  ? 'bg-blue-600 hover:bg-blue-700 text-white'
                  : 'text-gray-300 hover:text-white hover:bg-slate-700'
              } px-4 py-2 rounded-md transition-colors`}
            >
              Discovery
            </Button>
            
            <Button
              variant={location.pathname === '/watchlist' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/watchlist')}
              className={`${
                location.pathname === '/watchlist'
                  ? 'bg-blue-600 hover:bg-blue-700 text-white'
                  : 'text-gray-300 hover:text-white hover:bg-slate-700'
              } px-4 py-2 rounded-md transition-colors`}
            >
              Watchlist
            </Button>
            
            <Button
              variant={location.pathname === '/likes' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/likes')}
              className={`${
                location.pathname === '/likes'
                  ? 'bg-blue-600 hover:bg-blue-700 text-white'
                  : 'text-gray-300 hover:text-white hover:bg-slate-700'
              } px-4 py-2 rounded-md transition-colors`}
            >
              Favorites
            </Button>
          </nav>

          <div className="flex items-center space-x-4">
            <div className="text-right">
              <Typography variant="body1" className="text-white font-medium">
                {user.username || 'User'}
              </Typography>
              <Typography variant="body2" className="text-gray-300 text-sm">
                {user.email}
              </Typography>
            </div>
            
            <Avatar className="bg-blue-600 text-white">
              {(user.username || 'U').charAt(0).toUpperCase()}
            </Avatar>
            
            <Button
              variant="outlined"
              onClick={handleLogout}
              className="border-red-500 text-red-400 hover:bg-red-500 hover:text-white px-4 py-2"
            >
              Logout
            </Button>
          </div>
        </div>
      </div>
    </header>
  );
};

export default Header;
