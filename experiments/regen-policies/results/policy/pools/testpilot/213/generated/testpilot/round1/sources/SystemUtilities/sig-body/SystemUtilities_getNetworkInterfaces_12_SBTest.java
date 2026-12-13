package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import org.junit.Test;
import java.net.SocketException;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_12_SBTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Exercise the method under test
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("Returned list must not be null", interfaces);
        assertThat("There should be at least one network interface (e.g., loopback)", interfaces, not(empty()));

        // Verify that each element contains the expected non‑null data
        for (NetworkInfo info : interfaces) {
            assertNotNull("Interface name must not be null", info.getName());
            assertNotNull("Interface display name must not be null", info.getDisplayName());
            assertNotNull("Interface address list must not be null", info.getAddresses());
        }

        // At least one interface should be the loopback interface
        boolean hasLoopback = interfaces.stream().anyMatch(NetworkInfo::isLoopback);
        assertTrue("The list of interfaces should contain a loopback interface", hasLoopback);
    }
}
