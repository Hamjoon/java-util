package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Unit tests for {@link InetAddressUtilities}.
 *
 * These tests focus on the *observable* behavior of the public static methods.
 * Since the implementation delegates to {@link InetAddress#getLocalHost()},
 * the tests compare the results of the utility methods with the direct
 * calls to {@code InetAddress} to ensure they are consistent.
 *
 * Note: The utility class swallows any exception and returns a default value.
 * Triggering those error‑paths would require mocking static methods,
 * which is prohibited by the exercise constraints, therefore only the
 * successful paths are verified.
 */
public class InetAddressUtilitiesTest {

    /**
     * Verify that {@code getLocalHost()} returns a non‑null {@link InetAddress}
     * and that it matches the value returned directly from {@link InetAddress#getLocalHost()}.
     */
    @Test
    public void testGetLocalHost_ReturnsSameAsInetAddress() throws UnknownHostException {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual = InetAddressUtilities.getLocalHost();

        assertNotNull("getLocalHost() should never return null", actual);
        assertEquals("Utility method should return the same InetAddress as InetAddress.getLocalHost()", 
                     expected, actual);
    }

    /**
     * Verify that {@code getIpAddress()} returns the IPv4/IPv6 byte representation
     * of the local host address and that it is identical to calling {@code getAddress()}
     * on the result of {@code getLocalHost()}.
     */
    @Test
    public void testGetIpAddress_MatchesInetAddressAddress() throws UnknownHostException {
        byte[] expected = InetAddress.getLocalHost().getAddress();
        byte[] actual = InetAddressUtilities.getIpAddress();

        assertNotNull("IP address byte array must not be null", actual);
        assertEquals("Length of IP address byte array should match the platform's address length",
                     expected.length, actual.length);
        assertArrayEquals("Utility should return the same byte array as InetAddress.getAddress()", 
                          expected, actual);
    }

    /**
     * Verify that {@code getHostName()} returns the same host name string as
     * {@link InetAddress#getHostName()} for the local host.
     */
    @Test
    public void testGetHostName_MatchesInetAddressHostName() throws UnknownHostException {
        String expected = InetAddress.getLocalHost().getHostName();
        String actual = InetAddressUtilities.getHostName();

        assertNotNull("Host name must not be null", actual);
        assertEquals("Utility should return the same host name as InetAddress.getHostName()", 
                     expected, actual);
    }

    /**
     * Ensure that the utility class cannot be instantiated.
     * The private constructor should be inaccessible; attempting to
     * reflectively instantiate it must result in an exception.
     */
    @Test
    public void testUtilityClass_IsNotInstantiable() {
        try {
            InetAddressUtilities.class.getDeclaredConstructor().setAccessible(true);
            InetAddressUtilities.class.getDeclaredConstructor().newInstance();
            fail("Instantiating InetAddressUtilities should throw an exception");
        } catch (Exception e) {
            // Expected path: either IllegalAccessException or InvocationTargetException wrapping the IllegalStateException
            assertTrue(e.getCause() instanceof IllegalStateException ||
                       e instanceof IllegalAccessException);
        }
    }
}
