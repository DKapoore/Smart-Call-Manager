import React, { useRef, useState } from 'react';
import { BottomNav } from '../components/BottomNav';
import { Switch } from '../components/Switch';
import { useApp } from '../context/AppContext';
import { BeepSoundOption } from '../types/scm';
import { playBeepSound, speakPreview, stopSpeechPreview } from '../utils/audio';

export function VoiceMailSettingsScreen() {
  const {
    navigate,
    voicemailConfig,
    updateVoicemailConfig,
    voiceMessages,
    resetGreeting,
    recordedAudioUrls,
    showToast,
  } = useApp();

  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [isPreviewPlaying, setIsPreviewPlaying] = useState(false);
  const audioRef = useRef<HTMLAudioElement | null>(null);

  const unreadCount = voiceMessages.filter((m) => m.unread).length;
  const activeSim = voicemailConfig.selectedGreetingSim;
  const currentGreeting = voicemailConfig.greetings[activeSim];

  const handlePlayGreetingPreview = () => {
    if (isPreviewPlaying) {
      stopSpeechPreview();
      if (audioRef.current) {
        audioRef.current.pause();
        audioRef.current.currentTime = 0;
      }
      setIsPreviewPlaying(false);
      return;
    }

    const customUrl = recordedAudioUrls[activeSim];
    if (customUrl) {
      const audio = new Audio(customUrl);
      audioRef.current = audio;
      setIsPreviewPlaying(true);
      audio.onended = () => setIsPreviewPlaying(false);
      audio.play().catch(() => {
        setIsPreviewPlaying(false);
      });
      return;
    }

    setIsPreviewPlaying(true);
    const ok = speakPreview(currentGreeting, 1, () => setIsPreviewPlaying(false));
    if (!ok) {
      playBeepSound('Soft Chime');
      window.setTimeout(() => setIsPreviewPlaying(false), 1200);
    }
  };

  const handleBeepPreview = () => {
    playBeepSound(voicemailConfig.beepSound);
    showToast(`Playing "${voicemailConfig.beepSound}"`, 'info');
  };

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col">
      {/* App Shell Header */}
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-md bg-light-primary-container text-light-on-primary-container flex items-center justify-center shadow-sm">
            <span className="material-symbols-outlined material-symbols-filled text-[20px]" aria-hidden="true">
              voicemail
            </span>
          </div>
          <h1 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Voice Mail
          </h1>
        </div>
        <button
          type="button"
          onClick={() => navigate('voicemail-inbox')}
          className="inline-flex items-center gap-1.5 px-3 py-2 rounded-md bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary font-label text-label-md cursor-pointer"
        >
          <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
            inbox
          </span>
          Inbox ({unreadCount})
        </button>
      </header>

      <main className="flex-1 flex flex-col gap-section px-page-margin pt-4 pb-24 lg:pb-6">
        {/* Master Switch & Integration Status */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3">
          <div className="flex items-center justify-between gap-3">
            <div>
              <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Voice Mail Service
              </h2>
              <p
                className={`font-body text-body-sm ${
                  voicemailConfig.enabled ? 'text-success' : 'text-light-on-surface-variant dark:text-dark-on-surface-variant'
                }`}
              >
                {voicemailConfig.enabled ? 'SIM 1 Connected · Carrier Visual VM' : 'Voice Mail paused'}
              </p>
            </div>
            <Switch
              checked={voicemailConfig.enabled}
              onChange={() => updateVoicemailConfig({ enabled: !voicemailConfig.enabled })}
              ariaLabel="Enable Voice Mail"
            />
          </div>
          <div className="p-3 rounded-md bg-unsupported-container text-on-unsupported-container flex items-start gap-2">
            <span className="material-symbols-outlined text-[18px] shrink-0 mt-0.5" aria-hidden="true">
              info
            </span>
            <p className="font-body text-body-sm">
              SIM 2 (Jio True5G) does not expose automatic Android call-audio voicemail integration. Use SIM 1 or carrier forwarding.
            </p>
          </div>
        </section>

        {/* Greeting Message */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Greeting Message
            </h2>
            <div className="flex items-center gap-1">
              {([1, 2] as const).map((slot) => (
                <button
                  key={slot}
                  type="button"
                  onClick={() => updateVoicemailConfig({ selectedGreetingSim: slot })}
                  className={`px-2.5 py-1 rounded-DEFAULT font-label text-label-sm cursor-pointer ${
                    activeSim === slot
                      ? 'bg-light-primary-container text-light-on-primary-container'
                      : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface-variant dark:text-dark-on-surface-variant'
                  }`}
                >
                  SIM {slot}
                </button>
              ))}
            </div>
          </div>

          <blockquote className="p-3 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high font-body text-body-md text-light-on-surface dark:text-dark-on-surface text-pretty">
            &quot;{currentGreeting}&quot;
          </blockquote>

          <div className="grid grid-cols-2 gap-2">
            <button
              type="button"
              onClick={() => navigate('greeting-recording')}
              className="min-h-[44px] px-3 py-2 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-md flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                mic
              </span>
              Record Greeting
            </button>
            <button
              type="button"
              onClick={handlePlayGreetingPreview}
              className="min-h-[44px] px-3 py-2 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-primary dark:text-dark-primary font-label text-label-md flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                {isPreviewPlaying ? 'stop' : 'play_arrow'}
              </span>
              {isPreviewPlaying ? 'Stop Preview' : 'Play Preview'}
            </button>
            <button
              type="button"
              onClick={() => navigate('greeting-recording')}
              className="min-h-[44px] px-3 py-2 rounded-md border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface font-label text-label-md flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                refresh
              </span>
              Replace
            </button>
            <button
              type="button"
              onClick={() => setShowDeleteDialog(true)}
              className="min-h-[44px] px-3 py-2 rounded-md text-light-error dark:text-dark-error hover:bg-light-error-container/40 font-label text-label-md flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                delete
              </span>
              Delete
            </button>
          </div>
        </section>

        {/* Beep Settings */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Beep Settings
            </h2>
            <Switch
              checked={voicemailConfig.beepEnabled}
              onChange={() => updateVoicemailConfig({ beepEnabled: !voicemailConfig.beepEnabled })}
              ariaLabel="Enable Beep"
            />
          </div>
          <div className="flex items-center gap-2">
            <select
              aria-label="Select Beep Sound"
              value={voicemailConfig.beepSound}
              onChange={(e) => updateVoicemailConfig({ beepSound: e.target.value as BeepSoundOption })}
              className="flex-1 min-h-[44px] px-3 py-2 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high border border-light-outline-variant/50 font-body text-body-md"
            >
              <option value="Classic Tone (800 Hz)">Classic Tone (800 Hz)</option>
              <option value="Soft Chime">Soft Chime</option>
              <option value="Double Pulse">Double Pulse</option>
            </select>
            <button
              type="button"
              onClick={handleBeepPreview}
              className="min-h-[44px] px-4 py-2 rounded-md border border-light-outline-variant dark:border-dark-outline-variant font-label text-label-md text-light-primary dark:text-dark-primary hover:bg-light-surface-container-low cursor-pointer"
            >
              Preview
            </button>
          </div>
        </section>

        {/* Recording Settings */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3">
          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Recording Settings
          </h2>
          <div className="flex flex-col gap-1.5">
            <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Maximum Duration
            </span>
            <div className="grid grid-cols-3 gap-2">
              {([30, 60, 120] as const).map((sec) => (
                <button
                  key={sec}
                  type="button"
                  onClick={() => updateVoicemailConfig({ maxDurationSec: sec })}
                  className={`min-h-[40px] rounded-md font-mono text-mono-sm cursor-pointer ${
                    voicemailConfig.maxDurationSec === sec
                      ? 'bg-light-primary-container text-light-on-primary-container'
                      : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface dark:text-dark-on-surface'
                  }`}
                >
                  {sec}s
                </button>
              ))}
            </div>
          </div>

          <div className="flex items-center justify-between pt-2">
            <span className="font-body text-body-md text-light-on-surface dark:text-dark-on-surface">
              Automatic Recording Stop
            </span>
            <Switch
              checked={voicemailConfig.autoStop}
              onChange={() => updateVoicemailConfig({ autoStop: !voicemailConfig.autoStop })}
              ariaLabel="Automatic Recording Stop"
            />
          </div>

          <div className="flex items-center justify-between">
            <span className="font-body text-body-md text-light-on-surface dark:text-dark-on-surface">
              Schedule-Based Activation
            </span>
            <Switch
              checked={voicemailConfig.scheduleActivation}
              onChange={() =>
                updateVoicemailConfig({ scheduleActivation: !voicemailConfig.scheduleActivation })
              }
              ariaLabel="Schedule-Based Activation"
            />
          </div>

          <div className="flex flex-col gap-1.5 pt-1">
            <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Trigger Mode
            </span>
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => updateVoicemailConfig({ triggerMode: 'all' })}
                className={`min-h-[40px] px-3 rounded-md font-label text-label-sm cursor-pointer ${
                  voicemailConfig.triggerMode === 'all'
                    ? 'bg-light-primary-container text-light-on-primary-container'
                    : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface dark:text-dark-on-surface'
                }`}
              >
                All Callers
              </button>
              <button
                type="button"
                onClick={() => updateVoicemailConfig({ triggerMode: 'selected' })}
                className={`min-h-[40px] px-3 rounded-md font-label text-label-sm cursor-pointer ${
                  voicemailConfig.triggerMode === 'selected'
                    ? 'bg-light-primary-container text-light-on-primary-container'
                    : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface dark:text-dark-on-surface'
                }`}
              >
                Selected Numbers
              </button>
            </div>
          </div>
        </section>
      </main>

      {/* Delete Greeting Confirmation */}
      {showDeleteDialog && (
        <div
          className="fixed inset-0 z-50 bg-light-scrim/50 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
        >
          <div className="w-full max-w-[340px] rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container p-6 shadow-xl flex flex-col gap-4">
            <h2 className="font-headline text-headline-md text-light-on-surface dark:text-dark-on-surface">
              Delete custom greeting?
            </h2>
            <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
              SIM {activeSim} will revert to the default system greeting until you record a new one.
            </p>
            <div className="flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowDeleteDialog(false)}
                className="min-h-[44px] px-4 py-2 rounded-md text-light-primary dark:text-dark-primary font-label text-label-lg cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  resetGreeting(activeSim);
                  setShowDeleteDialog(false);
                }}
                className="min-h-[44px] px-4 py-2 rounded-md bg-light-error text-light-on-error font-label text-label-lg cursor-pointer"
              >
                Delete Greeting
              </button>
            </div>
          </div>
        </div>
      )}

      <BottomNav activeTab="voicemail" />
    </div>
  );
}
