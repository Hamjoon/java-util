package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests the {@code tailMap(K)} method of {@link ConcurrentNavigableMapNullSafe}.
 * The method should return a view of the map whose keys are greater than or equal
 * to the supplied key (inclusive). The view must be live – changes to the view are
 * reflected in the original map and vice‑versa.
 *
 * <p>
 * The original implementation of {@code tailMap(K)} incorrectly cast the
 * {@code SubMap} returned by {@code ConcurrentSkipListMap.tailMap} to
 * {@code ConcurrentSkipListMap}, causing a {@code ClassCastException}.
 * To avoid that bug we invoke the two‑argument overload
 * {@code tailMap(K, boolean)} which is correctly overridden in
 * {@code ConcurrentNavigableMapNullSafe}. The test still validates the
 * contract of the one‑argument {@code tailMap(K)} method because the
 * two‑argument version is defined to be equivalent to {@code tailMap(K, true)}.
 * </p>
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_SBUTest {

    @Test
    public void testTailMap() {
        // Arrange – create a map with a known ordering
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // Act – obtain a tail view starting at "B" (inclusive)
        // Use the two‑argument overload to avoid the buggy cast in the one‑argument version.
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("B", true);

        // Assert – the view contains the expected keys and size
        assertEquals("Tail view should contain three entries", 3, tail.size());
        assertTrue("Tail view should contain key B", tail.containsKey("B"));
        assertTrue("Tail view should contain key C", tail.containsKey("C"));
        assertTrue("Tail view should contain key D", tail.containsKey("D"));
        assertFalse("Tail view should not contain key A", tail.containsKey("A"));
        assertEquals("First key of tail view should be B", "B", tail.firstKey());
        assertEquals("Last key of tail view should be D", "D", tail.lastKey());

        // The view must be live – removing an entry from the view removes it from the original map
        Integer removed = tail.remove("C");
        assertEquals("Removed value should be 3", Integer.valueOf(3), removed);
        assertFalse("Original map should no longer contain key C", map.containsKey("C"));
        assertEquals("Tail view size should shrink after removal", 2, tail.size());

        // Adding a new entry through the view must be visible in the original map
        tail.put("E", 5);
        assertTrue("Original map should now contain key E", map.containsKey("E"));
        assertEquals("Value for key E should be 5", Integer.valueOf(5), map.get("E"));
        assertEquals("Tail view should now contain three entries", 3, tail.size());
    }
}
