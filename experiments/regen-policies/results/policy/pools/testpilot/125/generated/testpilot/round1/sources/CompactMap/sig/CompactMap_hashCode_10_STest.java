package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for {@link CompactMap#hashCode()}.
 */
public class CompactMap_hashCode_10_STest {

    @Test
    public void testHashCode() {
        // Create two maps with the same entries but inserted in different order.
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("alpha", 1);
        map1.put("beta", 2);
        map1.put("gamma", 3);

        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put("gamma", 3);
        map2.put("beta", 2);
        map2.put("alpha", 1);

        // The maps should be equal according to CompactMap's equals implementation.
        assertEquals("Maps with identical entries should be equal", map1, map2);

        // Their hash codes must also be equal.
        assertEquals("Equal maps must have identical hash codes", map1.hashCode(), map2.hashCode());

        // Changing one map must change its hash code.
        map2.put("delta", 4);
        assertNotEquals("Different maps must have different hash codes", map1.hashCode(), map2.hashCode());

        // Removing the extra entry restores equality and hash code equality.
        map2.remove("delta");
        assertEquals("After removal maps should be equal again", map1, map2);
        assertEquals("Hash codes should match after removal", map1.hashCode(), map2.hashCode());

        // Verify that the hash code of an empty CompactMap is consistent.
        CompactMap<String, Integer> empty1 = new CompactMap<>();
        CompactMap<String, Integer> empty2 = new CompactMap<>();
        assertEquals("Two empty maps must be equal", empty1, empty2);
        assertEquals("Hash codes of two empty maps must be equal", empty1.hashCode(), empty2.hashCode());

        // Ensure that hashCode does not throw for null values.
        CompactMap<String, Integer> withNull = new CompactMap<>();
        withNull.put(null, null);
        // The hash code should be a deterministic value; we simply compute it twice and compare.
        int first = withNull.hashCode();
        int second = withNull.hashCode();
        assertEquals("Hash code must be deterministic even with null keys/values", first, second);
    }
}
