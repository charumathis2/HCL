import { NotificationSender } from '../abstractions/NotificationSender.js';

/**
 * Concrete NotificationSender #2: In-App Portal Alerts.
 * Mirrors SterileTrack's existing Notification collection workflow.
 */
export class InAppNotificationSender extends NotificationSender {
  constructor() {
    super();
    this.alerts = [];
  }

  async send(notification) {
    const alert = {
      channel: 'IN_APP',
      type: notification.severity === 'critical' ? 'FAILED_CYCLE' : 'PENDING_REVIEW',
      severity: notification.severity,
      title: notification.title,
      message: notification.message,
      referenceId: notification.referenceId,
      link: notification.link,
      createdAt: new Date().toISOString()
    };

    this.alerts.push(alert);
    return alert;
  }
}
