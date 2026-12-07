import React from 'react';
import { useApp } from '../context/AppContext';

export function Toast() {
  const { toast } = useApp();
  if (!toast) return null;

  const toneStyles: Record<typeof toast.tone, string> = {
    info: 'bg-light-inverse-surface text-light-inverse-on-surface dark:bg-dark-inverse-surface dark:text-dark-inverse-on-surface',
    success: 'bg-success text-on-success',
    warning: 'bg-warning text-on-warning',
    error: 'bg-light-error text-light-on-error',
  };

  const toneIcon: Record<typeof toast.tone, string> = {
    info: 'info',
    success: 'check_circle',
    warning: 'warning',
    error: 'error',
  };

  return (
    <div
      role="status"
      aria-live="polite"
      className="fixed bottom-24 left-1/2 -translate-x-1/2 w-[calc(100%-32px)] max-w-[398px] lg:sticky lg:bottom-20 lg:left-auto lg:translate-x-0 lg:mx-auto z-50 pointer-events-none"
    >
      <div
        className={`rounded-md px-3.5 py-2.5 shadow-lg flex items-center gap-2.5 font-body text-body-sm ${toneStyles[toast.tone]}`}
      >
        <span className="material-symbols-outlined text-[18px] shrink-0" aria-hidden="true">
          {toneIcon[toast.tone]}
        </span>
        <span className="truncate">{toast.text}</span>
      </div>
    </div>
  );
}
