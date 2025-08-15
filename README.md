# Film Recommender - COMP6200_FINAL_PROJECT

An intelligent film recommendation system that combines real-time emotion detection with advanced machine learning to provide personalized movie and TV show suggestions based on your current emotional state.

**This project was developed as the final project for COMP6200 (MSc Dissertation) course.**

## Overview

This full-stack application leverages facial emotion recognition technology to analyze users' emotions in real-time and recommend movies/TV shows that match their mood. The system uses a comprehensive dataset of over 47,000 films and TV shows, enriched with emotional metadata and detailed information from IMDb and TMDB.

## Key Features

### Emotion Detection System
- **Real-time Facial Recognition**: Uses Face-API.js with TinyFaceDetector for live emotion analysis
- **Plutchik's Emotion Model**: Supports 8 core emotions (joy, sadness, anger, fear, disgust, surprise, trust, anticipation)
- **Manual Override**: Users can manually select emotions when automatic detection is insufficient
- **Webcam Integration**: Seamless camera access with privacy controls

### Intelligent Recommendations
- **Emotion-Based Filtering**: Matches movies to detected emotional states
- **Collaborative Filtering**: User-based recommendations based on similar taste patterns
- **Advanced Search Capabilities**: Filter by genres, release years, popularity, and mood
- **Large Dataset**: 47,911 movies and TV shows from the last 26 years
- **Randomized Results**: Prevents recommendation fatigue with shuffled results

### User Experience
- **Google OAuth Authentication**: Secure login with Google accounts
- **Personal Collections**: Maintain watchlists and liked movies
- **Discovery Mode**: Explore films without emotion constraints
- **Responsive Design**: Modern UI with Material-UI and Tailwind CSS
- **Progressive Web App**: Mobile-friendly interface

## Technology Stack

### Frontend
- **React 19.1.1**: Modern React with hooks and context
- **Material-UI**: Professional component library
- **Tailwind CSS**: Utility-first styling
- **Face-API.js**: Client-side emotion detection
- **Vite**: Fast build tool and development server
- **React Router**: Client-side routing

### Backend
- **Spring Boot 3.5.4**: Java enterprise framework
- **Spring Security**: Authentication and authorization
- **Spring Data JPA**: Database abstraction layer
- **MySQL**: Production database
- **JWT**: Secure token-based authentication
- **Google OAuth 2.0**: Third-party authentication

### Data Science & ML
- **Python**: Data processing and analysis
- **Pandas**: Data manipulation and cleaning
- **IMDb Datasets**: Official movie/TV show data
- **Emotion Prediction Models**: Custom ML models for mood classification
- **Jupyter Notebooks**: Data analysis and preprocessing

## Architecture

### System Components
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   Backend       │    │   Database      │
│   (React)       │◄──►│   (Spring Boot) │◄──►│   (MySQL)       │
│                 │    │                 │    │                 │
│ • Emotion UI    │    │ • REST APIs     │    │ • Media Data    │
│ • Face-API.js   │    │ • Authentication│    │ • User Data     │
│ • User Controls │    │ • Recommendations│    │ • Relationships │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Data Flow
1. **Emotion Detection**: Face-API.js analyzes user's facial expressions
2. **Emotion Processing**: Frontend maps detected emotions to Plutchik's model
3. **API Request**: Emotion data sent to Spring Boot backend
4. **Recommendation Engine**: Multiple algorithms applied:
   - Content-based filtering using emotion and genre matching
   - Collaborative filtering based on user similarity patterns
5. **Database Query**: Filtered recommendations retrieved from MySQL
6. **Response**: Personalized movie list returned to user

## Installation & Setup

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8.0+
- Python 3.8+ (for data processing)

### Backend Setup
1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Project/backend
   ```

2. **Configure database**
   ```bash
   # Create MySQL database
   mysql -u root -p
   CREATE DATABASE Film_Recommender;
   ```

3. **Update application properties**
   ```properties
   # backend/src/main/resources/application.properties
   spring.datasource.url=jdbc:mysql://localhost:3306/Film_Recommender
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

