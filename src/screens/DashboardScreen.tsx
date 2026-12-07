import React from 'react';
import { BottomNav } from '../components/BottomNav';
import { Switch } from '../components/Switch';
import { useApp } from '../context/AppContext';

export function DashboardScreen() {
  const {
    navigate,
    masterAutomation,
    setMasterAutomation,
    sims,
    toggleSim,
    rules,
    voiceMessages,
    notifications,
    activityLogs,
  } = useApp();

  const unreadNotifs = notifications.filter((n) => n.unread).length;
  const unreadMsgs = voiceMessages.filter((m) => m.unread).length;
  const activeForwardingCount = rules.filter((r) => r.enabled).length;
  const latestConfirmed = activityLogs.find((l) => l.status === 'successful');

  const activeSimSummary =
    sims[1].enabled && sims[2].enabled
      ? 'Monitoring SIM 1 & SIM 2'
      : sims[1].enabled
      ? 'Monitoring SIM 1 only'
      : sims[2].enabled
      ? 'Monitoring SIM 2 only'
      : 'Both SIMs paused';

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col">
      {/* App Shell Header */}
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-md bg-light-primary-container text-light-on-primary-container flex items-center justify-center shadow-sm">
            <span className="material-symbols-outlined material-symbols-filled text-[20px]" aria-hidden="true">
              phone_forwarded
            </span>
          </div>
          <div>
            <h1 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Smart Call Manager
            </h1>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => navigate('notifications')}
            aria-label="Notifications"
            className="relative inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant/50 dark:border-dark-outline-variant/50 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              notifications
            </span>
            {unreadNotifs > 0 && (
              <span className="absolute top-2.5 right-2.5 w-2 h-2 rounded-full bg-light-primary-container" />
            )}
          </button>
          <button
            type="button"
            onClick={() => navigate('settings')}
            aria-label="Settings"
            className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant/50 dark:border-dark-outline-variant/50 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              settings
            </span>
          </button>
        </div>
      </header>

      <main className="flex-1 flex flex-col gap-section px-page-margin pt-4 pb-24 lg:pb-6">
        {/* Master Automation Status Card */}
        <section
          aria-label="Automation status"
          className="rounded-lg bg-dark-surface-container-low dark:bg-dark-surface-container text-dark-on-surface p-4 shadow-sm flex flex-col gap-3"
        >
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5">
              <span className="w-9 h-9 rounded-md bg-dark-primary-container text-dark-on-primary-container flex items-center justify-center">
                <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                  bolt
                </span>
              </span>
              <div>
                <h2 className="font-title text-title-md text-dark-on-surface">Call Automation</h2>
                <p className="font-body text-body-sm text-dark-on-surface-variant">
                  {masterAutomation ? `Active · ${activeSimSummary}` : 'Paused · Rules will not trigger'}
                </p>
              </div>
            </div>
            <Switch
              checked={masterAutomation}
              onChange={() => setMasterAutomation(!masterAutomation)}
              ariaLabel="Toggle master call automation"
              darkSurface
            />
          </div>

          <div className="grid grid-cols-2 gap-3 pt-2 border-t border-dark-outline-variant/40">
            <div>
              <span className="font-label text-label-sm text-dark-on-surface-variant">Last Activity</span>
              <p className="font-mono text-mono-sm text-dark-on-surface tabular-nums">
                {latestConfirmed ? `Today, ${latestConfirmed.timestamp.replace(':04 ', ' ')}` : 'Today, 10:18 AM'}
              </p>
            </div>
            <div>
              <span className="font-label text-label-sm text-dark-on-surface-variant">Last Confirmed Op</span>
              <p className="font-body text-body-sm text-dark-on-surface truncate">Office VIP (SIM 1)</p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => navigate('activity-logs')}
            className="flex items-center justify-between gap-2 px-3 py-2 rounded-md bg-warning-container text-on-warning-container text-left cursor-pointer hover:opacity-95"
          >
            <div className="flex items-center gap-2">
              <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                info
              </span>
              <span className="font-body text-body-sm">
                SIM 2 automatic voicemail unsupported by carrier
              </span>
            </div>
            <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
              chevron_right
            </span>
          </button>
        </section>

        {/* SIM Status Cards */}
        <section className="flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              SIM Status
            </h2>
            <button
              type="button"
              onClick={() => navigate('dual-sim')}
              className="font-label text-label-md text-light-primary dark:text-dark-primary cursor-pointer hover:underline"
            >
              Manage SIMs
            </button>
          </div>
          <div className="grid grid-cols-1 gap-3">
            {([1, 2] as const).map((slot) => {
              const sim = sims[slot];
              return (
                <article
                  key={slot}
                  className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex items-center justify-between gap-3"
                >
                  <div className="flex flex-col gap-1">
                    <div className="flex items-center gap-2 flex-wrap">
                      <span
                        className={`px-2 py-0.5 rounded-sm font-label text-label-sm ${
                          slot === 1
                            ? 'bg-light-primary-container text-light-on-primary-container'
                            : 'bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container'
                        }`}
                      >
                        SIM {slot}
                      </span>
                      <h3 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                        {sim.carrier}
                      </h3>
                      <span
                        className={`px-2 py-0.5 rounded-DEFAULT font-label text-label-sm ${
                          sim.enabled
                            ? 'bg-success-container text-on-success-container'
                            : 'bg-unsupported-container text-on-unsupported-container'
                        }`}
                      >
                        {sim.enabled ? sim.badgeText : 'Paused'}
                      </span>
                    </div>
                    <p className="font-mono text-mono-md text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                      {sim.number}
                    </p>
                  </div>
                  <Switch
                    checked={sim.enabled}
                    onChange={() => toggleSim(slot)}
                    ariaLabel={`Enable SIM ${slot}`}
                  />
                </article>
              );
            })}
          </div>
        </section>

        {/* Statistics Grid */}
        <section className="flex flex-col gap-3">
          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Overview
          </h2>
          <div className="grid grid-cols-2 gap-3">
            <button
              type="button"
              onClick={() => navigate('rules')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-3.5 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-1 cursor-pointer hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high"
            >
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Total Rules
              </span>
              <span className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface tabular-nums">
                {rules.length}
              </span>
            </button>
            <button
              type="button"
              onClick={() => navigate('rules')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-3.5 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-1 cursor-pointer hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high"
            >
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Active Forwarding
              </span>
              <span className="font-headline text-headline-lg-mobile text-light-primary dark:text-dark-primary tabular-nums">
                {activeForwardingCount}
              </span>
            </button>
            <button
              type="button"
              onClick={() => navigate('voicemail-inbox')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-3.5 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-1 cursor-pointer hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high"
            >
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Voice Messages
              </span>
              <span className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface tabular-nums">
                {voiceMessages.length}
              </span>
            </button>
            <button
              type="button"
              onClick={() => navigate('voicemail-inbox')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-3.5 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-1 cursor-pointer hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high"
            >
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Unread Messages
              </span>
              <span className="font-headline text-headline-lg-mobile text-light-primary dark:text-dark-primary tabular-nums">
                {unreadMsgs}
              </span>
            </button>
          </div>
        </section>

        {/* Quick Actions */}
        <section className="flex flex-col gap-3">
          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Quick Actions
          </h2>
          <div className="grid grid-cols-2 gap-3">
            <button
              type="button"
              onClick={() => navigate('rules')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high flex flex-col gap-2 cursor-pointer"
            >
              <div className="w-10 h-10 rounded-md bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary flex items-center justify-center">
                <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                  phone_forwarded
                </span>
              </div>
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Smart Forwarding
              </span>
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Manage caller rules
              </span>
            </button>

            <button
              type="button"
              onClick={() => navigate('voicemail')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high flex flex-col gap-2 cursor-pointer"
            >
              <div className="w-10 h-10 rounded-md bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary flex items-center justify-center">
                <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                  voicemail
                </span>
              </div>
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Voice Mail
              </span>
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Greetings &amp; beep
              </span>
            </button>

            <button
              type="button"
              onClick={() => navigate('voicemail-inbox')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high flex flex-col gap-2 cursor-pointer"
            >
              <div className="flex items-center justify-between w-full">
                <div className="w-10 h-10 rounded-md bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary flex items-center justify-center">
                  <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                    inbox
                  </span>
                </div>
                {unreadMsgs > 0 && (
                  <span className="px-2 py-0.5 rounded-full bg-light-primary-container text-light-on-primary-container font-label text-label-sm tabular-nums">
                    {unreadMsgs} New
                  </span>
                )}
              </div>
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Voice Inbox
              </span>
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Listen &amp; call back
              </span>
            </button>

            <button
              type="button"
              onClick={() => navigate('history')}
              className="text-left bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high flex flex-col gap-2 cursor-pointer"
            >
              <div className="w-10 h-10 rounded-md bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary flex items-center justify-center">
                <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                  history
                </span>
              </div>
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Call History
              </span>
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Logs &amp; callbacks
              </span>
            </button>
          </div>
        </section>
      </main>

      <BottomNav activeTab="dashboard" />
    </div>
  );
}
