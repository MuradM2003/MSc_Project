import { Typography, Container, Alert } from '@mui/material';
import { GoogleLogin } from '@react-oauth/google';
import { useAuth } from '../contexts/AuthContext';

const WelcomePage = () => {
  const { login, error, clearError, loading } = useAuth();

  const handleLoginSuccess = async (credentialResponse) => {
    try {
      await login(credentialResponse.credential);
    } catch (err) {
      console.error('Login failed:', err);
    }
  };

  const handleLoginError = () => {
    console.log('Google Login Failed');
  };



  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black flex flex-col justify-center items-center p-4 md:p-8">
      <Container maxWidth="lg" className="flex flex-col justify-center min-h-screen py-12">
        
        {/* Main Content Wrapper */}
        <div className="text-center space-y-8 md:space-y-12">
          
          {/* Header Section */}
          <div className="space-y-4 md:space-y-6">
            <Typography 
              variant="h1" 
              className="font-black bg-gradient-to-r from-blue-400 via-purple-400 to-pink-400 bg-clip-text text-transparent text-4xl md:text-6xl lg:text-7xl tracking-tight leading-tight"
            >
              Welcome to
            </Typography>
            
            <Typography 
              variant="h2" 
              className="font-black bg-gradient-to-r from-purple-400 via-pink-400 to-blue-400 bg-clip-text text-transparent text-3xl md:text-5xl lg:text-6xl tracking-tight leading-tight"
            >
              Film Recommender
            </Typography>
          </div>

          {/* Description */}
          <div className="max-w-3xl mx-auto px-4">
            <Typography 
              variant="h5" 
              className="text-gray-300 text-lg md:text-xl lg:text-2xl leading-relaxed font-light"
            >
              Discover personalized film recommendations based on your emotions. 
            
            </Typography>
          </div>

          {/* Authentication Section */}
          <div className="space-y-8 py-8">
            <Typography 
              variant="h6" 
              className="text-white text-xl md:text-2xl font-medium"
            >
              Sign in to continue
            </Typography>
            
            {/* Error Display */}
            {error && (
              <Alert 
                severity="error" 
                onClose={clearError}
                className="max-w-md mx-auto"
              >
                {error}
              </Alert>
            )}
            
            {/* Login Buttons Container */}
            <div className="flex flex-col items-center space-y-6 max-w-md mx-auto">
              
              {/* Google Login */}
              <div className="bg-white rounded-xl p-3 shadow-2xl hover:shadow-3xl transition-shadow duration-300">
                <GoogleLogin
                  onSuccess={handleLoginSuccess}
                  onError={handleLoginError}
                  theme="outline"
                  size="large"
                  text="signin_with"
                  shape="rectangular"
                  logo_alignment="left"
                  disabled={loading}
                />
              </div>
              
              <Typography 
                variant="body2" 
                className="text-gray-500 text-sm max-w-xs text-center leading-relaxed"
              >
                Sign in with your Google account for secure authentication
              </Typography>
            </div>
          </div>

        </div>

        {/* Features Section */}
        <div className="mt-16 md:mt-20">
          <Typography 
            variant="h4" 
            className="text-center text-white font-bold mb-10 text-2xl md:text-3xl"
          >
            Why Choose Our System?
          </Typography>
          <br />
          
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 md:gap-8">
            <div className="bg-gradient-to-br from-blue-900/40 to-purple-900/40 rounded-2xl p-6 md:p-8 border border-blue-500/30 backdrop-blur-sm hover:border-blue-400/50 transition-all duration-300 transform hover:scale-105">
              <div className="text-center space-y-4">
                
                <Typography variant="h6" className="text-blue-400 font-bold text-lg md:text-xl">
                  Real-time Detection
                </Typography>
                <Typography className="text-gray-300 text-sm md:text-base leading-relaxed">
                  Advanced AI analyzes your facial expressions in real-time with high precision
                </Typography>
              </div>
            </div>
            
            <div className="bg-gradient-to-br from-purple-900/40 to-pink-900/40 rounded-2xl p-6 md:p-8 border border-purple-500/30 backdrop-blur-sm hover:border-purple-400/50 transition-all duration-300 transform hover:scale-105">
              <div className="text-center space-y-4">
                
                <Typography variant="h6" className="text-purple-400 font-bold text-lg md:text-xl">
                  Smart Recommendations
                </Typography>
                <Typography className="text-gray-300 text-sm md:text-base leading-relaxed">
                  Get personalized movie suggestions perfectly matched to your current mood
                </Typography>
              </div>
            </div>
            
            <div className="bg-gradient-to-br from-pink-900/40 to-blue-900/40 rounded-2xl p-6 md:p-8 border border-pink-500/30 backdrop-blur-sm hover:border-pink-400/50 transition-all duration-300 transform hover:scale-105">
              <div className="text-center space-y-4">
                
                <Typography variant="h6" className="text-pink-400 font-bold text-lg md:text-xl">
                  Seamless Experience
                </Typography>
                <Typography className="text-gray-300 text-sm md:text-base leading-relaxed">
                  Intuitive interface designed for the best user experience possible
                </Typography>
              </div>
            </div>
          </div>
        </div>
        
      </Container>
    </div>
  );
};

export default WelcomePage;