4. **Run the application**
   ```bash
   ./gradlew bootRun
   ```

### Frontend Setup
1. **Navigate to frontend directory**
   ```bash
   cd Project/frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Configure Google OAuth**
   ```javascript
   // Update GOOGLE_CLIENT_ID in src/App.jsx
   const GOOGLE_CLIENT_ID = "your_google_client_id"
   ```

4. **Start development server**
   ```bash
   npm run dev
   ```

### Data Setup
1. **Install Python dependencies**
   ```bash
   pip install pandas sqlalchemy pymysql jupyter
   ```

2. **Run data import notebook**
   ```bash
   jupyter notebook import_json.ipynb
   ```

## API Endpoints

### Authentication
- `POST /api/auth/google` - Google OAuth login
- `GET /api/auth/me` - Get current user info

### Recommendations
- `GET /api/recommendations` - Get filtered recommendations
  - Query parameters: `moods`, `genres`, `years`, `minVotes`, `maxVotes`, `page`
- `GET /api/user-media/similar` - Get collaborative filtering recommendations

### User Media Management
- `GET /api/user-media/watchlist` - Get user's watchlist
- `POST /api/user-media/watchlist/{mediaId}` - Add to watchlist
- `DELETE /api/user-media/watchlist/{mediaId}` - Remove from watchlist
- `GET /api/user-media/likes` - Get liked movies
- `POST /api/user-media/likes/{mediaId}` - Like a movie
- `DELETE /api/user-media/likes/{mediaId}` - Unlike a movie

### Media Discovery
- `GET /api/media/search` - Browse all media with filters

## Database Schema

### Core Tables
- **Media**: Movies and TV shows with metadata
- **User**: User profiles and authentication
- **Watchlist**: User's saved movies for later viewing
- **Like**: User's liked movies for recommendations



## Data Processing Pipeline

### Data Sources
1. **IMDb Official Datasets**: title.basics.tsv, title.ratings.tsv
2. **Custom Enrichment**: Additional metadata via web scraping
3. **Emotion Classification**: ML models for mood prediction

### Processing Steps
1. **Data Extraction**: Top 2,500 movies per year (last 26 years)
2. **Data Cleaning**: Handle missing values, normalize formats
3. **Emotion Mapping**: Predict emotional associations for each film
4. **Database Import**: Load processed data into MySQL

## Deployment

### Production Considerations
- Configure production database credentials
- Set up proper CORS policies
- Enable HTTPS for secure authentication
- Optimize Face-API.js model loading
- Implement proper error logging
- Set up monitoring and health checks

### Environment Variables
```bash
# Backend
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/Film_Recommender
SPRING_DATASOURCE_USERNAME=username
SPRING_DATASOURCE_PASSWORD=password
JWT_SECRET=your_jwt_secret


## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Future Enhancements

- **Advanced ML Models**: Improve emotion detection accuracy
- **Enhanced Collaborative Filtering**: Matrix factorization and deep learning approaches
- **Social Features**: Share recommendations with friends
- **Streaming Integration**: Direct links to Netflix, Hulu, etc.
- **Mobile App**: React Native implementation
- **Voice Commands**: Audio-based emotion detection
- **Hybrid Recommendations**: Combine multiple recommendation algorithms

## Academic Context

This project was developed as the dissertation project for **COMP6200 (MSc Dissertation)** course. 
It demonstrates the integration of multiple advanced technologies and research areas including:

- Full-stack web development with modern frameworks
- Real-time emotion detection and facial recognition
- Machine learning integration for personalized recommendations
- RESTful API design and implementation
- Database design and optimization for large datasets
- Authentication and security implementation
- Human-computer interaction through emotion analysis

## License

This project is developed as the final project for COMP6200. All rights reserved.

## Acknowledgments

- IMDb for providing comprehensive movie datasets
- Face-API.js team for emotion detection capabilities
- Spring Boot and React communities for excellent documentation
- Material-UI and Tailwind CSS for beautiful UI components