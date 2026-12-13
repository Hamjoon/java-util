package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtilities_getLocalHost_1_STest {

    @Test
    public void testGetLocalHost() throws UnknownHostException {
        // Exercise the method under test
        InetAddress utilAddress = InetAddressUtilities.getLocalHost();

        // Verify that a non‑null address is returned
        assertNotNull("InetAddressUtilities.getLocalHost() should not return null", utilAddress);

        // Verify that the address has a host name
        String hostName = utilAddress.getHostName();
        assertNotNull("Host name should not be null", hostName);
        assertFalse("Host name should not be empty", hostName.isEmpty());

        // Compare with the JDK's own implementation for consistency
        InetAddress jdkAddress = InetAddress.getLocalHost();
        assertEquals("InetAddressUtilities.getLocalHost() should match InetAddress.getLocalHost()", 
                     jdkAddress, utilAddress);
    }
}
