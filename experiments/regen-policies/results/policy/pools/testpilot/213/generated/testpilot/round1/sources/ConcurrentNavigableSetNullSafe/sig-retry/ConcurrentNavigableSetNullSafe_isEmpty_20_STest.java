package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_STest {

    @Test
    public void testIsEmpty() {
        // 1. When the wrapped NavigableSet is null the method should treat it as empty.
        // Cast null to Collection<String> to disambiguate the constructor overloads.
        ConcurrentNavigableSetNullSafe<String> nullWrapped =
                new ConcurrentNavigableSetNullSafe<>((Collection<String>) null);
        assertTrue("isEmpty() should return true when the underlying set is null", nullWrapped.isEmpty());

        // 2. When the wrapped NavigableSet contains elements the method should return false.
        NavigableSet<String> realSet = new TreeSet<>();
        realSet.add("element");
        ConcurrentNavigableSetNullSafe<String> nonEmptyWrapped = new ConcurrentNavigableSetNullSafe<>(realSet);
        assertFalse("isEmpty() should return false when the underlying set has elements", nonEmptyWrapped.isEmpty());

        // 3. When the wrapped NavigableSet is an empty collection the method should also return true.
        NavigableSet<String> emptySet = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> emptyWrapped = new ConcurrentNavigableSetNullSafe<>(emptySet);
        assertTrue("isEmpty() should return true when the underlying set is empty", emptyWrapped.isEmpty());
    }
}
