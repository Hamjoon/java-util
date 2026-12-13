package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_12_SBDUTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Invoke the method under test
        List<SystemUtilities.NetworkInfo> infos = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("Returned list must not be null", infos);
        assertTrue("At least one network interface (e.g., loopback) should be present", infos.size() > 0);

        // Verify each NetworkInfo entry against the real java.net.NetworkInterface
        for (SystemUtilities.NetworkInfo info : infos) {
            // fields must be populated
            assertNotNull("Interface name must not be null", info.getName());
            assertNotNull("Display name must not be null", info.getDisplayName());
            assertNotNull("Address list must not be null", info.getAddresses());

            // Find the underlying NetworkInterface by name
            NetworkInterface ni = NetworkInterface.getByName(info.getName());
            assertNotNull("Underlying NetworkInterface not found for name: " + info.getName(), ni);
            assertTrue("Underlying interface should be up", ni.isUp());

            // Loopback flag must match
            assertEquals("Loopback flag mismatch for interface " + info.getName(),
                    ni.isLoopback(), info.isLoopback());

            // Addresses returned by SystemUtilities must be exactly those reported by the JDK
            List<InetAddress> expectedAddrs = Collections.list(ni.getInetAddresses());
            assertThat("Address list mismatch for interface " + info.getName(),
                    info.getAddresses(),
                    Matchers.containsInAnyOrder(expectedAddrs.toArray()));
        }
    }
}
