# Frontend Application with Emotion Detection

This is a React application built with Vite, featuring Material UI components styled with Tailwind CSS and real-time emotion detection capabilities.

## Features

- **Modern UI Design**: Beautiful Material UI components with Tailwind CSS styling
- **Real-time Emotion Detection**: Uses face-api.js for facial emotion recognition
- **Webcam Integration**: Live video feed with face detection and bounding boxes
- **Emotion Override**: Manual emotion selection to override detected emotions
- **Context API**: Shared emotion state management across components
- **Responsive Design**: Works perfectly on all devices

## Emotion Detection Features

### Real-time Detection
- Uses the device's webcam to capture video
- Automatically detects faces and draws bounding boxes
- Analyzes facial expressions to determine emotions
- Maps detected emotions to Plutchik's eight basic emotions

### Emotion Override
- Dropdown menu to manually select emotions
- Override detected emotions when needed
- Visual indication of manual vs. detected emotions

### API Integration
- Current emotion state is available for backend API calls
- Example: `/recommendations?mood=joy`
- Emotion context shared across all components

## Technologies Used

- **React 19**: Latest React version with hooks
- **Vite**: Fast build tool and development server
- **Material UI**: Professional React component library
- **Tailwind CSS**: Utility-first CSS framework
- **face-api.js**: JavaScript face detection and emotion recognition library

## Getting Started

1. **Install Dependencies**
   ```bash
   npm install
   ```

2. **Start Development Server**
   ```bash
   npm run dev
   ```

3. **Open Browser**
   Navigate to `http://localhost:5173`

## Usage

1. **Start Emotion Detection**
   - Click "Start Detection" button
   - Allow webcam access when prompted
   - Position your face in the camera view

2. **View Detected Emotions**
   - Real-time emotion detection will begin
   - Green bounding box shows detected face
   - Current emotion is displayed below the video

3. **Override Emotions (Optional)**
   - Use the dropdown to manually select an emotion
   - Manual selection takes precedence over detection
   - Visual indicator shows when override is active

4. **Get Recommendations**
   - Click "Get Recommendations" to use current emotion
   - Emotion will be sent as query parameter to backend
   - Example: `/recommendations?mood=joy`

## Project Structure

```
src/
├── components/
│   ├── EmotionDetector.jsx      # Main emotion detection component
│   └── EmotionStateDisplay.jsx  # Emotion state and recommendations
├── contexts/
│   └── EmotionContext.jsx       # Emotion state management
├── App.jsx                      # Main application component
└── main.jsx                     # Application entry point

public/
└── models/                      # face-api.js model files
    ├── tiny_face_detector_model-weights_manifest.json
    ├── tiny_face_detector_model-shard1
    ├── face_expression_model-weights_manifest.json
    └── face_expression_model-shard1
```

## Build and Deploy

```bash
# Build for production
npm run build

# Preview production build
npm run preview
```

## Browser Compatibility

- Modern browsers with WebRTC support
- HTTPS required for webcam access in production
- Chrome, Firefox, Safari, Edge (latest versions)

## Notes

- First time loading may take a moment to download face detection models
- Webcam access requires user permission
- Emotion detection works best with good lighting and clear facial features
