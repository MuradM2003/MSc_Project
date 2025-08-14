
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { GoogleOAuthProvider } from '@react-oauth/google';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import WelcomePage from './components/WelcomePage';
import RecommendationsPage from './components/RecommendationsPage';
import EmotionDetectionPage from './components/EmotionDetectionPage';
import DiscoveryPage from './components/DiscoveryPage';
import WatchlistPage from './components/WatchlistPage';
import LikesPage from './components/LikesPage';
import LoadingSpinner from './components/LoadingSpinner';
import Header from './components/Header';
import { EmotionProvider } from './contexts/EmotionContext';

const GOOGLE_CLIENT_ID = "1057335369665-jkoktetql0j4agmibr76ovbes2r88ppa.apps.googleusercontent.com";

function App() {
  return (
    <GoogleOAuthProvider clientId={GOOGLE_CLIENT_ID}>
      <Router>
        <AuthProvider>
          <EmotionProvider>
            <Routes>
              <Route path="/" element={<WelcomePage />} />
              <Route 
                path="/emotion-detection" 
                element={<ProtectedRoute><Header /><EmotionDetectionPage /></ProtectedRoute>} 
              />
              <Route 
                path="/recommendations" 
                element={<ProtectedRoute><Header /><RecommendationsPage /></ProtectedRoute>} 
              />
              <Route 
                path="/discovery" 
                element={<ProtectedRoute><Header /><DiscoveryPage /></ProtectedRoute>} 
              />
              <Route 
                path="/watchlist" 
                element={<ProtectedRoute><Header /><WatchlistPage /></ProtectedRoute>} 
              />
              <Route 
                path="/likes" 
                element={<ProtectedRoute><Header /><LikesPage /></ProtectedRoute>} 
              />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </EmotionProvider>
        </AuthProvider>
      </Router>
    </GoogleOAuthProvider>
  );
}

const ProtectedRoute = ({ children }) => {
  const { isAuthenticated, loading } = useAuth();
  
  if (loading) {
    return <LoadingSpinner message="Checking authentication..." />;
  }
  
  return isAuthenticated ? children : <Navigate to="/" replace />;
};

export default App
