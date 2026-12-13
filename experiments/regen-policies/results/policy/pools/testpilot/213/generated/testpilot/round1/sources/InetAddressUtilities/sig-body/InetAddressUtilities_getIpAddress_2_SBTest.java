package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtilities_getIpAddress_2_SBTest {

    @Test
    public void testGetIpAddress() throws UnknownHostException {
        // Arrange: obtain the expected IP address directly from the JDK
        byte[] expected = InetAddress.getLocalHost().getAddress();

        // Act: call the utility method under test
        byte[] actual = InetAddressUtilities.getIpAddress();

        // Assert: the utility should return the same byte array as the JDK call
        assertNotNull("Returned IP address should not be null", actual);
        assertEquals("Returned IP address should have length 4", 4, actual.length);
        assertArrayEquals("Utility method should return the same IP address as InetAddress.getLocalHost()", expected, actual);
    }
}
