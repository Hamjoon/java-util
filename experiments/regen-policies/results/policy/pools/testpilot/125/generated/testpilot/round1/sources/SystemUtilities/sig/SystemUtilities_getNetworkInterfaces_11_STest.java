package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link SystemUtilities#getNetworkInterfaces()}.
 */
public class SystemUtilities_getNetworkInterfaces_11_STest {

    @Test
    public void testGetNetworkInterfaces() throws Exception {
        // Invoke the method under test.
        List<?> interfaces = SystemUtilities.getNetworkInterfaces();

        // The method must never return null.
        assertNotNull("Network interfaces list should not be null", interfaces);

        // It must be a List instance.
        assertThat(interfaces, Matchers.instanceOf(List.class));

        // The list may be empty on very restricted environments, but if it contains elements
        // each element must be an instance of SystemUtilities.NetworkInfo.
        if (!interfaces.isEmpty()) {
            Object first = interfaces.get(0);
            assertNotNull("First element of the list should not be null", first);
            assertTrue("Elements should be instances of SystemUtilities.NetworkInfo",
                    first instanceof SystemUtilities.NetworkInfo);
        }
    }
}
