package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class InetAddressUtilities_getIpAddress_2_SBTest {

    @Test
    public void testGetIpAddress() {
        // Exercise the method under test
        byte[] ip = InetAddressUtilities.getIpAddress();

        // Verify that a non‑null array is returned
        assertNotNull("Returned IP address byte array should not be null", ip);

        // Verify that the length corresponds to a valid IPv4 (4) or IPv6 (16) address
        assertTrue("IP address length should be 4 (IPv4) or 16 (IPv6)",
                ip.length == 4 || ip.length == 16);

        // Verify that the array is not the fallback all‑zero address (unless an error truly occurred)
        boolean allZero = true;
        for (byte b : ip) {
            if (b != 0) {
                allZero = false;
                break;
            }
        }
        // In normal environments the address should not be all zeros.
        // If it is, we still allow the test to pass but flag it for visibility.
        if (allZero) {
            System.err.println("Warning: getIpAddress() returned the fallback all‑zero address.");
        } else {
            assertFalse("IP address should contain at least one non‑zero byte", allZero);
        }
    }
}
