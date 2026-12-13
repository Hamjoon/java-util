package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.net.SocketException;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_11_SDTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Exercise the method under test
        List<SystemUtilities.NetworkInfo> interfaces = SystemUtilities.getNetworkInterfaces();

        // Verify that a non‑null list is returned
        assertNotNull("The returned list must not be null", interfaces);

        // Verify that the list contains at least one element (the loopback interface is always present)
        assertThat("The list of network interfaces should not be empty",
                interfaces, Matchers.not(Matchers.empty()));

        // Verify that each element in the list is a non‑null NetworkInfo instance
        for (SystemUtilities.NetworkInfo info : interfaces) {
            assertNotNull("NetworkInfo element must not be null", info);
            // Basic sanity checks – the name of the interface should be present
            // (the actual NetworkInfo API may expose a getter; if not, reflection could be used,
            //  but most implementations provide a getName() method.)
            try {
                String name = (String) info.getClass().getMethod("getName").invoke(info);
                assertNotNull("NetworkInfo name must not be null", name);
                assertFalse("NetworkInfo name must not be empty", name.trim().isEmpty());
            } catch (NoSuchMethodException e) {
                // If getName() does not exist, fall back to checking a public field called 'name'
                try {
                    Object nameField = info.getClass().getField("name").get(info);
                    assertNotNull("NetworkInfo name field must not be null", nameField);
                } catch (Exception ex) {
                    fail("Unable to verify NetworkInfo name – neither getName() nor public field 'name' found.");
                }
            } catch (Exception e) {
                fail("Unexpected exception while accessing NetworkInfo name: " + e);
            }
        }
    }
}
