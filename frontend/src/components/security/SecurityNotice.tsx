
interface SecurityNoticeProps {
    message?: string;
}

export default function SecurityNotice({
    message = 'Only administrators can view and manage API keys.',
}: SecurityNoticeProps) {
    return (
        <div
            className="security-notice"
            role="status"
            aria-live="polite"
        >
            <span aria-hidden="true">🔒</span>
            <p>{message}</p>
        </div>
    );
}
