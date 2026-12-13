package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SDTest {

    @Test
    public void testGetUniqueId() {
        // Obtain two consecutive IDs and verify ordering
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID should be greater than first", second > first);

        // Verify that the timestamp component (extracted via getDate) is sensible
        long tsFirst = UniqueIdGenerator.getDate(first);
        long tsSecond = UniqueIdGenerator.getDate(second);
        long now = System.currentTimeMillis();

        assertTrue("Timestamp of first ID should not be in the future", tsFirst <= now);
        assertTrue("Timestamp of second ID should not be in the future", tsSecond <= now);
        assertTrue("Timestamps should be non‑decreasing", tsSecond >= tsFirst);

        // Generate a batch of IDs and ensure strict monotonic increase
        long previous = second;
        for (int i = 0```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SDTest {

    @Test
    public void testGetUniqueId() {
        // Obtain two consecutive IDs and verify ordering
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID should be greater than first", second > first);

        // Verify that the timestamp component (extracted via getDate) is sensible
        long tsFirst = UniqueIdGenerator.getDate(first);
        long tsSecond = UniqueIdGenerator.getDate(second);
        long now = System.currentTimeMillis();

        assertTrue("Timestamp of first ID should not be in the future", tsFirst <= now);
        assertTrue("Timestamp of second ID should not be in the future", tsSecond <= now);
        assertTrue("Timestamps should be non‑decreasing", tsSecond >= tsFirst);

        // Generate a batch of IDs and ensure strict monotonic increase
        long previous = second;
        for (int i = 0; i < 1000; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            assertTrue("IDs must be strictly increasing", id > previous);
            previous = id;
        }
    }
}
