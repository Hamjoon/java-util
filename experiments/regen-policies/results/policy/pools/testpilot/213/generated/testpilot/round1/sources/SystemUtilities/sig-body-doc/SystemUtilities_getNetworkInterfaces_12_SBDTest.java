package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.*;

import static org.junit.Assert.*;

public class SystemUtilities_getNetworkInterfaces_12_SBDTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Call the method under test
        List<?> result = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("Result list must not be null", result);
        // The method returns a List<NetworkInfo>, but we keep the type as wildcard to avoid compile‑time dependency on the class.
        // It may be empty on machines with no up interfaces, but it must be a List instance.
        assertTrue("Result must be a List", result instanceof List);

        // Build a map from interface name to the NetworkInfo object returned by the utility method
        Map<String, Object> infoByName = new HashMap<>();
        for (Object info : result) {
            try {
                // Prefer getter methods if they exist
                String name = (String) info.getClass().getMethod("getName").invoke(info);
                infoByName.put(name, info);
            } catch (Exception e) {
                // If getters are not present, fall back to field access
                try {
                    String name = (String) info.getClass().getField("name").get(info);
                    infoByName.put(name, info);
                } catch (Exception ex) {
                    fail("Unable to extract interface name from NetworkInfo instance: " + ex);
                }
            }
        }

        // Enumerate the real network interfaces on the host and compare the data
        Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
        while (en.hasMoreElements()) {
            NetworkInterface ni = en.nextElement();
            if (!ni.isUp()) {
                continue; // SystemUtilities skips interfaces that are not up
            }

            String ifaceName = ni.getName();
            Object info = infoByName.get(ifaceName);
            assertNotNull("NetworkInfo for interface '" + ifaceName + "' should be present", info);

            // Verify display name
            try {
                String expectedDisplay = ni.getDisplayName();
                String actualDisplay = (String) info.getClass().getMethod("getDisplayName").invoke(info);
                assertEquals("Display name mismatch for interface " + ifaceName,
                        expectedDisplay, actualDisplay);
            } catch (Exception e) {
                fail("Failed to verify display name for interface " + ifaceName + ": " + e);
            }

            // Verify loopback flag
            try {
                boolean expectedLoop = ni.isLoopback();
                boolean actualLoop = (boolean) info.getClass().getMethod("isLoopback").invoke(info);
                assertEquals("Loopback flag mismatch for interface " + ifaceName,
                        expectedLoop, actualLoop);
            } catch (Exception e) {
                fail("Failed to verify loopback flag for interface " + ifaceName + ": " + e);
            }

            // Verify address list
            try {
                @SuppressWarnings("unchecked")
                List<InetAddress> expectedAddrs = Collections.list(ni.getInetAddresses());
                @SuppressWarnings("unchecked")
                List<InetAddress> actualAddrs = (List<InetAddress>) info.getClass()
                        .getMethod("getAddresses")
                        .invoke(info);
                assertNotNull("Address list must not be null for interface " + ifaceName, actualAddrs);
                // Compare as sets to ignore ordering
                assertEquals("Address list size mismatch for interface " + ifaceName,
                        expectedAddrs.size(), actualAddrs.size());
                assertTrue("Address contents differ for interface " + ifaceName,
                        new HashSet<>(expectedAddrs).equals(new HashSet<>(actualAddrs)));
            } catch (Exception e) {
                fail("Failed to verify address list for interface " + ifaceName + ": " + e);
            }
        }
    }
}
