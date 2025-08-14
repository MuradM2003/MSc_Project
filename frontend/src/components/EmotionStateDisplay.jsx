import { 
  Card, 
  CardContent, 
  Typography, 
  Button, 
  Box, 
  Chip,
  Avatar
} from '@mui/material'
import { Psychology, Recommend, Mood, SpaceBar, SpaceDashboard, EmojiEmotions } from '@mui/icons-material'
import { useEmotion } from '../contexts/EmotionContext'

const EmotionStateDisplay = () => {
  const { currentEmotion, isOverride } = useEmotion()

  

  const getEmotionColor = (emotion) => {
    const colors = {
      joy: 'success',
      sadness: 'info',
      anger: 'error',
      fear: 'warning',
      disgust: 'secondary',
      surprise: 'primary',
      trust: 'info',
      anticipation: 'warning'
    }
    return colors[emotion] || 'default'
  }

  const getEmotionIcon = (emotion) => {
    const icons = {
      joy: '😊',
      sadness: '😢',
      anger: '😠',
      fear: '😨',
      disgust: '🤢',
      surprise: '😲',
      trust: '😌',
      anticipation: '🤔'
    }
    return icons[emotion] || '😐'
  }

  return (
    <Card className="shadow-2xl hover:shadow-3xl transition-all duration-500 transform hover:-translate-y-2 border border-slate-300/20 bg-slate-50/90 backdrop-blur-sm">
      <CardContent className="p-8">
        <div className="flex items-center mb-6">
          <Avatar className="bg-gradient-to-r from-purple-500 to-pink-600 mr-4 w-12 h-12 shadow-lg">
            <Mood className="text-white" />
          </Avatar>
          <div>
            <Typography variant="h5" className="font-bold text-gray-800 mb-1">
              Current Emotion State
            </Typography>
            <Typography variant="body1" className="text-gray-600 font-medium">
              Use this emotion for personalized recommendations
            </Typography>
          </div>
        </div>

        <div className="flex justify-center">
          <div className="text-center p-6 bg-gradient-to-r from-blue-50 to-purple-50 rounded-lg border border-blue-200 max-w-md">
            <Typography variant="h6" className="text-gray-700 mb-4">
              Detected Emotion
            </Typography>
            {currentEmotion ? (
              <div className="space-y-3">
                <div className="text-4xl mb-2">
                  {getEmotionIcon(currentEmotion)}
                </div>
                <Chip
                  label={currentEmotion}
                  color={getEmotionColor(currentEmotion)}
                  className="text-lg font-bold px-4 py-2"
                  size="large"
                />
                {isOverride && (
                  <Chip
                    label="Manual Override"
                    color="warning"
                    variant="outlined"
                    className="text-sm"
                  />
                )}
              </div>
            ) : (
              <div className="text-gray-500 ">
                <Psychology className="text-4xl mx-auto mb-2 text-gray-400" />
                <Typography variant="body2">
                  No emotion detected yet
                </Typography>
                <Typography variant="caption" className="text-gray-400">
                  Start the emotion detector to begin
                </Typography>
              </div>
            )}
          </div>
        </div>


      </CardContent>
    </Card>
  )
}

export default EmotionStateDisplay
