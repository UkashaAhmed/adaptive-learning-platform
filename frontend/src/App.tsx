import React, { useState } from 'react';
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from 'react-query';
import { Box, AppBar, Toolbar, Typography, Button, Container, CircularProgress } from '@mui/material';
import { AdaptiveLearningInterface, ProgressDashboard, AdvancedFeatures } from './components';
import { UserSelection } from './components/UserSelection/UserSelection';
import { AuthPage } from './components/Auth/AuthPage';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import { LocalizationProvider } from './hooks/useMultilingualLocalization';
import './App.css';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 3,
      staleTime: 5 * 60 * 1000, // 5 minutes
    },
  },
});

// Professional theme with modern color palette
const theme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#2563eb', // Modern blue
      light: '#60a5fa',
      dark: '#1d4ed8',
    },
    secondary: {
      main: '#7c3aed', // Professional purple
      light: '#a78bfa',
      dark: '#5b21b6',
    },
    background: {
      default: '#f8fafc', // Light gray background
      paper: '#ffffff',
    },
    text: {
      primary: '#1e293b', // Dark slate
      secondary: '#64748b', // Medium slate
    },
    success: {
      main: '#10b981', // Modern green
      light: '#34d399',
      dark: '#059669',
    },
    warning: {
      main: '#f59e0b', // Amber
      light: '#fbbf24',
      dark: '#d97706',
    },
    error: {
      main: '#ef4444', // Modern red
      light: '#f87171',
      dark: '#dc2626',
    },
    info: {
      main: '#06b6d4', // Cyan
      light: '#22d3ee',
      dark: '#0891b2',
    },
  },
  typography: {
    fontSize: 16,
    h1: {
      fontSize: '2.5rem',
      fontWeight: 600,
    },
    h2: {
      fontSize: '2rem',
      fontWeight: 600,
    },
    h3: {
      fontSize: '1.75rem',
      fontWeight: 600,
    },
    body1: {
      fontSize: '1rem',
      lineHeight: 1.6,
    },
    button: {
      fontSize: '1rem',
      fontWeight: 500,
    },
  },
  components: {
    MuiButton: {
      styleOverrides: {
        root: {
          minHeight: '44px', // WCAG AA touch target size
          minWidth: '44px',
          fontSize: '1rem',
          borderRadius: '8px',
          textTransform: 'none',
          '&:focus': {
            outline: '3px solid #1976d2',
            outlineOffset: '2px',
          },
        },
      },
    },
    MuiTab: {
      styleOverrides: {
        root: {
          minHeight: '44px',
          fontSize: '1rem',
          textTransform: 'none',
          '&:focus': {
            outline: '3px solid #1976d2',
            outlineOffset: '2px',
          },
        },
      },
    },
    MuiIconButton: {
      styleOverrides: {
        root: {
          minWidth: '44px',
          minHeight: '44px',
          '&:focus': {
            outline: '3px solid #1976d2',
            outlineOffset: '2px',
          },
        },
      },
    },
    MuiSlider: {
      styleOverrides: {
        thumb: {
          width: 24,
          height: 24,
          '&:focus': {
            boxShadow: '0 0 0 8px rgba(25, 118, 210, 0.2)',
          },
        },
      },
    },
  },
});

