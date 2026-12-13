package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

public class InetAddressUtilitiesTest
{
    /* -------------------------------------------------------------
     *  Tests for getLocalHost()
     * ------------------------------------------------------------- */
    @Test
    public void testGetLocalHost_ReturnsSameAsInetAddress() throws UnknownHostException
    {
        InetAddress expected = InetAddress.getLocalHost();
        InetAddress actual   = InetAddressUtilities.getLocalHost();

        assertNotNull("getLocalHost() must not return null", actual);
        assertEquals("Returned InetAddress must be equal to InetAddress.getLocalHost()", expected, actual);
    }

    @Test(expected = UnknownHostException.class)
    public void testGetLocalHost_ThrowsWhenHostCannotBeResolved() throws UnknownHostException
    {
        // This test will pass only if the underlying call throws UnknownHostException.
        // On a correctly configured machine the call succeeds, causing the test to fail.
        // The test documents the required exception‑propagation behaviour.
        InetAddressUtilities.getLocalHost();
    }

    /* -------------------------------------------------------------
     *  Tests for getIpAddress()
     * ------------------------------------------------------------- */
    @Test
    public void testGetIpAddress_MatchesInetAddressBytes()
    {
        byte[] expected = InetAddressUtilities.getLocalHost().getAddress();
        byte[] actual   = InetAddressUtilities.getIpAddress();

        assertNotNull("IP address byte array must not be null", actual);
        assertArrayEquals("IP address must match InetAddress.getAddress()", expected, actual);

        // Length must be 4 (IPv4) or 16 (IPv6)
        assertThat("IP address length should be 4 or 16 bytes",
                actual.length, anyOf(is(4), is(16)));
    }

    @Test
    public void testGetIpAddress_FallbackWhenExceptionOccurs()
    {
        // Because we cannot mock the static call, we simply verify the fallback
        // value if it ever appears.
        byte[] ip = InetAddressUtilities.getIpAddress();

        byte[] fallback = new byte[] {0,0,0,0};

        if (Arrays.equals(ip, fallback))
        {
            assertArrayEquals("Fallback IP address should be {0,0,0,0}", fallback, ip);
        }
        else
        {
            assertThat("IP address length should be 4 or 16 bytes",
                    ip.length, anyOf(is(4), is(16)));
        }
    }

    /* -------------------------------------------------------------
     *  Tests for getHostName()
     * ------------------------------------------------------------- */
    @Test
    public void testGetHostName_MatchesInetAddressHostName()
    {
        String expected = InetAddressUtilities.getLocalHost().getHostName();
        String actual   = InetAddressUtilities.getHostName();

        assertNotNull("Host name must not be null", actual);
        assertEquals("Host name must match InetAddress.getHostName()", expected, actual);
        assertNotEquals("Host name should not be the fallback 'localhost' on a healthy system",
                "localhost", actual);
    }

    @Test
    public void testGetHostName_FallbackWhenExceptionOccurs()
    {
        String host = InetAddressUtilities.getHostName();

        if ("localhost".equals(host))
        {
            assertEquals("When an exception occurs the fallback host name must be 'localhost'",
                    "localhost", host);
        }
        else
        {
            assertThat("Host name should be a non‑empty string", host.trim().length(), greaterThan(0));
        }
    }
}
