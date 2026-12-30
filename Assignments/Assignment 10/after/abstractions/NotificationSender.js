/**
 * Abstraction (Interface) for sending cycle notifications (email, in-app, SMS, etc.).
 */
export class NotificationSender {
  send(_notification) {
    throw new Error('NotificationSender.send() must be implemented.');
  }
}
