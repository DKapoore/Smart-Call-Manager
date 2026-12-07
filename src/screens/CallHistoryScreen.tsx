import React, { useState } from 'react';
import { BottomNav } from '../components/BottomNav';
import { useApp } from '../context/AppContext';

type DateFilter = 'all' | 'today' | 'yesterday' | 'earlier';

export function CallHistoryScreen() {
  const { callHistory, logCallback, navigate } = useApp();
  const [query, setQuery] = useState('');
  const [dateFilter, setDateFilter] = useState<DateFilter>('all');
  const [showDatePicker, setShowDatePicker] = useState(false);

  const filtered = callHistory.filter((entry) => {
    const matchesQuery =
      query.trim() === '' ||
      entry.callerName.toLowerCase().includes(query.toLowerCase()) ||
      entry.callerNumber.toLowerCase().includes(query.toLowerCase());
    const matchesDate = dateFilter === 'all' || entry.dateGroup === dateFilter;
    return matchesQuery && matchesDate;
  });

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col">
      {/* App Shell Header */}
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-md bg-light-primary-container text-light-on-primary-container flex items-center justify-center shadow-sm">
            <span className="material-symbols-outlined material-symbols-filled text-[20px]" aria-hidden="true">
              history
            </span>
          </div>
          <h1 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Call History
          </h1>
        </div>
        <button
          type="button"
          onClick={() => navigate('activity-logs')}
          className="px-3 py-2 rounded-md bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary font-label text-label-md cursor-pointer"
        >
          Activity Logs
        </button>
      </header>

      <main className="flex-1 flex flex-col gap-4 px-page-margin pt-4 pb-24 lg:pb-6">
        {/* Search & Date Filter */}
        <div className="flex flex-col gap-2">
          <div className="flex items-center gap-2">
            <div className="relative flex-1">
              <span
                className="material-symbols-outlined text-[20px] text-light-on-surface-variant dark:text-dark-on-surface-variant absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none"
                aria-hidden="true"
              >
                search
              </span>
              <input
                type="search"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search name or number"
                aria-label="Search call history"
                className="w-full min-h-[44px] pl-11 pr-4 py-2 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 font-body text-body-md"
              />
            </div>
            <button
              type="button"
              onClick={() => setShowDatePicker((prev) => !prev)}
              aria-label="Filter by date"
              aria-expanded={showDatePicker}
              className={`w-11 h-11 rounded-md border flex items-center justify-center cursor-pointer ${
                dateFilter !== 'all' || showDatePicker
                  ? 'bg-light-primary-container text-light-on-primary-container border-transparent'
                  : 'bg-light-surface-container-lowest dark:bg-dark-surface-container border-light-outline-variant/60 dark:border-dark-outline-variant/60'
              }`}
            >
              <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                calendar_today
              </span>
            </button>
          </div>

          {showDatePicker && (
            <div className="grid grid-cols-4 gap-1.5">
              {(
                [
                  { id: 'all', label: 'All' },
                  { id: 'today', label: 'Today' },
                  { id: 'yesterday', label: 'Yesterday' },
                  { id: 'earlier', label: 'Earlier' },
                ] as const
              ).map((opt) => (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => setDateFilter(opt.id)}
                  className={`min-h-[36px] rounded-md font-label text-label-sm cursor-pointer ${
                    dateFilter === opt.id
                      ? 'bg-light-primary-container text-light-on-primary-container'
                      : 'bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/40 text-light-on-surface dark:text-dark-on-surface'
                  }`}
                >
                  {opt.label}
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Call Log Cards */}
        <section className="flex flex-col gap-3">
          {filtered.length === 0 ? (
            <article className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-6 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 text-center flex flex-col items-center gap-2">
              <span className="material-symbols-outlined text-[28px] text-light-on-surface-variant">
                search_off
              </span>
              <p className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                No matching calls found
              </p>
              <button
                type="button"
                onClick={() => {
                  setQuery('');
                  setDateFilter('all');
                }}
                className="px-3 py-1.5 rounded-md text-light-primary dark:text-dark-primary font-label text-label-md cursor-pointer"
              >
                Clear filters
              </button>
            </article>
          ) : (
            filtered.map((entry) => {
              const iconBg =
                entry.type === 'forwarded'
                  ? 'bg-success-container text-on-success-container'
                  : entry.type === 'missed'
                  ? 'bg-light-error-container text-light-on-error-container'
                  : 'bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary';

              const iconName =
                entry.type === 'forwarded'
                  ? 'phone_forwarded'
                  : entry.type === 'missed'
                  ? 'call_missed'
                  : 'call_made';

              const subColor =
                entry.type === 'forwarded'
                  ? 'text-success'
                  : entry.type === 'missed'
                  ? 'text-light-error dark:text-dark-error'
                  : 'text-light-on-surface-variant dark:text-dark-on-surface-variant';

              return (
                <article
                  key={entry.id}
                  className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex items-center justify-between gap-3"
                >
                  <div className="flex items-start gap-3 min-w-0">
                    <span
                      className={`w-10 h-10 rounded-md flex items-center justify-center shrink-0 ${iconBg}`}
                    >
                      <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                        {iconName}
                      </span>
                    </span>
                    <div className="flex flex-col gap-0.5 min-w-0">
                      <div className="flex items-center gap-2">
                        <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface truncate">
                          {entry.callerName}
                        </h2>
                        <span className="px-1.5 py-0.5 rounded-sm bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container font-label text-label-sm shrink-0">
                          SIM {entry.sim}
                        </span>
                      </div>
                      <p className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums truncate">
                        {entry.callerNumber} · {entry.timestamp}
                      </p>
                      <span className={`font-body text-body-sm ${subColor} truncate`}>
                        {entry.subtitle}
                      </span>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => logCallback(entry.callerName, entry.callerNumber, entry.sim)}
                    aria-label={`Call back ${entry.callerName}`}
                    className="w-11 h-11 rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-primary dark:text-dark-primary hover:bg-light-secondary-container flex items-center justify-center shrink-0 cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                      call
                    </span>
                  </button>
                </article>
              );
            })
          )}
        </section>
      </main>

      <BottomNav activeTab="history" />
    </div>
  );
}
