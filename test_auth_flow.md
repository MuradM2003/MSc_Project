# Authentication Flow Test Guide

## Backend Setup
1. Ensure MySQL is running and the database `Film_Recommender` exists
2. Start the backend: `cd backend && ./gradlew bootRun`
3. Backend will run on `http://localhost:8080`

## Frontend Setup
1. Start the frontend: `cd frontend && npm run dev`
2. Frontend will run on `http://localhost:5173`

## Testing the Authentication Flow

### 1. Initial State
- Open `http://localhost:5173`
- You should see the welcome page with Google OAuth and Demo Login buttons
- No user should be authenticated

### 2. Demo Login Test
- Click "Demo Login" button
- Should redirect to `/emotion-detection`
- Should show user info (Demo user)
- Should have logout button

### 3. Google OAuth Test
- Click Google Sign In button
- Complete Google OAuth flow
- Should redirect to `/emotion-detection`
- Should show real user info from Google
- Should have logout button

### 4. Protected Routes Test
- Try to access `/emotion-detection` directly without auth
- Should redirect to welcome page
- Try to access `/recommendations` directly without auth
- Should redirect to welcome page

### 5. Logout Test
- Click logout button
- Should redirect to welcome page
- Should clear authentication state
- Try to access protected routes again - should redirect

### 6. Session Persistence Test
- Login with demo or Google
- Refresh the page
- Should stay logged in
- User info should persist

## API Endpoints to Verify

### POST /auth/google
- Accepts Google ID token
- Returns user info
- Sets JWT cookie

### POST /auth/logout
- Clears JWT cookie
- Returns 200 OK

### GET /auth/me
- Requires valid JWT cookie
- Returns current user info
- Returns 401 if no valid token

## Expected Behavior

1. **Authentication State Management**: Frontend should properly track auth state
2. **Protected Routes**: Unauthenticated users should be redirected
3. **JWT Cookies**: Backend should set secure HTTP-only cookies
4. **Error Handling**: Proper error messages for failed auth attempts
5. **Loading States**: Loading indicators during auth operations
6. **User Info Display**: Authenticated user info should be visible

## Troubleshooting

### Common Issues:
1. **CORS errors**: Check backend CORS configuration
2. **Cookie not set**: Verify cookie settings in AuthService
3. **JWT parsing errors**: Check JWT secret and algorithm
4. **Database connection**: Ensure MySQL is running and accessible

### Debug Steps:
1. Check browser console for errors
2. Check backend logs for exceptions
3. Verify JWT token in browser cookies
4. Test API endpoints with Postman/curl
