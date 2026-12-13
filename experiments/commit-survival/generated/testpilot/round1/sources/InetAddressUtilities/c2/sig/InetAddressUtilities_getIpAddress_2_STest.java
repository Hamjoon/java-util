package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Tests for {@link InetAddressUtilities#getIpAddress()}.
 */
public class InetAddressUtilities_getIpAddress_2_STest {

    @Test
    public void testGetIpAddress() throws Exception {
        // Act: obtain the IP address from the utility class
        byte[] actual = InetAddressUtilities.getIpAddress();

        // Assert: the result must not be null
        assertNotNull("The returned IP address byte array must not be null", actual);

        // Assert: the length must correspond to IPv4 (4) or IPv6 (16)
        assertTrue("The IP address byte array length should be 4 (IPv4) or 16 (IPv6)",
                actual.length == 4 || actual.length == 16);

        // Expected value using the JDK's InetAddress
        byte[] expected = InetAddress.getLocalHost().getAddress();

        // Assert: the utility method must return the same byte representation as the JDK
        assertArrayEquals("Utility method should return the same IP address as InetAddress.getLocalHost()",
                expected, actual);
    }
}
