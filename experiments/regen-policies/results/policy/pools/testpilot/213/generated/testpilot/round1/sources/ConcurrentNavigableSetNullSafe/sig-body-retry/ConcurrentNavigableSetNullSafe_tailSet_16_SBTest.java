package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;

/**
 * Tests the {@code tailSet(E)} method of {@link ConcurrentNavigableSetNullSafe}.
 * The method is expected to delegate to {@code tailSet(E, true)} and to
 * propagate a {@code NullPointerException} when a {@code null} argument is supplied.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_16_SBTest {

    @Test
    public void testTailSet() {
        // ------------------------------------------------------------
        // 1. Verify delegation to tailSet(E, true) for a non‑null key.
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<String> spySet =
                (ConcurrentNavigableSetNullSafe<String>) Mockito.mock(
                        ConcurrentNavigableSetNullSafe.class,
                        Mockito.CALLS_REAL_METHODS);

        // Expected result that the delegated method should return.
        NavigableSet<String> expected = new TreeSet<>(Arrays.asList("b", "c", "d"));

        // Stub the overloaded method so we can verify the delegation.
        Mockito.when(spySet.tailSet("b", true)).thenReturn(expected);

        // Call the method under test.
        NavigableSet<String> actual = spySet.tailSet("b");

        // The returned set must be exactly the stubbed one.
        assertSame("tailSet should delegate to tailSet(E, true) and return its result",
                expected, actual);

        // Verify that the overloaded method was indeed invoked.
        Mockito.verify(spySet).tailSet("b", true);

        // ------------------------------------------------------------
        // 2. Verify that a null argument results in NPE (as per NavigableSet contract).
        // ------------------------------------------------------------
        try {
            spySet.tailSet(null);
            fail("Calling tailSet(null) should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected behaviour.
        }
    }
}