function AppContent() {
  const { user, logout, loading } = useAuth();
  // User management state
  const [currentChild, setCurrentChild] = useState<any>(null);
  const [currentView, setCurrentView] = useState<'user-select' | 'learning' | 'progress' | 'advanced'>('user-select');

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh">
        <CircularProgress size={60} />
      </Box>
    );
  }

  if (!user) {
    return <AuthPage />;
  }

  const handleChildSelect = (child: any) => {
    console.log('Child selected:', child);
    setCurrentChild(child);
    setCurrentView('learning');
    console.log('View set to learning, currentChild:', child);
  };

  const handleLogout = () => {
    setCurrentChild(null);
    setCurrentView('user-select');
  };

  return (
    <Box sx={{ flexGrow: 1, minHeight: '100vh' }}>


            {/* Navigation Bar - only show when user is selected */}
            {currentChild && (
              <AppBar 
                position="static" 
                elevation={0} 
                sx={{ 
                  zIndex: 1100,
                  background: 'linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%)',
                  borderBottom: '1px solid rgba(255,255,255,0.1)'
                }}
              >
                <Toolbar sx={{ py: 1 }}>
                  <Typography 
                    variant="h6" 
                    component="h1" 
                    sx={{ 
                      flexGrow: 1, 
                      fontWeight: 700,
                      fontSize: '1.5rem',
                      color: 'white'
                    }}
                  >
                    🧠 Adaptive Learning Platform
                  </Typography>
                  
                  {/* User Info */}
                  <Box 
                    display="flex" 
                    alignItems="center" 
                    gap={2} 
                    mr={3}
                    sx={{
                      backgroundColor: 'rgba(255,255,255,0.1)',
                      borderRadius: '12px',
                      px: 2,
                      py: 1
                    }}
                  >
                    <Typography variant="body1" sx={{ color: 'white', fontWeight: 500 }}>
                      {currentChild.avatar} {currentChild.name}
                    </Typography>
                  </Box>

                  <Button
                    color="inherit"
                    onClick={() => setCurrentView('learning')}
                    sx={{ 
                      mr: 1,
                      backgroundColor: currentView === 'learning' ? 'rgba(255,255,255,0.2)' : 'transparent',
                      borderRadius: '8px',
                      px: 2,
                      py: 1,
                      fontWeight: 500,
                      '&:hover': {
                        backgroundColor: 'rgba(255,255,255,0.15)',
                      }
                    }}
                    aria-pressed={currentView === 'learning'}
                  >
                    Learning
                  </Button>
                  <Button
                    color="inherit"
                    onClick={() => setCurrentView('progress')}
                    sx={{ 
                      mr: 1,
                      backgroundColor: currentView === 'progress' ? 'rgba(255,255,255,0.2)' : 'transparent',
                      borderRadius: '8px',
                      px: 2,
                      py: 1,
                      fontWeight: 500,
                      '&:hover': {
                        backgroundColor: 'rgba(255,255,255,0.15)',
                      }
                    }}
                    aria-pressed={currentView === 'progress'}
                  >
                    Progress
                  </Button>
                  <Button
                    color="inherit"
                    onClick={() => setCurrentView('advanced')}
                    sx={{ 
                      mr: 2,
                      backgroundColor: currentView === 'advanced' ? 'rgba(255,255,255,0.2)' : 'transparent',
                      borderRadius: '8px',
                      px: 2,
                      py: 1,
                      fontWeight: 500,
                      '&:hover': {
                        backgroundColor: 'rgba(255,255,255,0.15)',
                      }
                    }}
                    aria-pressed={currentView === 'advanced'}
                  >
                    Advanced
                  </Button>
                  <Button
                    color="inherit"
                    onClick={logout}
                    sx={{ 
                      backgroundColor: 'rgba(255,255,255,0.1)',
                      borderRadius: '8px',
                      px: 2,
                      py: 1,
                      fontWeight: 500,
                      border: '1px solid rgba(255,255,255,0.2)',
                      '&:hover': {
                        backgroundColor: 'rgba(255,255,255,0.2)',
                      }
                    }}
                  >
                    Logout
                  </Button>
                </Toolbar>
              </AppBar>
            )}

            {/* Main Content */}
            <Box component="main" role="main">
              {/* DEBUG: App routing */}
              {/* Removed debug box for cleaner professional look */}
              
              <Routes>
                <Route 
                  path="/" 
                  element={
                    currentView === 'user-select' ? (
                      <Container maxWidth="lg" sx={{ py: 4 }}>
                        <UserSelection 
                          onChildSelect={handleChildSelect}
                          selectedChildId={currentChild?.id}
                        />
                      </Container>
                    ) : currentView === 'learning' ? (
                      <Box sx={{ 
                        background: 'linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%)',
                        minHeight: 'calc(100vh - 80px)',
                        py: 3
                      }}>
                        <AdaptiveLearningInterface 
                          childId={currentChild?.id || 1}
                          onInteraction={(interaction) => {
                            console.log('Interaction recorded:', interaction);
                          }}
                        />
                      </Box>
                    ) : currentView === 'progress' ? (
                      <ProgressDashboard 
                        childId={currentChild?.id || 1}
                        userRole={user?.role === 'PARENT' ? 'parent' : 'teacher'}
                      />
                    ) : (
                      <AdvancedFeatures 
                        childId={currentChild?.id || 1}
                        onFeatureToggle={(feature, enabled) => {
                          console.log(`Advanced feature ${feature} ${enabled ? 'enabled' : 'disabled'}`);
                        }}
                      />
                    )
                  } 
                />
                <Route 
                  path="/learning" 
                  element={
                    currentChild ? (
                      <AdaptiveLearningInterface 
                        childId={currentChild.id}
                        onInteraction={(interaction) => {
                          console.log('Interaction recorded:', interaction);
                        }}
                      />
                    ) : (
                      <Navigate to="/" replace />
                    )
                  } 
                />
                <Route 
                  path="/progress" 
                  element={
                    currentChild ? (
                      <ProgressDashboard 
                        childId={currentChild.id}
                        userRole={user?.role === 'PARENT' ? 'parent' : 'teacher'}
                      />
                    ) : (
                      <Navigate to="/" replace />
                    )
                  } 
                />
                <Route 
                  path="/advanced" 
                  element={
                    currentChild ? (
                      <AdvancedFeatures 
                        childId={currentChild.id}
                        onFeatureToggle={(feature, enabled) => {
                          console.log(`Advanced feature ${feature} ${enabled ? 'enabled' : 'disabled'}`);
                        }}
                      />
                    ) : (
                      <Navigate to="/" replace />
                    )
                  } 
                />
                <Route path="*" element={<Navigate to="/" replace />} />
              </Routes>
            </Box>

            {/* Accessibility Features */}
            <Box
              component="div"
              sx={{
                position: 'fixed',
                top: -9999,
                left: -9999,
                width: 1,
                height: 1,
                overflow: 'hidden',
              }}
              role="region"
              aria-live="polite"
              aria-atomic="true"
              id="accessibility-announcements"
            >
              {/* Screen reader announcements will be inserted here */}
            </Box>

            {/* Skip Links */}
            <Box
              component="a"
              href="#main-content"
              sx={{
                position: 'absolute',
                left: '-9999px',
                zIndex: 9999,
                padding: 1,
                backgroundColor: 'primary.main',
                color: 'primary.contrastText',
                textDecoration: 'none',
                borderRadius: 1,
                '&:focus': {
                  position: 'fixed',
                  top: 16,
                  left: 16,
                },
              }}
            >
              Skip to main content
            </Box>
          </Box>
  );
}

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={theme}>
        <CssBaseline />
        <AuthProvider>
          <LocalizationProvider>
            <Router>
              <AppContent />
            </Router>
          </LocalizationProvider>
        </AuthProvider>
      </ThemeProvider>
    </QueryClientProvider>
  );
}

export default App;