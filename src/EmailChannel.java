public class EmailChannel implements NotificationChannel {   // ConcreteImplementorA
    private final String smtpServer = "smtp.lhm.com";

    @Override
    public boolean deliver(String address, String text) {
        System.out.println("[EMAIL via " + smtpServer + "] to " + address + ": " + text);
        return true;
    }
}