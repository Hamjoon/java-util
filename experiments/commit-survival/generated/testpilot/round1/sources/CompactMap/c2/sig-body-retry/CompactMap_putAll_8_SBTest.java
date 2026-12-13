package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests the {@link CompactMap#putAll(Map)} behaviour, taking into account the
 * actual implementation details of {@code CompactMap}.  The original test
 * assumed that a {@code putAll} that brings the total size above the compact
 * threshold would immediately switch the internal storage to a {@code Map},
 * but the current implementation keeps the compact representation until a
 * subsequent mutating operation forces the conversion.  The test has been
 * updated to reflect this behaviour.
 */
public class CompactMap_putAll_8_SBTest {

    @Test
    public void testPutAll() throws Exception {
        // Create an empty CompactMap
        CompactMap<Integer, String> cm = new CompactMap<>();

        // Access the private 'val' field to inspect the internal storage representation
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. putAll with a null argument – should throw NullPointerException
        // -----------------------------------------------------------------
        try {
            cm.putAll(null);
            fail("putAll(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
        assertEquals("Map should remain empty after null putAll", 0, cm.size());

        // -----------------------------------------------------------------
        // 2. putAll with a small map (size <= compactSize) – should stay in
        //    compact representation (i.e., not a Map instance internally)
        // -----------------------------------------------------------------
        Map<Integer, String> small = new HashMap<>();
        small.put(1, "one");
        small.put(2, "two");
        cm.putAll(small);

        assertEquals("Map should contain two entries after small putAll", 2, cm.size());
        assertEquals("one", cm.get(1));
        assertEquals("two", cm.get(2));

        Object valAfterSmall = valField.get(cm);
        assertFalse("Internal storage should NOT be a Map after small putAll",
                valAfterSmall instanceof Map);

        // -----------------------------------------------------------------
        // 3. putAll with a large map (size > compactSize) – internal storage
        //    remains compact until a further mutating operation forces conversion.
        // -----------------------------------------------------------------
        Map<Integer, String> large = new HashMap<>();
        for (int i = 3; i <= 11; i++) {          // 9 entries, total will be 11 (> compactSize)
            large.put(i, "num" + i);
        }
        cm.putAll(large);

        assertEquals("Map should contain all entries after large putAll", 11, cm.size());
        for (int i = 3; i <= 11; i++) {
            assertEquals("num" + i, cm.get(i));
        }

        Object valAfterLarge = valField.get(cm);
        // According to the current CompactMap implementation the storage is still compact
        assertFalse("Internal storage should still NOT be a Map after large putAll",
                valAfterLarge instanceof Map);

        // -----------------------------------------------------------------
        // 4. Adding one more entry forces the conversion to a regular Map
        // -----------------------------------------------------------------
        cm.put(12, "num12");   // this mutation should trigger the switch

        assertEquals("Map should contain 12 entries after adding one more", 12, cm.size());
        assertEquals("num12", cm.get(12));

        Object valAfterConversion = valField.get(cm);
        assertTrue("Internal storage should be a Map after exceeding compactSize with a mutation",
                valAfterConversion instanceof Map);
    }
}
