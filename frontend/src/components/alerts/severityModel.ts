export type BannerSeverity =
  | 'info'
  | 'success'
  | 'warning'
  | 'error'
  | 'critical';

export type SeverityModel = {
  label: string;
  icon: string;
  role: 'status' | 'alert';
  tone: string;
};

const SEVERITY_MODELS: Record<BannerSeverity, SeverityModel> = {
  info: {
    label: 'Information',
    icon: 'circle-info',
    role: 'status',
    tone: 'info',
  },
  success: {
    label: 'Success',
    icon: 'check',
    role: 'status',
    tone: 'success',
  },
  warning: {
    label: 'Warning',
    icon: 'triangle-alert',
    role: 'status',
    tone: 'warning',
  },
  error: {
    label: 'Error',
    icon: 'circle-x',
    role: 'alert',
    tone: 'error',
  },
  critical: {
    label: 'Critical error',
    icon: 'octagon-alert',
    role: 'alert',
    tone: 'critical',
  },
};

export function getSeverityModel(
  severity: BannerSeverity,
): SeverityModel {
  return SEVERITY_MODELS[severity];
}