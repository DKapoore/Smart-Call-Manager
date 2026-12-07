import {
  ActivityLogEntry,
  AppNotification,
  CallLogEntry,
  ForwardingRule,
  PermissionItem,
  SimConfig,
  VoiceMailConfig,
  VoiceMessage,
} from '../types/scm';

export const INITIAL_SIMS: Record<1 | 2, SimConfig> = {
  1: {
    slot: 1,
    carrier: 'Airtel 5G',
    shortCarrier: 'Airtel',
    number: '+91 98765 43210',
    enabled: true,
    badgeText: 'VoLTE Ready',
    networkStrength: '5G · -78 dBm',
    forwardingApi: 'Supported (USSD/IMS)',
    voicemailStatus: 'Connected',
    voicemailSupported: true,
  },
  2: {
    slot: 2,
    carrier: 'Jio True5G',
    shortCarrier: 'Jio',
    number: '+91 91234 56789',
    enabled: true,
    badgeText: 'Connected',
    networkStrength: '5G · -84 dBm',
    forwardingApi: 'Supported (IMS)',
    voicemailStatus: 'Carrier Unsupported',
    voicemailSupported: false,
  },
};

export const INITIAL_RULES: ForwardingRule[] = [
  {
    id: 'rule-1',
    name: 'Office Hours VIP',
    callerNumber: '+91 98201 11420',
    destinationNumber: '+91 99100 77812',
    sim: 1,
    priority: 'High (Evaluate First)',
    startTime: '09:00',
    endTime: '18:30',
    days: [true, true, true, true, true, false, false],
    scheduleLabel: 'Mon–Fri · 09:00–18:30',
    enabled: true,
    carrierStatus: 'confirmed',
  },
  {
    id: 'rule-2',
    name: 'Weekend Client Line',
    callerNumber: '+91 97654 22109',
    destinationNumber: '+91 98111 44550',
    sim: 2,
    priority: 'Medium (Standard)',
    startTime: '00:00',
    endTime: '23:59',
    days: [false, false, false, false, false, true, true],
    scheduleLabel: 'Sat–Sun · All Day',
    enabled: true,
    carrierStatus: 'pending',
  },
  {
    id: 'rule-3',
    name: 'After-Hours Support',
    callerNumber: '+91 99887 66554',
    destinationNumber: '+91 98765 00112',
    sim: 1,
    priority: 'Low (Fallback)',
    startTime: '20:00',
    endTime: '08:00',
    days: [true, true, true, true, true, true, true],
    scheduleLabel: 'Daily · 20:00–08:00',
    enabled: false,
    carrierStatus: 'rejected',
  },
];

export const INITIAL_VOICE_MESSAGES: VoiceMessage[] = [
  {
    id: 'msg-1',
    callerName: 'Ananya Sharma',
    callerNumber: '+91 98201 11420',
    sim: 1,
    timestamp: 'Today, 10:15 AM',
    durationSec: 42,
    unread: true,
    important: true,
    transcript: 'Hi, calling regarding the Q4 vendor sign-off. Please call back before 12:30 PM when you are free.',
  },
  {
    id: 'msg-2',
    callerName: 'Vikram Mehta',
    callerNumber: '+91 97654 22109',
    sim: 2,
    timestamp: 'Yesterday, 06:40 PM',
    durationSec: 78,
    unread: true,
    important: false,
    transcript: 'Hello, checking if the weekend site visit schedule is still confirmed for Saturday morning.',
  },
  {
    id: 'msg-3',
    callerName: 'Rohan Kulkarni',
    callerNumber: '+91 98112 33445',
    sim: 1,
    timestamp: 'Dec 05, 02:10 PM',
    durationSec: 29,
    unread: false,
    important: false,
    transcript: 'Thanks for sending over the invoice PDF. Everything looks good from our side.',
  },
];

export const INITIAL_CALL_HISTORY: CallLogEntry[] = [
  {
    id: 'call-1',
    callerName: 'Ananya Sharma',
    callerNumber: '+91 98201 11420',
    sim: 1,
    timestamp: '10:18 AM',
    dateGroup: 'today',
    type: 'forwarded',
    subtitle: 'Rule: Office Hours VIP · Voice mail received',
  },
  {
    id: 'call-2',
    callerName: 'Vikram Mehta',
    callerNumber: '+91 97654 22109',
    sim: 2,
    timestamp: 'Yesterday, 06:40 PM',
    dateGroup: 'yesterday',
    type: 'missed',
    subtitle: 'Missed call · Voice mail received',
  },
  {
    id: 'call-3',
    callerName: 'Rohan Kulkarni',
    callerNumber: '+91 98112 33445',
    sim: 1,
    timestamp: 'Dec 05, 02:35 PM',
    dateGroup: 'earlier',
    type: 'outgoing',
    subtitle: 'Outgoing callback · 03:12',
  },
];

