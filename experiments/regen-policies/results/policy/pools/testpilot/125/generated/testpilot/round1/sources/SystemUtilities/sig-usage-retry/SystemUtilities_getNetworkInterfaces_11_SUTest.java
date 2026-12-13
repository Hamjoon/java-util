package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_11_SUTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Exercise the method under test
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("Returned list must not be null", interfaces);
        // The list may be empty on very constrained environments, but it must be a List instance
        assertThat("Returned list should be an instance of List", interfaces, instanceOf(List.class));

        // Verify each element has consistent data
        for (NetworkInfo ni : interfaces) {
            assertNotNull("NetworkInfo element must not be null", ni);

            // name must be non‑null and non‑empty
            String name = ni.getName();
            assertNotNull("NetworkInfo.getName() must not be null", name);
            assertThat("NetworkInfo.getName() must not be empty", name.trim(), not(isEmptyString()));

            // display name may be null, but if present it should not be empty
            String display = ni.getDisplayName();
            if (display != null) {
                assertThat("NetworkInfo.getDisplayName() must not be empty when present",
                        display.trim(), not(isEmptyString()));
            }

            // addresses list must be non‑null (may be empty)
            List<InetAddress> addresses = ni.getAddresses();
            assertNotNull("NetworkInfo.getAddresses() must not be null", addresses);

            // isLoopback must match the underlying java.net.NetworkInterface
            NetworkInterface jni = NetworkInterface.getByName(name);
            assertNotNull("Corresponding java.net.NetworkInterface should exist for name: " + name, jni);
            assertEquals("Loopback flag must match java.net.NetworkInterface.isLoopback() for " + name,
                    jni.isLoopback(), ni.isLoopback());
        }

        // Additional cross‑check: ensure that the set of names returned by SystemUtilities
        // is a subset of the names reported by java.net.NetworkInterface.getNetworkInterfaces()
        Enumeration<NetworkInterface> allJni = NetworkInterface.getNetworkInterfaces();
        assertNotNull("java.net.NetworkInterface.getNetworkInterfaces() must not return null", allJni);
        // Build a set of all system interface names
        java.util.Set<String> systemNames = new java.util.HashSet<>();
        while (allJni.hasMoreElements()) {
            systemNames.add(allJni.nextElement().getName());
        }
        // Verify every name from SystemUtilities appears in the system set
        for (NetworkInfo ni : interfaces) {
            assertTrue("SystemUtilities returned unknown interface name: " + ni.getName(),
                    systemNames.contains(ni.getName()));
        }
    }
}
