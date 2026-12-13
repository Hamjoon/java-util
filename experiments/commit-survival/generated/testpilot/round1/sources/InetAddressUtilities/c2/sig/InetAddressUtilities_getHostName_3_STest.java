package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InetAddressUtilities_getHostName_3_STest {

    @Test
    public void testGetHostName() {
        // Exercise the method under test
        String hostName = InetAddressUtilities.getHostName();

        // Verify that a non‑null, non‑empty string is returned.
        // The exact value depends on the environment where the test runs,
        // so we only assert general contract expectations.
        assertNotNull("Host name should not be null", hostName);
        assertThat("Host name should not be empty or null", hostName, not(isEmptyOrNullString()));

        // Additional sanity check: host name should not contain whitespace only.
        assertThat("Host name should contain at least one non‑whitespace character",
                hostName.trim().length(), greaterThan(0));
    }
}
