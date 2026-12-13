package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;

public class InetAddressUtilities_getLocalHost_1_STest {

    @Test
    public void testGetLocalHost() throws Exception {
        // Obtain the expected value using the JDK's standard method.
        InetAddress expected = InetAddress.getLocalHost();

        // Call the utility method under test.
        InetAddress actual = InetAddressUtilities.getLocalHost();

        // Verify that a non‑null address is returned.
        assertNotNull("InetAddressUtilities.getLocalHost() returned null", actual);

        // Verify that the address and host name match the system's local host.
        assertEquals("Host address does not match the system's local host address",
                expected.getHostAddress(), actual.getHostAddress());
        assertEquals("Host name does not match the system's local host name",
                expected.getHostName(), actual.getHostName());
    }
}
