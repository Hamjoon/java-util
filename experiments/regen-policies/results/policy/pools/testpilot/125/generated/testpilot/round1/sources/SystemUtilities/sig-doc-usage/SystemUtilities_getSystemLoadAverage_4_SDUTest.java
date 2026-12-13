package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getSystemLoadAverage_4_SDUTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Act: obtain the system load average via the utility method.
        double load = SystemUtilities.getSystemLoadAverage();

        // Assert: the method should never return NaN. According to the Javadoc,
        // it returns either a non‑negative value (the load average) or -1.0
        // when the information is not available on the platform.
        assertThat("System load average should be a valid number", Double.isNaN(load), is(false));

        // Verify that the returned value matches the contract: either -1.0 or >= 0.0
        assertThat("System load average must be -1.0 (unavailable) or a non‑negative value",
                load, anyOf(equalTo(-1.0), greaterThanOrEqualTo(0.0)));
    }
}
