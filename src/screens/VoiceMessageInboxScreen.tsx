import React, { useEffect, useState } from 'react';
import { useApp } from '../context/AppContext';
import { formatSeconds, playBeepSound, speakPreview, stopSpeechPreview } from '../utils/audio';

type FilterType = 'all' | 'unread' | 'sim1' | 'sim2' | 'important';

const SPEEDS = [1, 1.5, 2] as const;

export function VoiceMessageInboxScreen() {
  const {
    voiceMessages,
    activeMessageId,
    setActiveMessageId,
    toggleMessageRead,
    toggleMessageImportant,
    deleteMessage,
    logCallback,
    goBack,
    showToast,
  } = useApp();

  const [filter, setFilter] = useState<FilterType>('all');
  const [isPlaying, setIsPlaying] = useState(false);
  const [speedIdx, setSpeedIdx] = useState(0);
  const [currentSec, setCurrentSec] = useState(16);

  const unreadCount = voiceMessages.filter((m) => m.unread).length;
  const speed = SPEEDS[speedIdx];

  const filteredMessages = voiceMessages.filter((m) => {
    if (filter === 'unread') return m.unread;
    if (filter === 'sim1') return m.sim === 1;
    if (filter === 'sim2') return m.sim === 2;
    if (filter === 'important') return m.important;
    return true;
  });

  const activeMsg =
    filteredMessages.find((m) => m.id === activeMessageId) ?? filteredMessages[0] ?? null;

  useEffect(() => {
    if (!isPlaying || !activeMsg) return;
    const interval = window.setInterval(() => {
      setCurrentSec((prev) => {
        if (prev + 1 >= activeMsg.durationSec) {
          setIsPlaying(false);
          stopSpeechPreview();
          return 0;
        }
        return prev + 1;
      });
    }, Math.round(1000 / speed));
    return () => window.clearInterval(interval);
  }, [isPlaying, activeMsg, speed]);

  useEffect(() => {
    return () => stopSpeechPreview();
  }, []);

  const handleSelectMessage = (id: string, durationSec: number) => {
    if (activeMsg?.id === id) return;
    stopSpeechPreview();
    setIsPlaying(false);
    setActiveMessageId(id);
    setCurrentSec(Math.min(16, Math.floor(durationSec * 0.35)));
  };

  const handleTogglePlay = () => {
    if (!activeMsg) return;
    if (isPlaying) {
      stopSpeechPreview();
      setIsPlaying(false);
    } else {
      setIsPlaying(true);
      if (activeMsg.unread) {
        toggleMessageRead(activeMsg.id, true);
      }
      const ok = speakPreview(activeMsg.transcript, speed);
      if (!ok) {
        playBeepSound('Soft Chime');
      }
    }
  };

  const handleSeek = (delta: number) => {
    if (!activeMsg) return;
    setCurrentSec((prev) => Math.max(0, Math.min(activeMsg.durationSec, prev + delta)));
  };

  const handleShare = (callerName: string, transcript: string) => {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(`${callerName}: ${transcript}`).catch(() => {});
    }
    showToast(`Copied voice message summary from ${callerName}`, 'success');
  };

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={() => goBack('voicemail')}
            aria-label="Back to Voice Mail"
            className="inline-flex items-center justify-center w-11 h-11 rounded-full hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
          >
            <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
              arrow_back
            </span>
          </button>
          <h1 className="font-title text-title-lg text-light-on-surface dark:text-dark-on-surface">
            Voice Message Inbox
          </h1>
        </div>
        <span className="px-2.5 py-1 rounded-full bg-light-primary-container text-light-on-primary-container font-label text-label-sm tabular-nums">
          {unreadCount} Unread
        </span>
      </header>

      <main className="flex flex-col gap-4 px-page-margin pt-4">
        {/* Filter Chips */}
        <div className="flex items-center gap-2 overflow-x-auto pb-1" role="tablist" aria-label="Filter voice messages">
          {(
            [
              { id: 'all', label: 'All Messages' },
              { id: 'unread', label: 'Unread' },
              { id: 'sim1', label: 'SIM 1' },
              { id: 'sim2', label: 'SIM 2' },
              { id: 'important', label: 'Important' },
            ] as const
          ).map((tab) => {
            const active = filter === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                role="tab"
                aria-selected={active}
                onClick={() => setFilter(tab.id)}
                className={`shrink-0 px-3.5 py-2 rounded-full font-label text-label-md cursor-pointer transition-colors duration-state-change ${
                  active
                    ? 'bg-light-primary-container text-light-on-primary-container'
                    : 'bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/50 dark:border-dark-outline-variant/50 text-light-on-surface dark:text-dark-on-surface'
                }`}
              >
                {tab.label}
              </button>
            );
          })}
        </div>

        {filteredMessages.length === 0 ? (
          <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-6 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col items-center text-center gap-2">
            <span className="material-symbols-outlined text-[32px] text-light-primary dark:text-dark-primary">
              inbox
            </span>
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              No matching voice messages
            </h2>
            <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Switch filters or simulate an incoming missed call on SIM 1 to receive a new message.
            </p>
          </section>
        ) : (
          filteredMessages.map((msg) => {
            const isActive = activeMsg?.id === msg.id;
            const progressPct = isActive
              ? Math.min(100, Math.round((currentSec / Math.max(1, msg.durationSec)) * 100))
              : 0;

            if (isActive) {
              return (
                <article
                  key={msg.id}
                  className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border-2 border-light-primary-container flex flex-col gap-3"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <div className="flex items-center gap-2">
                        <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                          {msg.callerName}
                        </h2>
                        <span
                          className={`px-2 py-0.5 rounded-sm font-label text-label-sm ${
                            msg.unread
                              ? 'bg-light-primary-container text-light-on-primary-container'
                              : 'bg-light-surface-variant dark:bg-dark-surface-container-highest text-light-on-surface-variant dark:text-dark-on-surface-variant'
                          }`}
                        >
                          {msg.unread ? 'New' : 'Listened'}
                        </span>
                      </div>
                      <p className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                        {msg.callerNumber} · {msg.timestamp}
                      </p>
                    </div>
                    <span className="px-2 py-0.5 rounded-sm bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container font-label text-label-sm">
                      SIM {msg.sim}
                    </span>
                  </div>

                  {/* Transcript snippet */}
                  <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    &quot;{msg.transcript}&quot;
                  </p>

                  {/* Integrated Audio Player */}
                  <div className="rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high p-3 flex flex-col gap-3">
                    <div className="flex items-center gap-2">
                      <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                        {formatSeconds(currentSec)}
                      </span>
                      <div
                        className="flex-1 h-2 rounded-full bg-light-outline-variant/40 overflow-hidden cursor-pointer"
                        onClick={(e) => {
                          const rect = e.currentTarget.getBoundingClientRect();
                          const ratio = Math.max(0, Math.min(1, (e.clientX - rect.left) / rect.width));
                          setCurrentSec(Math.round(ratio * msg.durationSec));
                        }}
                      >
                        <div
                          className="h-full rounded-full bg-light-primary-container transition-all duration-150"
                          style={{ width: `${progressPct}%` }}
                        />
                      </div>
                      <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                        {formatSeconds(msg.durationSec)}
                      </span>
                    </div>

                    <div className="flex items-center justify-between">
                      <button
                        type="button"
                        onClick={() => setSpeedIdx((prev) => (prev + 1) % SPEEDS.length)}
                        className="px-2.5 py-1.5 rounded-DEFAULT bg-light-surface-container-lowest dark:bg-dark-surface-container font-mono text-mono-sm text-light-primary dark:text-dark-primary cursor-pointer"
                      >
                        {speed}x
                      </button>
                      <div className="flex items-center gap-3">
                        <button
                          type="button"
                          onClick={() => handleSeek(-10)}
                          aria-label="Rewind 10 seconds"
                          className="w-10 h-10 rounded-full hover:bg-light-surface-container dark:hover:bg-dark-surface-container flex items-center justify-center cursor-pointer"
                        >
                          <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                            replay_10
                          </span>
                        </button>
                        <button
                          type="button"
                          onClick={handleTogglePlay}
                          aria-label="Play or Pause"
                          className="w-12 h-12 rounded-full bg-light-primary-container text-light-on-primary-container flex items-center justify-center shadow-sm cursor-pointer"
                        >
                          <span className="material-symbols-outlined text-[24px]" aria-hidden="true">
                            {isPlaying ? 'pause' : 'play_arrow'}
                          </span>
                        </button>
                        <button
                          type="button"
                          onClick={() => handleSeek(10)}
                          aria-label="Forward 10 seconds"
                          className="w-10 h-10 rounded-full hover:bg-light-surface-container dark:hover:bg-dark-surface-container flex items-center justify-center cursor-pointer"
                        >
                          <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                            forward_10
                          </span>
                        </button>
                      </div>
                      <button
                        type="button"
                        onClick={() => toggleMessageImportant(msg.id)}
                        aria-label="Save Important"
                        className={`w-10 h-10 rounded-full flex items-center justify-center cursor-pointer ${
                          msg.important
                            ? 'text-light-primary dark:text-dark-primary'
                            : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                        }`}
                      >
                        <span
                          className={`material-symbols-outlined text-[20px] ${
                            msg.important ? 'material-symbols-filled' : ''
                          }`}
                          aria-hidden="true"
                        >
                          star
                        </span>
                      </button>
                    </div>
                  </div>

                  {/* Message Actions */}
                  <footer className="grid grid-cols-4 gap-1 pt-1 border-t border-light-outline-variant/40 dark:border-dark-outline-variant/40">
                    <button
                      type="button"
                      onClick={() => logCallback(msg.callerName, msg.callerNumber, msg.sim)}
                      className="py-2 rounded-md text-light-primary dark:text-dark-primary hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high flex flex-col items-center gap-0.5 cursor-pointer"
                    >
                      <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                        call
                      </span>
                      <span className="font-label text-label-sm">Call Back</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => toggleMessageRead(msg.id)}
                      className="py-2 rounded-md text-light-on-surface-variant dark:text-dark-on-surface-variant hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high flex flex-col items-center gap-0.5 cursor-pointer"
                    >
                      <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                        mark_email_read
                      </span>
                      <span className="font-label text-label-sm">
                        {msg.unread ? 'Read' : 'Unread'}
                      </span>
                    </button>
                    <button
                      type="button"
                      onClick={() => handleShare(msg.callerName, msg.transcript)}
                      className="py-2 rounded-md text-light-on-surface-variant dark:text-dark-on-surface-variant hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high flex flex-col items-center gap-0.5 cursor-pointer"
                    >
                      <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                        share
                      </span>
                      <span className="font-label text-label-sm">Share</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => deleteMessage(msg.id)}
                      className="py-2 rounded-md text-light-error dark:text-dark-error hover:bg-light-error-container/40 flex flex-col items-center gap-0.5 cursor-pointer"
                    >
                      <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                        delete
                      </span>
                      <span className="font-label text-label-sm">Delete</span>
                    </button>
                  </footer>
                </article>
              );
            }

            return (
              <article
                key={msg.id}
                className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3"
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <div className="flex items-center gap-2">
                      <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                        {msg.callerName}
                      </h2>
                      <span
                        className={`px-2 py-0.5 rounded-sm font-label text-label-sm ${
                          msg.unread
                            ? 'bg-light-primary-container text-light-on-primary-container'
                            : 'bg-light-surface-variant dark:bg-dark-surface-container-highest text-light-on-surface-variant dark:text-dark-on-surface-variant'
                        }`}
                      >
                        {msg.unread ? 'New' : 'Listened'}
                      </span>
                    </div>
                    <p className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                      {msg.callerNumber} · {msg.timestamp}
                    </p>
                  </div>
                  <span className="px-2 py-0.5 rounded-sm bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container font-label text-label-sm">
                    SIM {msg.sim}
                  </span>
                </div>
                <div className="flex items-center justify-between gap-3 px-3 py-2 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high">
                  <button
                    type="button"
                    onClick={() => {
                      handleSelectMessage(msg.id, msg.durationSec);
                      setCurrentSec(0);
                      setIsPlaying(true);
                      if (msg.unread) toggleMessageRead(msg.id, true);
                      speakPreview(msg.transcript, speed);
                    }}
                    aria-label={`Play message from ${msg.callerName}`}
                    className="w-9 h-9 rounded-full bg-light-primary-container text-light-on-primary-container flex items-center justify-center cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
                      play_arrow
                    </span>
                  </button>
                  <button
                    type="button"
                    onClick={() => handleSelectMessage(msg.id, msg.durationSec)}
                    aria-label={`Open player for ${msg.callerName}`}
                    className="flex-1 flex items-center gap-1 h-6 cursor-pointer"
                  >
                    {[3, 5, 2, 4, 6, 3, 4].map((h, idx) => (
                      <span
                        key={idx}
                        className={`w-1 rounded-full ${
                          idx < 2 && msg.unread ? 'bg-light-primary' : 'bg-light-outline-variant'
                        }`}
                        style={{ height: `${h * 4}px` }}
                      />
                    ))}
                  </button>
                  <span className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                    {formatSeconds(msg.durationSec)}
                  </span>
                </div>
              </article>
            );
          })
        )}
      </main>
    </div>
  );
}
