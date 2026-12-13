package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_merge_21_STest {

    /**
     * Tests the contract of {@link AbstractConcurrentNullSafeMap#merge(Object, Object, java.util.function.BiFunction)}:
     * <ul>
     *   <li>When the key is absent the supplied value is stored and returned.</li>
     *   <li>When the key is present the remapping function is applied to the old and new values,
     *       the result is stored (or the entry removed if the result is {@code null}) and the
     *       result is returned.</li>
     *   <li>Null keys are not permitted and must result in a {@link NullPointerException}.</li>
     * </ul>
     */
    @Test
    public void testMerge() {
        // --------------------------------------------------------------------
        // Helper concrete implementation – the library’s abstract class only
        // needs a backing ConcurrentMap; we supply a plain ConcurrentHashMap.
        // --------------------------------------------------------------------
        class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
            SimpleMap() {
                super(new ConcurrentHashMap<>());
            }
        }

        SimpleMap map = new SimpleMap();

        // --------------------------------------------------------------
        // 1. Merge on a missing key – value should be stored and returned.
        // --------------------------------------------------------------
        Integer resultMissing = map.merge("missing", 5,
                (oldVal, newVal) -> {
                    fail("Remapping function must not be called for absent keys");
                    return null; // unreachable, but satisfies the compiler
                });
        assertEquals("Merge should return the supplied value when key is absent", Integer.valueOf(5), resultMissing);
        assertTrue("Key should now be present after merge", map.containsKey("missing"));
        assertEquals(Integer.valueOf(5), map.get("missing"));

        // --------------------------------------------------------------
        // 2. Merge on an existing key – remapping function combines values.
        // --------------------------------------------------------------
        map.put("present", 10);
        BiFunction<Integer, Integer, Integer> adder = (oldVal, newVal) -> oldVal + newVal;
        Integer resultPresent = map.merge("present", 7, adder);
        assertEquals("Merge should return the combined value", Integer.valueOf(17), resultPresent);
        assertEquals("Stored value must be the result of the remapping function", Integer.valueOf(17), map.get("present"));

        // --------------------------------------------------------------
        // 3. Remapping function returns null – entry must be removed.
        // --------------------------------------------------------------
        map.put("toRemove", 42);
        BiFunction<Integer, Integer, Integer> nullifier = (oldVal, newVal) -> null;
        Integer resultNull = map.merge("toRemove", 1, nullifier);
        assertNull("When remapping returns null, merge must return null", resultNull);
        assertFalse("Key must be removed when remapping returns null", map.containsKey("toRemove"));

        // --------------------------------------------------------------
        // 4. Null key – should throw NPE (the abstract map is null‑safe and
        //    forbids null keys).
        // --------------------------------------------------------------
        try {
            map.merge(null, 1, adder);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected – test passes
        }
    }
}
