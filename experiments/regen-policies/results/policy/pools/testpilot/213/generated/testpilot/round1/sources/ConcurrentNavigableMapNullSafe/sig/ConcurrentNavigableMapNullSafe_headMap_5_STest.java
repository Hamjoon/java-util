package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_STest {

    @Test
    public void testHeadMap() {
        // --------------------------------------------------------------------
        // Arrange – create a backing map with a known ordering and wrap it.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");
        backing.put(4, "d");

        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<>(backing);

        // --------------------------------------------------------------------
        // Act – obtain inclusive and exclusive head maps.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> inclusiveHead = safeMap.headMap(3, true);
        ConcurrentNavigableMap<Integer, String> exclusiveHead = safeMap.headMap(3, false);
        ConcurrentNavigableMap<Integer, String> nullKeyHead = safeMap.headMap(null, true);

        // --------------------------------------------------------------------
        // Assert – verify the key sets are as expected.
        // --------------------------------------------------------------------
        Set<Integer> inclusiveKeys = inclusiveHead.keySet();
        Set<Integer> exclusiveKeys = exclusiveHead.keySet();

        assertThat("Inclusive headMap should contain keys ≤ 3",
                inclusiveKeys, Matchers.containsInAnyOrder(1, 2, 3));

        assertThat("Exclusive headMap should```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_STest {

    @Test
    public void testHeadMap() {
        // --------------------------------------------------------------------
        // Arrange – create a backing map with a known ordering and wrap it.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");
        backing.put(4, "d");

        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<>(backing);

        // --------------------------------------------------------------------
        // Act – obtain inclusive and exclusive head maps.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> inclusiveHead = safeMap.headMap(3, true);
        ConcurrentNavigableMap<Integer, String> exclusiveHead = safeMap.headMap(3, false);
        ConcurrentNavigableMap<Integer, String> nullKeyHead = safeMap.headMap(null, true);

        // --------------------------------------------------------------------
        // Assert – verify the key sets are as expected.
        // --------------------------------------------------------------------
        Set<Integer> inclusiveKeys = inclusiveHead.keySet();
        Set<Integer> exclusiveKeys = exclusiveHead.keySet();

        assertThat("Inclusive headMap should contain keys ≤ 3",
                inclusiveKeys, Matchers.containsInAnyOrder(1, 2, 3));

        assertThat("Exclusive headMap should contain keys < 3",
                exclusiveKeys, Matchers.containsInAnyOrder(1, 2));

        // Null key should yield an empty map (null‑safe behaviour).
        assertTrue("headMap(null, true) should be empty", nullKeyHead.isEmpty());

        // --------------------------------------------------------------------
        // Additional behaviour – the returned map is a live view.
        // --------------------------------------------------------------------
        exclusiveHead.remove(2);
        assertFalse("Key 2 should be removed from the backing map via the view",
                backing.containsKey(2));
        assertFalse("Key 2 should no longer appear in the inclusive headMap",
                inclusiveHead.containsKey(2));

        // Ensure the original safeMap reflects the removal as well.
        assertFalse("Safe map should no longer contain key 2 after removal through view",
                safeMap.containsKey(2));
    }
}
