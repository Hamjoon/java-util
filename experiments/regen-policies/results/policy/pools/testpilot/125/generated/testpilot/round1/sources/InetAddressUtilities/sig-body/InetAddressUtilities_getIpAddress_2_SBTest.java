package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link InetAddressUtilities#getIpAddress()}.
 */
public class InetAddressUtilities_getIpAddress_2_SBTest {

    @Test
    public void testGetIpAddress() {
        // Exercise the method under test
        byte[] ip = InetAddressUtilities.getIpAddress();

        // Verify that a non‑null array is returned
        assertNotNull("IP address byte array should not be null", ip);

        // Verify that the array length corresponds to a valid IP address
        // IPv4 => 4 bytes, IPv6 => 16 bytes. Some JVMs may return other lengths,
        // but they must be > 0.
        assertTrue("IP address byte array should have positive length", ip.length > 0);
        assertThat("IP address length should be 4 (IPv4) or 16 (IPv6)",
                ip.length, Matchers.anyOf(Matchers.is(4), Matchers.is(16)));

        // Verify that the method does not return the default error value
        // (i.e., an array of four zeros) unless the length is exactly 4.
        if (ip.length == 4) {
            byte[] allZeros = new byte[] {0, 0, 0, 0};
            assertFalse("IP address should not be the default error value [0,0,0,0]",
                    java.util.Arrays.equals(ip, allZeros));
        }
    }
}
