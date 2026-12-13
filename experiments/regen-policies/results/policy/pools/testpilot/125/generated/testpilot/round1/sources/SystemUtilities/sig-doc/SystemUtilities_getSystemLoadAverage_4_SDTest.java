package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getSystemLoadAverage_4_SDTest {

    @Test
    public void testGetSystemLoadAverage() {
        double load = SystemUtilities.getSystemLoadAverage();

        // The contract: returns -1.0 if not available, otherwise a non‑negative value.
        // Verify that the returned value satisfies this contract.
        assertThat("System load average should be -1.0 (unavailable) or a non‑negative number",
                load, anyOf(equalTo(-1.0), greaterThanOrEqualTo(0.0)));

        // If a valid load average is reported, it should be a reasonable number.
        // Most systems will not report a load average exceeding 100.0.
        if (load != -1.0) {
            assertThat("Valid load average should be less than 100.0", load, lessThan(100.0));
        }
    }
}
