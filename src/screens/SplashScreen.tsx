import React, { useEffect, useState } from 'react';
import { useApp } from '../context/AppContext';

export function SplashScreen() {
  const { navigate } = useApp();
  const [progress, setProgress] = useState(66);

  useEffect(() => {
    const t1 = window.setTimeout(() => setProgress(100), 900);
    const t2 = window.setTimeout(() => navigate('onboarding'), 1900);
    return () => {
      window.clearTimeout(t1);
      window.clearTimeout(t2);
    };
  }, [navigate]);

  return (
    <main className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-dark-surface text-dark-on-surface flex flex-col justify-between px-gutter-xl py-12">
      <div className="flex items-center justify-between">
        <span className="font-mono text-mono-sm text-dark-on-surface-variant tabular-nums">v2.4.0</span>
        <span className="px-2.5 py-1 rounded-DEFAULT bg-dark-surface-container text-dark-primary font-label text-label-sm">
          DUAL SIM READY
        </span>
      </div>

      <section className="flex flex-col items-center text-center gap-6 my-auto">
        <div className="w-24 h-24 rounded-xl bg-dark-primary-container text-dark-on-primary-container flex items-center justify-center shadow-lg">
          <span className="material-symbols-outlined material-symbols-filled text-[48px]" aria-hidden="true">
            phone_forwarded
          </span>
        </div>
        <div className="flex flex-col gap-2">
          <h1 className="font-display text-display-lg-mobile text-dark-on-surface text-balance">
            Smart Call Manager
          </h1>
          <p className="font-body text-body-md text-dark-on-surface-variant max-w-prose text-pretty">
            Dual-SIM call forwarding, caller rules, and carrier-transparent voicemail.
          </p>
        </div>
      </section>

      <footer className="flex flex-col items-center gap-4">
        <div className="w-full max-w-[220px] h-1.5 rounded-full bg-dark-surface-container-high overflow-hidden">
          <div
            className="h-full rounded-full bg-dark-primary-container transition-all duration-700 ease-out"
            style={{ width: `${progress}%` }}
          />
        </div>
        <p className="font-body text-body-sm text-dark-on-surface-variant">
          Checking SIM slots &amp; carrier services…
        </p>
        <button
          type="button"
          onClick={() => navigate('onboarding')}
          className="px-4 py-2 rounded-md text-dark-primary hover:bg-dark-surface-container font-label text-label-md cursor-pointer"
        >
          Continue
        </button>
      </footer>
    </main>
  );
}
