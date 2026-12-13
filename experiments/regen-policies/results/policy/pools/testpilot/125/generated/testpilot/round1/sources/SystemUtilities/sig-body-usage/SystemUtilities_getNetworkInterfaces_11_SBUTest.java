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
import java.util.*;

public class SystemUtilities_getNetworkInterfaces_11_SBUTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Call the method under test
        List<NetworkInfo> infos = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("Returned list must not be null", infos);
        assertThat("Returned list should be a List", infos, Matchers.instanceOf(List.class));

        // Build a map of the real, up network interfaces keyed by name
        Map<String, NetworkInterface> realUpIfaces = new HashMap<>();
        Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
        while (en.hasMoreElements()) {
            NetworkInterface ni = en.nextElement();
            if (ni.isUp()) {
                realUpIfaces.put(ni.getName(), ni);
            }
        }

        // The method should only return interfaces that are up
        for (NetworkInfo info : infos) {
            assertNotNull("NetworkInfo element must not be null", info);
            String name = info.getName();
            assertNotNull("NetworkInfo name must not be null", name);
            assertTrue("Returned interface name must correspond to an up interface",
                    realUpIfaces.containsKey(name));

            NetworkInterface real = realUpIfaces.get(name);

            // display name
            assertEquals("Display name must match the real interface",
                    real.getDisplayName(), info.getDisplayName());

            // loopback flag
            assertEquals("Loopback flag must match the real interface",
                    real.isLoopback(), info.isLoopback());

            // address list – order is not guaranteed, compare as sets
            List<InetAddress> expectedAddrs = Collections.list(real.getInetAddresses());
            List<InetAddress> actualAddrs = info.getAddresses();

            assertNotNull("Address list must not be null", actualAddrs);
            assertEquals("Address list size must match the real interface",
                    expectedAddrs.size(), actualAddrs.size());

            assertThat("Address list must contain exactly the same addresses",
                    actualAddrs, Matchers.containsInAnyOrder(expectedAddrs.toArray()));
        }

        // If there are no up interfaces, the method should return an empty list
        if (realUpIfaces.isEmpty()) {
            assertTrue("When no interfaces are up, the returned list should be empty", infos.isEmpty());
        }
    }
}
