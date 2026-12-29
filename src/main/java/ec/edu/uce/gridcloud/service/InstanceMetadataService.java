package ec.edu.uce.gridcloud.service;

import ec.edu.uce.gridcloud.dto.InstanceInfo;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

@ApplicationScoped
public class InstanceMetadataService {

    private InstanceInfo cachedInfo;

    @PostConstruct
    void init() {
        String hostname = resolveEnvOrFallback("EC2_HOSTNAME", resolveHostname());
        String privateIp = resolveEnvOrFallback("EC2_PRIVATE_IP", resolvePrivateIp());
        String az = resolveEnvOrFallback("EC2_AZ", "local");
        this.cachedInfo = new InstanceInfo(hostname, privateIp, az);
    }

    public InstanceInfo getInstanceInfo() {
        return cachedInfo;
    }

    private String resolveEnvOrFallback(String envName, String fallback) {
        String val = System.getenv(envName);
        if (val != null && !val.isBlank()) {
            return val.trim();
        }
        return fallback;
    }

    private String resolveHostname() {
        String envHost = System.getenv("HOSTNAME");
        if (envHost != null && !envHost.isBlank()) {
            return envHost.trim();
        }
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown-host";
        }
    }

    private String resolvePrivateIp() {
        try {
            for (NetworkInterface iface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!iface.isUp() || iface.isLoopback() || iface.isVirtual()) {
                    continue;
                }
                for (InetAddress addr : Collections.list(iface.getInetAddresses())) {
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }
}
