# Google OAuth Setup Instructions

## Getting Google OAuth Client ID

1. Go to the [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the Google+ API
4. Go to "Credentials" in the sidebar
5. Click "Create Credentials" > "OAuth 2.0 Client IDs"
6. Configure the OAuth consent screen if you haven't already
7. Choose "Web application" as the application type
8. Add your authorized JavaScript origins:
   - `http://localhost:5173` (for development)
   - Your production domain (when deployed)
9. Copy the Client ID and replace it in `src/App.jsx`

## Current Setup

Replace the placeholder in `src/App.jsx`:
```javascript
const GOOGLE_CLIENT_ID = "your-actual-google-client-id-here.apps.googleusercontent.com";
```

## Security Note

For production, consider using environment variables to store the Client ID instead of hardcoding it.
