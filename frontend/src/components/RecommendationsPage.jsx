import { useState, useEffect, useMemo, useCallback } from 'react';
import { Typography, Button, Box, Container, Chip, Fade, Modal, IconButton, FormControl, FormGroup, FormControlLabel, Checkbox, Slider, Divider, Tooltip, Badge, TextField, Pagination, CircularProgress } from '@mui/material';
import { Close, Favorite, Bookmark, Refresh, Logout as LogoutIcon, Psychology } from '@mui/icons-material';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useEmotion } from '../contexts/EmotionContext';
import { useAuth } from '../contexts/AuthContext';
import FilmCard from './FilmCard';
import apiService from '../services/api';

const FilmDetailsModal = ({ film, open, onClose, onFavorite, onBookmark, isLiked = false, isInWatchlist = false }) => {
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
        } catch (_) { /* ignore parse errors */ }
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
                
                {/* Like and Watchlist buttons removed from modal - use FilmCard buttons instead */}
              </div>
            </div>
          </div>

          <div className="p-8 space-y-6">
            {film.plotSummary && (
              <div className="space-y-3">
                <Typography variant="h5" className="bg-gradient-to-r from-violet-300 via-fuchsia-300 to-rose-300 bg-clip-text text-transparent font-extrabold tracking-tight">
                  Plot Summary
                </Typography>
                <Typography variant="body1" className="text-gray-200 leading-relaxed text-[1.05rem] bg-gradient-to-br from-slate-900/40 to-slate-800/20 border border-white/10 rounded-xl p-4 shadow-inner">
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

const RecommendationsPage = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { currentEmotion } = useEmotion();
  const { refreshAuth } = useAuth();
  
  // API state
  const [films, setFilms] = useState([]);
  const [similarTasteFilms, setSimilarTasteFilms] = useState([]);
  const [likes, setLikes] = useState([]);
  const [watchlist, setWatchlist] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(0);
  const [totalItems, setTotalItems] = useState(0);
  
  // UI state
  const [selectedFilm, setSelectedFilm] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  
  // Filters state
  const GENRES = [
    'Action','Adventure','Animation','Comedy','Crime','Documentary','Drama','Family','Fantasy','History','Horror','Music','Mystery','Romance','Science Fiction','Thriller','TV Movie','War','Western'
  ];
  const EMOTIONS = ['joy','trust','fear','surprise','sadness','disgust','anger','anticipation'];
  const CURRENT_YEAR_RANGE = [2000, 2025];
  const [selectedGenres, setSelectedGenres] = useState([]);
  const [selectedEmotions, setSelectedEmotions] = useState([]);
  const [yearRange, setYearRange] = useState(CURRENT_YEAR_RANGE);
  const [votesRange, setVotesRange] = useState([0, 4000000]);
  const [searchQuery, setSearchQuery] = useState('');

  // Get emotion from URL query parameter
  const urlEmotion = searchParams.get('emotion');
  
  // Debug logging
  console.log('RecommendationsPage render - urlEmotion:', urlEmotion, 'currentEmotion:', currentEmotion, 'loading:', loading);

  // Guard: Don't render anything if no emotion is detected and we're not loading
  if (!urlEmotion && !currentEmotion && !loading) {
    console.log('Guard triggered - no emotion detected');
    return (
      <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black p-2 sm:p-4 md:p-8 flex items-center justify-center">
        <div className="text-center">
          <Typography variant="h4" className="text-gray-400 mb-4">
            No emotion detected
          </Typography>
          <Button 
            variant="outlined" 
            onClick={() => navigate('/emotion-detection')}
            className="border-blue-500 text-blue-400 hover:bg-blue-500 hover:text-white"
          >
            Go to Emotion Detection
          </Button>
        </div>
      </div>
    );
  }

  // Add custom scrollbar styles
  useEffect(() => {
    const style = document.createElement('style');
    style.textContent = `
      .custom-scrollbar::-webkit-scrollbar {
        width: 6px;
      }
      .custom-scrollbar::-webkit-scrollbar-track {
        background: rgba(30, 41, 59, 0.3);
        border-radius: 3px;
      }
      .custom-scrollbar::-webkit-scrollbar-thumb {
        background: rgba(99, 102, 241, 0.6);
        border-radius: 3px;
      }
      .custom-scrollbar::-webkit-scrollbar-thumb:hover {
        background: rgba(99, 102, 241, 0.8);
      }
    `;
    document.head.appendChild(style);
    
    return () => {
      document.head.removeChild(style);
    };
  }, []);

  // Fetch recommendations from API
  const fetchRecommendations = useCallback(async (page = 1, forceRefresh = false) => {
    if (forceRefresh) {
      setCurrentPage(1);
      page = 1;
    }
    
    setLoading(true);
    setError(null);
    
    try {
      const params = {
        page: page,
        genres: selectedGenres,
        years: yearRange[0] === CURRENT_YEAR_RANGE[0] && yearRange[1] === CURRENT_YEAR_RANGE[1] ? [] : [yearRange[0], yearRange[1]],
        moods: selectedEmotions,
        minVotes: votesRange[0] === 0 ? null : votesRange[0],
        maxVotes: votesRange[1] === 4000000 ? null : votesRange[1]
      };

      console.log('Fetching recommendations with params:', params);
      const response = await apiService.getRecommendations(params);
      
      setFilms(response);
      setCurrentPage(page);
      
      // Calculate total pages (backend returns 10 items per page, max 500 total)
      const totalItemsCount = Math.min(500, response.length > 0 ? 500 : 0);
      setTotalItems(totalItemsCount);
      setTotalPages(Math.ceil(totalItemsCount / 10));
      
      console.log(`Fetched ${response.length} films for page ${page}`);
    } catch (err) {
      console.error('Error fetching recommendations:', err);
      
      if (err.message === 'Authentication required') {
        console.log('Authentication error, attempting to refresh auth...');
        try {
          await refreshAuth();
          // Retry the request after refreshing auth
          const retryResponse = await apiService.getRecommendations(params);
          setFilms(retryResponse);
          setCurrentPage(page);
          const totalItemsCount = Math.min(500, retryResponse.length > 0 ? 500 : 0);
          setTotalItems(totalItemsCount);
          setTotalPages(Math.ceil(totalItemsCount / 10));
          setError(null);
          return;
        } catch (retryErr) {
          console.error('Retry failed:', retryErr);
          setError('Authentication failed. Please log in again.');
          navigate('/');
          return;
        }
      }
      
      setError(err.message || 'Failed to fetch recommendations');
      setFilms([]);
    } finally {
      setLoading(false);
    }
  }, [selectedGenres, selectedEmotions, yearRange, votesRange, refreshAuth, navigate]);

  // Fetch similar taste recommendations
  const fetchSimilarTasteRecommendations = useCallback(async () => {
    try {
      const response = await apiService.getSimilarTasteRecommendations();
      const uniqueFilms = Array.isArray(response)
        ? response.filter((film, index, self) => {
            const key = film && film.tconst;
            if (!key) return false;
            return index === self.findIndex(f => f && f.tconst === key);
          })
        : [];
      setSimilarTasteFilms(uniqueFilms);
    } catch (err) {
      console.error('Error fetching similar taste recommendations:', err);
      setSimilarTasteFilms([]);
    }
  }, []);

  // Fetch user's likes and watchlist
  const fetchUserData = useCallback(async () => {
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
  }, []);

  // Fetch user data when component mounts
  useEffect(() => {
    fetchUserData();
  }, [fetchUserData]);

  // Fetch similar taste recommendations when component mounts
  useEffect(() => {
    fetchSimilarTasteRecommendations();
  }, [fetchSimilarTasteRecommendations]);

  // Set detected emotion when page loads and fetch recommendations
  useEffect(() => {
    // Only proceed if there's an emotion from detection page
    if (urlEmotion) {
      console.log('Setting emotion from URL:', urlEmotion);
      setSelectedEmotions([urlEmotion]);
      setLoading(true);
    } else if (currentEmotion) {
      console.log('Setting detected emotion on page load:', currentEmotion);
      setSelectedEmotions([currentEmotion.toLowerCase()]);
      setLoading(true);
    } else {
      // No emotion detected - redirect back to detection page
      console.log('No emotion detected - redirecting to detection page');
      navigate('/emotion-detection');
    }
  }, [urlEmotion, currentEmotion, navigate]);

  // Fetch recommendations when filters change
  useEffect(() => {
    if (selectedEmotions.length > 0 || selectedGenres.length > 0 || yearRange[0] !== CURRENT_YEAR_RANGE[0] || yearRange[1] !== CURRENT_YEAR_RANGE[1] || votesRange[0] !== 0 || votesRange[1] !== 4000000) {
      console.log('Fetching recommendations with filters:', { selectedEmotions, selectedGenres, yearRange, votesRange });
      fetchRecommendations(1, true);
    }
  }, [selectedGenres, selectedEmotions, yearRange, votesRange]);

  // Handle page change
  const handlePageChange = (event, newPage) => {
    setCurrentPage(newPage);
    fetchRecommendations(newPage);
  };

  // Force refresh function
  const handleRefresh = () => {
    fetchRecommendations(1, true);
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

  // Filter handlers
  const toggleGenre = (genre) => {
    setSelectedGenres(prev => prev.includes(genre) ? prev.filter(g => g !== genre) : [...prev, genre]);
  };

  const toggleEmotion = (emotion) => {
    setSelectedEmotions(prev => prev.includes(emotion) ? prev.filter(e => e !== emotion) : [...prev, emotion]);
  };

  const handleYearRangeChange = (_, newValue) => {
    setYearRange(newValue);
  };

  const handleVotesRangeChange = (_, newValue) => {
    setVotesRange(newValue);
  };

  const clearFilters = () => {
    setSelectedGenres([]);
    setSelectedEmotions([]);
    setYearRange(CURRENT_YEAR_RANGE);
    setVotesRange([0, 4000000]);
    setSearchQuery('');
  };

  // Filter films based on search query (client-side filtering for better UX)
  const filteredFilms = useMemo(() => {
    if (!searchQuery.trim()) return films;
    
    return films.filter(film => {
      const title = (film.primaryTitle || '').toLowerCase();
      return title.includes(searchQuery.toLowerCase().trim());
    });
  }, [films, searchQuery]);

  const handleBackToDetection = () => {
    navigate('/emotion-detection');
  };

  const handleLogout = () => {
    localStorage.removeItem('googleCredential');
    navigate('/');
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black p-2 sm:p-4 md:p-8">
      <Container maxWidth="xl" className="px-2 sm:px-4">
        <Fade in timeout={800}>
          <Box className="text-center mb-8 sm:mb-12">
            <Typography 
              variant="h2" 
              className="font-black bg-gradient-to-r from-sky-300 via-fuchsia-300 to-rose-300 bg-clip-text text-transparent mb-4 sm:mb-6 text-3xl sm:text-4xl md:text-5xl lg:text-6xl tracking-tight drop-shadow-lg"
            >
              Film Recommendations
            </Typography>
            
            {/* Filters Section */}
            <Fade in timeout={900}>
              <div className="mx-auto max-w-7xl space-y-6">
                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5 gap-4">
                  {/* Search Panel */}
                  <div className="sm:col-span-2 lg:col-span-1 bg-gradient-to-br from-cyan-900/60 via-cyan-800/50 to-slate-900/60 border border-cyan-500/40 hover:border-cyan-400 transition-colors rounded-xl p-4 shadow-lg shadow-cyan-900/40">
                    <Typography variant="subtitle1" className="text-cyan-300 font-extrabold mb-2 tracking-wide drop-shadow">Search</Typography>
                    <TextField
                      fullWidth
                      variant="outlined"
                      size="small"
                      placeholder="Search by title..."
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      InputProps={{
                        style: { color: '#E2E8F0', fontWeight: 600 },
                      }}
                      sx={{
                        '& .MuiOutlinedInput-root': {
                          background: 'rgba(0,0,0,0.3)',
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
                          color: '#94A3B8', 
                          fontWeight: 500,
                          opacity: 1
                        }
                      }}
                    />
                    {searchQuery && (
                      <div className="mt-2 inline-flex items-center gap-2 text-[11px] text-cyan-200 bg-cyan-900/20 border border-cyan-400/20 rounded-full px-2 py-1 shadow-sm">
                        <span className="w-1.5 h-1.5 rounded-full bg-cyan-300" />
                        Searching for: "{searchQuery}"
                      </div>
                    )}
                  </div>
                  {/* Genres Filter */}
                  <div className="sm:col-span-2 lg:col-span-1 bg-gradient-to-br from-indigo-900/70 via-indigo-800/60 to-slate-900/60 border border-indigo-500/40 hover:border-indigo-400 transition-colors rounded-xl p-4 shadow-lg shadow-indigo-900/40">
                    <div className="flex items-center justify-between mb-3">
                      <Typography variant="subtitle1" className="text-blue-300 font-extrabold tracking-wide drop-shadow">Genres</Typography>
                      <Badge color="secondary" badgeContent={selectedGenres.length} sx={{'& .MuiBadge-badge':{background:'#6366F1', fontWeight:700}}} />
                    </div>
                    <div className="flex flex-wrap gap-2 max-h-32 overflow-y-auto pr-1 custom-scrollbar">
                      {GENRES.map(g => (
                        <Chip 
                          key={g} 
                          label={g} 
                          size="small" 
                          clickable 
                          onClick={() => toggleGenre(g)} 
                          className={`text-xs font-bold tracking-wide border ${selectedGenres.includes(g) ? 'bg-gradient-to-r from-indigo-500 to-fuchsia-600 text-white border-white/30 shadow-lg shadow-fuchsia-600/30' : 'bg-slate-700/70 text-slate-200 border-slate-500/40 hover:bg-slate-600/80 hover:border-indigo-400/60'}`}
                          sx={{
                            '& .MuiChip-label': {
                              color: selectedGenres.includes(g) ? '#ffffff' : '#e2e8f0',
                              fontWeight: 'bold',
                            }
                          }}
                        />
                      ))}
                    </div>
                  </div>
                  {/* Emotions Filter */}
                  <div className="bg-gradient-to-br from-fuchsia-900/60 via-pink-800/50 to-slate-900/60 border border-pink-500/40 hover:border-pink-400 transition-colors rounded-xl p-4 shadow-lg shadow-pink-900/40">
                    <div className="flex items-center justify-between mb-3">
                      <Typography variant="subtitle1" className="text-pink-300 font-extrabold tracking-wide drop-shadow">Emotions</Typography>
                      <Badge color="secondary" badgeContent={selectedEmotions.length} sx={{'& .MuiBadge-badge':{background:'#D946EF', fontWeight:700}}} />
                    </div>
                    {currentEmotion && (
                      <div className="mb-3 p-2 bg-pink-600/20 border border-pink-400/30 rounded-lg">
                        <Typography variant="caption" className="text-pink-200 font-medium">
                          Detected emotion: <span className="text-white font-bold capitalize">{currentEmotion}</span>
                        </Typography>
                      </div>
                    )}
                    <div className="grid grid-cols-2 gap-2">
                      {EMOTIONS.map(e => (
                        <Chip 
                          key={e} 
                          label={e} 
                          size="small" 
                          onClick={() => toggleEmotion(e)} 
                          clickable 
                          className={`capitalize text-xs font-bold tracking-wide border ${selectedEmotions.includes(e) ? 'bg-gradient-to-r from-pink-500 via-fuchsia-500 to-rose-500 text-white border-white/30 shadow-lg shadow-pink-500/40' : 'bg-slate-700/70 text-slate-200 border-slate-500/40 hover:bg-pink-600/40 hover:border-pink-400/70'}`}
                          sx={{
                            '& .MuiChip-label': {
                              color: selectedEmotions.includes(e) ? '#ffffff' : '#e2e8f0',
                              fontWeight: 'bold',
                            }
                          }}
                        />
                      ))}
                    </div>
                  </div>
                  {/* Year Range */}
                  <div className="bg-gradient-to-br from-emerald-900/60 via-emerald-800/50 to-slate-900/60 border border-emerald-500/40 hover:border-emerald-400 transition-colors rounded-xl p-4 shadow-lg shadow-emerald-900/40">
                    <Typography variant="subtitle1" className="text-emerald-300 font-extrabold mb-2 tracking-wide drop-shadow">Years</Typography>
                    <Slider value={yearRange} onChange={handleYearRangeChange} min={CURRENT_YEAR_RANGE[0]} max={CURRENT_YEAR_RANGE[1]} valueLabelDisplay="auto" sx={{color:'#10B981', '& .MuiSlider-thumb':{boxShadow:'0 0 0 6px rgba(16,185,129,0.3)'}, '& .MuiSlider-track':{border:0}}} />
                    <div className="flex justify-between text-[10px] text-gray-400 -mt-1">
                      <span>{yearRange[0]}</span><span>{yearRange[1]}</span>
                    </div>
                  </div>
                  {/* Votes Range */}
                  <div className="bg-gradient-to-br from-amber-900/60 via-amber-800/50 to-slate-900/60 border border-amber-500/40 hover:border-amber-400 transition-colors rounded-xl p-4 shadow-lg shadow-amber-900/40">
                    <Typography variant="subtitle1" className="text-yellow-300 font-extrabold mb-2 tracking-wide drop-shadow">Votes</Typography>
                    <Slider value={votesRange} onChange={handleVotesRangeChange} min={0} max={4000000} step={50000} valueLabelDisplay="auto" sx={{color:'#FBBF24', '& .MuiSlider-thumb':{boxShadow:'0 0 0 6px rgba(251,191,36,0.3)'}, '& .MuiSlider-track':{border:0}}} />
                    <div className="flex justify-between text-[10px] text-gray-400 -mt-1">
                      <span>{votesRange[0].toLocaleString()}</span><span>{votesRange[1].toLocaleString()}</span>
                    </div>
                  </div>
                </div>
                <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
                  <div className="flex flex-col gap-3 w-full sm:w-auto">
                    <div className="flex flex-wrap gap-2 items-center">
                      <Tooltip 
                        title="Clear filters"
                        slotProps={{
                          tooltip: {
                            sx: {
                              bgcolor: 'linear-gradient(90deg, rgba(15,23,42,0.95), rgba(51,65,85,0.95))',
                              color: '#e2e8f0',
                              fontWeight: 700,
                              letterSpacing: '0.02em',
                              borderRadius: '10px',
                              border: '1px solid rgba(148,163,184,0.35)',
                              boxShadow: '0 10px 25px rgba(148,163,184,0.25)'
                            }
                          }
                        }}
                      >
                        <Button 
                          variant="outlined" 
                          size="small" 
                          onClick={clearFilters}
                          startIcon={<Close />}
                          className="rounded-full border-slate-400/50 text-slate-200 hover:bg-slate-700/40 hover:border-slate-300/70 backdrop-blur-sm shadow-md hover:shadow-lg transition-all"
                          sx={{textTransform:'none', fontWeight:'bold'}}
                        >
                          <span className="bg-gradient-to-r from-slate-200 to-slate-100 bg-clip-text text-transparent">Clear Filters</span>
                        </Button>
                      </Tooltip>
                      <Tooltip 
                        title="Refresh picks"
                        slotProps={{
                          tooltip: {
                            sx: {
                              bgcolor: 'linear-gradient(90deg, rgba(6,78,59,0.95), rgba(16,185,129,0.85))',
                              color: '#ecfdf5',
                              fontWeight: 700,
                              letterSpacing: '0.02em',
                              borderRadius: '10px',
                              border: '1px solid rgba(16,185,129,0.35)',
                              boxShadow: '0 10px 25px rgba(16,185,129,0.25)'
                            }
                          }
                        }}
                      >
                        <Button 
                          variant="outlined" 
                          size="small" 
                          onClick={handleRefresh}
                          startIcon={<Refresh />}
                          className="rounded-full border-emerald-400/60 text-emerald-300 hover:bg-emerald-500/20 hover:border-emerald-300/80 shadow-md hover:shadow-emerald-500/30 transition-all"
                          sx={{textTransform:'none', fontWeight:'bold'}}
                        >
                          <span className="bg-gradient-to-r from-emerald-200 to-teal-100 bg-clip-text text-transparent">Refresh Picks</span>
                        </Button>
                      </Tooltip>
                    </div>
                    
                    {/* Selected Filters Display */}
                    {(selectedGenres.length > 0 || selectedEmotions.length > 0) && (
                      <div className="flex flex-wrap gap-2 items-center">
                        <Typography variant="caption" className="mr-2 inline-flex items-center gap-2 text-[11px] uppercase tracking-wider text-slate-200 bg-slate-800/50 border border-slate-600/40 rounded-full px-2 py-1">
                          <span className="w-1.5 h-1.5 rounded-full bg-slate-300" />
                          Applied Filters
                        </Typography>
                        {selectedGenres.map(g => (
                          <Chip 
                            key={g} 
                            size="small" 
                            label={g} 
                            onDelete={() => toggleGenre(g)} 
                            className="bg-gradient-to-r from-indigo-600 to-indigo-700 text-white border border-indigo-400/50 shadow-lg shadow-indigo-600/30 hover:shadow-indigo-600/50 transition-all duration-200" 
                            deleteIcon={<Close className="text-white text-sm" />}
                          />
                        ))}
                        {selectedEmotions.map(e => (
                          <Chip 
                            key={e} 
                            size="small" 
                            label={e} 
                            onDelete={() => toggleEmotion(e)} 
                            className="bg-gradient-to-r from-pink-600 to-pink-700 text-white border border-pink-400/50 shadow-lg shadow-pink-600/30 hover:shadow-pink-600/50 transition-all duration-200 capitalize" 
                            deleteIcon={<Close className="text-white text-sm" />}
                          />
                        ))}
                      </div>
                    )}
                  </div>
                  <Typography variant="subtitle2" className="text-gray-300 font-medium text-center sm:text-right w-full sm:w-auto">
                    <span className="inline-flex items-center gap-2 bg-slate-800/40 border border-slate-600/40 rounded-full px-3 py-1">
                      <span className="w-1.5 h-1.5 rounded-full bg-purple-300" />
                      Showing <span className="text-white font-bold">{filteredFilms.length}</span> curated pick{filteredFilms.length !== 1 && 's'} of {totalItems}
                    </span>
                  </Typography>
                </div>
              </div>
            </Fade>
          </Box>
        </Fade>

        {/* Loading State */}
        {loading && (
          <Fade in timeout={300}>
            <div className="text-center py-12 sm:py-16">
              <CircularProgress size={60} sx={{ color: '#3B82F6' }} />
              <Typography variant="h6" className="text-gray-400 font-semibold mt-4">
                Loading fresh recommendations...
              </Typography>
            </div>
          </Fade>
        )}

        {/* Error State */}
        {error && !loading && (
          <Fade in timeout={300}>
            <div className="text-center py-12 sm:py-16">
              <Typography variant="h6" className="text-red-400 font-semibold mb-4">
                {error}
              </Typography>
              <Button 
                variant="outlined" 
                onClick={handleRefresh}
                className="border-red-500 text-red-400 hover:bg-red-500 hover:text-white"
                sx={{textTransform:'none', fontWeight:'bold'}}
              >
                Try Again
              </Button>
            </div>
          </Fade>
        )}

        {/* Similar Taste Recommendations */}
        {!loading && !error && similarTasteFilms.length > 0 && (
          <Fade in timeout={1200}>
            <div className="mb-8 sm:mb-12">
              <Typography 
                variant="h4" 
                className="text-center font-extrabold bg-gradient-to-r from-emerald-300 via-teal-300 to-cyan-400 bg-clip-text text-transparent mb-6 tracking-tight drop-shadow-md"
              >
                Liked by People with Similar Taste
              </Typography>
              <br/>
              
              <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 sm:gap-6">
                {similarTasteFilms
                  .filter(film => film && film.tconst) // Filter out null/undefined films
                  .map((film, index) => {
                    const isLiked = likes.some(like => like.media.tconst === film.tconst);
                    const isInWatchlist = watchlist.some(item => item.media.tconst === film.tconst);
                    
                    return (
                      <div key={film.tconst || index} className="w-full h-full">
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
            </div>
          </Fade>
        )}

        {/* Results */}
        {!loading && !error && (
          <Fade in timeout={1200}>
            <div className="mb-8 sm:mb-12">
              <Typography 
                variant="h4" 
                className="text-center font-extrabold bg-gradient-to-r from-violet-300 via-purple-300 to-sky-300 bg-clip-text text-transparent mb-6 tracking-tight drop-shadow-md"
              >
                Matched Picks for You
              </Typography>
              <br/>
              
              <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 sm:gap-6">
                {filteredFilms
                  .filter(film => film && film.tconst) // Filter out null/undefined films
                  .map((film, index) => {
                    const isLiked = likes.some(like => like.media.tconst === film.tconst);
                    const isInWatchlist = watchlist.some(item => item.media.tconst === film.tconst);
                    
                    return (
                      <div key={film.tconst || index} className="w-full h-full">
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
              {(filteredFilms.length === 0) && (
                <div className="text-center py-12 sm:py-16">
                  <Typography variant="h6" className="text-gray-400 font-semibold">No films match the current filters.</Typography>
                </div>
              )}
            </div>
          </Fade>
        )}

        {/* Pagination */}
        {!loading && !error && totalPages > 1 && (
          <Fade in timeout={1400}>
            <div className="flex justify-center mb-6 sm:mb-8">
              <Pagination
                count={totalPages}
                page={currentPage}
                onChange={handlePageChange}
                color="primary"
                size="large"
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
            </div>
          </Fade>
        )}

        <Fade in timeout={1400}>
          <Box className="text-center space-y-4 sm:space-y-6">
            <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
              <Button 
                variant="outlined" 
                onClick={handleBackToDetection}
                startIcon={<Psychology />}
                className="rounded-full border-sky-400/70 text-sky-300 hover:bg-sky-500/20 hover:border-sky-300/90 px-6 sm:px-8 py-2 sm:py-3 text-base sm:text-lg font-bold transition-all duration-300 hover:scale-105 w-full sm:w-auto shadow-md hover:shadow-sky-500/30 backdrop-blur-sm"
                sx={{
                  borderWidth: '2px',
                  '&:hover': {
                    borderWidth: '3px',
                  }
                }}
              >
                Detect Emotions Again
              </Button>
              
              <Button 
                variant="outlined" 
                onClick={handleLogout}
                startIcon={<LogoutIcon />}
                className="rounded-full border-rose-400/70 text-rose-300 hover:bg-rose-500/20 hover:border-rose-300/90 px-6 sm:px-8 py-2 sm:py-3 text-base sm:text-lg font-bold transition-all duration-300 hover:scale-105 w-full sm:w-auto shadow-md hover:shadow-rose-500/30 backdrop-blur-sm"
                sx={{
                  borderWidth: '2px',
                  '&:hover': {
                    borderWidth: '3px',
                  }
                }}
              >
                Logout
              </Button>
            </div>
          </Box>
        </Fade>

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

export default RecommendationsPage;
