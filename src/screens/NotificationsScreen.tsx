import React from 'react';
import { useApp } from '../context/AppContext';

export function NotificationsScreen() {
  const { notifications, markAllNotificationsRead, markNotificationRead, navigate, retryRule, goBack } =
    useApp();

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => goBack('dashboard')}
            aria-label="Back to Dashboard"
            className="inline-flex items-center justify-center w-11 h-11 rounded-full hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
          >
            <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
              arrow_back
            </span>
          </button>
          <h1 className="font-title text-title-lg text-light-on-surface dark:text-dark-on-surface">
            Notifications
          </h1>
        </div>
        <button
          type="button"
          onClick={markAllNotificationsRead}
          className="font-label text-label-md text-light-primary dark:text-dark-primary px-3 py-2 rounded-md hover:bg-light-surface-container-low cursor-pointer"
        >
          Mark all read
        </button>
      </header>

      <main className="flex flex-col gap-3 px-page-margin pt-4">
        {notifications.map((notif) => {
          const iconWrap =
            notif.kind === 'voicemail'
              ? 'bg-light-primary-container text-light-on-primary-container'
              : notif.kind === 'confirmed'
              ? 'bg-success-container text-on-success-container'
              : 'bg-light-error-container text-light-on-error-container';

          const iconName =
            notif.kind === 'voicemail'
              ? 'voicemail'
              : notif.kind === 'confirmed'
              ? 'check_circle'
              : 'error';

          return (
            <button
              key={notif.id}
              type="button"
              onClick={() => {
                markNotificationRead(notif.id);
                if (notif.kind === 'failed' && notif.ruleId) {
                  retryRule(notif.ruleId);
                } else if (notif.targetScreen) {
                  navigate(notif.targetScreen);
                }
              }}
              className={`w-full text-left rounded-lg p-4 flex items-start gap-3 cursor-pointer transition-colors duration-state-change ${
                notif.unread
                  ? 'bg-light-surface-container-low dark:bg-dark-surface-container-high border border-light-primary-container/50'
                  : 'bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/40 dark:border-dark-outline-variant/40'
              }`}
            >
              <span
                className={`w-10 h-10 rounded-md flex items-center justify-center shrink-0 ${iconWrap}`}
              >
                <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                  {iconName}
                </span>
              </span>
              <div className="flex flex-col gap-1 flex-1 min-w-0">
                <div className="flex items-center justify-between gap-2">
                  <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                    {notif.title}
                  </h2>
                  {notif.unread && (
                    <span className="font-label text-label-sm text-light-primary dark:text-dark-primary shrink-0">
                      New
                    </span>
                  )}
                </div>
                <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  {notif.subtitle}
                </p>
              </div>
            </button>
          );
        })}
      </main>
    </div>
  );
}
