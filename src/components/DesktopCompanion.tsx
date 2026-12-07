import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import { ScreenId, SimSlot } from '../types/scm';
import { PWAInstallCard } from './PWAInstallCard';

const SCREEN_GROUPS: { title: string; items: { id: ScreenId; label: string }[] }[] = [
  {
    title: 'Primary Workspace',
    items: [
      { id: 'dashboard', label: 'Dashboard' },
      { id: 'rules', label: 'Smart Forwarding Rules' },
      { id: 'rule-form', label: 'Add & Edit Rule' },
      { id: 'dual-sim', label: 'Dual SIM Management' },
      { id: 'history', label: 'Call History' },
      { id: 'settings', label: 'Settings' },
    ],
  },
  {
    title: 'Voice Mail & Inbox',
    items: [
      { id: 'voicemail', label: 'Voice Mail Settings' },
      { id: 'greeting-recording', label: 'Greeting Recording' },
      { id: 'voicemail-inbox', label: 'Voice Message Inbox' },
    ],
  },
  {
    title: 'Setup & Diagnostics',
    items: [
      { id: 'splash', label: 'Splash Screen' },
      { id: 'onboarding', label: 'Onboarding' },
      { id: 'permissions', label: 'Permissions' },
      { id: 'notifications', label: 'Notifications' },
      { id: 'activity-logs', label: 'Automation Activity Logs' },
      { id: 'system-states', label: 'System States' },
    ],
  },
];

export function DesktopCompanion() {
  const { screen, navigate, sims, simulateIncomingCall, theme, setTheme } = useApp();
  const [sim, setSim] = useState<SimSlot>(1);
  const [callerName, setCallerName] = useState('Ananya Sharma');
  const [callerNumber, setCallerNumber] = useState('+91 98201 11420');

  const handleSimulate = (e: React.FormEvent) => {
    e.preventDefault();
    if (!callerNumber.trim()) return;
    simulateIncomingCall(sim, callerNumber.trim(), callerName.trim() || 'Unknown Caller');
  };

  return (
    <aside className="hidden lg:flex flex-col gap-5 w-[320px] shrink-0">
      <PWAInstallCard compact />

      {/* Screen Directory */}
      <div className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-5 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-4">
        <div className="flex items-center justify-between gap-2">
          <div>
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Screen Explorer
            </h2>
            <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              15 interactive screens
            </p>
          </div>
          <button
            type="button"
            onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}
            aria-label="Toggle color theme"
            className="w-10 h-10 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface dark:text-dark-on-surface flex items-center justify-center cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              {theme === 'dark' ? 'light_mode' : 'dark_mode'}
            </span>
          </button>
        </div>

        <div className="flex flex-col gap-3">
          {SCREEN_GROUPS.map((group) => (
            <div key={group.title} className="flex flex-col gap-1">
              <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant px-2">
                {group.title}
              </span>
              <div className="flex flex-col gap-0.5">
                {group.items.map((item) => {
                  const active = screen === item.id;
                  return (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => navigate(item.id)}
                      className={`text-left px-2.5 py-1.5 rounded-md font-body text-body-sm transition-colors duration-state-change cursor-pointer ${
                        active
                          ? 'bg-light-primary-container text-light-on-primary-container font-medium'
                          : 'text-light-on-surface dark:text-dark-on-surface hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high'
                      }`}
                    >
                      {item.label}
                    </button>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Incoming Call Rule Tester */}
      <form
        onSubmit={handleSimulate}
        className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-5 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3"
      >
        <div>
          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Test Incoming Call
          </h2>
          <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Evaluates active forwarding rules and voicemail routing.
          </p>
        </div>

        <div className="grid grid-cols-2 gap-2">
          {([1, 2] as const).map((slot) => (
            <button
              key={slot}
              type="button"
              onClick={() => setSim(slot)}
              className={`min-h-[38px] px-3 rounded-md font-label text-label-sm cursor-pointer ${
                sim === slot
                  ? 'bg-light-primary-container text-light-on-primary-container'
                  : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface dark:text-dark-on-surface'
              }`}
            >
              SIM {slot} · {sims[slot].shortCarrier}
            </button>
          ))}
        </div>

        <label className="flex flex-col gap-1">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Caller Name
          </span>
          <input
            type="text"
            value={callerName}
            onChange={(e) => setCallerName(e.target.value)}
            className="w-full min-h-[40px] px-3 py-1.5 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high border border-light-outline-variant/50 font-body text-body-sm"
          />
        </label>

        <label className="flex flex-col gap-1">
          <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Caller Number
          </span>
          <input
            type="tel"
            value={callerNumber}
            onChange={(e) => setCallerNumber(e.target.value)}
            className="w-full min-h-[40px] px-3 py-1.5 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high border border-light-outline-variant/50 font-mono text-mono-sm tabular-nums"
          />
        </label>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => {
              setSim(1);
              setCallerName('Ananya Sharma');
              setCallerNumber('+91 98201 11420');
            }}
            className="flex-1 py-1.5 px-2 rounded-DEFAULT bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface-variant dark:text-dark-on-surface-variant font-label text-label-sm cursor-pointer"
          >
            VIP Rule Match
          </button>
          <button
            type="button"
            onClick={() => {
              setSim(1);
              setCallerName('Meera Nair');
              setCallerNumber('+91 99001 22334');
            }}
            className="flex-1 py-1.5 px-2 rounded-DEFAULT bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface-variant dark:text-dark-on-surface-variant font-label text-label-sm cursor-pointer"
          >
            Voicemail Drop
          </button>
        </div>

        <button
          type="submit"
          className="w-full min-h-[44px] px-4 py-2 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-md flex items-center justify-center gap-2 cursor-pointer"
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            call_received
          </span>
          Simulate Incoming Call
        </button>
      </form>
    </aside>
  );
}
