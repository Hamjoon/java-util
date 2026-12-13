package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link InetAddressUtilities#getLocalHost()}.
 */
public class InetAddressUtilities_getLocalHost_1_STest {

    @Test
    public void testGetLocalHost() throws UnknownHostException {
        // Obtain the expected value directly from the JDK.
        InetAddress expected = InetAddress.getLocalHost();

        // Call the utility method under test.
        InetAddress actual = InetAddressUtilities.getLocalHost();

        // Verify that the method never returns null.
        assertNotNull("InetAddressUtilities.getLocalHost() returned null", actual);

        // Verify that the returned address matches the JDK's result.
        assertEquals("InetAddressUtilities.getLocalHost() did not return the same address as InetAddress.getLocalHost()", expected, actual);

        // Additional sanity checks: host name and address string should be non‑empty.
        assertNotNull("Host name should not be null", actual.getHostName());
        assertFalse("Host name should not be empty", actual.getHostName().isEmpty());

        assertNotNull("Host address should not be null", actual.getHostAddress());
        assertFalse("Host address should not be empty", actual.getHostAddress().isEmpty());
    }
}
