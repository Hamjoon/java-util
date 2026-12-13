package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_SBTest {

    @Test
    public void testIsEmpty() {
        // ----- scenario 1: internal set reports empty -----
        NavigableSet<String> emptySet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> emptyWrapper = new ConcurrentNavigableSetNullSafe<>(emptySet);
        assertTrue("Wrapper should report empty when internal set is empty", emptyWrapper.isEmpty());

        // ----- scenario 2: internal set reports not empty -----
        NavigableSet<String> nonEmptySet = new ConcurrentSkipListSet<>();
        nonEmptySet.add("element");
        ConcurrentNavigableSetNullSafe<String> nonEmptyWrapper = new ConcurrentNavigableSetNullSafe<>(nonEmptySet);
        assertFalse("Wrapper should report not empty when internal set is not empty", nonEmptyWrapper.isEmpty());
    }
}
