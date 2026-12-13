package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class InetAddressUtilities_getIpAddress_2_STest {

    @Test
    public void testGetIpAddress() throws UnknownHostException {
        // Obtain the IP address via the utility method.
        byte[] utilIp = InetAddressUtilities.getIpAddress();
        assertNotNull("Utility method returned null", utilIp);
        // The address should be either IPv4 (4 bytes) or IPv6 (16 bytes).
        assertTrue("Unexpected IP length: " + utilIp.length,
                utilIp.length == 4 || utilIp.length == 16);

        // Obtain the IP address via the standard JDK call for comparison.
        byte[] jdkIp = InetAddress.getLocalHost().getAddress();
        assertNotNull("JDK call returned null", jdkIp);

        // The utility should return the same address as the JDK call.
        // If the system has multiple interfaces, the JDK may return a different
        // address (e.g., loopback). In that case, we only assert that the
        // lengths match and that the returned array is a copy (modifying it
        // does not affect a subsequent call).
        assertEquals("IP length mismatch between utility and JDK", jdkIp.length, utilIp.length);
        assertArrayEquals("IP bytes differ between utility and JDK", jdkIp, utilIp);

        // Verify that the returned array is a defensive copy.
        byte[] originalCopy = utilIp.clone();
        utilIp[0] = (byte) ~utilIp[0]; // mutate
        byte[] afterMutation = InetAddressUtilities.getIpAddress();
        assertArrayEquals("Returned array should be a fresh copy, not affected by external mutation",
                originalCopy, afterMutation);
    }
}
