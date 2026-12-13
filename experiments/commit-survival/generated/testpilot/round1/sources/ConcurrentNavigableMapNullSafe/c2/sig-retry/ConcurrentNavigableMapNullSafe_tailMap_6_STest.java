package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_6_STest {

    @Test
    public void testTailMap() {
        // ----- Scenario 1: normal underlying map -----
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");

        // Explicit generic arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // inclusive = true : should contain keys 2 and 3
        ConcurrentNavigableMap<Integer, String> inclusive = safe.tailMap(2, true);
        assertNotNull("Inclusive tailMap must not be null", inclusive);
        assertThat("Inclusive tailMap should contain keys 2 and 3",
                inclusive.keySet(),
                Matchers.containsInAnyOrder(2, 3));
        assertEquals("Value for key 2 must be 'b'", "b", inclusive.get(2));
        assertEquals("Value for key 3 must be 'c'", "c", inclusive.get(3));

        // inclusive = false : should contain only key 3
        ConcurrentNavigableMap<Integer, String> exclusive = safe.tailMap(2, false);
        assertNotNull("Exclusive tailMap must not be null", exclusive);
        assertThat("Exclusive tailMap should contain only key 3",
                exclusive.keySet(),
                Matchers.containsInAnyOrder(3));
        assertEquals("Value for key 3 must be 'c'", "c", exclusive.get(3));
        assertNull("Key 2 must not be present in exclusive view", exclusive.get(2));

        // ----- Scenario 2: underlying map is null (null‑safe behavior) -----
        ConcurrentNavigableMapNullSafe<Integer, String> safeWithNull =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        ConcurrentNavigableMap<Integer, String> nullResult = safeWithNull.tailMap(1, true);
        assertNotNull("tailMap on a null‑backed safe map must return a non‑null map", nullResult);
        assertTrue("Resulting map should be empty when underlying map is null", nullResult.isEmpty());
    }
}
