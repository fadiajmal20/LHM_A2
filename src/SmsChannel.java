public class SmsChannel implements NotificationChannel {     // ConcreteImplementorB
    private final String gatewayUrl = "https://sms.lhm.com";

    @Override
    public boolean deliver(String address, String text) {
        System.out.println("[SMS via " + gatewayUrl + "] to " + address + ": " + text);
        return true;
    }
}