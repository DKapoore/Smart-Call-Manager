import React from 'react';
import { DesktopCompanion } from './components/DesktopCompanion';
import { OfflineIndicator } from './components/PWAInstallCard';
import { Toast } from './components/Toast';
import { AppProvider, useApp } from './context/AppContext';
import { AddEditRuleScreen } from './screens/AddEditRuleScreen';
import { AutomationActivityLogsScreen } from './screens/AutomationActivityLogsScreen';
import { CallHistoryScreen } from './screens/CallHistoryScreen';
import { DashboardScreen } from './screens/DashboardScreen';
import { DualSimManagementScreen } from './screens/DualSimManagementScreen';
import { GreetingRecordingScreen } from './screens/GreetingRecordingScreen';
import { NotificationsScreen } from './screens/NotificationsScreen';
import { OnboardingScreen } from './screens/OnboardingScreen';
import { PermissionsScreen } from './screens/PermissionsScreen';
import { SettingsScreen } from './screens/SettingsScreen';
import { SmartForwardingRulesScreen } from './screens/SmartForwardingRulesScreen';
import { SplashScreen } from './screens/SplashScreen';
import { SystemStatesScreen } from './screens/SystemStatesScreen';
import { VoiceMailSettingsScreen } from './screens/VoiceMailSettingsScreen';
import { VoiceMessageInboxScreen } from './screens/VoiceMessageInboxScreen';

function ScreenRouter() {
  const { screen } = useApp();

  switch (screen) {
    case 'splash':
      return <SplashScreen />;
    case 'onboarding':
      return <OnboardingScreen />;
    case 'permissions':
      return <PermissionsScreen />;
    case 'dashboard':
      return <DashboardScreen />;
    case 'rules':
      return <SmartForwardingRulesScreen />;
    case 'rule-form':
      return <AddEditRuleScreen />;
    case 'dual-sim':
      return <DualSimManagementScreen />;
    case 'voicemail':
      return <VoiceMailSettingsScreen />;
    case 'greeting-recording':
      return <GreetingRecordingScreen />;
    case 'voicemail-inbox':
      return <VoiceMessageInboxScreen />;
    case 'history':
      return <CallHistoryScreen />;
    case 'activity-logs':
      return <AutomationActivityLogsScreen />;
    case 'notifications':
      return <NotificationsScreen />;
    case 'settings':
      return <SettingsScreen />;
    case 'system-states':
      return <SystemStatesScreen />;
    default:
      return <DashboardScreen />;
  }
}

export default function App() {
  return (
    <AppProvider>
      <div className="min-h-screen w-full bg-light-surface dark:bg-dark-surface lg:bg-light-surface-container-low lg:dark:bg-dark-surface-container-lowest text-light-on-surface dark:text-dark-on-surface">
        <div className="lg:max-w-5xl lg:mx-auto lg:py-8 lg:px-6 lg:flex lg:items-start lg:justify-center lg:gap-8">
          <DesktopCompanion />
          <div className="w-full max-w-[430px] mx-auto lg:mx-0 lg:rounded-xl lg:border lg:border-light-outline-variant/40 lg:dark:border-dark-outline-variant/40 lg:shadow-lg lg:overflow-y-auto lg:h-[844px] scm-scroll relative bg-light-surface dark:bg-dark-surface">
            <ScreenRouter />
            <Toast />
          </div>
        </div>
        <OfflineIndicator />
      </div>
    </AppProvider>
  );
}
