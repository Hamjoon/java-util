package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link InetAddressUtilities#getIpAddress()}.
 */
public class InetAddressUtilities_getIpAddress_2_STest {

    @Test
    public void testGetIpAddress() throws UnknownHostException {
        // Obtain the expected IP address directly from the JVM
        byte[] expected = InetAddress.getLocalHost().getAddress();

        // Call the method under test
        byte[] actual = InetAddressUtilities.getIpAddress();

        // Verify that the method returns a non‑null array
        assertNotNull("Returned IP address should not be null", actual);

        // Verify that the length matches the expected (IPv4 = 4, IPv6 = 16)
        assertEquals("Returned IP address length should match the system address length",
                     expected.length, actual.length);

        // Verify that the content of the array matches the system address
        assertArrayEquals("Returned IP address bytes should match InetAddress.getLocalHost()", expected, actual);
    }
}
