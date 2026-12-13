package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;

/**
 * Tests for {@link InetAddressUtilities#getLocalHost()}.
 */
public class InetAddressUtilities_getLocalHost_1_SBTest {

    @Test
    public void testGetLocalHost() throws Exception {
        // Obtain the expected value directly from the JDK.
        InetAddress expected = InetAddress.getLocalHost();

        // Invoke the method under test.
        InetAddress actual = InetAddressUtilities.getLocalHost();

        // Basic sanity checks.
        assertNotNull("InetAddressUtilities.getLocalHost() returned null", actual);
        assertEquals("Returned InetAddress does not match InetAddress.getLocalHost()", expected, actual);
        assertEquals("Host names differ", expected.getHostName(), actual.getHostName());
    }
}
