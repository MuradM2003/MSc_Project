import React, { useState, useEffect } from 'react';
import { 
  Container, 
  TextField, 
  Typography, 
  Grid, 
  Box, 
  InputAdornment,
  IconButton,
  Paper,
  Alert,
  Pagination,
  CircularProgress,
  Modal,
  Chip
} from '@mui/material';
import { Search, Clear, Close, Favorite } from '@mui/icons-material';
import FilmCard from './FilmCard';
import { apiService } from '../services/api';

const FilmDetailsModal = ({ film, open, onClose, onFavorite, onBookmark, isLiked = false, isInWatchlist = false }) => {
  if (!film) return null;

  // Normalize possibly stringified JSON or delimited strings; also support 'emotions' field name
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
    return colors[emotion.toLowerCase()] || 'bg-gradient-to-r from-gray-400 to-slate-500';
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
                
                <div className="flex space-x-3">
                  {/* Bookmark button removed */}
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

const DiscoveryPage = () => {
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [selectedFilm, setSelectedFilm] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [likes, setLikes] = useState([]);
  const [watchlist, setWatchlist] = useState([]);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(searchQuery);
      setPage(1);
    }, 500);

    return () => clearTimeout(timer);
  }, [searchQuery]);

  useEffect(() => {
    if (debouncedQuery.trim()) {
      performSearch();
    } else {
      setSearchResults([]);
      setTotalPages(1);
    }
  }, [debouncedQuery, page]);

  // Fetch user's likes and watchlist
  useEffect(() => {
    const fetchUserData = async () => {
      try {
        const [likesResponse, watchlistResponse] = await Promise.all([
          apiService.getLikes(),
          apiService.getWatchlist()
        ]);
        setLikes(likesResponse);
        setWatchlist(watchlistResponse);
      } catch (err) {
        console.error('Error fetching user data:', err);
        setLikes([]);
        setWatchlist([]);
      }
    };

    fetchUserData();
  }, []);

  const performSearch = async () => {
    if (!debouncedQuery.trim()) return;

    setLoading(true);
    setError('');

    try {
      const results = await apiService.searchMedia(debouncedQuery, page, 20);
      setSearchResults(results);
      setTotalPages(Math.ceil(results.length / 20) || 1);
    } catch (err) {
      setError(err.message || 'Failed to search media');
      setSearchResults([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSearchChange = (event) => {
    setSearchQuery(event.target.value);
  };

  const handleClearSearch = () => {
    setSearchQuery('');
    setSearchResults([]);
    setTotalPages(1);
    setPage(1);
  };

  const handlePageChange = (event, value) => {
    setPage(value);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleFavorite = async (film) => {
    try {
      const isLiked = likes.some(like => like.media.tconst === film.tconst);
      
      if (isLiked) {
        await apiService.removeLike(film.tconst);
        // Refresh likes from backend to ensure consistency
        const updatedLikes = await apiService.getLikes();
        setLikes(updatedLikes);
      } else {
        await apiService.addLike(film.tconst);
        // Refresh likes from backend to ensure consistency
        const updatedLikes = await apiService.getLikes();
        setLikes(updatedLikes);
      }
    } catch (err) {
      console.error('Error handling favorite:', err);
      setError('Failed to update favorite status');
    }
  };

  const handleBookmark = async (film) => {
    try {
      const isInWatchlist = watchlist.some(item => item.media.tconst === film.tconst);
      
      if (isInWatchlist) {
        await apiService.removeFromWatchlist(film.tconst);
        // Refresh watchlist from backend to ensure consistency
        const updatedWatchlist = await apiService.getWatchlist();
        setWatchlist(updatedWatchlist);
      } else {
        await apiService.addToWatchlist(film.tconst);
        // Refresh watchlist from backend to ensure consistency
        const updatedWatchlist = await apiService.getWatchlist();
        setWatchlist(updatedWatchlist);
      }
    } catch (err) {
      console.error('Error handling bookmark:', err);
      setError('Failed to update watchlist status');
    }
  };

  const handleInfo = (film) => {
    setSelectedFilm(film);
    setModalOpen(true);
  };

  const handleCloseModal = () => {
    setModalOpen(false);
    setSelectedFilm(null);
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black p-2 sm:p-4 md:p-8">
      <Container maxWidth="xl" className="px-2 sm:px-4">
        <Box className="text-center mb-8 sm:mb-12">
          <Typography 
            variant="h2" 
            className="font-black bg-gradient-to-r from-blue-400 via-purple-400 to-pink-400 bg-clip-text text-transparent mb-4 sm:mb-6 text-3xl sm:text-4xl md:text-5xl lg:text-6xl tracking-tight"
          >
            Discover Media
          </Typography>
          <Typography 
            variant="h6" 
            className="text-center text-gray-300 mb-8"
          >
            Search through our extensive database of films, TV shows, and more
          </Typography>
        </Box>

        <div className="mb-8">
          <TextField
            fullWidth
            variant="outlined"
            placeholder="Search for movies, TV shows, documentaries..."
            value={searchQuery}
            onChange={handleSearchChange}
            InputProps={{
              startAdornment: (
                <InputAdornment position="start">
                  <Search className="text-cyan-300" />
                </InputAdornment>
              ),
              endAdornment: searchQuery && (
                <InputAdornment position="end">
                  <IconButton onClick={handleClearSearch} size="small" className="text-cyan-300 hover:text-cyan-100">
                    <Clear />
                  </IconButton>
                </InputAdornment>
              ),
              style: { color: '#E2E8F0', fontWeight: 600 },
            }}
            sx={{
              '& .MuiOutlinedInput-root': {
                background: 'rgba(15, 23, 42, 0.8)',
                borderRadius: '0.75rem',
                '& fieldset': { borderColor: 'rgba(34,211,238,0.35)' },
                '&:hover fieldset': { borderColor: 'rgba(34,211,238,0.55)' },
                '&.Mui-focused fieldset': { borderColor: 'rgba(34,211,238,0.9)', boxShadow: '0 0 0 3px rgba(34,211,238,0.25)' }
              },
              '& input': { 
                color: '#E2E8F0',
                fontWeight: 600
              },
              '& input::placeholder': { 
                color: '#E2E8F0', 
                fontWeight: 700,
                opacity: 0.8
              }
            }}
            className="mb-4"
          />
          
          {searchQuery && !debouncedQuery && (
            <Typography variant="body2" className="text-cyan-300/80 text-center">
              Type to search...
            </Typography>
          )}
        </div>

        {error && (
          <Alert severity="error" className="mb-6 bg-red-900/60 border border-red-500/40 text-red-200">
            {error}
          </Alert>
        )}

        {loading && (
          <Box className="flex justify-center items-center py-12">
            <CircularProgress size={60} sx={{ color: '#3B82F6' }} />
          </Box>
        )}

        {!loading && searchResults.length > 0 && (
          <>
            <Box className="mb-6">
              <Typography variant="h6" className="text-gray-200 mb-2">
                Found {searchResults.length} results for "{debouncedQuery}"
              </Typography>
            </Box>

            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 sm:gap-6 mb-8">
              {searchResults
                .filter(film => film && film.tconst) // Filter out null/undefined films
                .map((film) => {
                  const isLiked = likes.some(like => like.media.tconst === film.tconst);
                  const isInWatchlist = watchlist.some(item => item.media.tconst === film.tconst);
                  
                  return (
                    <div key={film.tconst} className="w-full h-full">
                      <FilmCard
                        film={film}
                        onFavorite={handleFavorite}
                        onBookmark={handleBookmark}
                        onInfo={handleInfo}
                        isLiked={isLiked}
                        isInWatchlist={isInWatchlist}
                      />
                    </div>
                  );
                })}
            </div>

            {totalPages > 1 && (
              <Box className="flex justify-center">
                <Pagination
                  count={totalPages}
                  page={page}
                  onChange={handlePageChange}
                  color="primary"
                  size="large"
                  showFirstButton
                  showLastButton
                  sx={{
                    '& .MuiPaginationItem-root': {
                      color: '#E2E8F0',
                      fontWeight: 'bold',
                      fontSize: '1rem',
                      '&.Mui-selected': {
                        backgroundColor: '#3B82F6',
                        color: 'white',
                        '&:hover': {
                          backgroundColor: '#2563EB',
                        }
                      },
                      '&:hover': {
                        backgroundColor: 'rgba(59, 130, 246, 0.1)',
                      }
                    }
                  }}
                />
              </Box>
            )}
          </>
        )}

        {!loading && debouncedQuery && searchResults.length === 0 && (
          <Box className="text-center py-12">
            <Typography variant="h6" className="text-gray-300 mb-2">
              No results found for "{debouncedQuery}"
            </Typography>
            <Typography variant="body1" className="text-gray-400">
              Try adjusting your search terms or browse our recommendations instead
            </Typography>
          </Box>
        )}

        {!debouncedQuery && !loading && (
          <Box className="text-center py-12">
            <Typography variant="h6" className="text-gray-300 mb-2">
              Start searching to discover amazing content
            </Typography>
            <Typography variant="body1" className="text-gray-400">
              Enter a title to begin your journey
            </Typography>
          </Box>
        )}

        <FilmDetailsModal
          film={selectedFilm}
          open={modalOpen}
          onClose={handleCloseModal}
          onFavorite={handleFavorite}
          onBookmark={handleBookmark}
          isLiked={selectedFilm ? likes.some(like => like.media.tconst === selectedFilm.tconst) : false}
          isInWatchlist={selectedFilm ? watchlist.some(item => item.media.tconst === selectedFilm.tconst) : false}
        />
      </Container>
    </div>
  );
};

export default DiscoveryPage;
