package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.SocketException;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_11_SDUTest {

    @Test
    public void testGetNetworkInterfaces() {
        try {
            // Invoke the method under test
            List<SystemUtilities.NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

            // Basic sanity checks
            assertNotNull("The returned list must not be null", interfaces);
            assertThat("The list of network interfaces should not be empty",
                       interfaces, Matchers.not(Matchers.empty()));

            boolean foundLoopback = false;

            // Verify each NetworkInfo instance
            for (SystemUtilities.NetworkInfo ni : interfaces) {
                assertNotNull("Interface name must not be null", ni.getName());
                assertNotNull("Interface display name must not be null", ni.getDisplayName());
                assertNotNull("Interface addresses list must not be null", ni.getAddresses());

                // At least one loopback interface is expected on any JVM
                if (ni.isLoopback()) {
                    foundLoopback = true;
                }
            }

            assertTrue("At least one loopback interface should be present", foundLoopback);
        } catch (SocketException e) {
            fail("SocketException was thrown while retrieving network interfaces: " + e.getMessage());
        }
    }
}
