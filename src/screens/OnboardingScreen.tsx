import React, { useState } from 'react';
import { useApp } from '../context/AppContext';

const STEPS = [
  {
    counter: 'STEP 1 OF 3',
    icon: 'sim_card',
    title: 'Rule-based forwarding for both SIMs',
    desc: 'Route specific callers on SIM 1 or SIM 2 by schedule, priority, and carrier-verified forwarding requests.',
    cta: 'Continue to Voice Mail',
  },
  {
    counter: 'STEP 2 OF 3',
    icon: 'voicemail',
    title: 'Custom greetings & organized inbox',
    desc: 'Record separate greetings per SIM, play messages with speed controls, and never miss a callback.',
    cta: 'Continue to Carrier Transparency',
  },
  {
    counter: 'STEP 3 OF 3',
    icon: 'verified_user',
    title: 'Honest carrier & device status',
    desc: 'Every forwarding request waits for real carrier confirmation. Unsupported features are always explained clearly.',
    cta: 'Review Permissions & Start',
  },
];

export function OnboardingScreen() {
  const { navigate, sims } = useApp();
  const [stepIdx, setStepIdx] = useState(0);

  const step = STEPS[stepIdx];

  const handleNext = () => {
    if (stepIdx < STEPS.length - 1) {
      setStepIdx((prev) => prev + 1);
    } else {
      navigate('permissions');
    }
  };

  return (
    <main className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col justify-between px-page-margin py-6">
      <header className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 rounded-md bg-light-primary-container text-light-on-primary-container flex items-center justify-center">
            <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
              phone_forwarded
            </span>
          </div>
          <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Smart Call Manager
          </span>
        </div>
        <button
          type="button"
          onClick={() => navigate('dashboard')}
          className="px-3 py-2 rounded-md text-light-primary dark:text-dark-primary font-label text-label-lg hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
        >
          Skip
        </button>
      </header>

      <section className="flex flex-col gap-6 my-auto py-6">
        <div className="w-full rounded-xl bg-light-surface-container-low dark:bg-dark-surface-container p-6 flex flex-col items-center gap-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40">
          <div className="w-16 h-16 rounded-lg bg-light-primary-container text-light-on-primary-container flex items-center justify-center shadow-sm">
            <span className="material-symbols-outlined text-[32px]" aria-hidden="true">
              {step.icon}
            </span>
          </div>
          <div className="w-full grid grid-cols-2 gap-3">
            <div className="p-3 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container-high border border-light-outline-variant/40 dark:border-dark-outline-variant/40">
              <span className="font-label text-label-sm text-light-primary dark:text-dark-primary">SIM 1</span>
              <p className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                {sims[1].carrier}
              </p>
              <p className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                Work Rules
              </p>
            </div>
            <div className="p-3 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container-high border border-light-outline-variant/40 dark:border-dark-outline-variant/40">
              <span className="font-label text-label-sm text-light-secondary dark:text-dark-secondary">SIM 2</span>
              <p className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                {sims[2].carrier}
              </p>
              <p className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                Personal
              </p>
            </div>
          </div>
        </div>

        <div className="flex flex-col gap-2 text-left">
          <span className="font-label text-label-sm text-light-primary dark:text-dark-primary">
            {step.counter}
          </span>
          <h1 className="font-headline text-headline-lg-mobile text-light-on-surface dark:text-dark-on-surface text-balance">
            {step.title}
          </h1>
          <p className="font-body text-body-lg text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
            {step.desc}
          </p>
        </div>

        <div className="flex items-center gap-2" aria-label="Onboarding progress">
          {STEPS.map((_, idx) => (
            <button
              key={idx}
              type="button"
              aria-label={`Go to step ${idx + 1}`}
              onClick={() => setStepIdx(idx)}
              className={`h-2 rounded-full transition-all duration-state-change cursor-pointer ${
                idx === stepIdx
                  ? 'w-8 bg-light-primary-container'
                  : 'w-2 bg-light-outline-variant dark:bg-dark-outline-variant'
              }`}
            />
          ))}
        </div>
      </section>

      <footer className="flex flex-col gap-3">
        <button
          type="button"
          onClick={handleNext}
          className="w-full min-h-[48px] px-6 py-3 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-lg flex items-center justify-center gap-2 shadow-sm cursor-pointer"
        >
          <span>{step.cta}</span>
          <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
            arrow_forward
          </span>
        </button>
        <p className="text-center font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
          Permissions are requested only when you enable a feature.
        </p>
      </footer>
    </main>
  );
}
