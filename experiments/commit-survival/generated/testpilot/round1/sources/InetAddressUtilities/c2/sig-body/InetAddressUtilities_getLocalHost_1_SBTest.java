package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtilities_getLocalHost_1_SBTest {

    @Test
    public void testGetLocalHost() throws UnknownHostException {
        // Arrange: obtain the expected value directly from the JDK
        InetAddress expected = InetAddress.getLocalHost();

        // Act: invoke the utility method under test
        InetAddress actual = InetAddressUtilities.getLocalHost();

        // Assert: the result should not be null and must equal the JDK value
        assertNotNull("InetAddressUtilities.getLocalHost() returned null", actual);
        assertEquals("InetAddressUtilities.getLocalHost() did not return the expected address", expected, actual);
    }
}
