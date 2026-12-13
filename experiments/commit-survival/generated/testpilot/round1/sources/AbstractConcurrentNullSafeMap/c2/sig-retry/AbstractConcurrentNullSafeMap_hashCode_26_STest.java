package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_hashCode_26_STest {

    @Test
    public void testHashCode() {
        // Create two independent maps with the same content, including null key/value
        ConcurrentNullSafeMap<String, String> map1 = new ConcurrentNullSafeMap<>();
        ConcurrentNullSafeMap<String, String> map2 = new ConcurrentNullSafeMap<>();

        map1.put("a", "1");
        map1.put(null, "nullKey");
        map1.put("nullValue", null);

        map2.put("a", "1");
        map2.put(null, "nullKey");
        map2.put("nullValue", null);

        // Verify that hashCode is consistent for the same map
        int hash1First = map1.hashCode();
        int hash1Second = map1.hashCode();
        assertEquals("hashCode should be consistent across invocations", hash1First, hash1Second);

        // Verify that two maps with identical entries produce the same hashCode
        int hash2 = map2.hashCode();
        assertEquals("Maps with identical entries must have equal hashCodes", hash1First, hash2);

        // Modify one map and ensure the hashCode changes
        map2.put("b", "2");
        int hash2Modified = map2.hashCode();
        assertNotEquals("HashCode must change after the map is modified", hash1First, hash2Modified);
    }
}
