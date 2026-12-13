package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.NavigableSet;
import java.util.Collection;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_STest {

    @Test
    public void testIsEmpty() {
        // 1. Underlying set is null → should be reported as empty
        // Cast null to Collection to disambiguate the constructor call.
        ConcurrentNavigableSetNullSafe<String> nullSafeNull =
                new ConcurrentNavigableSetNullSafe<>((Collection<String>) null);
        assertTrue("isEmpty() should return true when the wrapped set is null",
                nullSafeNull.isEmpty());

        // 2. Underlying set is an empty NavigableSet → should be reported as empty
        NavigableSet<String> emptySet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> nullSafeEmpty =
                new ConcurrentNavigableSetNullSafe<>(emptySet);
        assertTrue("isEmpty() should return true for an empty wrapped set",
                nullSafeEmpty.isEmpty());

        // 3. Underlying set contains an element → should be reported as non‑empty
        NavigableSet<String> populatedSet = new ConcurrentSkipListSet<>();
        populatedSet.add("element");
        ConcurrentNavigableSetNullSafe<String> nullSafePopulated =
                new ConcurrentNavigableSetNullSafe<>(populatedSet);
        assertFalse("isEmpty() should return false when the wrapped set contains elements",
                nullSafePopulated.isEmpty());
    }
}
