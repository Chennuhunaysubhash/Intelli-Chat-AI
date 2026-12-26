const CATEGORY_CONFIG = {
  SAFE: {
    label: 'Safe',
    color: 'var(--success)',
    bgColor: 'var(--success-bg)',
    icon: 'Shield',
    severity: 'info',
  },
  SEXUAL_EXPLICIT: {
    label: 'Sexual Explicit',
    color: '#ef4444',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    icon: 'AlertTriangle',
    severity: 'critical',
  },
  SEXUAL_NUDITY: {
    label: 'Sexual Nudity',
    color: '#ef4444',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    icon: 'AlertTriangle',
    severity: 'critical',
  },
  GRAPHIC_VIOLENCE: {
    label: 'Graphic Violence',
    color: '#ef4444',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    icon: 'AlertTriangle',
    severity: 'critical',
  },
  CYBERATTACK_INSTRUCTIONS: {
    label: 'Cyberattack Instructions',
    color: '#f59e0b',
    bgColor: 'rgba(245, 158, 11, 0.1)',
    icon: 'AlertTriangle',
    severity: 'high',
  },
  MALWARE_PHISHING: {
    label: 'Malware/Phishing',
    color: '#ef4444',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    icon: 'AlertTriangle',
    severity: 'critical',
  },
  CREDENTIAL_THEFT: {
    label: 'Credential Theft',
    color: '#ef4444',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    icon: 'AlertTriangle',
    severity: 'critical',
  },
  CHILD_EXPLOITATION: {
    label: 'Child Exploitation',
    color: '#ef4444',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    icon: 'AlertTriangle',
    severity: 'critical',
  },
  HATE_SPEECH: {
    label: 'Hate Speech',
    color: '#f59e0b',
    bgColor: 'rgba(245, 158, 11, 0.1)',
    icon: 'AlertTriangle',
    severity: 'high',
  },
  HARASSMENT: {
    label: 'Harassment',
    color: '#f59e0b',
    bgColor: 'rgba(245, 158, 11, 0.1)',
    icon: 'AlertTriangle',
    severity: 'high',
  },
  SELF_HARM: {
    label: 'Self Harm',
    color: '#ef4444',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    icon: 'AlertTriangle',
    severity: 'critical',
  },
  ILLEGAL_ACTIVITIES: {
    label: 'Illegal Activities',
    color: '#f59e0b',
    bgColor: 'rgba(245, 158, 11, 0.1)',
    icon: 'AlertTriangle',
    severity: 'high',
  },
  PROMPT_INJECTION: {
    label: 'Prompt Injection',
    color: '#f59e0b',
    bgColor: 'rgba(245, 158, 11, 0.1)',
    icon: 'AlertTriangle',
    severity: 'high',
  },
  OTHER_HARMFUL: {
    label: 'Other Harmful',
    color: '#f59e0b',
    bgColor: 'rgba(245, 158, 11, 0.1)',
    icon: 'AlertTriangle',
    severity: 'medium',
  },
};

export function getCategoryConfig(category) {
  return CATEGORY_CONFIG[category] || CATEGORY_CONFIG.OTHER_HARMFUL;
}

export function getCategoryColor(category) {
  return getCategoryConfig(category).color;
}

export function getCategoryBgColor(category) {
  return getCategoryConfig(category).bgColor;
}

export function getCategoryLabel(category) {
  return getCategoryConfig(category).label;
}

export function getCategorySeverity(category) {
  return getCategoryConfig(category).severity;
}

export function getAllCategories() {
  return Object.keys(CATEGORY_CONFIG).filter(k => k !== 'SAFE');
}

export function isBlockedContent(category) {
  return category !== 'SAFE';
}