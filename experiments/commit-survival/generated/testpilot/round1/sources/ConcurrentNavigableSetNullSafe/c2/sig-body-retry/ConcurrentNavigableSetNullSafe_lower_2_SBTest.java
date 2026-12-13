package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#lower(Object)}.
 * The test verifies correct behavior for normal elements, for {@code null},
 * and for the interaction between {@code null} and non‑null elements.
 *
 * Note: In {@code ConcurrentNavigableSetNullSafe} a {@code null} element is
 * represented internally by a sentinel that is **greater** than any
 * non‑null element. Consequently:
 * <ul>
 *   <li>{@code lower(null)} returns the greatest non‑null element when a
 *       {@code null} element is present, otherwise {@code null}.</li>
 *   <li>{@code lower(x)} for a non‑null {@code x} never returns {@code null}
 *       because of the presence of the sentinel; it returns the greatest
 *       element that is strictly less than {@code x}.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_lower_2_SBTest {

    @Test
    public void testLower() {
        // underlying set that does NOT support nulls
        NavigableSet<String> base = new ConcurrentSkipListSet<>();
        base.add("apple");
        base.add("banana");
        base.add("cherry");

        // wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(base);

        // 1. Normal element: lower of "banana" should be "apple"
        assertEquals("apple", set.lower("banana"));

        // 2. Smallest element: lower of "apple" should be null (nothing smaller)
        assertNull(set.lower("apple"));

        // 3. lower(null) when no null element is present – should be null
        assertNull(set.lower(null));

        // 4. Add a null element (allowed by the null‑safe wrapper)
        assertTrue(set.add(null));

        // After adding null, null becomes the greatest element in the set.
        // lower of "apple" should still be null because there is no element less than "apple".
        assertNull(set.lower("apple"));

        // lower(null) should now be the greatest non‑null element ("cherry")
        assertEquals("cherry", set.lower(null));

        // lower of "banana" should still be "apple" (null is greater than "banana")
        assertEquals("apple", set.lower("banana"));

        // Verify that lower of a value not present works as expected
        // e.g., lower of "blueberry" (between "banana" and "cherry") should be "banana"
        assertEquals("banana", set.lower("blueberry"));
    }
}
