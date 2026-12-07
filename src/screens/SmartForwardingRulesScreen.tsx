import React, { useState } from 'react';
import { BottomNav } from '../components/BottomNav';
import { Switch } from '../components/Switch';
import { useApp } from '../context/AppContext';
import { ForwardingRule } from '../types/scm';

export function SmartForwardingRulesScreen() {
  const {
    navigate,
    rules,
    toggleRule,
    deleteRule,
    retryRule,
    allCallsForwarding,
    setAllCallsForwarding,
    notifications,
  } = useApp();

  const [pendingDelete, setPendingDelete] = useState<ForwardingRule | null>(null);
  const unreadNotifs = notifications.filter((n) => n.unread).length;

  const confirmDelete = () => {
    if (pendingDelete) {
      deleteRule(pendingDelete.id);
      setPendingDelete(null);
    }
  };

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col">
      {/* App Shell Header */}
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center justify-between">
        <div className="flex items-center gap-2.5">
          <div className="w-9 h-9 rounded-md bg-light-primary-container text-light-on-primary-container flex items-center justify-center shadow-sm">
            <span className="material-symbols-outlined material-symbols-filled text-[20px]" aria-hidden="true">
              phone_forwarded
            </span>
          </div>
          <div>
            <h1 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              Forwarding Rules
            </h1>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => navigate('notifications')}
            aria-label="Notifications"
            className="relative inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant/50 dark:border-dark-outline-variant/50 hover:bg-light-surface-container-low cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              notifications
            </span>
            {unreadNotifs > 0 && (
              <span className="absolute top-2.5 right-2.5 w-2 h-2 rounded-full bg-light-primary-container" />
            )}
          </button>
          <button
            type="button"
            onClick={() => navigate('settings')}
            aria-label="Settings"
            className="inline-flex items-center justify-center w-11 h-11 rounded-full bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant/50 dark:border-dark-outline-variant/50 hover:bg-light-surface-container-low cursor-pointer"
          >
            <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
              settings
            </span>
          </button>
        </div>
      </header>

      <main className="flex-1 flex flex-col gap-section px-page-margin pt-4 pb-24 lg:pb-6">
        {/* All Calls Forwarding Card */}
        <section className="bg-light-surface-container-low dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/50 dark:border-dark-outline-variant/50 flex items-center justify-between gap-3">
          <div className="flex flex-col gap-0.5">
            <h2 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              All Calls Forwarding
            </h2>
            <p className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Forward every incoming call unconditionally
            </p>
          </div>
          <Switch
            checked={allCallsForwarding}
            onChange={() => setAllCallsForwarding(!allCallsForwarding)}
            ariaLabel="All Calls Forwarding"
          />
        </section>

        {/* Add New Rule CTA */}
        <button
          type="button"
          onClick={() => navigate('rule-form', { editingRuleId: null })}
          className="w-full min-h-[48px] px-5 py-3 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary font-label text-label-lg flex items-center justify-center gap-2 shadow-sm cursor-pointer"
        >
          <span className="material-symbols-outlined text-[20px]" aria-hidden="true">
            add
          </span>
          <span>Add New Rule</span>
        </button>

        {/* Rules List */}
        {rules.length === 0 ? (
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
        ) : (
          <section className="flex flex-col gap-3">
            {rules.map((rule) => (
              <article
                key={rule.id}
                className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 shadow-sm border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3"
              >
                <div className="flex items-start justify-between gap-2">
                  <div className="flex flex-col gap-1 min-w-0">
                    <div className="flex items-center gap-2 flex-wrap">
                      <h3 className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                        {rule.name}
                      </h3>
                      <span className="px-2 py-0.5 rounded-sm bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container font-label text-label-sm">
                        SIM {rule.sim}
                      </span>
                    </div>
                    <p className="font-mono text-mono-sm text-light-on-surface-variant dark:text-dark-on-surface-variant tabular-nums truncate">
                      {rule.callerNumber} → {rule.destinationNumber}
                    </p>
                  </div>
                  <Switch
                    checked={rule.enabled}
                    onChange={() => toggleRule(rule.id)}
                    ariaLabel={`Toggle ${rule.name}`}
                  />
                </div>

                <div className="flex items-center justify-between gap-2 flex-wrap">
                  {rule.carrierStatus === 'confirmed' && (
                    <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-DEFAULT bg-success-container text-on-success-container font-label text-label-sm">
                      <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
                        check_circle
                      </span>
                      Carrier Confirmed
                    </span>
                  )}
                  {rule.carrierStatus === 'pending' && (
                    <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-DEFAULT bg-warning-container text-on-warning-container font-label text-label-sm">
                      <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
                        schedule
                      </span>
                      Pending Carrier
                    </span>
                  )}
                  {rule.carrierStatus === 'rejected' && (
                    <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-DEFAULT bg-light-error-container text-light-on-error-container font-label text-label-sm">
                      <span className="material-symbols-outlined text-[14px]" aria-hidden="true">
                        error
                      </span>
                      Carrier Rejected
                    </span>
                  )}
                  <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    {rule.scheduleLabel}
                  </span>
                </div>

                <footer className="flex items-center justify-between gap-2 pt-2 border-t border-light-outline-variant/40 dark:border-dark-outline-variant/40">
                  <div>
                    {rule.carrierStatus === 'rejected' && (
                      <button
                        type="button"
                        onClick={() => retryRule(rule.id)}
                        className="inline-flex items-center gap-1 px-3 py-2 rounded-md bg-light-error-container/50 text-light-error dark:text-dark-error hover:bg-light-error-container font-label text-label-md cursor-pointer"
                      >
                        <span className="material-symbols-outlined text-[16px]" aria-hidden="true">
                          refresh
                        </span>
                        Retry
                      </button>
                    )}
                  </div>
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => navigate('rule-form', { editingRuleId: rule.id })}
                      className="inline-flex items-center gap-1 px-3 py-2 rounded-md text-light-primary dark:text-dark-primary hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high font-label text-label-md cursor-pointer"
                    >
                      <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                        edit
                      </span>
                      Edit
                    </button>
                    <button
                      type="button"
                      onClick={() => setPendingDelete(rule)}
                      className="inline-flex items-center gap-1 px-3 py-2 rounded-md text-light-error dark:text-dark-error hover:bg-light-error-container/40 font-label text-label-md cursor-pointer"
                    >
                      <span className="material-symbols-outlined text-[18px]" aria-hidden="true">
                        delete
                      </span>
                      Delete
                    </button>
                  </div>
                </footer>
              </article>
            ))}
          </section>
        )}
      </main>

      {/* Delete Confirmation Dialog */}
      {pendingDelete && (
        <div
          className="fixed inset-0 z-50 bg-light-scrim/50 flex items-center justify-center p-4"
          role="dialog"
          aria-modal="true"
          aria-labelledby="delete-title"
        >
          <div className="w-full max-w-[340px] rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container p-6 shadow-xl flex flex-col gap-4">
            <h2 id="delete-title" className="font-headline text-headline-md text-light-on-surface dark:text-dark-on-surface">
              Delete forwarding rule?
            </h2>
            <p className="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Delete &quot;{pendingDelete.name}&quot;? Carrier forwarding will be disabled for this caller.
            </p>
            <div className="flex items-center justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setPendingDelete(null)}
                className="min-h-[44px] px-4 py-2 rounded-md text-light-primary dark:text-dark-primary font-label text-label-lg cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={confirmDelete}
                className="min-h-[44px] px-4 py-2 rounded-md bg-light-error text-light-on-error font-label text-label-lg cursor-pointer"
              >
                Delete Rule
              </button>
            </div>
          </div>
        </div>
      )}

      <BottomNav activeTab="rules" />
    </div>
  );
}
