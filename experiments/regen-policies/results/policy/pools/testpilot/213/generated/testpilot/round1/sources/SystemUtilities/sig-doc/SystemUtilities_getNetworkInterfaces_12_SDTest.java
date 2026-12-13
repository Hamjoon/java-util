package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import org.junit.Test;

import java.net.SocketException;
import java.util.List;

import static org.junit.Assert.*;

public class SystemUtilities_getNetworkInterfaces_12_SDTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Exercise the method under test
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // Verify that the method never returns null
        assertNotNull("The returned list must not be null", interfaces);

        // The list may be empty on machines without network interfaces,
        // but if it contains elements they should be well‑formed.
        for (NetworkInfo info : interfaces) {
            // Basic sanity checks – each NetworkInfo should expose a name and a list of IP addresses.
            // The actual getters are part of the public API of NetworkInfo.
            assertNotNull("NetworkInfo name must not be null", info.getName());
            assertNotNull("NetworkInfo display name must not be null", info.getDisplayName());
            assertNotNull("NetworkInfo IP address list must not be null", info.getIpAddresses());

            // The IP address list itself may be empty, but it must be a concrete list.
            assertTrue("IP address list should be a List implementation",
                    info.getIpAddresses() instanceof List);
        }
    }
}
