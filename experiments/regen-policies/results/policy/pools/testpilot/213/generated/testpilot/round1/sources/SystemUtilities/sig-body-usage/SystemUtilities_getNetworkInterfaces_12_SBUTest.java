package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.NetworkInfo;
import org.junit.Test;

import java.net.SocketException;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getNetworkInterfaces_12_SBUTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Exercise the method under test
        List<NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("The returned list must not be null", interfaces);
        assertThat("There should be at least one network interface that is up", interfaces, not(empty()));

        // Verify each element contains expected non‑null data and that at least one
        // interface is the loopback interface (which is guaranteed to exist on all JVMs).
        boolean foundLoopback = false;
        for (NetworkInfo ni : interfaces) {
            assertNotNull("NetworkInfo name must not be null", ni.getName());
            assertNotNull("NetworkInfo display name must not be null", ni.getDisplayName());
            assertNotNull("NetworkInfo addresses list must not be null", ni.getAddresses());

            // The isLoopback flag should reflect the underlying NetworkInterface state.
            if (ni.isLoopback()) {
                foundLoopback = true;
            }
        }

        assertTrue("At least one interface should be reported as loopback", foundLoopback);
    }
}
