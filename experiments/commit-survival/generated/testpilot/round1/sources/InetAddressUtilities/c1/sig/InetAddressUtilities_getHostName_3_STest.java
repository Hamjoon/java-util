package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class InetAddressUtilities_getHostName_3_STest {

    @Test
    public void testGetHostName() {
        // Exercise the method under test
        String host = InetAddressUtilities.getHostName();

        // Verify that a host name is returned and it looks like a valid hostname
        assertNotNull("Host name should not be null", host);
        assertFalse("Host name should not be empty or whitespace only", host.trim().isEmpty());

        // Simple validation: hostnames consist of letters, digits, hyphens and dots
        assertThat("Host name should match a typical hostname pattern",
                host, Matchers.matchesPattern("^[a-zA-Z0-9.-]+$"));
    }
}
