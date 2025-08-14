import { Box, CircularProgress, Typography } from '@mui/material';

const LoadingSpinner = ({ message = 'Loading...' }) => {
  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-black flex flex-col items-center justify-center">
      <Box className="text-center space-y-6">
        <CircularProgress 
          size={60} 
          thickness={4}
          className="text-blue-400"
        />
        <Typography 
          variant="h6" 
          className="text-white font-medium"
        >
          {message}
        </Typography>
      </Box>
    </div>
  );
};

export default LoadingSpinner;
