package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_11_SBDUTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Invoke the method under test
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // The method must never return null
        assertNotNull("Returned list must not be null", interfaces);

        // Iterate over each discovered interface and perform sanity checks
        for (NetworkInfo info : interfaces) {
            // Basic non‑null checks
            assertNotNull("Interface name must not be null", info.getName());
            assertNotNull("Interface display name must not be null", info.getDisplayName());
            assertNotNull("Interface address list must not be null", info.getAddresses());

            // All addresses must be instances of InetAddress
            for (Object addr : info.getAddresses()) {
                assertThat("Address should be an InetAddress", addr, Matchers.instanceOf(InetAddress.class));
            }

            // Cross‑check the loopback flag against the real NetworkInterface, if it can be resolved
            NetworkInterface realNi = NetworkInterface.getByName(info.getName());
            if (realNi != null) {
                assertEquals(
                        "Loopback flag mismatch for interface " + info.getName(),
                        realNi.isLoopback(),
                        info.isLoopback()
                );
            }
        }
    }
}
