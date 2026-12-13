package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

public class InetAddressUtilities_getHostName_3_SBTest {

    @Test
    public void testGetHostName() {
        // Determine the expected value using the same logic that the utility method uses.
        String expected;
        try {
            expected = InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            expected = "localhost";
        }

        // Call the method under test.
        String actual = InetAddressUtilities.getHostName();

        // Verify that the returned host name matches the expected value.
        assertEquals("InetAddressUtilities.getHostName() should return the system host name or fallback to 'localhost'",
                     expected, actual);
    }
}
