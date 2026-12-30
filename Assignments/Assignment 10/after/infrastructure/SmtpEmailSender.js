import { NotificationSender } from '../abstractions/NotificationSender.js';

/**
 * Concrete NotificationSender #1: SMTP Email dispatcher (simulated transport).
 * Single Responsibility: Format and send email alerts.
 */
export class SmtpEmailSender extends NotificationSender {
  constructor({ host = 'smtp.hospital.local', from = 'cssd-alerts@hospital.local' } = {}) {
    super();
    this.host = host;
    this.from = from;
    this.sentEmails = [];
  }

  async send(notification) {
    const recipient =
      notification.severity === 'critical'
        ? 'qa-emergency@hospital.local'
        : 'supervisor@hospital.local';

    const email = {
      channel: 'EMAIL',
      transport: this.host,
      from: this.from,
      to: recipient,
      subject: notification.title,
      body: notification.message,
      referenceId: notification.referenceId
    };

    this.sentEmails.push(email);
    return email;
  }
}
