package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getSystemLoadAverage_4_SBDTest {

    @Test
    public void testGetSystemLoadAverage() {
        // Act
        double load = SystemUtilities.getSystemLoadAverage();

        // Assert
        // The JDK specification states that getSystemLoadAverage() returns
        // a negative value (commonly -1.0) if the load average is not available.
        // Otherwise it returns a non‑negative double representing the 1‑minute load.
        assertThat("System load average should be -1.0 (unavailable) or a non‑negative value",
                load, anyOf(equalTo(-1.0), greaterThanOrEqualTo(0.0)));
    }
}
