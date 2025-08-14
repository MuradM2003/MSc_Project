import { useEffect, useRef, useState } from 'react'
import * as faceapi from 'face-api.js'
import { 
  Card, 
  CardContent, 
  Typography, 
  Button, 
  FormControl, 
  Select, 
  MenuItem, 
  Box,
  Avatar,
  Chip
} from '@mui/material'
import { CameraAlt, Face, Psychology } from '@mui/icons-material'
import { useEmotion } from '../contexts/EmotionContext'

const EmotionDetector = () => {
  const videoRef = useRef(null)
  const canvasRef = useRef(null)
  const intervalRef = useRef(null)
  const { currentEmotion, updateEmotion, overrideEmotion } = useEmotion()
  const [isStreaming, setIsStreaming] = useState(false)
  const [detectedEmotion, setDetectedEmotion] = useState(null)
  const [overrideEmotionValue, setOverrideEmotionValue] = useState('')
  const [error, setError] = useState('')
  const [detectionActive, setDetectionActive] = useState(false)
  const [modelsLoaded, setModelsLoaded] = useState(false)
  const [neutralDetected, setNeutralDetected] = useState(false)

  const emotions = [
    'joy', 'sadness', 'anger', 'fear', 'disgust', 'surprise', 'trust', 'anticipation'
  ]

  // Map face-api.js emotions to Plutchik's 8 emotions
  const mapToPlutchikEmotion = (faceApiEmotion) => {
    const emotionMapping = {
      'happy': 'joy',
      'sad': 'sadness', 
      'angry': 'anger',
      'fearful': 'fear',
      'disgusted': 'disgust',
      'surprised': 'surprise',
      // Note: neutral is not mapped - we'll handle it separately
    }
    return emotionMapping[faceApiEmotion] || null // Return null for unmapped emotions
  }

  // Load face-api models on component mount
  useEffect(() => {
    const loadModels = async () => {
      try {
        console.log('Loading face-api models...')
        setError('')
        const MODEL_URL = '/models'
        
        await Promise.all([
          faceapi.nets.tinyFaceDetector.loadFromUri(MODEL_URL),
          faceapi.nets.faceExpressionNet.loadFromUri(MODEL_URL)
        ])
        
        console.log('Models loaded successfully!')
        setModelsLoaded(true)
        
        // Don't set default emotion - let user start detection or use override
      } catch (err) {
        console.error('Failed to load models:', err)
        setError(`Failed to load AI models: ${err.message}`)
      }
    }
    
    loadModels()
  }, [])

  const startVideo = async () => {
    try {
      setError('')
      console.log('Starting webcam...')
      
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { 
          width: { ideal: 640 }, 
          height: { ideal: 480 },
          facingMode: 'user'
        }
      })
      
      if (videoRef.current) {
        videoRef.current.srcObject = stream
        videoRef.current.onloadeddata = () => {
          console.log('Video loaded, starting detection')
          setIsStreaming(true)
          startDetection()
        }
      }
    } catch (err) {
      console.error('Webcam error:', err)
      setError(`Webcam error: ${err.message}`)
    }
  }

  const stopVideo = () => {
    console.log('Stopping webcam...')
    
    // Stop video stream
    if (videoRef.current && videoRef.current.srcObject) {
      const tracks = videoRef.current.srcObject.getTracks()
      tracks.forEach(track => track.stop())
      videoRef.current.srcObject = null
    }
    
    // Stop detection
    if (intervalRef.current) {
      clearInterval(intervalRef.current)
      intervalRef.current = null
    }
    
    // Clear canvas
    if (canvasRef.current) {
      const ctx = canvasRef.current.getContext('2d')
      ctx.clearRect(0, 0, canvasRef.current.width, canvasRef.current.height)
    }
    
    setIsStreaming(false)
    setDetectionActive(false)
    setNeutralDetected(false)
    // Keep detectedEmotion and currentEmotion - don't clear them
    setError('')
  }

  const startDetection = () => {
    if (!modelsLoaded || !videoRef.current) return
    
    setDetectionActive(true)
    console.log('Starting emotion detection...')
    
    const detectEmotions = async () => {
      try {
        const video = videoRef.current
        const canvas = canvasRef.current
        
        if (!video || !canvas) return
        
        // Set canvas size to match video
        canvas.width = video.videoWidth
        canvas.height = video.videoHeight
        
        const ctx = canvas.getContext('2d')
        ctx.clearRect(0, 0, canvas.width, canvas.height)
        
        // Detect faces with expressions
        const detections = await faceapi
          .detectAllFaces(video, new faceapi.TinyFaceDetectorOptions())
          .withFaceExpressions()
        
        if (detections && detections.length > 0) {
          // Draw detections on canvas
          const resizedDetections = faceapi.resizeResults(detections, {
            width: canvas.width,
            height: canvas.height
          })
          
          // Draw face box
          faceapi.draw.drawDetections(canvas, resizedDetections)
          
          // Get the first face's emotions
          const expressions = detections[0].expressions
          
          // Find emotion with highest confidence
          let maxEmotion = ''
          let maxConfidence = 0
          
          Object.entries(expressions).forEach(([emotion, conf]) => {
            if (conf > maxConfidence) {
              maxConfidence = conf
              maxEmotion = emotion
            }
          })
          
          if (maxConfidence > 0.3) { // Only show if confidence is reasonable
            // Check if it's neutral emotion
            if (maxEmotion === 'neutral') {
              setNeutralDetected(true)
              // Don't update the detected emotion, keep the previous one
            } else {
              // Map to Plutchik emotion
              const plutchikEmotion = mapToPlutchikEmotion(maxEmotion)
              if (plutchikEmotion) {
                setDetectedEmotion(plutchikEmotion)
                updateEmotion(plutchikEmotion)
                setNeutralDetected(false)
              } else {
                // Unknown emotion detected
                setNeutralDetected(true)
              }
            }
          } else {
            setNeutralDetected(false)
          }
          
          // Draw emotion labels (show original + mapped)
          const box = resizedDetections[0].detection.box
          ctx.fillStyle = '#00ff00'
          ctx.font = '16px Arial'
          if (maxEmotion === 'neutral') {
            ctx.fillText(`Neutral (not supported): ${Math.round(maxConfidence * 100)}%`, 
                        box.x, box.y - 10)
          } else {
            const mappedEmotion = mapToPlutchikEmotion(maxEmotion)
            ctx.fillText(`${mappedEmotion || 'unknown'}: ${Math.round(maxConfidence * 100)}%`, 
                        box.x, box.y - 10)
          }
        } else {
          // No face detected - reset neutral detection state
          setNeutralDetected(false)
          // Don't clear the last emotion, just don't update it
          // The UI will show "No face detected" but keep the last detected emotion
        }
        
      } catch (err) {
        console.error('Detection error:', err)
      }
    }
    
    // Run detection every 200ms
    intervalRef.current = setInterval(detectEmotions, 200)
  }

  const clearCanvas = () => {
    const canvas = canvasRef.current
    if (canvas) {
      const ctx = canvas.getContext('2d')
      ctx.clearRect(0, 0, canvas.width, canvas.height)
    }
  }

  // Cleanup on unmount
  useEffect(() => {
    return () => {
      stopVideo()
    }
  }, [])

  const handleOverrideChange = (event) => {
    const emotion = event.target.value
    setOverrideEmotionValue(emotion)
    overrideEmotion(emotion)
  }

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

  return (
    <Card className="shadow-2xl hover:shadow-3xl transition-all duration-500 transform hover:-translate-y-2 border border-slate-300/20 bg-slate-50/90 backdrop-blur-sm">
      <CardContent className="p-8">
        <div className="flex items-center mb-6">
          <Avatar className="bg-gradient-to-r from-green-500 to-blue-600 mr-4 w-12 h-12 shadow-lg">
            <Psychology className="text-white" />
          </Avatar>
          <div>
            <Typography variant="h5" className="font-bold text-gray-800 mb-1">
              Emotion Detection
            </Typography>
            <Typography variant="body1" className="text-gray-600 font-medium">
              Real-time facial emotion recognition
            </Typography>
          </div>
        </div>

        {error && (
          <div className="mb-4 p-3 bg-red-100 border border-red-300 rounded text-red-700">
            <Typography variant="body2">{error}</Typography>
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6">
          <div className="relative lg:col-span-2">
            <video
              ref={videoRef}
              autoPlay
              muted
              playsInline
              className="w-full h-96 object-cover rounded-lg border-2 border-gray-300"
            />
            <canvas
              ref={canvasRef}
              className="absolute top-0 left-0 w-full h-96 pointer-events-none"
            />
            {!isStreaming && (
              <div className="absolute inset-0 flex items-center justify-center bg-gray-900 bg-opacity-50 rounded-lg">
                <div className="text-center text-white">
                  <CameraAlt className="text-4xl mb-2 mx-auto" />
                  <Typography variant="body2">Click Start to begin detection</Typography>
                </div>
              </div>
            )}
          </div>

          <div className="space-y-4">
            <div className="text-center p-4 bg-gray-50 rounded-lg">
              <Typography variant="h6" className="text-gray-700 mb-2">
                Detected Emotion
              </Typography>
              {neutralDetected ? (
                <div>
                  <Typography variant="body2" className="text-orange-600 mb-2">
                    ⚠️ Neutral emotion detected
                  </Typography>
                  <Typography variant="body2" className="text-gray-500 text-sm">
                    Neutral emotion is not supported. Please select among the 8 emotions below.
                  </Typography>
                </div>
              ) : detectedEmotion ? (
                <Chip
                  label={detectedEmotion}
                  color={getEmotionColor(detectedEmotion)}
                  className="text-lg font-bold"
                  icon={<Face />}
                />
              ) : (
                <Typography variant="body2" className="text-gray-500">
                  {isStreaming ? 'No face detected' : 'Start detection to analyze emotions'}
                </Typography>
              )}
            </div>

            <div className="space-y-3">
              <Typography variant="h6" className="text-gray-700">
                Override Emotion
              </Typography>
              <FormControl fullWidth>
                <Select
                  value={overrideEmotionValue}
                  onChange={handleOverrideChange}
                  displayEmpty
                  className="bg-white"
                >
                  <MenuItem value="">
                    <em>Select emotion to override</em>
                  </MenuItem>
                  {emotions.map((emotion) => (
                    <MenuItem key={emotion} value={emotion}>
                      {emotion.charAt(0).toUpperCase() + emotion.slice(1)}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
              
              {currentEmotion && (
                <div className="text-center p-3 bg-blue-50 rounded-lg">
                  <Typography variant="body2" className="text-blue-700 mb-1">
                    Current Emotion State
                  </Typography>
                  <Chip
                    label={currentEmotion}
                    color="primary"
                    className="font-bold"
                  />
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="flex gap-4 justify-center">
          {!isStreaming ? (
            <Button
              variant="contained"
              onClick={startVideo}
              disabled={!modelsLoaded}
              className="bg-gradient-to-r from-green-500 to-blue-500 hover:from-green-600 hover:to-blue-600 disabled:from-gray-400 disabled:to-gray-500 text-white font-bold py-3 px-8 rounded-xl shadow-lg hover:shadow-xl transition-all duration-300 transform hover:scale-105"
              startIcon={<CameraAlt />}
            >
              {modelsLoaded ? 'Start Detection' : 'Loading Models...'}
            </Button>
          ) : (
            <Button
              variant="contained"
              onClick={stopVideo}
              className="bg-gradient-to-r from-red-500 to-pink-500 hover:from-red-600 hover:to-pink-600 text-white font-bold py-3 px-8 rounded-xl shadow-lg hover:shadow-xl transition-all duration-300 transform hover:scale-105"
            >
              Stop Detection
            </Button>
          )}
        </div>
        
        <div className="text-center mt-4">
          <Typography variant="body2" className="text-gray-600">
            {!modelsLoaded ? 'Loading AI models...' :
             !isStreaming ? 'Click Start Detection to begin' : 
             detectionActive ? 'Real-time emotion detection active' : 
             'Detection stopped'}
          </Typography>
        </div>
      </CardContent>
    </Card>
  )
}

export default EmotionDetector
