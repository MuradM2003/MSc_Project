import { useState, useEffect, useCallback } from 'react';
import { Typography, Button, Box, Container, Fade, CircularProgress, IconButton, Tooltip, Alert } from '@mui/material';
import { Favorite, Refresh, ArrowBack } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import FilmCard from './FilmCard';
import apiService from '../services/api';

const LikesPage = () => {
  const navigate = useNavigate();
  const { refreshAuth } = useAuth();
  
  const [likes, setLikes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchLikes = useCallback(async () => {
    setLoading(true);
    setError(null);
    
    try {
      const response = await apiService.getLikes();
      console.log('Fetched likes response:', response);
      setLikes(response);
    } catch (err) {
      console.error('Error fetching likes:', err);
      
      if (err.message === 'Authentication required') {
        try {
          await refreshAuth();
          const retryResponse = await apiService.getLikes();
          setLikes(retryResponse);
          setError(null);
          return;
        } catch (retryErr) {
          setError('Authentication failed. Please log in again.');
          navigate('/');
          return;
        }
      }
      
      setError(err.message || 'Failed to fetch likes');
    } finally {
      setLoading(false);
    }
  }, [refreshAuth, navigate]);

  useEffect(() => {
    fetchLikes();
  }, [fetchLikes]);

  const handleUnlike = async (mediaId) => {
    try {
      await apiService.removeLike(mediaId);
      setLikes(prev => prev.filter(like => like.media.tconst !== mediaId));
    } catch (err) {
      console.error('Error removing like:', err);
      setError('Failed to remove like');
    }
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
            Loading your likes...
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
              className="font-black bg-gradient-to-r from-red-400 via-pink-400 to-purple-400 bg-clip-text text-transparent mb-4 sm:mb-6 text-3xl sm:text-4xl md:text-5xl lg:text-6xl tracking-tight"
            >
              My Favorites
            </Typography>
            
            <Typography 
              variant="h6" 
              className="text-gray-300 font-medium mb-6"
            >
              {likes.length} item{likes.length !== 1 ? 's' : ''} you've liked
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
                onClick={fetchLikes}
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

        {likes.length === 0 ? (
          <Fade in timeout={1200}>
            <div className="text-center py-12 sm:py-16">
              <Typography variant="h5" className="text-gray-400 font-semibold mb-4">
                You haven't liked anything yet
              </Typography>
              <Typography variant="body1" className="text-gray-500 mb-6">
                Start liking movies and TV shows from the discovery page to see them here
              </Typography>
              <Button 
                variant="contained" 
                onClick={handleBackToDiscovery}
                className="bg-gradient-to-r from-red-500 to-pink-600 hover:from-red-600 hover:to-pink-700 text-white px-8 py-3 text-lg font-bold transition-all duration-300 hover:scale-105"
                sx={{ textTransform: 'none' }}
              >
                Discover Content
              </Button>
            </div>
          </Fade>
        ) : (
          <Fade in timeout={1200}>
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 sm:gap-6">
              {likes
                .filter(like => like && like.media && like.media.tconst) // Filter out invalid likes
                .map((like, index) => (
                <div key={like.media.tconst} className="w-full h-full relative group">
                  <FilmCard
                    film={like.media}
                    onFavorite={() => {}}
                    onBookmark={() => {}}
                    onInfo={() => {}}
                  />
                  
                  <div className="absolute top-2 right-2 opacity-0 group-hover:opacity-100 transition-opacity duration-300">
                    <Tooltip title="Remove from favorites" arrow>
                      <IconButton
                        onClick={() => handleUnlike(like.media.tconst)}
                        className="bg-gradient-to-r from-red-500 to-pink-500 hover:from-red-600 hover:to-pink-600 text-white shadow-lg hover:shadow-red-500/50 transition-all duration-300 transform hover:scale-110"
                        size="small"
                      >
                        <Favorite />
                      </IconButton>
                    </Tooltip>
                  </div>
                  
                  <div className="absolute bottom-2 left-2 opacity-0 group-hover:opacity-100 transition-opacity duration-300">
                    <div className="bg-gradient-to-r from-red-500 to-pink-500 text-white text-xs font-bold px-2 py-1 rounded-full">
                      Liked {new Date(like.likedAt).toLocaleDateString()}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </Fade>
        )}
      </Container>
    </div>
  );
};

export default LikesPage;
