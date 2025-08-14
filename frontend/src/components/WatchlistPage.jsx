import React, { useState, useEffect, useCallback } from 'react';
import { Typography, Button, Container, CircularProgress, Alert, Tooltip, Modal, IconButton, Chip } from '@mui/material';
import { Refresh, ArrowBack, DeleteOutline, Close, DragIndicator } from '@mui/icons-material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import FilmCard from './FilmCard';
import apiService from '../services/api';
import {
  DndContext,
  closestCenter,
  KeyboardSensor,
  PointerSensor,
  useSensor,
  useSensors,
} from '@dnd-kit/core';
import {
  arrayMove,
  SortableContext,
  sortableKeyboardCoordinates,
  rectSortingStrategy,
} from '@dnd-kit/sortable';
import {
  useSortable,
} from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';

// Modal for film details (adapted from LikesPage)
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

// Sortable Watchlist Item Component
const SortableWatchlistItem = ({ item, onRemove, onInfo, isLiked }) => {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
    isDragging,
  } = useSortable({ id: item.media.tconst });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
  };

  const film = item.media;

  return (
    <div
      ref={setNodeRef}
      style={style}
      className={`w-full h-full group transition-all duration-200 ${
        isDragging 
          ? 'shadow-2xl scale-105 rotate-2 z-50' 
          : 'hover:scale-105'
      }`}
    >
      <div className="relative">
        <FilmCard
          film={film}
          onInfo={onInfo}
          hideActions={true}
          isLiked={isLiked}
          isInWatchlist={true}
        />
        
        {/* Remove Button */}
        <div className="absolute top-2 right-2 opacity-0 group-hover:opacity-100 transition-opacity duration-300">
          <Tooltip 
            title="Remove from watchlist" 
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
              onClick={() => onRemove(film.tconst)}
              startIcon={<DeleteOutline />}
              className="rounded-full bg-gradient-to-r from-blue-500 to-purple-500 hover:from-red-500 hover:to-red-600 text-white shadow-lg hover:shadow-red-500/40 backdrop-blur-sm border border-blue-400/30 hover:border-red-400/30 transition-all duration-300 transform hover:scale-105"
              size="small"
              variant="contained"
              sx={{ textTransform: 'none', paddingLeft: '10px', paddingRight: '12px', minHeight: '32px' }}
            >
              <span className="bg-clip-text text-transparent bg-gradient-to-r from-white to-slate-100 drop-shadow-sm">Remove from watchlist</span>
            </Button>
          </Tooltip>
        </div>
        
        {/* Drag Handle */}
        <div 
          {...attributes}
          {...listeners}
          className="absolute top-2 left-2 opacity-0 group-hover:opacity-100 transition-opacity duration-300 cursor-grab active:cursor-grabbing"
        >
          <Tooltip 
            title="Drag to reorder" 
            arrow
            slotProps={{
              tooltip: {
                sx: {
                  background: 'linear-gradient(90deg, rgba(59,130,246,0.95), rgba(147,51,234,0.95))',
                  color: '#fff',
                  fontWeight: 700,
                  letterSpacing: '0.02em',
                  borderRadius: '10px',
                  border: '1px solid rgba(255,255,255,0.25)',
                  boxShadow: '0 10px 25px rgba(59,130,246,0.35)'
                }
              }
            }}
          >
            <div className="w-8 h-8 bg-gradient-to-r from-blue-500 to-purple-500 rounded-full flex items-center justify-center shadow-lg border border-white/20">
              <DragIndicator className="text-white text-sm" />
            </div>
          </Tooltip>
        </div>
      </div>
      
      <div className="mt-2">
        <div className="inline-block bg-gradient-to-r from-blue-500 to-purple-500 text-white text-xs font-bold px-2 py-1 rounded-full">
          Added {new Date(item.addedAt).toLocaleDateString()}
        </div>
      </div>
    </div>
  );
};

