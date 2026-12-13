package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link InetAddressUtilities#getLocalHost()}.
 */
public class InetAddressUtilities_getLocalHost_1_SBTest {

    @Test
    public void testGetLocalHost() throws UnknownHostException {
        // Arrange: obtain the expected value directly from the JDK
        InetAddress expected = InetAddress.getLocalHost();

        // Act: call the utility method under test
        InetAddress actual = InetAddressUtilities.getLocalHost();

        // Assert: the utility should return the same InetAddress instance (or an equal one)
        assertNotNull("Returned InetAddress should not be null", actual);
        assertEquals("InetAddressUtilities.getLocalHost() should match InetAddress.getLocalHost()", expected, actual);
    }
}
