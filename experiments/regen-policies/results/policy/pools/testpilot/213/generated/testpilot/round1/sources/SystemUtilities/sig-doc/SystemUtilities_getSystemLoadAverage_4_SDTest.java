package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getSystemLoadAverage_4_SDTest {

    @Test
    public void testGetSystemLoadAverage() {
        double load = SystemUtilities.getSystemLoadAverage();

        // The method should return either a non‑negative load average or -1.0 if the metric is unavailable.
        assertThat("System load average should be -1.0 (unavailable) or a non‑negative value",
                load, anyOf(equalTo(-1.0), greaterThanOrEqualTo(0.0)));
    }
}
