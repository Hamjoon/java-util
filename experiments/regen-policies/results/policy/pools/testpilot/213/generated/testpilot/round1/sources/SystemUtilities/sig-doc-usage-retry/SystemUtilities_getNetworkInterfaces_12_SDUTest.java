package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.InetAddress;
import java.net.SocketException;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_12_SDUTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Invoke the method under test
        List<SystemUtilities.NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("The returned list must not be null", interfaces);
        assertThat("The list of network interfaces should not be empty", interfaces,
                Matchers.not(Matchers.empty()));

        // Verify each NetworkInfo instance contains expected non‑null data
        for (SystemUtilities.NetworkInfo ni : interfaces) {
            assertNotNull("NetworkInfo name must not be null", ni.getName());
            assertNotNull("NetworkInfo display name must not be null", ni.getDisplayName());

            // Addresses list must be non‑null (may be empty)
            List<InetAddress> addresses = ni.getAddresses();
            assertNotNull("NetworkInfo addresses list must not be null", addresses);
            for (InetAddress addr : addresses) {
                assertNotNull("InetAddress in addresses list must not be null", addr);
            }

            // isLoopback returns a primitive boolean – just ensure the method can be called
            // (no further assertion needed as it always yields true/false)
            ni.isLoopback();
        }
    }
}