export const INITIAL_ACTIVITY_LOGS: ActivityLogEntry[] = [
  {
    id: 'log-1',
    status: 'successful',
    timestamp: '10:18:04 AM',
    title: 'Caller +91 98201 11420 detected',
    description:
      'Matched rule: Office Hours VIP · SIM 1 (Airtel 5G) · Forwarding request submitted · Carrier response: Confirmed (200 OK).',
    ruleId: 'rule-1',
  },
  {
    id: 'log-2',
    status: 'pending',
    timestamp: '09:42:19 AM',
    title: 'Forwarding update requested',
    description:
      'Matched rule: Weekend Client Line · SIM 2 (Jio True5G) · Waiting for carrier USSD/IMS confirmation.',
    ruleId: 'rule-2',
  },
  {
    id: 'log-3',
    status: 'failed',
    timestamp: 'Yesterday, 08:05 PM',
    title: 'Carrier rejected forwarding request',
    description:
      'Rule: After-Hours Support · SIM 1 · Carrier returned Error 403 (Conditional forwarding busy/unreachable).',
    ruleId: 'rule-3',
  },
  {
    id: 'log-4',
    status: 'unsupported',
    timestamp: 'Yesterday, 06:40 PM',
    title: 'Voice mail integration unavailable',
    description:
      'SIM 2 (Jio True5G) · Carrier does not support automatic in-app voicemail recording on this device.',
  },
];

export const INITIAL_NOTIFICATIONS: AppNotification[] = [
  {
    id: 'notif-1',
    kind: 'voicemail',
    title: 'New Voice Message from Ananya Sharma',
    subtitle: 'SIM 1 · 00:42 duration · Today, 10:15 AM',
    unread: true,
    targetScreen: 'voicemail-inbox',
  },
  {
    id: 'notif-2',
    kind: 'confirmed',
    title: 'Office Hours VIP confirmed by Airtel 5G',
    subtitle: 'Forwarding active until 06:30 PM',
    unread: false,
    targetScreen: 'rules',
    ruleId: 'rule-1',
  },
  {
    id: 'notif-3',
    kind: 'failed',
    title: 'After-Hours Support failed',
    subtitle: 'Carrier rejected forwarding request · Tap to retry',
    unread: true,
    targetScreen: 'rules',
    ruleId: 'rule-3',
  },
];

export const INITIAL_PERMISSIONS: PermissionItem[] = [
  {
    id: 'phone_sim',
    title: 'Phone & Dual SIM State',
    description: 'Required to detect SIM 1/SIM 2 and send forwarding requests.',
    granted: true,
  },
  {
    id: 'call_contacts',
    title: 'Call Log & Contacts',
    description: 'Matches incoming caller numbers against your saved rules.',
    granted: true,
  },
  {
    id: 'microphone',
    title: 'Microphone',
    description: 'Used only when recording your personal voicemail greeting.',
    granted: false,
  },
];

export const DEFAULT_GREETING_SIM_1 =
  'Hello, abhi main available nahi hoon. Kripya beep ke baad apna message chhodein. Main aapko jald hi call back karunga. Thank you.';

export const DEFAULT_GREETING_SIM_2 =
  'Hi, you have reached my personal Jio line. Please leave your name and number after the beep and I will return your call soon.';

export const INITIAL_VOICEMAIL_CONFIG: VoiceMailConfig = {
  enabled: true,
  selectedGreetingSim: 1,
  greetings: {
    1: DEFAULT_GREETING_SIM_1,
    2: DEFAULT_GREETING_SIM_2,
  },
  customRecordingDurations: {
    1: 14,
    2: 11,
  },
  beepEnabled: true,
  beepSound: 'Classic Tone (800 Hz)',
  maxDurationSec: 60,
  autoStop: true,
  scheduleActivation: false,
  triggerMode: 'all',
};