const WatchlistPage = () => {
  const navigate = useNavigate();
  const { refreshAuth } = useAuth();
  
  const [watchlist, setWatchlist] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [likes, setLikes] = useState([]);
  const [etag, setEtag] = useState(null);
  const [selectedFilm, setSelectedFilm] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);

  // Drag and drop sensors
  const sensors = useSensors(
    useSensor(PointerSensor),
    useSensor(KeyboardSensor, {
      coordinateGetter: sortableKeyboardCoordinates,
    })
  );

  const fetchWatchlist = useCallback(async () => {
    setLoading(true);
    setError(null);
    
    try {
      const [{ items, etag: nextEtag }, likesResponse] = await Promise.all([
        apiService.getWatchlistWithETag(),
        apiService.getLikes()
      ]);
      setWatchlist(Array.isArray(items) ? items : []);
      setLikes(Array.isArray(likesResponse) ? likesResponse : []);
      setEtag(nextEtag || null);
    } catch (err) {
      console.error('Error fetching watchlist:', err);
      
      if (err.message === 'Authentication required') {
        try {
          await refreshAuth();
          const [{ items: retryItems, etag: retryEtag }, retryLikes] = await Promise.all([
            apiService.getWatchlistWithETag(),
            apiService.getLikes()
          ]);
          setWatchlist(Array.isArray(retryItems) ? retryItems : []);
          setLikes(Array.isArray(retryLikes) ? retryLikes : []);
          setEtag(retryEtag || null);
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
      const { etag: nextEtag } = await apiService.removeFromWatchlist(mediaId);
      setEtag(nextEtag || null);
      await fetchWatchlist();
    } catch (err) {
      console.error('Error removing from watchlist:', err);
      setError('Failed to remove item from watchlist');
    }
  };

  const handleDragEnd = async (event) => {
    console.log('Drag end event:', event);
    const { active, over } = event;

    if (active.id !== over.id) {
      console.log('Reordering from', active.id, 'to', over.id);
      const oldIndex = watchlist.findIndex(item => item.media.tconst === active.id);
      const newIndex = watchlist.findIndex(item => item.media.tconst === over.id);
      console.log('Indices:', oldIndex, '->', newIndex);

      try {
        // Create new order array
        const newOrder = arrayMove(watchlist, oldIndex, newIndex);
        console.log('New order created:', newOrder.map(item => item.media.tconst));

        // Update local state immediately for better UX
        setWatchlist(newOrder);

        // Update positions
        const updatedOrder = newOrder.map((item, index) => ({
          mediaId: item.media.tconst,
          position: index + 1
        }));
        console.log('Updated order for backend:', updatedOrder);

        // Send reorder request to backend (don't block UI)
        try {
          const result = await apiService.reorderWatchlist(updatedOrder, etag);
          
          if (result.error) {
            console.warn('Reorder had issues:', result.message);
            // Don't show error to user, just log it
            // The UI is already updated, so user experience is smooth
          } else {
            // Success - update etag
            setEtag(result.etag || null);
            console.log('Reorder successful, new etag:', result.etag);
          }
        } catch (backendErr) {
          console.error('Backend reorder failed, but UI updated:', backendErr);
          // Don't show error to user, just log it
          // The UI is already updated, so user experience is smooth
        }
      } catch (err) {
        console.error('Error reordering watchlist:', err);
        // Don't logout user for reorder failures
        setError('Failed to save reorder. Your changes are still visible.');
      }
    } else {
      console.log('No reordering needed, same position');
    }
  };

  const handleFavorite = async (film) => {
    try {
      const isLiked = likes.some(like => like.media.tconst === film.tconst);
      if (isLiked) {
        await apiService.removeLike(film.tconst);
      } else {
        await apiService.addLike(film.tconst);
      }
      const refreshedLikes = await apiService.getLikes();
      setLikes(Array.isArray(refreshedLikes) ? refreshedLikes : []);
    } catch (err) {
      console.error('Error toggling favorite:', err);
      setError('Failed to update favorite');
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
        <div className="text-center mb-8 sm:mb-12">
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
        </div>

        {error && (
          <div className="mb-6">
            <Alert severity="error" className="mb-6" onClose={() => setError(null)}>
              {error}
            </Alert>
          </div>
        )}

        {watchlist.length === 0 ? (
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
        ) : (
          <>
            <Typography 
              variant="h4" 
              className="text-center font-extrabold bg-gradient-to-r from-violet-300 via-purple-300 to-sky-300 bg-clip-text text-transparent mb-6 tracking-tight drop-shadow-md"
            >
              Your Saved Titles
            </Typography>
            <Typography 
              variant="body2" 
              className="text-center text-gray-400 mb-4 italic"
            >
              💡 Drag and drop items to reorder your watchlist
            </Typography>
            
            <DndContext
              sensors={sensors}
              collisionDetection={closestCenter}
              onDragStart={(event) => console.log('Drag started:', event)}
              onDragOver={(event) => console.log('Drag over:', event)}
              onDragEnd={handleDragEnd}
            >
              <SortableContext
                items={watchlist.map(item => item.media.tconst)}
                strategy={rectSortingStrategy}
              >
                <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 sm:gap-6">
                  {watchlist
                    .filter(item => item && item.media && item.media.tconst)
                    .map((item, index) => {
                      const film = item.media;
                      const isLiked = likes.some(like => like.media.tconst === film.tconst);
                      return (
                        <SortableWatchlistItem
                          key={film.tconst}
                          item={item}
                          onRemove={handleRemoveFromWatchlist}
                          onInfo={handleInfo}
                          isLiked={isLiked}
                        />
                      );
                    })}
                </div>
              </SortableContext>
            </DndContext>
            
            <FilmDetailsModal film={selectedFilm} open={modalOpen} onClose={handleCloseModal} />
          </>
        )}
      </Container>
    </div>
  );
};

export default WatchlistPage;
