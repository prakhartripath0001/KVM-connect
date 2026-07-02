package com.kvmconnect.common.protocol;

public record DiscoveryMessage(String deviceId, String deviceName, int servicePort) {
    public static final int UDP_PORT = 47540;
    public static final String PREFIX = "KVM_CONNECT";

    public String encode() {
        return String.join("|", PREFIX, deviceId, deviceName, Integer.toString(servicePort));
    }

    public static DiscoveryMessage decode(String raw) {
        String[] parts = raw == null ? new String[0] : raw.split("\\|", 4);
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            throw new IllegalArgumentException("Invalid discovery message");
        }
        return new DiscoveryMessage(parts[1], parts[2], Integer.parseInt(parts[3]));
    }
}
