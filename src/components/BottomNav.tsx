import React from 'react';
import { useApp } from '../context/AppContext';
import { ScreenId } from '../types/scm';

interface BottomNavProps {
  activeTab: 'dashboard' | 'rules' | 'voicemail' | 'history' | 'settings';
}

const NAV_ITEMS: { id: ScreenId; label: string; icon: string }[] = [
  { id: 'dashboard', label: 'Home', icon: 'home' },
  { id: 'rules', label: 'Rules', icon: 'rule' },
  { id: 'voicemail', label: 'Voice Mail', icon: 'voicemail' },
  { id: 'history', label: 'History', icon: 'history' },
  { id: 'settings', label: 'Settings', icon: 'settings' },
];

export function BottomNav({ activeTab }: BottomNavProps) {
  const { navigate } = useApp();

  return (
    <nav
      aria-label="Primary navigation"
      className="fixed bottom-0 left-1/2 -translate-x-1/2 w-full max-w-[430px] lg:sticky lg:bottom-0 lg:left-auto lg:translate-x-0 z-30 bg-light-surface-container-lowest dark:bg-dark-surface-container-low border-t border-light-outline-variant/50 dark:border-dark-outline-variant/50 px-2 py-2 grid grid-cols-5 mt-auto shrink-0"
    >
      {NAV_ITEMS.map((item) => {
        const isActive = activeTab === item.id;
        return (
          <button
            key={item.id}
            type="button"
            onClick={() => navigate(item.id)}
            aria-current={isActive ? 'page' : undefined}
            className={`flex flex-col items-center gap-1 py-1 cursor-pointer transition-colors duration-state-change whitespace-nowrap shrink-0 focus-visible:outline-2 focus-visible:outline-light-primary rounded-md ${
              isActive
                ? 'text-light-primary dark:text-dark-primary'
                : 'text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-on-surface dark:hover:text-dark-on-surface'
            }`}
          >
            <span
              className={`px-4 py-1 rounded-full transition-colors duration-state-change ${
                isActive ? 'bg-light-secondary-container dark:bg-dark-secondary-container' : ''
              }`}
            >
              <span
                className={`material-symbols-outlined text-[20px] ${isActive ? 'material-symbols-filled' : ''}`}
                aria-hidden="true"
              >
                {item.icon}
              </span>
            </span>
            <span className="font-label text-label-sm">{item.label}</span>
          </button>
        );
      })}
    </nav>
  );
}
