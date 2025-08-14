import { useState, useEffect, useCallback } from 'react';
import { Typography, Button, Box, Container, Fade, CircularProgress, IconButton, Tooltip, Alert } from '@mui/material';
import { Delete, DragIndicator, Refresh, ArrowBack } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import FilmCard from './FilmCard';
import apiService from '../services/api';

const WatchlistPage = () => {
  const navigate = useNavigate();
  const { refreshAuth } = useAuth();
  
  const [watchlist, setWatchlist] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [etag, setEtag] = useState(null);
  const [draggedItem, setDraggedItem] = useState(null);
  const [dragOverItem, setDragOverItem] = useState(null);

  const fetchWatchlist = useCallback(async () => {
    setLoading(true);
    setError(null);
    
    try {
      const response = await apiService.getWatchlist();
      setWatchlist(response);
      
      const responseHeaders = response.headers;
      if (responseHeaders && responseHeaders.etag) {
        setEtag(responseHeaders.etag);
      }
    } catch (err) {
      console.error('Error fetching watchlist:', err);
      
      if (err.message === 'Authentication required') {
        try {
          await refreshAuth();
          const retryResponse = await apiService.getWatchlist();
          setWatchlist(retryResponse);
          setError(null);
          return;
        } catch (retryErr) {
          setError('Authentication failed. Please log in again.');
          navigate('/');
          return;
        }
      }
      
      setError(err.message || 'Failed to fetch watchlist');
    } finally {
      setLoading(false);
    }
  }, [refreshAuth, navigate]);

  useEffect(() => {
    fetchWatchlist();
  }, [fetchWatchlist]);

  const handleRemoveFromWatchlist = async (mediaId) => {
    try {
      await apiService.removeFromWatchlist(mediaId);
      setWatchlist(prev => prev.filter(item => item.media.tconst !== mediaId));
    } catch (err) {
      console.error('Error removing from watchlist:', err);
      setError('Failed to remove item from watchlist');
    }
  };

  const handleReorderWatchlist = async (newOrder) => {
    try {
      // Update positions in the new order
      const updatedOrder = newOrder.map((item, index) => ({
        ...item,
        position: index + 1
      }));
      
      const orderData = updatedOrder.map((item) => ({
        mediaId: item.media.tconst,
        position: item.position
      }));
      
      console.log('Sending reorder data:', orderData);
      await apiService.reorderWatchlist(orderData, etag);
      
      // Update local state with the new order and positions
      setWatchlist(updatedOrder);
    } catch (err) {
      console.error('Error reordering watchlist:', err);
      setError('Failed to reorder watchlist');
      // Refresh from backend to get the correct state
      fetchWatchlist();
    }
  };

  const handleDragStart = (e, item) => {
    setDraggedItem(item);
    e.dataTransfer.effectAllowed = 'move';
  };

  const handleDragOver = (e, item) => {
    e.preventDefault();
    if (draggedItem && draggedItem.media.tconst !== item.media.tconst) {
      setDragOverItem(item);
    }
  };

  const handleDrop = (e, targetItem) => {
    e.preventDefault();
    if (!draggedItem || draggedItem.media.tconst === targetItem.media.tconst) {
      setDraggedItem(null);
      setDragOverItem(null);
      return;
    }

    const newOrder = [...watchlist];
    const draggedIndex = newOrder.findIndex(item => item.media.tconst === draggedItem.media.tconst);
    const targetIndex = newOrder.findIndex(item => item.media.tconst === targetItem.media.tconst);
    
    newOrder.splice(draggedIndex, 1);
    newOrder.splice(targetIndex, 0, draggedItem);
    
    handleReorderWatchlist(newOrder);
    setDraggedItem(null);
    setDragOverItem(null);
  };

  const handleDragEnd = () => {
    setDraggedItem(null);
    setDragOverItem(null);
  };

  const handleBackToDiscovery = () => {
    navigate('/discovery');
  };

  const handleLogout = () => {
    localStorage.removeItem('googleCredential');
    navigate('/');
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black p-2 sm:p-4 md:p-8 flex items-center justify-center">
        <div className="text-center">
          <CircularProgress size={60} sx={{ color: '#3B82F6' }} />
          <Typography variant="h6" className="text-gray-400 font-semibold mt-4">
            Loading your watchlist...
          </Typography>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black p-2 sm:p-4 md:p-8">
      <Container maxWidth="xl" className="px-2 sm:px-4">
        <Fade in timeout={800}>
          <Box className="text-center mb-8 sm:mb-12">
            <Typography 
              variant="h2" 
              className="font-black bg-gradient-to-r from-blue-400 via-purple-400 to-pink-400 bg-clip-text text-transparent mb-4 sm:mb-6 text-3xl sm:text-4xl md:text-5xl lg:text-6xl tracking-tight"
            >
              My Watchlist
            </Typography>
            
            <Typography 
              variant="h6" 
              className="text-gray-300 font-medium mb-6"
            >
              {watchlist.length} item{watchlist.length !== 1 ? 's' : ''} in your watchlist
            </Typography>

            <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
              <Button 
                variant="outlined" 
                onClick={handleBackToDiscovery}
                className="border-blue-500 text-blue-400 hover:bg-blue-500 hover:text-white px-6 sm:px-8 py-2 sm:py-3 text-base sm:text-lg font-bold transition-all duration-300 hover:scale-105"
                sx={{ borderWidth: '2px' }}
              >
                <ArrowBack className="mr-2" />
                Back to Discovery
              </Button>
              
              <Button 
                variant="outlined" 
                onClick={fetchWatchlist}
                startIcon={<Refresh />}
                className="border-green-500 text-green-400 hover:bg-green-500 hover:text-white px-6 sm:px-8 py-2 sm:py-3 text-base sm:text-lg font-bold transition-all duration-300 hover:scale-105"
                sx={{ borderWidth: '2px' }}
              >
                Refresh
              </Button>
              
              <Button 
                variant="outlined" 
                onClick={handleLogout}
                className="border-red-500 text-red-400 hover:bg-red-500 hover:text-white px-6 sm:px-8 py-2 sm:py-3 text-base sm:text-lg font-bold transition-all duration-300 hover:scale-105"
                sx={{ borderWidth: '2px' }}
              >
                Logout
              </Button>
            </div>
          </Box>
        </Fade>

        {error && (
          <Fade in timeout={300}>
            <Alert severity="error" className="mb-6" onClose={() => setError(null)}>
              {error}
            </Alert>
          </Fade>
        )}

        {watchlist.length === 0 ? (
          <Fade in timeout={1200}>
            <div className="text-center py-12 sm:py-16">
              <Typography variant="h5" className="text-gray-400 font-semibold mb-4">
                Your watchlist is empty
              </Typography>
              <Typography variant="body1" className="text-gray-500 mb-6">
                Start adding movies and TV shows to your watchlist from the discovery page
              </Typography>
              <Button 
                variant="contained" 
                onClick={handleBackToDiscovery}
                className="bg-gradient-to-r from-blue-500 to-purple-600 hover:from-blue-600 hover:to-purple-700 text-white px-8 py-3 text-lg font-bold transition-all duration-300 hover:scale-105"
                sx={{ textTransform: 'none' }}
              >
                Discover Content
              </Button>
            </div>
          </Fade>
        ) : (
          <Fade in timeout={1200}>
            <div className="space-y-4">
              <Typography variant="h6" className="text-gray-300 font-semibold text-center mb-6">
                Drag and drop to reorder your watchlist
              </Typography>
              
              <div className="space-y-4">
                {watchlist
                  .filter(item => item && item.media && item.media.tconst) // Filter out invalid items
                  .map((item, index) => (
                  <div
                    key={item.media.tconst}
                    className={`relative transition-all duration-300 ${
                      draggedItem?.media.tconst === item.media.tconst 
                        ? 'opacity-50 scale-95' 
                        : dragOverItem?.media.tconst === item.media.tconst 
                        ? 'border-l-4 border-blue-500 pl-4' 
                        : ''
                    }`}
                    draggable
                    onDragStart={(e) => handleDragStart(e, item)}
                    onDragOver={(e) => handleDragOver(e, item)}
                    onDrop={(e) => handleDrop(e, item)}
                    onDragEnd={handleDragEnd}
                  >
                    <div className="flex items-center gap-4 bg-gradient-to-r from-gray-800/50 to-gray-700/50 border border-gray-600 rounded-xl p-4 hover:border-purple-500 transition-all duration-300">
                      <div className="flex items-center gap-3">
                        <Tooltip title="Drag to reorder" arrow>
                          <IconButton
                            className="text-gray-400 hover:text-purple-400 cursor-grab active:cursor-grabbing"
                            size="small"
                          >
                            <DragIndicator />
                          </IconButton>
                        </Tooltip>
                        
                        <div className="bg-gradient-to-r from-purple-600 to-pink-600 text-white font-bold rounded-full w-8 h-8 flex items-center justify-center text-sm">
                          {item.position}
                        </div>
                      </div>
                      
                      <div className="flex-1">
                        <FilmCard
                          film={item.media}
                          onFavorite={() => {}}
                          onBookmark={() => {}}
                          onInfo={() => {}}
                        />
                      </div>
                      
                      <div className="flex flex-col items-center gap-2">
                        <Typography variant="caption" className="text-gray-400 text-center">
                          Added
                        </Typography>
                        <Typography variant="caption" className="text-gray-300 font-medium text-center">
                          {new Date(item.addedAt).toLocaleDateString()}
                        </Typography>
                        
                        <Tooltip title="Remove from watchlist" arrow>
                          <IconButton
                            onClick={() => handleRemoveFromWatchlist(item.media.tconst)}
                            className="bg-gradient-to-r from-red-500 to-pink-500 hover:from-red-600 hover:to-pink-600 text-white hover:scale-110 transition-all duration-300"
                            size="small"
                          >
                            <Delete />
                          </IconButton>
                        </Tooltip>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </Fade>
        )}
      </Container>
    </div>
  );
};

export default WatchlistPage;
