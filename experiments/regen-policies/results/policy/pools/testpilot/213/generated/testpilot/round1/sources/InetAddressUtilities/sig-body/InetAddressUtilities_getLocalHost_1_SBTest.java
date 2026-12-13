package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtilities_getLocalHost_1_SBTest {

    @Test
    public void testGetLocalHost() throws UnknownHostException {
        // Obtain the expected value directly from the JDK
        InetAddress expected = InetAddress.getLocalHost();

        // Obtain the value from the utility method under test
        InetAddress actual = InetAddressUtilities.getLocalHost();

        // Verify that the utility method returns a non‑null address
        assertNotNull("InetAddressUtilities.getLocalHost() returned null", actual);

        // Verify that the returned address matches the JDK's result
        assertEquals("InetAddressUtilities.getLocalHost() did not return the expected address",
                     expected, actual);
    }
}
