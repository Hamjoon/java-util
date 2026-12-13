package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.Map;

public class ConcurrentNavigableMapNullSafe_tailMap_6_SUTest {

    @Test
    public void testTailMap() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // ----- inclusive = true -----
        ConcurrentNavigableMap<String, Integer> tailInclusive = map.tailMap("B", true);
        // Expected keys: B, C, D
        assertThat(tailInclusive.keySet(), contains("B", "C", "D"));
        assertEquals(3, tailInclusive.size());
        assertTrue(tailInclusive.containsKey("B"));
        assertFalse(tailInclusive.containsKey("A"));

        // Mutate the view and verify the underlying map reflects the change
        tailInclusive.remove("C");
        assertFalse(tailInclusive.containsKey("C"));
        assertFalse(map.containsKey("C"));
        assertEquals(3, map.size()); // A, B, D remain

        // ----- inclusive = false -----
        ConcurrentNavigableMap<String, Integer> tailExclusive = map.tailMap("B", false);
        // Expected keys: D (B is excluded, C was removed above)
        assertThat(tailExclusive.keySet(), contains("D"));
        assertEquals(1, tailExclusive.size());
        assertFalse(tailExclusive.containsKey("B"));
        assertTrue(tailExclusive.containsKey("D"));

        // Verify that changes via the exclusive view also affect the original map
        tailExclusive.put("E", 5);
        assertTrue(map.containsKey("E"));
        assertEquals(Integer.valueOf(5), map.get("E"));

        // ----- null key handling -----
        try {
            map.tailMap(null, true);
            fail("Expected NullPointerException when passing null key to tailMap");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
