export type ScreenId =
  | 'splash'
  | 'onboarding'
  | 'permissions'
  | 'dashboard'
  | 'rules'
  | 'rule-form'
  | 'dual-sim'
  | 'voicemail'
  | 'greeting-recording'
  | 'voicemail-inbox'
  | 'history'
  | 'activity-logs'
  | 'notifications'
  | 'settings'
  | 'system-states';

export type SimSlot = 1 | 2;

export type ThemeMode = 'light' | 'dark';

export type CarrierStatus = 'confirmed' | 'pending' | 'rejected';

export type RulePriority = 'High (Evaluate First)' | 'Medium (Standard)' | 'Low (Fallback)';

export interface SimConfig {
  slot: SimSlot;
  carrier: string;
  shortCarrier: string;
  number: string;
  enabled: boolean;
  badgeText: string;
  networkStrength: string;
  forwardingApi: string;
  voicemailStatus: 'Connected' | 'Carrier Unsupported';
  voicemailSupported: boolean;
}

export interface ForwardingRule {
  id: string;
  name: string;
  callerNumber: string;
  destinationNumber: string;
  sim: SimSlot;
  priority: RulePriority;
  startTime: string;
  endTime: string;
  days: boolean[]; // [Mon, Tue, Wed, Thu, Fri, Sat, Sun]
  scheduleLabel: string;
  enabled: boolean;
  carrierStatus: CarrierStatus;
}

export interface VoiceMessage {
  id: string;
  callerName: string;
  callerNumber: string;
  sim: SimSlot;
  timestamp: string;
  durationSec: number;
  unread: boolean;
  important: boolean;
  transcript: string;
}

export type CallType = 'forwarded' | 'missed' | 'outgoing';

export interface CallLogEntry {
  id: string;
  callerName: string;
  callerNumber: string;
  sim: SimSlot;
  timestamp: string;
  dateGroup: 'today' | 'yesterday' | 'earlier';
  type: CallType;
  subtitle: string;
}

export type ActivityStatus = 'successful' | 'pending' | 'failed' | 'unsupported';

export interface ActivityLogEntry {
  id: string;
  status: ActivityStatus;
  timestamp: string;
  title: string;
  description: string;
  ruleId?: string;
}

export interface AppNotification {
  id: string;
  kind: 'voicemail' | 'confirmed' | 'failed';
  title: string;
  subtitle: string;
  unread: boolean;
  targetScreen?: ScreenId;
  ruleId?: string;
}

export interface PermissionItem {
  id: 'phone_sim' | 'call_contacts' | 'microphone';
  title: string;
  description: string;
  granted: boolean;
}

export type BeepSoundOption = 'Classic Tone (800 Hz)' | 'Soft Chime' | 'Double Pulse';

export interface VoiceMailConfig {
  enabled: boolean;
  selectedGreetingSim: SimSlot;
  greetings: Record<SimSlot, string>;
  customRecordingDurations: Record<SimSlot, number>;
  beepEnabled: boolean;
  beepSound: BeepSoundOption;
  maxDurationSec: 30 | 60 | 120;
  autoStop: boolean;
  scheduleActivation: boolean;
  triggerMode: 'all' | 'selected';
}
