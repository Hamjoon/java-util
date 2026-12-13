package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.NetworkInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_12_SUTest {

    @Test
    public void testGetNetworkInterfaces() throws Exception {
        // Exercise the method under test
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // Verify that a non‑null list is returned
        assertNotNull("The returned list of NetworkInfo should not be null", interfaces);

        // Most environments provide at least the loopback interface; enforce that the list is not empty
        assertThat("The list of network interfaces should contain at least one element",
                interfaces, Matchers.not(Matchers.empty()));

        // Validate each NetworkInfo instance for basic contract compliance
        for (NetworkInfo ni : interfaces) {
            assertNotNull("NetworkInfo.getName() must not return null", ni.getName());
            assertNotNull("NetworkInfo.getDisplayName() must not return null", ni.getDisplayName());
            assertNotNull("NetworkInfo.getAddresses() must not return null", ni.getAddresses());

            // The isLoopback() method returns a primitive boolean; calling it ensures it does not throw
            boolean loopback = ni.isLoopback();
            // No further assertion on the value – both true and false are valid depending on the interface
        }
    }
}
