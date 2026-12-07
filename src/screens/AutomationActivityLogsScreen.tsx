import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import { ActivityStatus } from '../types/scm';

export function AutomationActivityLogsScreen() {
  const { activityLogs, goBack, retryRule } = useApp();
  const [statusFilter, setStatusFilter] = useState<'all' | ActivityStatus>('all');

  const filtered =
    statusFilter === 'all'
      ? activityLogs
      : activityLogs.filter((l) => l.status === statusFilter);

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center gap-3">
        <button
          type="button"
          onClick={() => goBack('history')}
          aria-label="Back to Call History"
          className="inline-flex items-center justify-center w-11 h-11 rounded-full hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
        >
          <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
            arrow_back
          </span>
        </button>
        <h1 className="font-title text-title-lg text-light-on-surface dark:text-dark-on-surface">
          Automation Activity Logs
        </h1>
      </header>

      <main className="flex flex-col gap-3 px-page-margin pt-4">
        <div className="flex items-center gap-1.5 overflow-x-auto pb-1">
          {(
            [
              { id: 'all', label: 'All' },
              { id: 'successful', label: 'Successful' },
              { id: 'pending', label: 'Pending' },
              { id: 'failed', label: 'Failed' },
              { id: 'unsupported', label: 'Unsupported' },
            ] as const
          ).map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setStatusFilter(tab.id)}
              className={`shrink-0 px-3 py-1.5 rounded-full font-label text-label-sm cursor-pointer ${
                statusFilter === tab.id
                  ? 'bg-light-primary-container text-light-on-primary-container'
                  : 'bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/40 text-light-on-surface dark:text-dark-on-surface'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {filtered.map((log) => {
          const badgeConfig: Record<
            ActivityStatus,
            { label: string; icon: string; cls: string }
          > = {
            successful: {
              label: 'Successful',
              icon: 'check_circle',
              cls: 'bg-success-container text-on-success-container',
            },
            pending: {
              label: 'Pending',
              icon: 'schedule',
              cls: 'bg-warning-container text-on-warning-container',
            },
            failed: {
              label: 'Failed',
              icon: 'error',
              cls: 'bg-light-error-container text-light-on-error-container',
            },
            unsupported: {
              label: 'Unsupported',
              icon: 'block',
              cls: 'bg-unsupported-container text-on-unsupported-container',
            },
          };

          const badge = badgeConfig[log.status];

          return (
            <article
              key={log.id}
              className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-2"
            >
              <div className="flex items-center justify-between gap-2">
                <span
                  className={`inline-flex items-center gap-1 px-2.5 py-1 rounded-DEFAULT font-label text-label-sm ${badge.cls}`}
                >
                  <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
                    {badge.icon}
                  </span>
                  {badge.label}
                </span>
                <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                  {log.timestamp}
                </span>
              </div>
              <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                {log.title}
              </h2>
              <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                {log.description}
              </p>
              {log.status === 'failed' && log.ruleId && (
                <button
                  type="button"
                  onClick={() => retryRule(log.ruleId!)}
                  className="self-start mt-1 px-3 py-1.5 rounded-md bg-light-error text-light-on-error font-label text-label-sm cursor-pointer"
                >
                  Retry Forwarding Request
                </button>
              )}
            </article>
          );
        })}
      </main>
    </div>
  );
}
