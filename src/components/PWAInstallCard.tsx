import React, { useState } from 'react';
import { useOnlineStatus, usePWAInstall } from '../hooks/usePWAInstall';

export function PWAInstallCard({ compact = false }: { compact?: boolean }) {
  const { isInstallable, isInstalled, isIOS, isAndroid, install } = usePWAInstall();
  const [showGuide, setShowGuide] = useState(false);

  if (isInstalled) {
    return null;
  }

  const handleAction = async () => {
    if (isInstallable) {
      await install();
    } else {
      setShowGuide(true);
    }
  };

  const buttonLabel = isInstallable
    ? 'Install Android App'
    : isIOS
      ? 'Install on iPhone'
      : isAndroid
        ? 'Install on Android'
        : 'Install App on Phone';

  return (
    <>
      <section
        className={`bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3 ${
          compact ? 'p-4' : 'p-4'
        }`}
      >
        <div className="flex items-start gap-3">
          <div className="w-10 h-10 rounded-md bg-light-primary-container text-light-on-primary-container flex items-center justify-center shrink-0">
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              install_mobile
            </span>
          </div>
          <div className="min-w-0 flex-1">
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Android App Install
            </h2>
            <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Install Smart Call Manager on your Android home screen (offline-ready) or build the native Kotlin APK in Android Studio.
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={handleAction}
          className="w-full min-h-[44px] px-4 py-2 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-md flex items-center justify-center gap-2 cursor-pointer transition-colors duration-state-change"
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            download
          </span>
          {buttonLabel}
        </button>
      </section>

      {showGuide && (
        <div
          className="fixed inset-0 z-50 bg-light-scrim/50 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="w-full max-w-[350px] rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container p-5 shadow-xl flex flex-col gap-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40">
            <h3 className="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">
              {isIOS ? 'Install on iPhone / iPad' : 'Install on Android Phone'}
            </h3>
            {isIOS ? (
              <ol className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant list-decimal pl-5 flex flex-col gap-2">
                <li>Open the app URL in Safari.</li>
                <li>Tap the <strong>Share</strong> button at the bottom toolbar.</li>
                <li>Tap <strong>Add to Home Screen</strong> and confirm.</li>
              </ol>
            ) : (
              <div className="flex flex-col gap-3 font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                <div>
                  <p className="font-label text-label-md text-light-on-surface dark:text-dark-on-surface mb-1">
                    Option 1 — Instant Install (Android Chrome):
                  </p>
                  <ol className="list-decimal pl-5 flex flex-col gap-1">
                    <li>Open the shared app link in <strong>Google Chrome</strong> on Android.</li>
                    <li>Tap the <strong>⋮ menu</strong> (top-right) and choose <strong>Install app</strong> / <strong>Add to Home screen</strong>.</li>
                  </ol>
                </div>
                <div>
                  <p className="font-label text-label-md text-light-on-surface dark:text-dark-on-surface mb-1">
                    Option 2 — Native Android APK:
                  </p>
                  <p>
                    Open this project folder in <strong>Android Studio</strong> or run <code className="font-mono text-mono-sm">BUILD.bat</code> and <code className="font-mono text-mono-sm">INSTALL.bat</code> to build and install the native Kotlin APK with Dual-SIM &amp; Room DB.
                  </p>
                </div>
              </div>
            )}
            <div className="flex justify-end">
              <button
                type="button"
                onClick={() => setShowGuide(false)}
                className="min-h-[44px] px-4 py-2 rounded-md bg-light-primary-container text-light-on-primary-container font-label text-label-lg cursor-pointer"
              >
                Got it
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}

export function OfflineIndicator() {
  const isOnline = useOnlineStatus();

  if (isOnline) return null;

  return (
    <div
      role="status"
      className="fixed bottom-20 lg:bottom-4 left-4 z-50 flex items-center gap-2 rounded-md bg-semantic-warning-container text-semantic-on-warning-container border border-semantic-warning/30 px-3 py-2 font-label text-label-sm shadow-md"
    >
      <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
        cloud_off
      </span>
      Offline Mode — Local data active
    </div>
  );
}
