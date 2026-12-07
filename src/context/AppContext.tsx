import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import {
  DEFAULT_GREETING_SIM_1,
  DEFAULT_GREETING_SIM_2,
  INITIAL_ACTIVITY_LOGS,
  INITIAL_CALL_HISTORY,
  INITIAL_NOTIFICATIONS,
  INITIAL_PERMISSIONS,
  INITIAL_RULES,
  INITIAL_SIMS,
  INITIAL_VOICEMAIL_CONFIG,
  INITIAL_VOICE_MESSAGES,
} from '../data/initialData';
import {
  ActivityLogEntry,
  AppNotification,
  CallLogEntry,
  ForwardingRule,
  PermissionItem,
  ScreenId,
  SimConfig,
  SimSlot,
  ThemeMode,
  VoiceMailConfig,
  VoiceMessage,
} from '../types/scm';

interface ToastMessage {
  id: number;
  text: string;
  tone: 'info' | 'success' | 'warning' | 'error';
}

interface AppContextValue {
  screen: ScreenId;
  previousScreen: ScreenId;
  navigate: (to: ScreenId, options?: { editingRuleId?: string | null }) => void;
  goBack: (fallback?: ScreenId) => void;

  theme: ThemeMode;
  setTheme: (mode: ThemeMode) => void;

  masterAutomation: boolean;
  setMasterAutomation: (val: boolean) => void;
  allCallsForwarding: boolean;
  setAllCallsForwarding: (val: boolean) => void;

  sims: Record<SimSlot, SimConfig>;
  toggleSim: (slot: SimSlot) => void;
  defaultAutomationSim: SimSlot;
  setDefaultAutomationSim: (slot: SimSlot) => void;

  rules: ForwardingRule[];
  editingRuleId: string | null;
  setEditingRuleId: (id: string | null) => void;
  toggleRule: (id: string) => void;
  saveRule: (rule: Omit<ForwardingRule, 'id' | 'carrierStatus' | 'scheduleLabel'>, existingId?: string | null) => void;
  deleteRule: (id: string) => void;
  retryRule: (id: string) => void;

  voiceMessages: VoiceMessage[];
  activeMessageId: string | null;
  setActiveMessageId: (id: string | null) => void;
  toggleMessageRead: (id: string, forceRead?: boolean) => void;
  toggleMessageImportant: (id: string) => void;
  deleteMessage: (id: string) => void;

  voicemailConfig: VoiceMailConfig;
  updateVoicemailConfig: (patch: Partial<VoiceMailConfig>) => void;
  saveGreeting: (sim: SimSlot, script: string, durationSec: number, audioUrl?: string | null) => void;
  resetGreeting: (sim: SimSlot) => void;
  recordedAudioUrls: Partial<Record<SimSlot, string>>;

  callHistory: CallLogEntry[];
  logCallback: (callerName: string, callerNumber: string, sim: SimSlot) => void;

  activityLogs: ActivityLogEntry[];
  notifications: AppNotification[];
  markAllNotificationsRead: () => void;
  markNotificationRead: (id: string) => void;

  permissions: PermissionItem[];
  grantPermission: (id: PermissionItem['id']) => void;

  storageUsedMb: number;
  clearRecordingCache: () => void;
  lastBackupLabel: string;
  runBackupNow: () => void;
  resetAllData: () => void;

  simulateIncomingCall: (sim: SimSlot, callerNumber: string, callerName?: string) => void;

  toast: ToastMessage | null;
  showToast: (text: string, tone?: ToastMessage['tone']) => void;
}

const AppContext = createContext<AppContextValue | null>(null);

const STORAGE_KEY = 'scm-app-state-v1';

interface PersistedState {
  masterAutomation: boolean;
  allCallsForwarding: boolean;
  sims: Record<SimSlot, SimConfig>;
  defaultAutomationSim: SimSlot;
  rules: ForwardingRule[];
  voiceMessages: VoiceMessage[];
  voicemailConfig: VoiceMailConfig;
  callHistory: CallLogEntry[];
  activityLogs: ActivityLogEntry[];
  notifications: AppNotification[];
  permissions: PermissionItem[];
  storageUsedMb: number;
  lastBackupLabel: string;
}

function loadPersisted(): Partial<PersistedState> {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return {};
    return JSON.parse(raw) as Partial<PersistedState>;
  } catch {
    return {};
  }
}

