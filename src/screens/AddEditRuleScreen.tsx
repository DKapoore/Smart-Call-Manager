import React, { useState } from 'react';
import { Switch } from '../components/Switch';
import { useApp } from '../context/AppContext';
import { RulePriority, SimSlot } from '../types/scm';

const DAY_LABELS = ['M', 'T', 'W', 'T', 'F', 'S', 'S'];

export function AddEditRuleScreen() {
  const { rules, editingRuleId, saveRule, goBack, navigate, sims, showToast } = useApp();

  const existing = editingRuleId ? rules.find((r) => r.id === editingRuleId) : undefined;

  const [name, setName] = useState(existing?.name ?? 'Office Hours VIP');
  const [callerNumber, setCallerNumber] = useState(existing?.callerNumber ?? '+91 98201 11420');
  const [destinationNumber, setDestinationNumber] = useState(existing?.destinationNumber ?? '+91 99100 77812');
  const [sim, setSim] = useState<SimSlot>(existing?.sim ?? 1);
  const [priority, setPriority] = useState<RulePriority>(existing?.priority ?? 'High (Evaluate First)');
  const [startTime, setStartTime] = useState(existing?.startTime ?? '09:00');
  const [endTime, setEndTime] = useState(existing?.endTime ?? '18:30');
  const [days, setDays] = useState<boolean[]>(existing?.days ?? [true, true, true, true, true, false, false]);
  const [enabled, setEnabled] = useState<boolean>(existing?.enabled ?? true);
  const [submitted, setSubmitted] = useState(false);

  const toggleDay = (idx: number) => {
    setDays((prev) => prev.map((d, i) => (i === idx ? !d : d)));
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    saveRule(
      {
        name: name.trim() || 'Custom Rule',
        callerNumber: callerNumber.trim(),
        destinationNumber: destinationNumber.trim(),
        sim,
        priority,
        startTime,
        endTime,
        days,
        enabled,
      },
      existing?.id ?? null
    );
    setSubmitted(true);
    showToast('Forwarding request submitted to carrier', 'info');
    window.setTimeout(() => {
      navigate('rules');
    }, 900);
  };

  return (
    <div className="min-h-screen lg:min-h-[844px] w-full max-w-[430px] mx-auto bg-light-surface dark:bg-dark-surface flex flex-col pb-8">
      <header className="sticky top-0 z-20 bg-light-surface dark:bg-dark-surface border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40 px-page-margin py-3 flex items-center gap-3">
        <button
          type="button"
          onClick={() => goBack('rules')}
          aria-label="Back to Rules"
          className="inline-flex items-center justify-center w-11 h-11 rounded-full hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container cursor-pointer"
        >
          <span className="material-symbols-outlined text-[22px]" aria-hidden="true">
            arrow_back
          </span>
        </button>
        <h1 className="font-title text-title-lg text-light-on-surface dark:text-dark-on-surface">
          {existing ? 'Edit Forwarding Rule' : 'Add Forwarding Rule'}
        </h1>
      </header>

      <main className="flex flex-col gap-section px-page-margin pt-4">
        <form className="flex flex-col gap-4" onSubmit={handleSubmit}>
          <label className="flex flex-col gap-1.5">
            <span className="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">
              Rule Name
            </span>
            <input
              type="text"
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="e.g., Office Hours VIP"
              className="w-full min-h-[48px] px-4 py-3 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant dark:border-dark-outline-variant font-body text-body-md"
            />
          </label>

          <label className="flex flex-col gap-1.5">
            <span className="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">
              Incoming Caller Number
            </span>
            <input
              type="tel"
              required
              value={callerNumber}
              onChange={(e) => setCallerNumber(e.target.value)}
              placeholder="+91 98765 43210"
              className="w-full min-h-[48px] px-4 py-3 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant dark:border-dark-outline-variant font-mono text-mono-md tabular-nums"
            />
          </label>

          <label className="flex flex-col gap-1.5">
            <span className="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">
              Forwarding Destination Number
            </span>
            <input
              type="tel"
              required
              value={destinationNumber}
              onChange={(e) => setDestinationNumber(e.target.value)}
              placeholder="+91 99100 77812"
              className="w-full min-h-[48px] px-4 py-3 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant dark:border-dark-outline-variant font-mono text-mono-md tabular-nums"
            />
          </label>

          {/* SIM Selection */}
          <div className="flex flex-col gap-1.5">
            <span className="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">
              SIM Selection
            </span>
            <div className="grid grid-cols-2 gap-2">
              {([1, 2] as const).map((slot) => (
                <button
                  key={slot}
                  type="button"
                  onClick={() => setSim(slot)}
                  className={`min-h-[48px] px-4 py-2 rounded-md font-label text-label-lg cursor-pointer transition-colors duration-state-change ${
                    sim === slot
                      ? 'bg-light-primary-container text-light-on-primary-container'
                      : 'bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant dark:border-dark-outline-variant'
                  }`}
                >
                  SIM {slot} · {sims[slot].shortCarrier}
                </button>
              ))}
            </div>
          </div>

          {/* Rule Priority */}
          <label className="flex flex-col gap-1.5">
            <span className="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">
              Rule Priority
            </span>
            <select
              value={priority}
              onChange={(e) => setPriority(e.target.value as RulePriority)}
              className="w-full min-h-[48px] px-4 py-3 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-on-surface dark:text-dark-on-surface border border-light-outline-variant dark:border-dark-outline-variant font-body text-body-md"
            >
              <option value="High (Evaluate First)">High (Evaluate First)</option>
              <option value="Medium (Standard)">Medium (Standard)</option>
              <option value="Low (Fallback)">Low (Fallback)</option>
            </select>
          </label>

          {/* Schedule */}
          <div className="bg-light-surface-container-lowest dark:bg-dark-surface-container rounded-lg p-4 border border-light-outline-variant/40 dark:border-dark-outline-variant/40 flex flex-col gap-3">
            <div className="flex items-center justify-between">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Schedule
              </span>
              <span className="font-body text-body-sm text-light-primary dark:text-dark-primary">
                Custom window
              </span>
            </div>
            <div className="grid grid-cols-2 gap-3">
              <label className="flex flex-col gap-1">
                <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  Start Time
                </span>
                <input
                  type="time"
                  value={startTime}
                  onChange={(e) => setStartTime(e.target.value)}
                  className="w-full min-h-[44px] px-3 py-2 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high border border-light-outline-variant/60 font-mono text-mono-sm"
                />
              </label>
              <label className="flex flex-col gap-1">
                <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  End Time
                </span>
                <input
                  type="time"
                  value={endTime}
                  onChange={(e) => setEndTime(e.target.value)}
                  className="w-full min-h-[44px] px-3 py-2 rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-high border border-light-outline-variant/60 font-mono text-mono-sm"
                />
              </label>
            </div>
            <div className="flex flex-col gap-1.5">
              <span className="font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Active Days
              </span>
              <div className="grid grid-cols-7 gap-1.5">
                {DAY_LABELS.map((label, idx) => (
                  <button
                    key={idx}
                    type="button"
                    aria-pressed={days[idx]}
                    onClick={() => toggleDay(idx)}
                    className={`h-9 rounded-DEFAULT font-label text-label-sm cursor-pointer transition-colors duration-state-change ${
                      days[idx]
                        ? 'bg-light-primary-container text-light-on-primary-container'
                        : 'bg-light-surface-container-low dark:bg-dark-surface-container-high text-light-on-surface-variant dark:text-dark-on-surface-variant'
                    }`}
                  >
                    {label}
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Enable/Disable Rule */}
          <div className="flex items-center justify-between gap-4 p-4 rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/40 dark:border-dark-outline-variant/40">
            <div className="flex flex-col">
              <span className="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                Enable Rule
              </span>
              <span className="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Sends forwarding request to carrier upon save
              </span>
            </div>
            <Switch
              checked={enabled}
              onChange={() => setEnabled((prev) => !prev)}
              ariaLabel="Enable Rule"
            />
          </div>

          {/* Carrier Confirmation Notice */}
          <div className="rounded-lg p-3.5 bg-warning-container text-on-warning-container flex items-start gap-2.5">
            <span className="material-symbols-outlined text-[20px] shrink-0 mt-0.5" aria-hidden="true">
              {submitted ? 'sync' : 'schedule'}
            </span>
            <div className="flex flex-col gap-0.5">
              <span className="font-label text-label-md">
                {submitted ? 'Forwarding Request Submitted' : 'Awaiting Carrier Confirmation'}
              </span>
              <span className="font-body text-body-sm">
                {submitted
                  ? 'Status: Pending carrier response. Check Activity Logs for confirmation.'
                  : `Rule will show Pending until ${sims[sim].carrier} confirms the forwarding USSD/IMS request.`}
              </span>
            </div>
          </div>

          <button
            type="submit"
            disabled={submitted}
            className="w-full min-h-[48px] px-6 py-3 rounded-md bg-light-primary-container text-light-on-primary-container hover:bg-light-primary disabled:opacity-70 font-label text-label-lg shadow-sm cursor-pointer"
          >
            {submitted ? 'Submitting to Carrier…' : 'Submit & Request Carrier Forwarding'}
          </button>
        </form>
      </main>
    </div>
  );
}
