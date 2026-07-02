package com.kvmconnect.server.discovery;

import com.kvmconnect.common.protocol.DiscoveryMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class DiscoveryBroadcaster {
    private static final Logger LOGGER = LoggerFactory.getLogger(DiscoveryBroadcaster.class);
    private final String deviceName;
    private final int servicePort;
    private final String deviceId = UUID.randomUUID().toString();

    public DiscoveryBroadcaster(
            @Value("${kvm.device-name:${user.name}-kvm}") String deviceName,
            @Value("${server.port:8080}") int servicePort
    ) {
        this.deviceName = deviceName;
        this.servicePort = servicePort;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void broadcastOnce() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            byte[] payload = new DiscoveryMessage(deviceId, deviceName, servicePort)
                    .encode()
                    .getBytes(StandardCharsets.UTF_8);
            DatagramPacket packet = new DatagramPacket(
                    payload,
                    payload.length,
                    InetAddress.getByName("255.255.255.255"),
                    DiscoveryMessage.UDP_PORT
            );
            socket.send(packet);
        } catch (Exception exception) {
            LOGGER.warn("Unable to broadcast device discovery", exception);
        }
    }
}
