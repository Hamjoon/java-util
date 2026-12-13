package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.NetworkInfo;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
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
            // Basic sanity checks – each NetworkInfo should expose a name and a display name.
            assertNotNull("NetworkInfo name must not be null", info.getName());
            assertNotNull("NetworkInfo display name must not be null", info.getDisplayName());

            // Retrieve the IP address collection via reflection – the exact accessor name
            // may differ between library versions.
            List<?> ipAddresses = extractIpAddresses(info);

            // The IP address list itself may be empty, but it must be a concrete list.
            assertNotNull("NetworkInfo IP address list must not be null", ipAddresses);
            assertTrue("IP address list should be a List implementation",
                    ipAddresses instanceof List);
        }
    }

    /**
     * Attempts to obtain the collection of IP addresses from a {@link NetworkInfo}
     * instance.  The concrete {@code SystemUtilities} implementation may expose
     * this data through a method named {@code getIpAddresses},
     * {@code getIpAddressList}, {@code getIpAddress}, or via a field named
     * {@code ipAddresses}.  This helper uses reflection to support any of those
     * possibilities without tying the test to a specific version.
     *
     * @param info the NetworkInfo instance
     * @return the list of IP addresses (never {@code null})
     */
    @SuppressWarnings("unchecked")
    private static List<?> extractIpAddresses(NetworkInfo info) {
        Class<?> clazz = info.getClass();

        // 1. Try a method called getIpAddresses()
        try {
            Method m = clazz.getMethod("getIpAddresses");
            Object result = m.invoke(info);
            return (List<?>) result;
        } catch (NoSuchMethodException ignored) {
            // continue
        } catch (Exception e) {
            fail("Failed to invoke getIpAddresses(): " + e);
        }

        // 2. Try a method called getIpAddressList()
        try {
            Method m = clazz.getMethod("getIpAddressList");
            Object result = m.invoke(info);
            return (List<?>) result;
        } catch (NoSuchMethodException ignored) {
            // continue
        } catch (Exception e) {
            fail("Failed to invoke getIpAddressList(): " + e);
        }

        // 3. Try a method called getIpAddress()
        try {
            Method m = clazz.getMethod("getIpAddress");
            Object result = m.invoke(info);
            return (List<?>) result;
        } catch (NoSuchMethodException ignored) {
            // continue
        } catch (Exception e) {
            fail("Failed to invoke getIpAddress(): " + e);
        }

        // 4. Fallback to a field named ipAddresses
        try {
            Field f = clazz.getDeclaredField("ipAddresses");
            f.setAccessible(true);
            Object result = f.get(info);
            return (List<?>) result;
        } catch (NoSuchFieldException ignored) {
            // continue
        } catch (Exception e) {
            fail("Failed to access field ipAddresses: " + e);
        }

        // If none of the above worked, the test cannot proceed.
        fail("Unable to locate IP address collection on NetworkInfo class: " + clazz.getName());
        return null; // unreachable
    }
}
