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
    <header className="sticky top-0 z-50 bg-gradient-to-br from-slate-900 via-blue-950 to-black shadow-lg border-b border-slate-800">
      <div className="max-w-screen-2xl mx-auto px-2 sm:px-4 lg:px-6">
        <div className="flex justify-between items-center h-16">
          <div className="flex items-center space-x-4">
            <Typography 
              variant="h5" 
              className="font-bold bg-gradient-to-r from-blue-400 to-purple-400 bg-clip-text text-transparent"
            >
              Emotion Film Finder
            </Typography>
          </div>

          <nav className="flex items-center space-x-3">
            <Button
              variant={location.pathname === '/emotion-detection' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/emotion-detection')}
              className={`${
                location.pathname === '/emotion-detection'
                  ? 'bg-gradient-to-r from-sky-500 to-indigo-500 text-white shadow-md'
                  : 'text-slate-300 hover:text-white hover:bg-slate-800/60 border border-slate-700/50 backdrop-blur-sm'
              } px-4 py-2 rounded-full transition-all duration-300 font-bold tracking-wide hover:scale-105 hover:-translate-y-0.5 hover:shadow-lg hover:shadow-sky-500/30 focus-visible:ring-2 focus-visible:ring-sky-400/60 focus-visible:outline-none`}
              sx={{ fontWeight: 800 }}
            >
              Emotion Detection
            </Button>
            
            <Button
              variant={location.pathname === '/recommendations' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/recommendations')}
              className={`${
                location.pathname === '/recommendations'
                  ? 'bg-gradient-to-r from-sky-500 to-indigo-500 text-white shadow-md'
                  : 'text-slate-300 hover:text-white hover:bg-slate-800/60 border border-slate-700/50 backdrop-blur-sm'
              } px-4 py-2 rounded-full transition-all duration-300 font-bold tracking-wide hover:scale-105 hover:-translate-y-0.5 hover:shadow-lg hover:shadow-sky-500/30 focus-visible:ring-2 focus-visible:ring-sky-400/60 focus-visible:outline-none`}
              sx={{ fontWeight: 800 }}
            >
              Recommendations
            </Button>
            
            <Button
              variant={location.pathname === '/discovery' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/discovery')}
              className={`${
                location.pathname === '/discovery'
                  ? 'bg-gradient-to-r from-sky-500 to-indigo-500 text-white shadow-md'
                  : 'text-slate-300 hover:text-white hover:bg-slate-800/60 border border-slate-700/50 backdrop-blur-sm'
              } px-4 py-2 rounded-full transition-all duration-300 font-bold tracking-wide hover:scale-105 hover:-translate-y-0.5 hover:shadow-lg hover:shadow-sky-500/30 focus-visible:ring-2 focus-visible:ring-sky-400/60 focus-visible:outline-none`}
              sx={{ fontWeight: 800 }}
            >
              Discovery
            </Button>
            
            <Button
              variant={location.pathname === '/watchlist' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/watchlist')}
              className={`${
                location.pathname === '/watchlist'
                  ? 'bg-gradient-to-r from-sky-500 to-indigo-500 text-white shadow-md'
                  : 'text-slate-300 hover:text-white hover:bg-slate-800/60 border border-slate-700/50 backdrop-blur-sm'
              } px-4 py-2 rounded-full transition-all duration-300 font-bold tracking-wide hover:scale-105 hover:-translate-y-0.5 hover:shadow-lg hover:shadow-sky-500/30 focus-visible:ring-2 focus-visible:ring-sky-400/60 focus-visible:outline-none`}
              sx={{ fontWeight: 800 }}
            >
              Watchlist
            </Button>
            
            <Button
              variant={location.pathname === '/likes' ? 'contained' : 'text'}
              onClick={() => handleNavigation('/likes')}
              className={`${
                location.pathname === '/likes'
                  ? 'bg-gradient-to-r from-sky-500 to-indigo-500 text-white shadow-md'
                  : 'text-slate-300 hover:text-white hover:bg-slate-800/60 border border-slate-700/50 backdrop-blur-sm'
              } px-4 py-2 rounded-full transition-all duration-300 font-bold tracking-wide hover:scale-105 hover:-translate-y-0.5 hover:shadow-lg hover:shadow-sky-500/30 focus-visible:ring-2 focus-visible:ring-sky-400/60 focus-visible:outline-none`}
              sx={{ fontWeight: 800 }}
            >
              Favorites
            </Button>
          </nav>

          <div className="flex items-center space-x-4">
            <div className="text-right">
              <Typography 
                variant="body1" 
                className="font-extrabold bg-gradient-to-r from-sky-200 to-fuchsia-200 bg-clip-text text-transparent leading-tight drop-shadow"
                sx={{ fontWeight: 900 }}
              >
                {user.username || 'User'}
              </Typography>
              <Typography 
                variant="body2" 
                className="text-slate-300 text-[11px] sm:text-xs font-semibold tracking-wider bg-slate-800/50 border border-slate-700/50 rounded-full px-2 py-0.5 inline-block"
              >
                {user.email}
              </Typography>
            </div>
            
            <Avatar className="bg-gradient-to-r from-sky-500 to-indigo-600 text-white ring-2 ring-cyan-300/60 shadow-lg w-10 h-10 md:w-11 md:h-11">
              {(user.username || 'U').charAt(0).toUpperCase()}
            </Avatar>
            
            <Button
              variant="outlined"
              onClick={handleLogout}
              className="rounded-full border-rose-400/70 text-rose-300 hover:bg-rose-500/20 hover:border-rose-300/90 px-4 py-2 font-bold shadow-md hover:shadow-rose-500/30 backdrop-blur-sm transition-all hover:scale-105 hover:-translate-y-0.5 focus-visible:ring-2 focus-visible:ring-rose-400/60 focus-visible:outline-none"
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
