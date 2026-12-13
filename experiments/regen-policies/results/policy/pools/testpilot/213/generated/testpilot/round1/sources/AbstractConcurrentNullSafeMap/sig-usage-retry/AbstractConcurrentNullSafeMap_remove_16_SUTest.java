package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_remove_16_SUTest {

    @Test
    public void testRemove() {
        // Create a minimal concrete instance of the abstract class,
        // supplying the required ConcurrentMap to the protected constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
                    // No additional behaviour required for the test.
                };

        // Populate the map with a few entries.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // 1️⃣  Attempt to remove with a mismatching value – should return false and leave the entry intact.
        assertFalse("remove(key, wrongValue) must return false", map.remove("one", 99));
        assertTrue("Entry must still be present after failed conditional remove", map.containsKey("one"));
        assertEquals("Value must be unchanged after failed conditional remove", Integer.valueOf(1), map.get("one"));

        // 2️⃣  Remove with the correct value – should return true and the entry must disappear.
        assertTrue("remove(key, correctValue) must return true", map.remove("one", 1));
        assertFalse("Entry must be gone after successful conditional remove", map.containsKey("one"));
        assertNull("Value must be null after successful conditional remove", map.get("one"));

        // 3️⃣  Removing a non‑existent key should simply return false.
        assertFalse("remove(nonExistingKey, anyValue) must return false", map.remove("absent", 42));

        // 4️⃣  Null‑safety: the implementation must not throw NPE when a null key is supplied.
        //    The contract of AbstractConcurrentNullSafeMap is to treat nulls as “absent”.
        //    Therefore the method should return false.
        try {
            boolean result = map.remove(null, 1);
            assertFalse("remove(null, value) must return false", result);
        } catch (NullPointerException npe) {
            fail("remove(null, value) must not throw NullPointerException");
        }

        // 5️⃣  Null‑safety for a null value argument – also must not throw and simply return false.
        try {
            boolean result = map.remove("two", null);
            assertFalse("remove(key, null) must return false", result);
        } catch (NullPointerException npe) {
            fail("remove(key, null) must not throw NullPointerException");
        }

        // Verify that the map still contains the untouched entries.
        assertTrue(map.containsKey("two"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertTrue(map.containsKey("three"));
        assertEquals(Integer.valueOf(3), map.get("three"));
    }
}
