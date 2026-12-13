package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import com.cedarsoftware.util.SystemUtilities.MemoryInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SystemUtilities_getMemoryInfo_3_SDUTest {

    @Test
    public void testGetMemoryInfo() {
        // Act
        MemoryInfo memoryInfo = SystemUtilities.getMemoryInfo();

        // Assert that the object is not null
        assertNotNull("MemoryInfo should not be null", memoryInfo);

        // Assert that the reported values are sensible (non‑negative and internally consistent)
        long total = memoryInfo.getTotalMemory();
        long free  = memoryInfo.getFreeMemory();
        long max   = memoryInfo.getMaxMemory();

        // total memory reported by the JVM must be > 0
        assertThat("Total memory should be greater than zero", total, greaterThan(0L));

        // free memory cannot be negative and cannot exceed total
        assertThat("Free memory should be non‑negative", free, greaterThanOrEqualTo(0L));
        assertThat("Free memory should not exceed total memory", free, lessThanOrEqualTo(total));

        // max memory must be > 0 (or -1 if undefined – treat -1 as unknown but still non‑negative)
        assertThat("Max memory should be non‑negative (or -1 if undefined)", max, anyOf(greaterThan(0L), equalTo(-1L)));

        // If max is defined (positive), total should not exceed max
        if (max > 0) {
            assertThat("Total memory should not exceed max memory", total, lessThanOrEqualTo(max));
        }
    }
}
