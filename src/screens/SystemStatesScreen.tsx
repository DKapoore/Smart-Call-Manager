import React, { useState } from 'react';
import { useApp } from '../context/AppContext';

export function SystemStatesScreen() {
  const { goBack, navigate } = useApp();
  const [retryPhase, setRetryPhase] = useState<'error' | 'loading' | 'success'>('error');

  const handleRetry = () => {
    setRetryPhase('loading');
    window.setTimeout(() => {
      setRetryPhase('success');
    }, 1200);
  };

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center gap-3">
        <button
          type="button"
          onClick={() => goBack('settings')}
          aria-label="Back to Settings"
          className="inline-flex items-center justify-center w-11 h-11 rounded-full hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
        >
          <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
            arrow_back
          </span>
        </button>
        <h1 className="font-title text-title-lg text-light-on-surface dark:text-dark-on-surface">
          Empty, Loading, Success &amp; Error States
        </h1>
      </header>

      <main className="flex flex-col gap-4 px-page-margin pt-4">
        {/* Empty State */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-5 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col items-center text-center gap-3">
          <div className="w-12 h-12 rounded-full bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-primary dark:text-dark-primary flex items-center justify-center">
            <span className="material-symbols-outlined text-[24px]" aria-hidden="true">
              rule
            </span>
          </div>
          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            No forwarding rules yet
          </h2>
          <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Create your first rule to route specific callers on SIM 1 or SIM 2.
          </p>
          <button
            type="button"
            onClick={() => navigate('rule-form', { editingRuleId: null })}
            className="min-h-[44px] px-5 py-2 rounded-md bg-light-primary-container text-light-on-primary-container font-label text-label-md flex items-center justify-center cursor-pointer"
          >
            Add First Rule
          </button>
        </section>

        {/* Loading State */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex items-center gap-3">
          <span className="material-symbols-outlined text-[24px] text-light-primary dark:text-dark-primary animate-spin" aria-hidden="true">
            sync
          </span>
          <div className="flex flex-col gap-0.5">
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Contacting Airtel 5G carrier…
            </h2>
            <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Waiting for USSD/IMS forwarding confirmation.
            </p>
          </div>
        </section>

        {/* Success State */}
        <section className="rounded-lg p-4 bg-success-container text-on-success-container flex items-start gap-3">
          <span className="material-symbols-outlined text-[22px] shrink-0 mt-0.5" aria-hidden="true">
            check_circle
          </span>
          <div className="flex flex-col gap-0.5">
            <h2 className="font-title text-title-md">Carrier forwarding confirmed</h2>
            <p className="font-body text-body-sm">
              Calls to +91 98201 11420 on SIM 1 now forward to +91 99100 77812.
            </p>
          </div>
        </section>

        {/* Interactive Error -> Retry -> Success State */}
        {retryPhase === 'error' && (
          <section className="rounded-lg p-4 bg-light-error-container text-light-on-error-container flex items-start gap-3">
            <span className="material-symbols-outlined text-[22px] shrink-0 mt-0.5" aria-hidden="true">
              error
            </span>
            <div className="flex flex-col gap-2">
              <div>
                <h2 className="font-title text-title-md">Carrier rejected forwarding request</h2>
                <p className="font-body text-body-sm">
                  Ensure SIM 1 has active network signal and conditional forwarding enabled.
                </p>
              </div>
              <button
                type="button"
                onClick={handleRetry}
                className="self-start px-3 py-1.5 rounded-md bg-light-error text-light-on-error font-label text-label-sm cursor-pointer"
              >
                Retry Request
              </button>
            </div>
          </section>
        )}

        {retryPhase === 'loading' && (
          <section className="rounded-lg p-4 bg-warning-container text-on-warning-container flex items-center gap-3">
            <span className="material-symbols-outlined text-[22px] animate-spin" aria-hidden="true">
              sync
            </span>
            <div className="flex flex-col gap-0.5">
              <h2 className="font-title text-title-md">Retrying USSD/IMS handshake…</h2>
              <p className="font-body text-body-sm">Awaiting response from Airtel 5G.</p>
            </div>
          </section>
        )}

        {retryPhase === 'success' && (
          <section className="rounded-lg p-4 bg-success-container text-on-success-container flex items-start justify-between gap-3">
            <div className="flex items-start gap-3">
              <span className="material-symbols-outlined text-[22px] shrink-0 mt-0.5" aria-hidden="true">
                check_circle
              </span>
              <div className="flex flex-col gap-0.5">
                <h2 className="font-title text-title-md">Retry confirmed by Airtel 5G</h2>
                <p className="font-body text-body-sm">Conditional forwarding is now active.</p>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setRetryPhase('error')}
              className="px-2.5 py-1 rounded-md bg-on-success-container/10 font-label text-label-sm shrink-0 cursor-pointer"
            >
              Reset
            </button>
          </section>
        )}
      </main>
    </div>
  );
}
