import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add request interceptor to ensure cookies are sent
apiClient.interceptors.request.use(
  (config) => {
    console.log(`Making ${config.method?.toUpperCase()} request to: ${config.url}`);
    
    // Ensure cookies are included for all requests
    config.withCredentials = true;
    
    return config;
  },
  (error) => {
    console.error('Request error:', error);
    return Promise.reject(error);
  }
);

apiClient.interceptors.response.use(
  (response) => {
    console.log(`Response received from ${response.config.url}:`, response.status);
    return response;
  },
  (error) => {
    console.error('Response error:', error.response?.status, error.response?.data);
    return Promise.reject(error);
  }
);

class ApiService {
  async googleAuth(idToken) {
    console.log('Sending Google auth request with token:', idToken.substring(0, 20) + '...');
    
    try {
      const response = await apiClient.post('/auth/google', { idToken });
      console.log('Google auth response status:', response.status);
      console.log('Google auth response data:', response.data);
      return response.data;
    } catch (error) {
      console.error('Google auth error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Authentication failed');
    }
  }

  async logout() {
    try {
      const response = await apiClient.post('/auth/logout');
      console.log('Logout successful');
      return response;
    } catch (error) {
      console.error('Logout error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Logout failed');
    }
  }

  async getMe() {
    try {
      const response = await apiClient.get('/auth/me');
      console.log('Get me response:', response.data);
      return response.data;
    } catch (error) {
      console.error('Get me error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to get user info');
    }
  }

  async getRecommendations({ genres = [], years = [], moods = [], minVotes, maxVotes, page = 1 }) {
    try {
      const params = {};
      if (genres.length) params.genresCsv = genres.join(',');
      if (years.length) params.yearsCsv = years.join(',');
      if (moods.length) params.moodsCsv = moods.join(',');
      if (minVotes != null) params.minVotes = minVotes;
      if (maxVotes != null) params.maxVotes = maxVotes;
      if (page) params.page = page;
      
      console.log('Making request with params:', params);
      const response = await apiClient.get('/api/recommendations', { params });
      console.log('Get recommendations response:', response.data);
      return response.data; // Backend returns List<Media> directly
    } catch (error) {
      console.error('Get recommendations error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to fetch recommendations');
    }
  }

  async searchMedia(query, page = 1, size = 20) {
    try {
      const params = { q: query, page, size };
      console.log('Making search request with params:', params);
      const response = await apiClient.get('/api/media/search', { params });
      console.log('Search response:', response.data);
      return response.data;
    } catch (error) {
      console.error('Search error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to search media');
    }
  }

  async getLikes() {
    try {
      const response = await apiClient.get('/api/likes');
      console.log('Get likes response:', response.data);
      return response.data;
    } catch (error) {
      console.error('Get likes error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to fetch likes');
    }
  }

  async addLike(mediaId) {
    try {
      const response = await apiClient.post(`/api/likes/${mediaId}`);
      console.log('Add like response:', response.status);
      return response.data;
    } catch (error) {
      console.error('Add like error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to add like');
    }
  }

  async removeLike(mediaId) {
    try {
      const response = await apiClient.delete(`/api/likes/${mediaId}`);
      console.log('Remove like response:', response.status);
      return response.data;
    } catch (error) {
      console.error('Remove like error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to remove like');
    }
  }

  async getWatchlist() {
    try {
      const response = await apiClient.get('/api/watchlist');
      console.log('Get watchlist response:', response.data);
      return response.data;
    } catch (error) {
      console.error('Get watchlist error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to fetch watchlist');
    }
  }

  async getWatchlistWithETag() {
    try {
      const response = await apiClient.get('/api/watchlist');
      const etag = response.headers?.etag || response.headers?.ETag || null;
      console.log('Get watchlist (with ETag) response:', { 
        data: response.data, 
        count: Array.isArray(response.data) ? response.data.length : 0, 
        etag,
        dataType: typeof response.data,
        isArray: Array.isArray(response.data)
      });
      
      // Ensure we return a valid structure
      if (!Array.isArray(response.data)) {
        console.warn('Watchlist response is not an array:', response.data);
        return { items: [], etag };
      }
      
      return { items: response.data, etag };
    } catch (error) {
      console.error('Get watchlist error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to fetch watchlist');
    }
  }

  async addToWatchlist(mediaId) {
    try {
      const response = await apiClient.post(`/api/watchlist/${mediaId}`);
      console.log('Add to watchlist response:', response.status);
      return response.data;
    } catch (error) {
      console.error('Add to watchlist error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to add to watchlist');
    }
  }

  async removeFromWatchlist(mediaId) {
    try {
      const response = await apiClient.delete(`/api/watchlist/${mediaId}`);
      const etag = response.headers?.etag || response.headers?.ETag || null;
      console.log('Remove from watchlist response:', response.status, 'etag:', etag);
      return { etag };
    } catch (error) {
      console.error('Remove from watchlist error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to remove from watchlist');
    }
  }

  async reorderWatchlist(order, etag) {
    try {
      const headers = etag ? { 'If-Match': etag } : {};
      console.log('Sending reorder request with headers:', headers, 'order:', order);
      
      const response = await apiClient.put('/api/watchlist', order, { headers });
      const newEtag = response.headers?.etag || response.headers?.ETag || null;
      console.log('Reorder watchlist response:', response.status, 'etag:', newEtag);
      return { etag: newEtag };
    } catch (error) {
      const status = error.response?.status;
      const currentEtag = error.response?.headers?.etag || error.response?.headers?.ETag || null;
      console.error('Reorder watchlist error:', status, error.response?.data || error.message, 'currentEtag:', currentEtag);
      
      // Don't throw authentication errors - just return a failure indicator
      if (status === 403 || status === 401) {
        console.warn('Authentication issue during reorder, but continuing...');
        return { error: 'auth_failed', message: 'Authentication issue during reorder' };
      } else if (status === 412) {
        const err = new Error('Precondition Failed');
        err.status = status;
        err.currentEtag = currentEtag;
        throw err;
      }
      
      // For other errors, return a failure indicator instead of throwing
      return { error: 'reorder_failed', message: error.response?.data?.message || error.message || 'Failed to reorder watchlist' };
    }
  }

  async getSimilarTasteRecommendations() {
    try {
      const response = await apiClient.get('/api/similar');
      console.log('Get similar taste recommendations response:', response.data);
      return response.data;
    } catch (error) {
      console.error('Get similar taste recommendations error:', error.response?.data || error.message);
      throw new Error(error.response?.data?.message || error.message || 'Failed to fetch similar taste recommendations');
    }
  }
}

export const apiService = new ApiService();
export default apiService;
