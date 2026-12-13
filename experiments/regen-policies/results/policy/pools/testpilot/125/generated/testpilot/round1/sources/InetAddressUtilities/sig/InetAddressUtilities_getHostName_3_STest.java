package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;

public class InetAddressUtilities_getHostName_3_STest {

    @Test
    public void testGetHostName() throws Exception {
        // Call the method under test
        String hostName = InetAddressUtilities.getHostName();

        // Basic sanity checks – it must be non‑null and non‑empty
        assertNotNull("Host name should not be null", hostName);
        assertThat("Host name should not be empty", hostName,
                Matchers.not(Matchers.isEmptyOrNullString()));

        // Compare with the JVM's view of the local host name.
        // Some environments may return the IP address instead of a DNS name,
        // so we accept either an exact match or a string that contains the expected name.
        String systemHostName = InetAddress.getLocalHost().getHostName();
        boolean matches = hostName.equals(systemHostName) || hostName.contains(systemHostName);
        assertTrue("Host name should correspond to the system host name", matches);
    }
}
