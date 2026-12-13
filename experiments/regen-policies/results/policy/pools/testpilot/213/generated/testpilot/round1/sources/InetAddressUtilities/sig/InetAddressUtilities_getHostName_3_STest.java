package com.cedarsoftware.util;

import com.cedarsoftware.util.InetAddressUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Tests for {@link InetAddressUtilities#getHostName()}.
 */
public class InetAddressUtilities_getHostName_3_STest {

    @Test
    public void testGetHostName() throws UnknownHostException {
        // Obtain the host name via the standard JDK call – this is what the utility
        // method is expected to return (or a sensible fallback such as "localhost").
        String jdkHostName = InetAddress.getLocalHost().getHostName();

        // Call the method under test.
        String utilHostName = InetAddressUtilities.getHostName();

        // Basic sanity checks – the result must never be null or empty.
        assertNotNull("InetAddressUtilities.getHostName() returned null", utilHostName);
        assertFalse("InetAddressUtilities.getHostName() returned an empty string", utilHostName.isEmpty());

        // The returned value should look like a valid host name (letters, digits, hyphens, dots).
        assertThat("Returned host name does not match a typical hostname pattern",
                utilHostName, Matchers.matchesPattern("^[a-zA-Z0-9.-]+$"));

        // If the JDK can provide a non‑blank host name, the utility should match it (ignoring case).
        if (jdkHostName != null && !jdkHostName.isEmpty()) {
            assertThat("Utility host name differs from InetAddress.getLocalHost().getHostName()",
                    utilHostName, Matchers.equalToIgnoringCase(jdkHostName));
        }
    }
}
