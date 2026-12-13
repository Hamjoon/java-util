package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;

public class InetAddressUtilities_getIpAddress_2_STest {

    @Test
    public void testGetIpAddress() throws Exception {
        // Expected value obtained directly from the JDK
        byte[] expected = InetAddress.getLocalHost().getAddress();

        // Actual value from the utility method under test
        byte[] actual = InetAddressUtilities.getIpAddress();

        // Verify the method returns a non‑null array of the correct length and content
        assertNotNull("Returned IP address should not be null", actual);
        assertEquals("IP address length should match the system's address length", expected.length, actual.length);
        assertArrayEquals("Returned IP address bytes should match the system's local host address", expected, actual);
    }
}
