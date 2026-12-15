package week8.tuesday;

public class NotificationDemo {
    public static void main(String[] args) {
        Notification email = new Email();
        Notification sms = new Sms();

        checkMessage(email, "Email: Your order is ready.");
        checkMessage(sms, "SMS: Your order is ready.");
    }

    private static void checkMessage(Notification notification, String expectedMessage) {
        String actualMessage = notification.send();
        if (!expectedMessage.equals(actualMessage)) {
            throw new AssertionError("Expected '" + expectedMessage + "', got '" + actualMessage + "'");
        }
        System.out.println(actualMessage);
    }

    abstract static class Notification {
        abstract String send();
    }

    static final class Email extends Notification {
        @Override
        String send() {
            return "Email: Your order is ready.";
        }
    }

    static final class Sms extends Notification {
        @Override
        String send() {
            return "SMS: Your order is ready.";
        }
    }
}
