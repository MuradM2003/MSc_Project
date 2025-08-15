import React, { createContext, useContext, useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import apiService from "../services/api";

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    checkAuthStatus();
  }, [navigate]);

  const checkAuthStatus = async () => {
    try {
      setLoading(true);
      const userData = await apiService.getMe();
      setUser(userData);
      setError(null);
    } catch (err) {
      setUser(null);
      setError(null);
    } finally {
      setLoading(false);
    }
  };

  const login = async (idToken) => {
      try {
      setLoading(true);
      setError(null);
       

      const userData = await apiService.googleAuth(idToken);
      
      setUser(userData);

      navigate("/emotion-detection");
      return userData;
    } catch (err) {
      
      setError(err.message || "Login failed");
      throw err;
    } finally {
      setLoading(false);
    }
  };

  const logout = async () => {
    try {
      setLoading(true);
      await apiService.logout();
      setUser(null);
      setError(null);
      navigate("/");
    } catch (err) {
      
      setUser(null);
      setError(null);
      navigate("/");
    } finally {
      setLoading(false);
    }
  };

  const clearError = () => {
    setError(null);
  };

  const refreshAuth = async () => {
    try {
      setLoading(true);
      const userData = await apiService.getMe();
      setUser(userData);
      setError(null);
      return userData;
    } catch (err) {
      
      setUser(null);
      setError(err.message || "Authentication refresh failed");
      throw err;
    } finally {
      setLoading(false);
    }
  };

  const value = {
    user,
    loading,
    error,
    login,
    logout,
    clearError,
    refreshAuth,
    isAuthenticated: !!user,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
