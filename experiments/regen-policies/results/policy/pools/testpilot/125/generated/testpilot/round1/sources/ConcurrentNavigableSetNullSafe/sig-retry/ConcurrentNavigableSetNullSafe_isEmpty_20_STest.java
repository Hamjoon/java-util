package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_STest {

    @Test
    public void testIsEmpty() {
        // 1. Underlying set is null -> should be considered empty
        // Cast null to Collection to disambiguate the constructor call.
        ConcurrentNavigableSetNullSafe<String> nullSetWrapper =
                new ConcurrentNavigableSetNullSafe<>((java.util.Collection<String>) null);
        assertTrue("Wrapper with null backing set should be empty", nullSetWrapper.isEmpty());

        // 2. Underlying set is an empty ConcurrentSkipListSet -> should be empty
        NavigableSet<String> emptySet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> emptySetWrapper = new ConcurrentNavigableSetNullSafe<>(emptySet);
        assertTrue("Wrapper with an empty backing set should be empty", emptySetWrapper.isEmpty());

        // 3. Underlying set contains an element -> should not be empty
        NavigableSet<String> nonEmptySet = new ConcurrentSkipListSet<>();
        nonEmptySet.add("element");
        ConcurrentNavigableSetNullSafe<String> nonEmptySetWrapper = new ConcurrentNavigableSetNullSafe<>(nonEmptySet);
        assertFalse("Wrapper with a non‑empty backing set should not be empty", nonEmptySetWrapper.isEmpty());
    }
}