export function buildScheduleLabel(days: boolean[], startTime: string, endTime: string): string {
  const dayNames = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
  const allDays = days.every(Boolean);
  const weekdaysOnly = days[0] && days[1] && days[2] && days[3] && days[4] && !days[5] && !days[6];
  const weekendOnly = !days[0] && !days[1] && !days[2] && !days[3] && !days[4] && days[5] && days[6];

  let dayPart = '';
  if (allDays) dayPart = 'Daily';
  else if (weekdaysOnly) dayPart = 'Mon–Fri';
  else if (weekendOnly) dayPart = 'Sat–Sun';
  else {
    const selected = dayNames.filter((_, idx) => days[idx]);
    dayPart = selected.length > 0 ? selected.join(', ') : 'Custom';
  }

  const timePart = startTime === '00:00' && endTime === '23:59' ? 'All Day' : `${startTime}–${endTime}`;
  return `${dayPart} · ${timePart}`;
}

function nowTimeString(): string {
  return new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
}

function nowShortTime(): string {
  return new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

export function AppProvider({ children }: { children: React.ReactNode }) {
  const saved = useMemo(() => loadPersisted(), []);

  const [screen, setScreen] = useState<ScreenId>('dashboard');
  const [historyStack, setHistoryStack] = useState<ScreenId[]>(['dashboard']);
  const [editingRuleId, setEditingRuleId] = useState<string | null>(null);
  const [activeMessageId, setActiveMessageId] = useState<string | null>('msg-1');

  const [theme, setThemeState] = useState<ThemeMode>(() => {
    try {
      return localStorage.getItem('scm-theme') === 'dark' ? 'dark' : 'light';
    } catch {
      return 'light';
    }
  });

  const [masterAutomation, setMasterAutomationState] = useState<boolean>(saved.masterAutomation ?? true);
  const [allCallsForwarding, setAllCallsForwardingState] = useState<boolean>(saved.allCallsForwarding ?? false);
  const [sims, setSims] = useState<Record<SimSlot, SimConfig>>(saved.sims ?? INITIAL_SIMS);
  const [defaultAutomationSim, setDefaultAutomationSimState] = useState<SimSlot>(saved.defaultAutomationSim ?? 1);
  const [rules, setRules] = useState<ForwardingRule[]>(saved.rules ?? INITIAL_RULES);
  const [voiceMessages, setVoiceMessages] = useState<VoiceMessage[]>(saved.voiceMessages ?? INITIAL_VOICE_MESSAGES);
  const [voicemailConfig, setVoicemailConfig] = useState<VoiceMailConfig>(saved.voicemailConfig ?? INITIAL_VOICEMAIL_CONFIG);
  const [callHistory, setCallHistory] = useState<CallLogEntry[]>(saved.callHistory ?? INITIAL_CALL_HISTORY);
  const [activityLogs, setActivityLogs] = useState<ActivityLogEntry[]>(saved.activityLogs ?? INITIAL_ACTIVITY_LOGS);
  const [notifications, setNotifications] = useState<AppNotification[]>(saved.notifications ?? INITIAL_NOTIFICATIONS);
  const [permissions, setPermissions] = useState<PermissionItem[]>(saved.permissions ?? INITIAL_PERMISSIONS);
  const [storageUsedMb, setStorageUsedMb] = useState<number>(saved.storageUsedMb ?? 18.4);
  const [lastBackupLabel, setLastBackupLabel] = useState<string>(saved.lastBackupLabel ?? 'Today');
  const [recordedAudioUrls, setRecordedAudioUrls] = useState<Partial<Record<SimSlot, string>>>({});
  const [toast, setToast] = useState<ToastMessage | null>(null);

  const showToast = useCallback((text: string, tone: ToastMessage['tone'] = 'info') => {
    const id = Date.now();
    setToast({ id, text, tone });
    window.setTimeout(() => {
      setToast((prev) => (prev?.id === id ? null : prev));
    }, 3200);
  }, []);

  useEffect(() => {
    if (theme === 'dark') {
      document.documentElement.classList.add('dark');
    } else {
      document.documentElement.classList.remove('dark');
    }
    try {
      localStorage.setItem('scm-theme', theme);
    } catch {
      // ignore
    }
  }, [theme]);

  useEffect(() => {
    try {
      const payload: PersistedState = {
        masterAutomation,
        allCallsForwarding,
        sims,
        defaultAutomationSim,
        rules,
        voiceMessages,
        voicemailConfig,
        callHistory,
        activityLogs,
        notifications,
        permissions,
        storageUsedMb,
        lastBackupLabel,
      };
      localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
    } catch {
      // ignore
    }
  }, [
    masterAutomation,
    allCallsForwarding,
    sims,
    defaultAutomationSim,
    rules,
    voiceMessages,
    voicemailConfig,
    callHistory,
    activityLogs,
    notifications,
    permissions,
    storageUsedMb,
    lastBackupLabel,
  ]);

  const setTheme = useCallback((mode: ThemeMode) => {
    setThemeState(mode);
  }, []);

  const navigate = useCallback((to: ScreenId, options?: { editingRuleId?: string | null }) => {
    if (options && 'editingRuleId' in options) {
      setEditingRuleId(options.editingRuleId ?? null);
    } else if (to === 'rule-form') {
      setEditingRuleId(null);
    }
    setScreen(to);
    setHistoryStack((prev) => {
      const last = prev[prev.length - 1];
      if (last === to) return prev;
      return [...prev.slice(-10), to];
    });
  }, []);

  const goBack = useCallback((fallback: ScreenId = 'dashboard') => {
    setHistoryStack((prev) => {
      if (prev.length <= 1) {
        setScreen(fallback);
        return [fallback];
      }
      const nextStack = prev.slice(0, -1);
      const target = nextStack[nextStack.length - 1] ?? fallback;
      setScreen(target);
      return nextStack;
    });
  }, []);

  const setMasterAutomation = useCallback(
    (val: boolean) => {
      setMasterAutomationState(val);
      showToast(val ? 'Call Automation enabled' : 'Call Automation paused', val ? 'success' : 'warning');
    },
    [showToast]
  );

  const setAllCallsForwarding = useCallback(
    (val: boolean) => {
      setAllCallsForwardingState(val);
      setActivityLogs((prev) => [
        {
          id: `log-${Date.now()}`,
          status: val ? 'successful' : 'pending',
          timestamp: nowTimeString(),
          title: val ? 'Unconditional forwarding enabled' : 'Unconditional forwarding disabled',
          description: val
            ? `All incoming calls on SIM ${defaultAutomationSim} (${sims[defaultAutomationSim].carrier}) forwarded per global override.`
            : 'Reverted to rule-based conditional forwarding.',
        },
        ...prev,
      ]);
      showToast(val ? 'All Calls Forwarding active' : 'All Calls Forwarding disabled', val ? 'success' : 'info');
    },
    [defaultAutomationSim, showToast, sims]
  );

  const toggleSim = useCallback(
    (slot: SimSlot) => {
      setSims((prev) => {
        const nextEnabled = !prev[slot].enabled;
        showToast(
          `SIM ${slot} (${prev[slot].carrier}) ${nextEnabled ? 'enabled' : 'disabled'}`,
          nextEnabled ? 'success' : 'warning'
        );
        return {
          ...prev,
          [slot]: {
            ...prev[slot],
            enabled: nextEnabled,
          },
        };
      });
    },
    [showToast]
  );

  const setDefaultAutomationSim = useCallback(
    (slot: SimSlot) => {
      setDefaultAutomationSimState(slot);
      showToast(`Default automation SIM set to SIM ${slot} (${sims[slot].shortCarrier})`, 'success');
    },
    [showToast, sims]
  );

  const toggleRule = useCallback(
    (id: string) => {
      setRules((prev) =>
        prev.map((r) => {
          if (r.id !== id) return r;
          const next = !r.enabled;
          showToast(`"${r.name}" ${next ? 'enabled' : 'paused'}`, next ? 'success' : 'info');
          return { ...r, enabled: next };
        })
      );
    },
    [showToast]
  );

  const saveRule = useCallback(
    (ruleData: Omit<ForwardingRule, 'id' | 'carrierStatus' | 'scheduleLabel'>, existingId?: string | null) => {
      const scheduleLabel = buildScheduleLabel(ruleData.days, ruleData.startTime, ruleData.endTime);
      const id = existingId || `rule-${Date.now()}`;

      const newRule: ForwardingRule = {
        ...ruleData,
        id,
        scheduleLabel,
        carrierStatus: 'pending',
      };

      setRules((prev) => {
        const exists = prev.some((r) => r.id === id);
        if (exists) {
          return prev.map((r) => (r.id === id ? newRule : r));
        }
        return [newRule, ...prev];
      });

      setActivityLogs((prev) => [
        {
          id: `log-${Date.now()}`,
          status: 'pending',
          timestamp: nowTimeString(),
          title: existingId ? `Forwarding update requested` : `New rule submitted: ${ruleData.name}`,
          description: `Matched rule: ${ruleData.name} · SIM ${ruleData.sim} (${sims[ruleData.sim].carrier}) · Waiting for carrier USSD/IMS confirmation.`,
          ruleId: id,
        },
        ...prev,
      ]);

      // Simulate realistic carrier confirmation after 1.6s
      window.setTimeout(() => {
        setRules((prev) =>
          prev.map((r) => (r.id === id ? { ...r, carrierStatus: 'confirmed' } : r))
        );
        setActivityLogs((prev) => [
          {
            id: `log-conf-${Date.now()}`,
            status: 'successful',
            timestamp: nowTimeString(),
            title: `${ruleData.name} confirmed by carrier`,
            description: `SIM ${ruleData.sim} (${sims[ruleData.sim].carrier}) · Forwarding to ${ruleData.destinationNumber} confirmed (200 OK).`,
            ruleId: id,
          },
          ...prev,
        ]);
        setNotifications((prev) => [
          {
            id: `notif-${Date.now()}`,
            kind: 'confirmed',
            title: `${ruleData.name} confirmed by ${sims[ruleData.sim].carrier}`,
            subtitle: `Forwarding active · ${scheduleLabel}`,
            unread: true,
            targetScreen: 'rules',
            ruleId: id,
          },
          ...prev,
        ]);
      }, 1600);
    },
    [sims]
  );

  const deleteRule = useCallback(
    (id: string) => {
      setRules((prev) => {
        const target = prev.find((r) => r.id === id);
        if (target) {
          showToast(`Deleted "${target.name}"`, 'info');
        }
        return prev.filter((r) => r.id !== id);
      });
    },
    [showToast]
  );

  const retryRule = useCallback(
    (id: string) => {
      const target = rules.find((r) => r.id === id);
      if (!target) return;

      setRules((prev) =>
        prev.map((r) => (r.id === id ? { ...r, carrierStatus: 'pending', enabled: true } : r))
      );
      showToast(`Retrying carrier request for "${target.name}"…`, 'info');

      window.setTimeout(() => {
        setRules((prev) =>
          prev.map((r) => (r.id === id ? { ...r, carrierStatus: 'confirmed', enabled: true } : r))
        );
        setActivityLogs((prev) => [
          {
            id: `log-retry-${Date.now()}`,
            status: 'successful',
            timestamp: nowTimeString(),
            title: `Retry succeeded for ${target.name}`,
            description: `SIM ${target.sim} (${sims[target.sim].carrier}) · Conditional forwarding confirmed (200 OK).`,
            ruleId: id,
          },
          ...prev,
        ]);
        showToast(`"${target.name}" confirmed by ${sims[target.sim].carrier}`, 'success');
      }, 1300);
    },
    [rules, showToast, sims]
  );

  const toggleMessageRead = useCallback((id: string, forceRead?: boolean) => {
    setVoiceMessages((prev) =>
      prev.map((m) => {
        if (m.id !== id) return m;
        const nextUnread = forceRead !== undefined ? !forceRead : !m.unread;
        return { ...m, unread: nextUnread };
      })
    );
  }, []);

  const toggleMessageImportant = useCallback((id: string) => {
    setVoiceMessages((prev) =>
      prev.map((m) => (m.id === id ? { ...m, important: !m.important } : m))
    );
  }, []);

  const deleteMessage = useCallback(
    (id: string) => {
      setVoiceMessages((prev) => {
        const remaining = prev.filter((m) => m.id !== id);
        setActiveMessageId((curr) => (curr === id ? remaining[0]?.id ?? null : curr));
        return remaining;
      });
      showToast('Voice message deleted', 'info');
    },
    [showToast]
  );

  const updateVoicemailConfig = useCallback((patch: Partial<VoiceMailConfig>) => {
    setVoicemailConfig((prev) => ({ ...prev, ...patch }));
  }, []);

  const saveGreeting = useCallback(
    (sim: SimSlot, script: string, durationSec: number, audioUrl?: string | null) => {
      setVoicemailConfig((prev) => ({
        ...prev,
        greetings: { ...prev.greetings, [sim]: script },
        customRecordingDurations: { ...prev.customRecordingDurations, [sim]: Math.max(1, durationSec) },
      }));
      if (audioUrl) {
        setRecordedAudioUrls((prev) => ({ ...prev, [sim]: audioUrl }));
      }
      setStorageUsedMb((prev) => Number((prev + 0.6).toFixed(1)));
      showToast(`Greeting saved for SIM ${sim} (${sims[sim].carrier})`, 'success');
    },
    [showToast, sims]
  );

  const resetGreeting = useCallback(
    (sim: SimSlot) => {
      const defText = sim === 1 ? DEFAULT_GREETING_SIM_1 : DEFAULT_GREETING_SIM_2;
      setVoicemailConfig((prev) => ({
        ...prev,
        greetings: { ...prev.greetings, [sim]: defText },
      }));
      setRecordedAudioUrls((prev) => {
        const copy = { ...prev };
        delete copy[sim];
        return copy;
      });
      showToast(`SIM ${sim} reverted to default greeting`, 'info');
    },
    [showToast]
  );

  const logCallback = useCallback(
    (callerName: string, callerNumber: string, sim: SimSlot) => {
      const entry: CallLogEntry = {
        id: `call-${Date.now()}`,
        callerName,
        callerNumber,
        sim,
        timestamp: `Today, ${nowShortTime()}`,
        dateGroup: 'today',
        type: 'outgoing',
        subtitle: `Outgoing callback · SIM ${sim} (${sims[sim].shortCarrier})`,
      };
      setCallHistory((prev) => [entry, ...prev]);
      showToast(`Calling ${callerName} on SIM ${sim}…`, 'success');
    },
    [showToast, sims]
  );

  const markAllNotificationsRead = useCallback(() => {
    setNotifications((prev) => prev.map((n) => ({ ...n, unread: false })));
    showToast('All notifications marked read', 'success');
  }, [showToast]);

  const markNotificationRead = useCallback((id: string) => {
    setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, unread: false } : n)));
  }, []);

  const grantPermission = useCallback(
    (id: PermissionItem['id']) => {
      setPermissions((prev) => prev.map((p) => (p.id === id ? { ...p, granted: true } : p)));
      showToast('Permission granted', 'success');
    },
    [showToast]
  );

  const clearRecordingCache = useCallback(() => {
    setStorageUsedMb(2.1);
    showToast('Temporary recording cache cleared (2.1 MB remaining)', 'success');
  }, [showToast]);

  const runBackupNow = useCallback(() => {
    const label = `Today, ${nowShortTime()}`;
    setLastBackupLabel(label);
    showToast('Rules & settings backed up locally', 'success');
  }, [showToast]);

  const resetAllData = useCallback(() => {
    localStorage.removeItem(STORAGE_KEY);
    setMasterAutomationState(true);
    setAllCallsForwardingState(false);
    setSims(INITIAL_SIMS);
    setDefaultAutomationSimState(1);
    setRules(INITIAL_RULES);
    setVoiceMessages(INITIAL_VOICE_MESSAGES);
    setVoicemailConfig(INITIAL_VOICEMAIL_CONFIG);
    setCallHistory(INITIAL_CALL_HISTORY);
    setActivityLogs(INITIAL_ACTIVITY_LOGS);
    setNotifications(INITIAL_NOTIFICATIONS);
    setPermissions(INITIAL_PERMISSIONS);
    setStorageUsedMb(18.4);
    setLastBackupLabel('Today');
    showToast('Restored default Smart Call Manager data', 'info');
  }, [showToast]);

  const simulateIncomingCall = useCallback(
    (sim: SimSlot, callerNumber: string, callerName?: string) => {
      const cleanName = callerName?.trim() || 'Unknown Caller';
      const normalized = callerNumber.replace(/\s+/g, '');

      const matchedRule = masterAutomation
        ? rules.find(
            (r) =>
              r.enabled &&
              r.sim === sim &&
              r.carrierStatus === 'confirmed' &&
              (r.callerNumber.replace(/\s+/g, '') === normalized || allCallsForwarding)
          )
        : undefined;

      if (matchedRule || (masterAutomation && allCallsForwarding && sims[sim].enabled)) {
        const ruleName = matchedRule?.name ?? 'All Calls Forwarding';
        const dest = matchedRule?.destinationNumber ?? '+91 99100 77812';
        setCallHistory((prev) => [
          {
            id: `call-${Date.now()}`,
            callerName: cleanName,
            callerNumber,
            sim,
            timestamp: nowShortTime(),
            dateGroup: 'today',
            type: 'forwarded',
            subtitle: `Rule: ${ruleName} · Forwarded to ${dest}`,
          },
          ...prev,
        ]);
        setActivityLogs((prev) => [
          {
            id: `log-${Date.now()}`,
            status: 'successful',
            timestamp: nowTimeString(),
            title: `Caller ${callerNumber} detected`,
            description: `Matched rule: ${ruleName} · SIM ${sim} (${sims[sim].carrier}) · Forwarded to ${dest} (200 OK).`,
            ruleId: matchedRule?.id,
          },
          ...prev,
        ]);
        showToast(`Call from ${cleanName} forwarded via "${ruleName}"`, 'success');
      } else if (voicemailConfig.enabled && sims[sim].voicemailSupported) {
        const msgId = `msg-${Date.now()}`;
        setVoiceMessages((prev) => [
          {
            id: msgId,
            callerName: cleanName,
            callerNumber,
            sim,
            timestamp: `Today, ${nowShortTime()}`,
            durationSec: 24,
            unread: true,
            important: false,
            transcript: `Simulated voicemail left for SIM ${sim}: "Hi, tried reaching you just now. Please call me back when free."`,
          },
          ...prev,
        ]);
        setActiveMessageId(msgId);
        setCallHistory((prev) => [
          {
            id: `call-${Date.now()}`,
            callerName: cleanName,
            callerNumber,
            sim,
            timestamp: nowShortTime(),
            dateGroup: 'today',
            type: 'missed',
            subtitle: 'Missed call · Voice mail received',
          },
          ...prev,
        ]);
        setNotifications((prev) => [
          {
            id: `notif-${Date.now()}`,
            kind: 'voicemail',
            title: `New Voice Message from ${cleanName}`,
            subtitle: `SIM ${sim} · 00:24 duration · Today, ${nowShortTime()}`,
            unread: true,
            targetScreen: 'voicemail-inbox',
          },
          ...prev,
        ]);
        showToast(`Missed call from ${cleanName} → Voice mail saved`, 'info');
      } else {
        setCallHistory((prev) => [
          {
            id: `call-${Date.now()}`,
            callerName: cleanName,
            callerNumber,
            sim,
            timestamp: nowShortTime(),
            dateGroup: 'today',
            type: 'missed',
            subtitle: sims[sim].voicemailSupported
              ? 'Missed call · Automation paused'
              : 'Missed call · SIM 2 voicemail unsupported',
          },
          ...prev,
        ]);
        setActivityLogs((prev) => [
          {
            id: `log-${Date.now()}`,
            status: sims[sim].voicemailSupported ? 'pending' : 'unsupported',
            timestamp: nowTimeString(),
            title: sims[sim].voicemailSupported
              ? `Incoming call ${callerNumber} missed`
              : 'Voice mail integration unavailable',
            description: sims[sim].voicemailSupported
              ? `No active confirmed rule matched ${callerNumber} on SIM ${sim}.`
              : `SIM 2 (${sims[2].carrier}) · Carrier does not support automatic in-app voicemail recording.`,
          },
          ...prev,
        ]);
        showToast(
          sims[sim].voicemailSupported
            ? `Missed call logged (${cleanName})`
            : `Missed on SIM 2 · Voicemail unsupported by carrier`,
          'warning'
        );
      }
    },
    [allCallsForwarding, masterAutomation, rules, showToast, sims, voicemailConfig.enabled]
  );

  const previousScreen = historyStack[historyStack.length - 2] ?? 'dashboard';

  const value: AppContextValue = {
    screen,
    previousScreen,
    navigate,
    goBack,
    theme,
    setTheme,
    masterAutomation,
    setMasterAutomation,
    allCallsForwarding,
    setAllCallsForwarding,
    sims,
    toggleSim,
    defaultAutomationSim,
    setDefaultAutomationSim,
    rules,
    editingRuleId,
    setEditingRuleId,
    toggleRule,
    saveRule,
    deleteRule,
    retryRule,
    voiceMessages,
    activeMessageId,
    setActiveMessageId,
    toggleMessageRead,
    toggleMessageImportant,
    deleteMessage,
    voicemailConfig,
    updateVoicemailConfig,
    saveGreeting,
    resetGreeting,
    recordedAudioUrls,
    callHistory,
    logCallback,
    activityLogs,
    notifications,
    markAllNotificationsRead,
    markNotificationRead,
    permissions,
    grantPermission,
    storageUsedMb,
    clearRecordingCache,
    lastBackupLabel,
    runBackupNow,
    resetAllData,
    simulateIncomingCall,
    toast,
    showToast,
  };

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp(): AppContextValue {
  const ctx = useContext(AppContext);
  if (!ctx) {
    throw new Error('useApp must be used inside AppProvider');
  }
  return ctx;
}
