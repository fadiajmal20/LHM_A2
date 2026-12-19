public interface NotificationChannel {          // Implementor
    boolean deliver(String address, String text);
}