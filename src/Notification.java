public abstract class Notification {             // Abstraction
    private final String address;
    private NotificationChannel channel;         // THE BRIDGE

    protected Notification(String address, NotificationChannel channel) {
        this.address = address;
        setChannel(channel);
    }

    public final void setChannel(NotificationChannel channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Channel is required");
        }
        this.channel = channel;
    }

    protected abstract String buildText();       // each notice builds its own text

    public boolean send() {
        return channel.deliver(address, buildText());   // delegates over the bridge
    }
}