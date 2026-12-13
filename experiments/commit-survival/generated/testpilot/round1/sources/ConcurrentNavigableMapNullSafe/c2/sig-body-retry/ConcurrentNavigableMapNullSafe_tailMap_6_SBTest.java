package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_6_SBTest {

    @Test
    public void testTailMap() {
        // Set up a natural‑ordered ConcurrentSkipListMap and wrap it.
        ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        internal.put("a", 1);
        internal.put("b", 2);
        internal.put("c", 3);

        // Explicitly specify the generic types (or cast the null) so the compiler can infer them.
        ConcurrentNavigableMapNullSafe<String, Integer> safe =
                new ConcurrentNavigableMapNullSafe<String, Integer>(internal, (Integer) null);

        // -----------------------------------------------------------------
        // 1. Verify inclusive tailMap works as expected.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> inclusive = safe.tailMap("b", true);
        assertThat(inclusive.keySet(), contains("b", "c"));
        assertThat(inclusive.size(), is(2));
        assertTrue(inclusive.containsKey("b"));
        assertTrue(inclusive.containsKey("c"));
        assertFalse(inclusive.containsKey("a"));

        // -----------------------------------------------------------------
        // 2. Verify exclusive tailMap works as expected.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> exclusive = safe.tailMap("b", false);
        assertThat(exclusive.keySet(), contains("c"));
        assertThat(exclusive.size(), is(1));
        assertTrue(exclusive.containsKey("c"));
        assertFalse(exclusive.containsKey("b"));
        assertFalse(exclusive.containsKey("a"));

        // -----------------------------------------------------------------
        // 3. Verify that null keys are handled correctly.
        //    The wrapper should allow a null key, which is masked internally.
        // -----------------------------------------------------------------
        safe.put(null, 0); // insert a null key via the null‑safe wrapper

        // Inclusive from null → should contain the null key and all others.
        ConcurrentNavigableMap<String, Integer> fromNullInc = safe.tailMap(null, true);
        assertThat(fromNullInc.size(), is(4));
        assertTrue(fromNullInc.containsKey(null));
        assertThat(fromNullInc.keySet(), contains(null, "a", "b", "c"));

        // Exclusive from null → should skip the null key but include the rest.
        ConcurrentNavigableMap<String, Integer> fromNullExc = safe.tailMap(null, false);
        assertThat(fromNullExc.size(), is(3));
        assertFalse(fromNullExc.containsKey(null));
        assertThat(fromNullExc.keySet(), contains("a", "b", "c"));
    }
}
