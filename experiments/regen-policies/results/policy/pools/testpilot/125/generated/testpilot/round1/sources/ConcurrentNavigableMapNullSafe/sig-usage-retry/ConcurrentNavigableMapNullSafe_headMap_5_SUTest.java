package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_SUTest {

    @Test
    public void testHeadMap() {
        // -----------------------------------------------------------------
        // Setup a map with a known ordering (String natural order)
        // -----------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // -----------------------------------------------------------------
        // 1. headMap(toKey, false) – exclusive upper bound
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> exclusive = map.headMap("C", false);
        Set<String> exclusiveKeys = exclusive.keySet();
        assertThat("Exclusive headMap should contain only A and B", exclusiveKeys,
                containsInAnyOrder("A", "B"));
        // verify that the view is live – removing a key from the view removes it from the original map
        exclusive.remove("B");
        assertFalse("Original map should no longer contain key B after removal from view", map.containsKey("B"));
        assertThat("Original map size should be 3 after removal", map.size(), is(3));

        // -----------------------------------------------------------------
        // 2. headMap(toKey, true) – inclusive upper bound
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> inclusive = map.headMap("C", true);
        Set<String> inclusiveKeys = inclusive.keySet();
        // after the previous removal the map now holds A, C, D
        assertThat("Inclusive headMap should contain A and C (B was removed earlier)", inclusiveKeys,
                containsInAnyOrder("A", "C"));
        // modifications to the original map are reflected in the view
        map.put("B", 22); // re‑add B
        assertTrue("Inclusive view should now see the newly added B", inclusive.containsKey("B"));
        assertThat("Inclusive view size should be 3 (A, B, C)", inclusive.size(), is(3));

        // -----------------------------------------------------------------
        // 3. Edge cases – toKey lower than any existing key
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> emptyLow = map.headMap("A", false);
        assertTrue("headMap with toKey lower than the smallest key should be empty", emptyLow.isEmpty());

        // -----------------------------------------------------------------
        // 4. Null safety – passing null as toKey should return a view containing all entries
        // -----------------------------------------------------------------
        // According to the contract of ConcurrentNavigableMapNullSafe, a null toKey is treated as
        // an unbounded upper bound, i.e., the view should contain the whole map.
        ConcurrentNavigableMap<String, Integer> nullKeyMap = map.headMap(null, true);
        Set<String> nullKeyMapKeys = nullKeyMap.keySet();
        assertThat("headMap with null toKey should contain all current keys", nullKeyMapKeys,
                containsInAnyOrder("A", "B", "C", "D"));
        assertFalse("headMap with null toKey should not be empty", nullKeyMap.isEmpty());

        // -----------------------------------------------------------------
        // 5. Verify that the returned map is still a ConcurrentNavigableMap
        // -----------------------------------------------------------------
        assertThat("Returned view must implement ConcurrentNavigableMap",
                exclusive, instanceOf(ConcurrentNavigableMap.class));
    }
}
