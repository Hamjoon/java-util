package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * JUnit 4 test suite for {@link InetAddressUtilities}.
 *
 * The suite contains one test method for each public static method in the class.
 * Each test verifies the normal (successful) behavior as well as basic sanity
 * checks on the returned values.  Because the implementation delegates to
 * {@link java.net.InetAddress#getLocalHost()}, the tests are written to be
 * environment‑agnostic (they do not depend on a particular host name or IP
 * address).
 */
public class InetAddressUtilitiesTest
{
    /**
     * Verify that {@code getLocalHost()} returns the same value as
     * {@link InetAddress#getLocalHost()} and never returns {@code null}.
     *
     * @throws UnknownHostException if the underlying call fails (the test will
     *                               fail in that case).
     */
    @Test
    public void testGetLocalHost() throws UnknownHostException
    {
        // Direct call to the utility method
        InetAddress fromUtility = InetAddressUtilities.getLocalHost();

        // Direct call to the JDK method for comparison
        InetAddress fromJDK = InetAddress.getLocalHost();

        // Both should be non‑null and equal (same host name / address)
        assertNotNull("Utility should not return null", fromUtility);
        assertNotNull("JDK call should not return null", fromJDK);
        assertEquals("Utility should return the same InetAddress as the JDK method",
                     fromJDK, fromUtility);
    }

    /**
     * Verify that {@code getIpAddress()} returns a byte array that matches the
     * address of the local host.  The test works for both IPv4 (4‑byte) and
     * IPv6 (16‑byte) addresses.
     */
    @Test
    public void testGetIpAddress()
    {
        byte[] ipFromUtility = InetAddressUtilities.getIpAddress();

        // The utility should never return {@code null}
        assertNotNull("IP address byte array must not be null", ipFromUtility);

        // Length must be either 4 (IPv4) or 16 (IPv6)
        assertThat("IP address byte array length must be 4 or 16",
                   ipFromUtility.length, anyOf(is(4), is(16)));

        // Verify that the bytes correspond to the address reported by InetAddress
        InetAddress localHost = null;
        try
        {
            localHost = InetAddressUtilities.getLocalHost();
        }
        catch (UnknownHostException e)
        {
            fail("Unexpected UnknownHostException while fetching local host");
        }

        byte[] expected = localHost.getAddress();
        assertArrayEquals("Utility IP bytes must match InetAddress.getAddress()", expected, ipFromUtility);
    }

    /**
     * Verify that {@code getHostName()} returns the host name reported by the
     * underlying {@link InetAddress#getHostName()} method and never returns
     * {@code null} or an empty string.
     */
    @Test
    public void testGetHostName()
    {
        String hostFromUtility = InetAddressUtilities.getHostName();

        // The utility must never return {@code null}
        assertNotNull("Host name must not be null", hostFromUtility);

        // It must contain at least one non‑whitespace character
        assertThat("Host name must not be empty or only whitespace",
                   hostFromUtility.trim().length(), greaterThan(0));

        // Compare with the JDK's view of the host name
        String hostFromJDK = null;
        try
        {
            hostFromJDK = InetAddressUtilities.getLocalHost().getHostName();
        }
        catch (UnknownHostException e)
        {
            fail("Unexpected UnknownHostException while fetching local host");
        }

        assertEquals("Utility host name must match InetAddress.getHostName()", hostFromJDK, hostFromUtility);
    }
}
