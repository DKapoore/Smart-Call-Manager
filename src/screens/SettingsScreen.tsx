import React, { useState } from 'react';
import { BottomNav } from '../components/BottomNav';
import { PWAInstallCard } from '../components/PWAInstallCard';
import { useApp } from '../context/AppContext';

export function SettingsScreen() {
  const {
    theme,
    setTheme,
    navigate,
    storageUsedMb,
    clearRecordingCache,
    lastBackupLabel,
    runBackupNow,
    resetAllData,
  } = useApp();

  const [showPrivacyModal, setShowPrivacyModal] = useState(false);

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-md bg-light-primary-container text-light-on-primary-container flex items-center justify-center shadow-sm">
            <span className="material-symbols-outlined material-symbols-filled text-[20px]" aria-hidden="true">
              settings
            </span>
          </div>
          <h1 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Settings
          </h1>
        </div>
      </header>

      <main className="flex-1 flex flex-col gap-4 px-page-margin pt-4 pb-24 lg:pb-6">
        <PWAInstallCard />

        {/* Theme Selection */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3">
          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Theme Selection
          </h2>
          <div className="grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => setTheme('light')}
              className={`min-h-[44px] px-4 py-2 rounded-md font-label text-label-md flex items-center justify-center gap-2 cursor-pointer transition-colors duration-state-change ${
                theme === 'light'
                  ? 'bg-light-primary-container text-light-on-primary-container'
                  : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface dark:text-dark-on-surface'
              }`}
            >
              <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                light_mode
              </span>
              Light Mode
            </button>
            <button
              type="button"
              onClick={() => setTheme('dark')}
              className={`min-h-[44px] px-4 py-2 rounded-md font-label text-label-md flex items-center justify-center gap-2 cursor-pointer transition-colors duration-state-change ${
                theme === 'dark'
                  ? 'bg-dark-primary-container text-dark-on-primary-container'
                  : 'bg-dark-surface-container text-dark-on-surface'
              }`}
            >
              <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                dark_mode
              </span>
              Dark Mode
            </button>
          </div>
        </section>

        {/* Settings List */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg border border-light-outline-variant/40 dark:border-dark-outline-variant/40 divide-y divide-light-outline-variant/30 dark:divide-dark-outline-variant/30 overflow-hidden">
          <button
            type="button"
            onClick={() => navigate('dual-sim')}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                sim_card
              </span>
              <span className="font-body text-body-md">SIM Management</span>
            </div>
            <span className="material-symbols-outlined text-[20px] text-light-on-surface-variant dark:text-dark-on-surface-variant" aria-hidden="true">
              chevron_right
            </span>
          </button>

          <button
            type="button"
            onClick={() => navigate('notifications')}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                notifications
              </span>
              <span className="font-body text-body-md">Notification Settings</span>
            </div>
            <span className="material-symbols-outlined text-[20px] text-light-on-surface-variant dark:text-dark-on-surface-variant" aria-hidden="true">
              chevron_right
            </span>
          </button>

          <button
            type="button"
            onClick={() => navigate('voicemail')}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                voicemail
              </span>
              <span className="font-body text-body-md">Voice Mail Settings</span>
            </div>
            <span className="material-symbols-outlined text-[20px] text-light-on-surface-variant dark:text-dark-on-surface-variant" aria-hidden="true">
              chevron_right
            </span>
          </button>

          <button
            type="button"
            onClick={() => navigate('permissions')}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                verified_user
              </span>
              <span className="font-body text-body-md">Permissions Management</span>
            </div>
            <span className="material-symbols-outlined text-[20px] text-light-on-surface-variant dark:text-dark-on-surface-variant" aria-hidden="true">
              chevron_right
            </span>
          </button>

          <button
            type="button"
            onClick={() => setShowPrivacyModal(true)}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                lock
              </span>
              <span className="font-body text-body-md">Privacy &amp; Security</span>
            </div>
            <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Local only
            </span>
          </button>

          <button
            type="button"
            onClick={clearRecordingCache}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                folder
              </span>
              <span className="font-body text-body-md">Recording Storage</span>
            </div>
            <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
              {storageUsedMb.toFixed(1)} MB
            </span>
          </button>

          <button
            type="button"
            onClick={runBackupNow}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                backup
              </span>
              <span className="font-body text-body-md">Backup &amp; Restore</span>
            </div>
            <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              {lastBackupLabel}
            </span>
          </button>

          <button
            type="button"
            onClick={() => navigate('system-states')}
            className="w-full flex items-center justify-between px-4 py-3.5 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer text-left"
          >
            <div className="flex items-center gap-3">
              <span className="material-symbols-outlined text-[20px] text-light-primary dark:text-dark-primary" aria-hidden="true">
                info
              </span>
              <span className="font-body text-body-md">About App &amp; System States</span>
            </div>
            <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
              v2.4.0
            </span>
          </button>
        </section>

        {/* Quick Flow Links */}
        <section className="grid grid-cols-2 gap-2">
          <button
            type="button"
            onClick={() => navigate('onboarding')}
            className="min-h-[44px] px-3 py-2 rounded-md border border-light-outline-variant/60 dark:border-dark-outline-variant/60 text-light-on-surface dark:text-dark-on-surface font-label text-label-md hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
          >
            Replay Onboarding
          </button>
          <button
            type="button"
            onClick={resetAllData}
            className="min-h-[44px] px-3 py-2 rounded-md border border-light-outline-variant/60 dark:border-dark-outline-variant/60 text-light-primary dark:text-dark-primary font-label text-label-md hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
          >
            Reset Demo Data
          </button>
        </section>
      </main>

      {showPrivacyModal && (
        <div
          className="fixed inset-0 z-50 bg-light-scrim/50 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="w-full max-w-[340px] rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container p-6 shadow-xl flex flex-col gap-4">
            <h2 className="font-headline text-headline-md text-light-on-surface dark:text-dark-on-surface">
              Privacy &amp; Security
            </h2>
            <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
              All forwarding rules, caller lists, and voicemail recordings are stored locally on your device. No call logs are uploaded to external servers.
            </p>
            <div className="flex justify-end">
              <button
                type="button"
                onClick={() => setShowPrivacyModal(false)}
                className="min-h-[44px] px-4 py-2 rounded-md bg-light-primary-container text-light-on-primary-container font-label text-label-lg cursor-pointer"
              >
                Got it
              </button>
            </div>
          </div>
        </div>
      )}

      <BottomNav activeTab="settings" />
    </div>
  );
}
