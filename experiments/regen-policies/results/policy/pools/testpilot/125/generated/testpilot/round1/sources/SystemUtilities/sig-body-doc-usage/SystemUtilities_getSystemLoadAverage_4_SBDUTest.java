package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getSystemLoadAverage_4_SBDUTest {

    @Test
    public void testGetSystemLoadAverage() {
        double load = SystemUtilities.getSystemLoadAverage();

        // According to the Javadoc, the method returns -1.0 if the load average is not available.
        // Otherwise it returns a non‑negative value representing the 1‑minute load average.
        // Verify that the returned value conforms to this contract.
        assertThat("System load average should be -1.0 (unavailable) or a non‑negative number",
                load, anyOf(equalTo(-1.0), greaterThanOrEqualTo(0.0)));
    }
}
