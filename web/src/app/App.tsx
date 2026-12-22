import React, { useState } from 'react';
import { AnimatePresence } from 'framer-motion';
import { HashRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AppProvider, useApp } from './AppContext';
import { SplashScreen } from '../components/SplashScreen';
import { AppLayout } from '../layouts/AppLayout';
import { AuthPage } from '../pages/AuthPage';
import { DirectoryPage } from '../pages/DirectoryPage';
import { FeedPage } from '../pages/FeedPage';
import { FirebaseRequiredPage } from '../pages/FirebaseRequiredPage';
import { JobsPage } from '../pages/JobsPage';
import { MessagesPage } from '../pages/MessagesPage';
import { NotificationsPage } from '../pages/NotificationsPage';
import { OwnerCenterPage } from '../pages/OwnerCenterPage';
import { PortfolioPage } from '../pages/PortfolioPage';
import { ProfilePage } from '../pages/ProfilePage';
import { RecruitmentPage } from '../pages/RecruitmentPage';
import { SettingsPage } from '../pages/SettingsPage';
import { VerificationPage } from '../pages/VerificationPage';

const AppRouter: React.FC = () => {
  const { firebaseReady, authChecked, user, reducedMotion } = useApp();
  const [showSplash, setShowSplash] = useState(true);

  if (showSplash) {
    return (
      <AnimatePresence>
        <SplashScreen reducedMotion={reducedMotion} onFinished={() => setShowSplash(false)} />
      </AnimatePresence>
    );
  }

  if (!firebaseReady) {
    return <FirebaseRequiredPage />;
  }

  if (!authChecked) {
    return (
      <div className="splash" aria-label="Checking authentication">
        <div className="splash-slogan">AUTHENTICATING...</div>
      </div>
    );
  }

  if (!user) {
    return <AuthPage />;
  }

  return (
    <HashRouter>
      <Routes>
        <Route element={<AppLayout />}>
          <Route index element={<Navigate to="/feed" replace />} />
          <Route path="/feed" element={<FeedPage />} />
          <Route path="/directory" element={<DirectoryPage />} />
          <Route path="/portfolio" element={<PortfolioPage />} />
          <Route path="/jobs" element={<JobsPage />} />
          <Route path="/messages" element={<MessagesPage />} />
          <Route path="/notifications" element={<NotificationsPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route path="/recruitment" element={<RecruitmentPage />} />
          <Route path="/verification" element={<VerificationPage />} />
          <Route path="/settings" element={<SettingsPage />} />
          <Route path="/owner" element={<OwnerCenterPage />} />
          <Route path="*" element={<Navigate to="/feed" replace />} />
        </Route>
      </Routes>
    </HashRouter>
  );
};

export const App: React.FC = () => (
  <AppProvider>
    <AppRouter />
  </AppProvider>
);
