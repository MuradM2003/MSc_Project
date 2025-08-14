# Emotion Detection System with Movie Recommendations

A React application that uses AI-powered facial emotion detection to provide personalized movie recommendations.

## Features

- **Welcome Page**: Google OAuth sign-in with demo login option
- **Emotion Detection**: Real-time facial emotion analysis using Face-API.js
- **Movie Recommendations**: Personalized suggestions based on detected emotions
- **Responsive Design**: Modern UI with Tailwind CSS and Material-UI

## Tech Stack

- React 19
- React Router DOM
- Google OAuth (@react-oauth/google)
- Face-API.js
- Material-UI
- Tailwind CSS
- Vite

## Setup Instructions

### 1. Install Dependencies
```bash
npm install
```

### 2. Google OAuth Setup (Optional)
For production use, you'll need to set up Google OAuth:

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable Google+ API
4. Create OAuth 2.0 credentials
5. Add `http://localhost:5173` to authorized origins
6. Replace the Client ID in `src/App.jsx`

For development, you can use the "Demo Login" button.

### 3. Run the Application
```bash
npm run dev
```

Visit `http://localhost:5173` to see the application.

## Application Flow

1. **Welcome Page** (`/`): User signs in with Google or uses demo login
2. **Emotion Detection** (`/emotion-detection`): Camera-based emotion analysis
3. **Recommendations** (`/recommendations`): Movie suggestions based on detected emotion

## Protected Routes

- `/emotion-detection` and `/recommendations` require authentication
- Unauthenticated users are redirected to the welcome page

## Movie Recommendation Logic

The system provides different movie genres based on detected emotions:

- **Happy**: Comedy, Adventure, Musical
- **Sad**: Drama, Animation, Biography
- **Angry**: Action, Thriller
- **Surprised**: Sci-Fi, Mystery
- **Fearful**: Horror, Psychological Thriller
- **Disgusted**: Uplifting Comedy, Adventure
- **Neutral**: Classic Drama, Acclaimed Films

## File Structure

```
src/
├── components/
│   ├── WelcomePage.jsx          # Landing page with Google sign-in
│   ├── EmotionDetectionPage.jsx # Emotion detection interface
│   ├── RecommendationsPage.jsx  # Movie recommendations display
│   ├── EmotionDetector.jsx      # Camera and emotion detection logic
│   └── EmotionStateDisplay.jsx  # Emotion state visualization
├── contexts/
│   └── EmotionContext.jsx       # Emotion state management
└── App.jsx                      # Main app with routing
```

## Development Notes

- The demo login stores a simple token in localStorage
- Google OAuth integration requires valid client ID for production
- Emotion detection requires camera permissions
- Movie data is currently mocked for demonstration

## Future Enhancements

- Integration with real movie APIs (TMDB, OMDB)
- User preference learning
- Emotion history tracking
- Social sharing features
- Enhanced recommendation algorithms
