import { Card, CardContent, CardMedia, Typography, Chip, Box, Rating, IconButton, Tooltip } from '@mui/material';
import { Favorite, Bookmark, Info } from '@mui/icons-material';

const FilmCard = ({ film, onFavorite, onBookmark, onInfo, isLiked = false, isInWatchlist = false, hideActions = false }) => {
  // Add null check for film
  if (!film) {
    return (
      <Card className="h-full w-full bg-gradient-to-br from-gray-900 via-gray-800 to-black border border-gray-700 overflow-hidden">
        <CardContent className="p-4 flex items-center justify-center h-48">
          <Typography variant="body2" className="text-gray-400">
            Film data not available
          </Typography>
        </CardContent>
      </Card>
    );
  }

  const {
    tconst,
    titleType,
    primaryTitle,
    year,
    genres,
    numVotes,
    plotSummary,
    posterUrl,
    predictedEmotions,
    emotions // some endpoints (e.g., similar taste) return 'emotions'
  } = film;

  // Add fallback values for required fields
  const safeTitle = primaryTitle || 'Unknown Title';
  const safeYear = year || 'N/A';
  const safeTitleType = titleType || 'Unknown';

  // Helper to normalize a potentially JSON-string or CSV list into an array
  const normalizeList = (value) => {
    if (Array.isArray(value)) return value;
    if (!value) return [];
    if (typeof value === 'string') {
      const trimmed = value.trim();
      // Try JSON parse first
      if ((trimmed.startsWith('[') && trimmed.endsWith(']')) || (trimmed.startsWith('"') && trimmed.endsWith('"'))) {
        try {
          const parsed = JSON.parse(trimmed);
          return Array.isArray(parsed) ? parsed : [parsed];
        } catch (_) {
          // fall through to split
        }
      }
      // Fallback: split by comma / pipe / semicolon
      return trimmed.split(/[;,]|\s*,\s*/).map(s => s.trim()).filter(Boolean);
    }
    return [];
  };

  const genreList = normalizeList(genres).slice(0, 10); // limit for safety
  const emotionList = normalizeList(predictedEmotions || emotions).slice(0, 10);

  const getEmotionColor = (emotion) => {
    if (!emotion) return 'bg-gradient-to-r from-gray-400 to-slate-500';
    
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
    <Card className="h-full w-full bg-gradient-to-br from-gray-900 via-gray-800 to-black border border-gray-700 hover:border-purple-500 transition-all duration-500 transform hover:scale-105 hover:shadow-2xl hover:shadow-purple-500/30 overflow-hidden">
      <div className="relative">
        <CardMedia
          component="img"
          height="200"
          image={posterUrl || `https://via.placeholder.com/400x200/1f2937/FFFFFF?text=${encodeURIComponent(safeTitle)}`}
          alt={safeTitle}
          className="w-full h-48 object-contain"
        />
        
        {!hideActions && (
          <div className="absolute top-2 right-2 space-y-1">
            <Tooltip 
              title={isLiked ? "Remove Favorite" : "Save to Favorites"} 
              arrow 
              slotProps={{
                tooltip: {
                  sx: {
                    bgcolor: 'linear-gradient(90deg, rgba(88,28,135,0.95), rgba(219,39,119,0.95))',
                    color: '#fff',
                    fontWeight: 700,
                    letterSpacing: '0.02em',
                    borderRadius: '10px',
                    border: '1px solid rgba(255,255,255,0.25)',
                    boxShadow: '0 10px 25px rgba(219,39,119,0.35)'
                  }
                }
              }}
            >
              <IconButton
                onClick={() => onFavorite?.(film)}
                className={`${
                  isLiked 
                    ? 'bg-gradient-to-r from-red-600 to-pink-600 text-white shadow-lg shadow-red-500/50' 
                    : 'bg-gradient-to-r from-red-500 to-pink-500 hover:from-red-600 hover:to-pink-600 text-white backdrop-blur-sm border border-white/30 hover:border-red-400'
                } transition-all duration-300 transform hover:scale-110 hover:rotate-3 shadow-lg hover:shadow-red-500/50`}
                size="small"
              >
                <Favorite className={`text-xs ${isLiked ? 'text-white' : ''}`} />
              </IconButton>
            </Tooltip>
            
            <Tooltip 
              title={isInWatchlist ? "Remove from Watchlist" : "Save to Watchlist"} 
              arrow 
              slotProps={{
                tooltip: {
                  sx: {
                    bgcolor: 'linear-gradient(90deg, rgba(29,78,216,0.95), rgba(8,145,178,0.95))',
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
              <IconButton
                onClick={() => onBookmark?.(film)}
                className={`${
                  isInWatchlist 
                    ? 'bg-gradient-to-r from-blue-600 to-cyan-600 text-white shadow-lg shadow-blue-500/50' 
                    : 'bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600 text-white backdrop-blur-sm border border-white/30 hover:border-blue-400'
                } transition-all duration-300 transform hover:scale-110 hover:-rotate-3 shadow-lg hover:shadow-blue-500/50`}
                size="small"
              >
                <Bookmark className={`text-xs ${isInWatchlist ? 'text-white' : ''}`} />
              </IconButton>
            </Tooltip>
          </div>
        )}

        <div className="absolute bottom-2 left-2">
          <Tooltip 
            title="View Details" 
            arrow 
            slotProps={{
              tooltip: {
                sx: {
                  background: 'linear-gradient(90deg, rgba(124,58,237,0.95), rgba(244,63,94,0.95))',
                  color: '#fff',
                  fontWeight: 700,
                  letterSpacing: '0.02em',
                  borderRadius: '10px',
                  border: '1px solid rgba(255,255,255,0.25)',
                  boxShadow: '0 10px 25px rgba(168,85,247,0.35)'
                }
              }
            }}
          >
            <IconButton
              onClick={() => onInfo?.(film)}
              className="bg-gradient-to-r from-purple-600 to-pink-600 hover:from-purple-700 hover:to-pink-700 text-white shadow-lg hover:shadow-purple-500/50 transition-all duration-300"
              size="small"
            >
              <Info className="text-lg" />
            </IconButton>
          </Tooltip>
        </div>
      </div>

      <CardContent className="p-4 space-y-3">
        <div className="space-y-2">
          <Typography 
            variant="h6" 
            className="text-black font-bold text-lg leading-tight min-h-[3rem] flex items-center group cursor-pointer hover:text-purple-600 transition-all duration-300"
            sx={{ 
              fontWeight: 700
            }}
          >
            {safeTitle}
          </Typography>
          
          <div className="flex items-center justify-between">
            <Typography 
              variant="body2" 
              className="text-white font-bold bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600 px-3 py-1 rounded-lg text-sm transition-all duration-300 cursor-pointer transform hover:scale-105"
              sx={{ fontWeight: 600 }}
            >
              {safeYear}
            </Typography>
            
            <Typography 
              variant="body2" 
              className="text-white font-bold bg-gradient-to-r from-purple-500 to-pink-500 hover:from-purple-600 hover:to-pink-600 px-3 py-1 rounded-lg capitalize transition-all duration-300 cursor-pointer transform hover:scale-105"
              sx={{ fontWeight: 600 }}
            >
              {safeTitleType}
            </Typography>
          </div>
        </div>

        {plotSummary && (
          <Typography 
            variant="body2" 
            className="text-black leading-relaxed text-sm min-h-[3rem] flex items-start"
            sx={{ 
              fontWeight: 500,
              lineHeight: 1.4
            }}
          >
            {plotSummary.length > 100 ? `${plotSummary.substring(0, 100)}...` : plotSummary}
          </Typography>
        )}

        <div className="space-y-3">
          {genreList.length > 0 && (
            <div className="space-y-1">
              <Typography variant="caption" className="text-black font-bold text-xs uppercase tracking-wide">
                Genres
              </Typography>
              <div className="flex flex-wrap gap-1">
                {genreList.slice(0, 2).map((genre, index) => (
                  <Chip
                    key={index}
                    label={genre}
                    size="small"
                    className="bg-gradient-to-r from-blue-600 to-blue-700 text-white border border-blue-500/50 font-semibold text-xs"
                  />
                ))}
                {genreList.length > 2 && (
                  <Chip
                    label={`+${genreList.length - 2}`}
                    size="small"
                    className="bg-gray-600 text-gray-200 border border-gray-500/50 font-semibold text-xs"
                  />
                )}
              </div>
            </div>
          )}

          {emotionList.length > 0 && (
            <div className="space-y-1">
              <Typography variant="caption" className="text-black font-bold text-xs uppercase tracking-wide">
                Emotions
              </Typography>
              <div className="flex flex-wrap gap-1">
                {emotionList.slice(0, 2).map((emotion, index) => (
                  <Chip
                    key={index}
                    label={emotion}
                    size="small"
                    className={`${getEmotionColor(emotion)} text-white border border-white/30 font-semibold capitalize text-xs`}
                  />
                ))}
              </div>
            </div>
          )}

          {numVotes && (
            <div className="pt-3 border-t border-gray-600 bg-gradient-to-r from-gray-800/50 to-gray-700/50 rounded-lg p-3">
              <Typography variant="caption" className="text-white font-bold text-xs uppercase tracking-wide text-center block mb-2">
                Votes
              </Typography>
              <div className="flex items-center justify-center">
                <div className="flex items-center space-x-2">
                  <div className="w-2 h-2 bg-yellow-400 rounded-full"></div>
                  <Typography 
                    variant="body1" 
                    className="text-white font-bold text-lg"
                  >
                    {numVotes.toLocaleString()}
                  </Typography>
                </div>
              </div>
            </div>
          )}
        </div>
      </CardContent>
    </Card>
  );
};

export default FilmCard;
