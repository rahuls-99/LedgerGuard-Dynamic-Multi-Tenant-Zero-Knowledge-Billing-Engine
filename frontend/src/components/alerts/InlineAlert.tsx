

import AlertBanner, {
  type AlertBannerProps,
} from './AlertBanner';

export type InlineAlertProps = Omit<
  AlertBannerProps,
  'variant'
>;

export function InlineAlert(props: InlineAlertProps) {
  return (
    <AlertBanner
      {...props}
      variant="inline"
      headingLevel={props.headingLevel ?? 3}
    />
  );
}

export default InlineAlert;
