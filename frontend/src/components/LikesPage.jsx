import { useState, useEffect, useCallback } from 'react';
import { Typography, Button, Box, Container, Fade, CircularProgress, IconButton, Tooltip, Alert, Modal, Chip } from '@mui/material';
import { Favorite, Refresh, ArrowBack, DeleteOutline, Close } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import FilmCard from './FilmCard';
import apiService from '../services/api';

const FilmDetailsModal = ({ film, open, onClose }) => {
  if (!film) return null;

  const normalizeList = (value) => {
    if (Array.isArray(value)) return value;
    if (!value) return [];
    if (typeof value === 'string') {
      const trimmed = value.trim();
      if ((trimmed.startsWith('[') && trimmed.endsWith(']')) || (trimmed.startsWith('"') && trimmed.endsWith('"'))) {
        try {
          const parsed = JSON.parse(trimmed);
          return Array.isArray(parsed) ? parsed : [parsed];
        } catch (_) {/* ignore */}
      }
      return trimmed.split(/[;,]|\s*,\s*/).map(s => s.trim()).filter(Boolean);
    }
    return [];
  };

  const genreList = normalizeList(film.genres).slice(0, 25);
  const emotionList = normalizeList(film.predictedEmotions || film.emotions).slice(0, 25);

  const getEmotionColor = (emotion) => {
    const colors = {
      joy: 'bg-gradient-to-r from-yellow-400 to-orange-500',
      trust: 'bg-gradient-to-r from-blue-400 to-cyan-500',
      fear: 'bg-gradient-to-r from-gray-400 to-slate-500',
      surprise: 'bg-gradient-to-r from-purple-400 to-indigo-500',
      sadness: 'bg-gradient-to-r from-blue-600 to-indigo-600',
      disgust: 'bg-gradient-to-r from-green-400 to-emerald-500',
      anger: 'bg-gradient-to-r from-red-400 to-pink-500',
      anticipation: 'bg-gradient-to-r from-orange-500 to-red-600'
    };
    return colors[(emotion || '').toLowerCase()] || 'bg-gradient-to-r from-gray-400 to-slate-500';
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      className="flex items-center justify-center p-4"
    >
      <div className="bg-gradient-to-br from-gray-900 via-gray-800 to-black border border-gray-700 rounded-2xl max-w-4xl w-full max-h-[90vh] overflow-y-auto">
        <div className="relative">
          <div className="relative h-96 w-full">
            <img
              src={film.posterUrl}
              alt={film.primaryTitle}
              className="w-full h-full object-contain rounded-t-2xl"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/40 to-transparent" />

            <div className="absolute top-4 right-4 space-y-2">
              <IconButton
                onClick={onClose}
                className="bg-black/70 hover:bg-red-500 text-white backdrop-blur-sm border border-white/30 transition-all duration-300 transform hover:scale-110"
                size="large"
              >
                <Close />
              </IconButton>
            </div>

            <div className="absolute bottom-4 left-4 right-4">
              <div className="flex items-center justify-between">
                <div className="space-y-2">
                  <Typography variant="h3" className="text-white font-bold text-4xl md:text-5xl">
                    {film.primaryTitle}
                  </Typography>
                  <div className="flex items-center space-x-4">
                    <Typography variant="h6" className="text-blue-300 font-bold bg-blue-900/50 px-4 py-2 rounded-lg">
                      {film.year}
                    </Typography>
                    <Typography variant="h6" className="text-purple-300 font-bold bg-purple-900/50 px-4 py-2 rounded-lg capitalize">
                      {film.titleType}
                    </Typography>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div className="p-8 space-y-6">
            {film.plotSummary && (
              <div className="space-y-3">
                <Typography variant="h5" className="text-white font-bold">
                  Plot Summary
                </Typography>
                <Typography variant="body1" className="text-gray-300 leading-relaxed text-lg">
                  {film.plotSummary}
                </Typography>
              </div>
            )}

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {genreList.length > 0 && (
                <div className="space-y-3">
                  <Typography variant="h6" className="text-white font-bold">
                    Genres
                  </Typography>
                  <div className="flex flex-wrap gap-2">
                    {genreList.map((genre, index) => (
                      <Chip
                        key={index}
                        label={genre}
                        size="medium"
                        className="bg-gradient-to-r from-blue-600 to-blue-700 text-white border border-blue-500/50 font-semibold text-base"
                      />
                    ))}
                  </div>
                </div>
              )}

              {emotionList.length > 0 && (
                <div className="space-y-3">
                  <Typography variant="h6" className="text-white font-bold">
                    Predicted Emotions
                  </Typography>
                  <div className="flex flex-wrap gap-2">
                    {emotionList.map((emotion, index) => (
                      <Chip
                        key={index}
                        label={emotion}
                        size="medium"
                        className={`${getEmotionColor(emotion)} text-white border border-white/30 font-semibold capitalize text-base`}
                      />
                    ))}
                  </div>
                </div>
              )}
            </div>

            {film.numVotes && (
              <div className="pt-4 border-t border-gray-700">
                <Typography variant="h6" className="text-white font-bold mb-3">
                  Votes
                </Typography>
                <div className="flex items-center justify-center">
                  <div className="flex items-center space-x-3">
                    <div className="w-3 h-3 bg-yellow-400 rounded-full"></div>
                    <Typography variant="h4" className="text-white font-bold">
                      {film.numVotes.toLocaleString()}
                    </Typography>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </Modal>
  );
};

const LikesPage = () => {
  const navigate = useNavigate();
  const { refreshAuth } = useAuth();
  
  const [likes, setLikes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [selectedFilm, setSelectedFilm] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);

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

  const handleInfo = (film) => {
    setSelectedFilm(film);
    setModalOpen(true);
  };

  const handleCloseModal = () => {
    setModalOpen(false);
    setSelectedFilm(null);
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
                Start liking movies and TV shows  to see them here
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
                <div key={like.media.tconst} className="w-full h-full group">
                  <div className="relative">
                    <FilmCard
                      film={like.media}
                      onFavorite={() => {}}
                      onBookmark={() => {}}
                      onInfo={handleInfo}
                      isLiked={true}
                      hideActions={true}
                    />

                    <div className="absolute top-2 right-2 opacity-0 group-hover:opacity-100 transition-opacity duration-300">
                      <Tooltip 
                        title="Remove from list" 
                        arrow
                        slotProps={{
                          tooltip: {
                            sx: {
                              background: 'linear-gradient(90deg, rgba(244,63,94,0.95), rgba(236,72,153,0.95))',
                              color: '#fff',
                              fontWeight: 700,
                              letterSpacing: '0.02em',
                              borderRadius: '10px',
                              border: '1px solid rgba(255,255,255,0.25)',
                              boxShadow: '0 10px 25px rgba(244,63,94,0.35)'
                            }
                          }
                        }}
                      >
                        <Button
                          onClick={() => handleUnlike(like.media.tconst)}
                          startIcon={<DeleteOutline />}
                          className="rounded-full bg-gradient-to-r from-rose-600 to-pink-600 hover:from-rose-700 hover:to-pink-700 text-white shadow-lg hover:shadow-rose-500/40 backdrop-blur-sm border border-white/20 transition-all duration-300 transform hover:scale-105"
                          size="small"
                          variant="contained"
                          sx={{ textTransform: 'none', paddingLeft: '10px', paddingRight: '12px', minHeight: '32px' }}
                        >
                          <span className="bg-clip-text text-transparent bg-gradient-to-r from-white to-slate-100 drop-shadow-sm">Remove from list</span>
                        </Button>
                      </Tooltip>
                    </div>
                  </div>

                  <div className="mt-2">
                    <div className="inline-block bg-gradient-to-r from-red-500 to-pink-500 text-white text-xs font-bold px-2 py-1 rounded-full">
                      Liked {new Date(like.likedAt).toLocaleDateString()}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </Fade>
        )}
        <FilmDetailsModal
          film={selectedFilm}
          open={modalOpen}
          onClose={handleCloseModal}
        />
      </Container>
    </div>
  );
};

export default LikesPage;
