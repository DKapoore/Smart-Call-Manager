import React, { useEffect, useRef, useState } from 'react';
import { useApp } from '../context/AppContext';
import { formatSeconds, playBeepSound, speakPreview, stopSpeechPreview } from '../utils/audio';

const INITIAL_BARS = [5, 10, 14, 8, 12, 6, 11, 4, 7, 5];

export function GreetingRecordingScreen() {
  const { voicemailConfig, sims, saveGreeting, goBack, showToast } = useApp();
  const activeSim = voicemailConfig.selectedGreetingSim;

  const [isRecording, setIsRecording] = useState(false);
  const [isPlaying, setIsPlaying] = useState(false);
  const [elapsedSec, setElapsedSec] = useState(
    voicemailConfig.customRecordingDurations[activeSim] || 14
  );
  const [script, setScript] = useState(voicemailConfig.greetings[activeSim]);
  const [bars, setBars] = useState<number[]>(INITIAL_BARS);
  const [audioUrl, setAudioUrl] = useState<string | null>(null);

  const mediaRecorderRef = useRef<MediaRecorder | null>(null);
  const chunksRef = useRef<Blob[]>([]);
  const audioElRef = useRef<HTMLAudioElement | null>(null);

  useEffect(() => {
    if (!isRecording) return;
    const waveTimer = window.setInterval(() => {
      setBars((prev) => prev.map(() => Math.floor(Math.random() * 11) + 4));
    }, 220);
    const secTimer = window.setInterval(() => {
      setElapsedSec((prev) => prev + 1);
    }, 1000);
    return () => {
      window.clearInterval(waveTimer);
      window.clearInterval(secTimer);
    };
  }, [isRecording]);

  useEffect(() => {
    return () => {
      stopSpeechPreview();
      if (mediaRecorderRef.current && mediaRecorderRef.current.state === 'recording') {
        mediaRecorderRef.current.stop();
      }
    };
  }, []);

  const stopRecording = () => {
    setIsRecording(false);
    setBars(INITIAL_BARS);
    if (mediaRecorderRef.current && mediaRecorderRef.current.state === 'recording') {
      mediaRecorderRef.current.stop();
    }
    showToast('Recording stopped — ready to preview or save', 'info');
  };

  const startRecording = async () => {
    stopSpeechPreview();
    setIsPlaying(false);
    setElapsedSec(0);
    setAudioUrl(null);

    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
        const recorder = new MediaRecorder(stream);
        chunksRef.current = [];
        recorder.ondataavailable = (ev) => {
          if (ev.data.size > 0) chunksRef.current.push(ev.data);
        };
        recorder.onstop = () => {
          const blob = new Blob(chunksRef.current, { type: 'audio/webm' });
          const url = URL.createObjectURL(blob);
          setAudioUrl(url);
          stream.getTracks().forEach((t) => t.stop());
        };
        mediaRecorderRef.current = recorder;
        recorder.start();
        setIsRecording(true);
        showToast('Recording microphone audio…', 'info');
        return;
      } catch {
        // Fallback to studio timer when microphone access is restricted
      }
    }

    setIsRecording(true);
    showToast('Studio recorder active (simulated mic input)', 'info');
  };

  const handleToggleRecord = () => {
    if (isRecording) {
      stopRecording();
    } else {
      void startRecording();
    }
  };

  const handlePlayPreview = () => {
    if (isRecording) return;
    if (isPlaying) {
      stopSpeechPreview();
      if (audioElRef.current) {
        audioElRef.current.pause();
        audioElRef.current.currentTime = 0;
      }
      setIsPlaying(false);
      return;
    }

    if (audioUrl) {
      const audio = new Audio(audioUrl);
      audioElRef.current = audio;
      setIsPlaying(true);
      audio.onended = () => setIsPlaying(false);
      audio.play().catch(() => setIsPlaying(false));
      return;
    }

    setIsPlaying(true);
    const ok = speakPreview(script, 1, () => setIsPlaying(false));
    if (!ok) {
      playBeepSound('Soft Chime');
      window.setTimeout(() => setIsPlaying(false), 1200);
    }
  };

  const handleReset = () => {
    if (isRecording) stopRecording();
    stopSpeechPreview();
    setIsPlaying(false);
    setElapsedSec(0);
    setAudioUrl(null);
    setBars(INITIAL_BARS);
    showToast('Recording cleared', 'info');
  };

  const handleSave = () => {
    if (isRecording) stopRecording();
    saveGreeting(activeSim, script.trim() || voicemailConfig.greetings[activeSim], elapsedSec || 1, audioUrl);
    goBack('voicemail');
  };

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col justify-between pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center gap-3">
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
          Record Greeting
        </h1>
      </header>

      <main className="flex flex-col gap-6 px-page-margin pt-4 my-auto">
        <div className="flex items-center justify-center gap-2">
          <span className="px-3 py-1 rounded-full bg-light-primary-container text-light-on-primary-container font-label text-label-md">
            SIM {activeSim} · {sims[activeSim].carrier}
          </span>
        </div>

        {/* Waveform Studio Card */}
        <section className="rounded-xl bg-dark-surface-container-low text-dark-on-surface p-6 flex flex-col items-center gap-6 shadow-md">
          <span className="font-mono text-display-lg-mobile text-dark-on-surface tabular-nums">
            {formatSeconds(elapsedSec)}
          </span>
          <div className="w-full h-16 flex items-center justify-center gap-1.5" aria-hidden="true">
            {bars.map((height, idx) => (
              <span
                key={idx}
                className={`w-1.5 rounded-full transition-all duration-150 ${
                  isRecording || idx < 5
                    ? 'bg-dark-primary-container'
                    : idx < 7
                    ? 'bg-dark-primary'
                    : 'bg-dark-outline'
                }`}
                style={{ height: `${height * 4}px` }}
              />
            ))}
          </div>
          <div className="flex items-center gap-6">
            <button
              type="button"
              onClick={handlePlayPreview}
              aria-label="Play Preview"
              className="w-12 h-12 rounded-full bg-dark-surface-container-high text-dark-on-surface hover:bg-dark-surface-bright flex items-center justify-center cursor-pointer"
            >
              <span className="material-symbols-outlined text-[24px]" aria-hidden="true">
                {isPlaying ? 'pause' : 'play_arrow'}
              </span>
            </button>
            <button
              type="button"
              onClick={handleToggleRecord}
              aria-label={isRecording ? 'Stop Recording' : 'Start Recording'}
              className={`w-16 h-16 rounded-full flex items-center justify-center shadow-lg cursor-pointer transition-transform active:scale-95 ${
                isRecording
                  ? 'bg-light-error text-light-on-error'
                  : 'bg-light-primary-container text-light-on-primary-container'
              }`}
            >
              <span className="material-symbols-outlined text-[28px]" aria-hidden="true">
                {isRecording ? 'stop' : 'mic'}
              </span>
            </button>
            <button
              type="button"
              onClick={handleReset}
              aria-label="Reset Recording"
              className="w-12 h-12 rounded-full bg-dark-surface-container-high text-dark-on-surface hover:bg-dark-surface-bright flex items-center justify-center cursor-pointer"
            >
              <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                refresh
              </span>
            </button>
          </div>
        </section>

        {/* Script Prompt */}
        <section className="rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-2">
          <span className="font-label text-label-sm text-light-primary dark:text-dark-primary">
            SAMPLE SCRIPT
          </span>
          <textarea
            rows={3}
            aria-label="Greeting script"
            value={script}
            onChange={(e) => setScript(e.target.value)}
            className="w-full rounded-md bg-transparent border border-light-outline-variant/40 dark:border-dark-outline-variant/40 p-2 font-body text-body-md text-light-on-surface dark:text-dark-on-surface text-pretty"
          />
        </section>
      </main>

      <footer className="px-page-margin pt-4 grid grid-cols-2 gap-3">
        <button
          type="button"
          onClick={() => goBack('voicemail')}
          className="min-h-[48px] px-4 py-3 rounded-md border border-light-outline-variant dark:border-dark-outline-variant text-light-on-surface dark:text-dark-on-surface font-label text-label-lg flex items-center justify-center cursor-pointer"
        >
          Discard
        </button>
        <button
          type="button"
          onClick={handleSave}
          className="min-h-[48px] px-4 py-3 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-lg flex items-center justify-center shadow-sm cursor-pointer"
        >
          Save Greeting
        </button>
      </footer>
    </div>
  );
}
