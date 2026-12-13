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
        // ----- 1. Normal (non‑null) underlying map ---------------------------------
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");

        // Explicit generic type arguments are required for the wrapper's constructor
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // inclusive = true : should contain the key itself and all higher keys
        ConcurrentNavigableMap<Integer, String> inclusive = safe.tailMap(2, true);
        assertThat(inclusive, Matchers.instanceOf(ConcurrentNavigableMap.class));
        assertThat(inclusive.size(), Matchers.is(2));
        assertThat(inclusive.keySet(), Matchers.contains(2, 3));
        assertThat(inclusive.get(2), Matchers.is("two"));
        assertThat(inclusive.get(3), Matchers.is("three"));

        // inclusive = false : should start *after* the supplied key
        ConcurrentNavigableMap<Integer, String> exclusive = safe.tailMap(2, false);
        assertThat(exclusive, Matchers.instanceOf(ConcurrentNavigableMap.class));
        assertThat(exclusive.size(), Matchers.is(1));
        assertThat(exclusive.keySet(), Matchers.contains(3));
        assertThat(exclusive.get(3), Matchers.is("three"));

        // ----- 2. Underlying map is null (null‑safe behaviour) -----------------------
        // Explicit generic type arguments are also required here
        ConcurrentNavigableMapNullSafe<Integer, String> nullSafe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);

        // The contract of the null‑safe wrapper is to return an *empty* map rather than NPE.
        ConcurrentNavigableMap<Integer, String> nullResult = nullSafe.tailMap(1, true);
        assertNotNull("tailMap should never return null", nullResult);
        assertTrue("tailMap on a null underlying map must be empty", nullResult.isEmpty());

        // Verify that the returned map is still a ConcurrentNavigableMap (even if empty)
        assertThat(nullResult, Matchers.instanceOf(ConcurrentNavigableMap.class));
    }
}
