import { Typography, Button, Box, Chip } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useEmotion } from '../contexts/EmotionContext';
import EmotionDetector from './EmotionDetector';
import EmotionStateDisplay from './EmotionStateDisplay';

const EmotionDetectionPage = () => {
  const navigate = useNavigate();
  const { currentEmotion } = useEmotion();

  const handleGetRecommendations = () => {
    console.log('handleGetRecommendations called with currentEmotion:', currentEmotion);
    if (currentEmotion) {
      const emotionParam = currentEmotion.toLowerCase();
      console.log('Navigating to recommendations with emotion:', emotionParam);
      navigate(`/recommendations?emotion=${emotionParam}`);
    } else {
      console.log('No emotion detected, navigating without emotion parameter');
      navigate('/recommendations');
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('googleCredential');
    navigate('/');
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black p-8 flex flex-col items-center justify-center">
      <div className="max-w-4xl w-full">
        {/* Header Section */}
        <div className="text-center mb-16">
          <Typography 
            variant="h1" 
            className="font-black bg-gradient-to-r from-blue-400 via-purple-400 to-pink-400 bg-clip-text text-transparent mb-6 text-6xl tracking-tight"
          >
            Emotion Detection System
          </Typography>
        </div>

        {/* Main Content Grid */}
        <div className="grid grid-cols-1 gap-8 mb-8">
          {/* Emotion Detector */}
          <EmotionDetector />
        </div>

        {/* Emotion State Display */}
        <div className="mb-8">
          <EmotionStateDisplay />
        </div>

        {/* Action Buttons */}
        <div className="text-center mb-8 space-y-4">
          {currentEmotion && (
            <Button 
              variant="contained" 
              onClick={handleGetRecommendations}
              className="bg-gradient-to-r from-purple-500 to-pink-500 hover:from-purple-600 hover:to-pink-600 text-white font-bold px-8 py-3 text-lg mr-4"
            >
              Get Film Recommendations
            </Button>
          )}
          
          <Button 
            variant="outlined" 
            onClick={handleLogout}
            className="border-red-500 text-red-400 hover:bg-red-500 hover:text-white px-8 py-3 text-lg"
          >
            Logout
          </Button>
        </div>

        {/* Footer */}
        <div className="text-center mt-16">
          <Chip 
            label="AI-Powered Emotion Recognition for Film Discovery" 
            className="bg-gradient-to-r from-blue-500 via-purple-500 to-pink-500 text-white font-bold text-lg py-2 px-4 shadow-lg"
            sx={{
              '& .MuiChip-label': {
                fontSize: '1.1rem',
                fontWeight: 'bold',
              }
            }}
          />
        </div>
      </div>
    </div>
  );
};

export default EmotionDetectionPage;
