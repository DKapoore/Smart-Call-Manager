import React from 'react';
import { Switch } from '../components/Switch';
import { useApp } from '../context/AppContext';

export function DualSimManagementScreen() {
  const { sims, toggleSim, defaultAutomationSim, setDefaultAutomationSim, rules, goBack } = useApp();

  const countActiveRules = (slot: 1 | 2) => {
    const count = rules.filter((r) => r.sim === slot && r.enabled).length;
    return `${count} ${count === 1 ? 'rule' : 'rules'}`;
  };

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center gap-3">
        <button
          type="button"
          onClick={() => goBack('dashboard')}
          aria-label="Back to Dashboard"
          className="inline-flex items-center justify-center w-11 h-11 rounded-full hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
        >
          <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
            arrow_back
          </span>
        </button>
        <h1 className="font-title text-title-lg text-light-on-surface dark:text-dark-on-surface">
          Dual SIM Management
        </h1>
      </header>

      <main className="flex flex-col gap-section px-page-margin pt-4">
        {([1, 2] as const).map((slot) => {
          const sim = sims[slot];
          return (
            <article
              key={slot}
              className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-4"
            >
              <div className="flex items-start justify-between gap-3">
                <div className="flex items-center gap-3">
                  <div
                    className={`w-11 h-11 rounded-md flex items-center justify-center ${
                      slot === 1
                        ? 'bg-light-primary-container text-light-on-primary-container'
                        : 'bg-light-secondary-container dark:bg-dark-secondary-container text-light-primary dark:text-dark-primary'
                    }`}
                  >
                    <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
                      sim_card
                    </span>
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span
                        className={`px-2 py-0.5 rounded-sm font-label text-label-sm ${
                          slot === 1
                            ? 'bg-light-primary-container text-light-on-primary-container'
                            : 'bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container'
                        }`}
                      >
                        SIM {slot}
                      </span>
                      <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                        {sim.carrier}
                      </h2>
                    </div>
                    <p className="font-mono text-mono-md text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums">
                      {sim.number}
                    </p>
                  </div>
                </div>
                <Switch
                  checked={sim.enabled}
                  onChange={() => toggleSim(slot)}
                  ariaLabel={`Enable SIM ${slot}`}
                />
              </div>

              <div className="grid grid-cols-2 gap-3 pt-3 border-t border-light-outline-variant/40 dark:border-dark-outline-variant/40">
                <div>
                  <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Network
                  </span>
                  <p className="font-body text-body-md text-light-on-surface dark:text-dark-on-surface">
                    {sim.enabled ? sim.networkStrength : 'Disabled'}
                  </p>
                </div>
                <div>
                  <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Forwarding API
                  </span>
                  <p className="font-body text-body-md text-success">{sim.forwardingApi}</p>
                </div>
                <div>
                  <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Active Rules
                  </span>
                  <p className="font-mono text-mono-md text-light-on-surface dark:text-dark-on-surface tabular-nums">
                    {countActiveRules(slot)}
                  </p>
                </div>
                <div>
                  <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Voice Mail
                  </span>
                  <p
                    className={`font-body text-body-md ${
                      sim.voicemailSupported ? 'text-success' : 'text-unsupported dark:text-dark-on-surface-variant'
                    }`}
                  >
                    {sim.voicemailStatus}
                  </p>
                </div>
              </div>
            </article>
          );
        })}

        {/* Default SIM Preferences */}
        <section className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3">
          <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
            Default Automation SIM
          </h2>
          <div className="grid grid-cols-2 gap-2">
            {([1, 2] as const).map((slot) => (
              <button
                key={slot}
                type="button"
                onClick={() => setDefaultAutomationSim(slot)}
                className={`min-h-[48px] px-4 py-2 rounded-md font-label text-label-lg cursor-pointer transition-colors duration-state-change ${
                  defaultAutomationSim === slot
                    ? 'bg-light-primary-container text-light-on-primary-container'
                    : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface dark:text-dark-on-surface'
                }`}
              >
                SIM {slot} ({sims[slot].shortCarrier})
              </button>
            ))}
          </div>
        </section>
      </main>
    </div>
  );
}
