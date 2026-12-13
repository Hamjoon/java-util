package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConcurrentSet_toArray_9_SBTest {

    private static <T> void assertArrayContainsAll(T[] actual, T... expected) {
        // Convert both to sets to ignore order and allow null values.
        Set<T> actualSet = new HashSet<>(Arrays.asList(actual));
        Set<T> expectedSet = new HashSet<>(Arrays.asList(expected));
        assertEquals("Array does not contain the expected elements (order ignored)", expectedSet, actualSet);
    }

    @Test
    public void testToArray() {
        // Create a set and add elements, including a null value.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add(null);
        set.add("b");

        // 1. Pass a zero‑length array – a new array of the correct size must be created.
        String[] zeroLength = new String[0];
        String[] resultFromZero = set.toArray(zeroLength);
        assertNotSame("A new array should be allocated when the supplied array is too small",
                zeroLength, resultFromZero);
        assertEquals("Result array should have exactly three elements", 3, resultFromZero.length);
        assertArrayContainsAll(resultFromZero, "a", null, "b");

        // 2. Pass an array larger than the set – the same array should be returned,
        //    the element immediately after the last filled slot must be set to null.
        String[] larger = new String[5];
        // Fill with a sentinel value to ensure we can detect unchanged slots.
        for (int i = 0; i < larger.length; i++) larger[i] = "UNCHANGED";
        String[] resultFromLarger = set.toArray(larger);
        assertSame("When the supplied array is large enough, the same instance must be returned",
                larger, resultFromLarger);
        // The first three positions contain the set elements (order not guaranteed).
        assertArrayContainsAll(resultFromLarger, "a", null, "b");
        // The slot right after the last element must be null.
        assertNull("Slot after the last element must be null", resultFromLarger[3]);
        // The remaining slots should stay unchanged (the implementation does not clear them).
        assertEquals("Remaining slots should retain their original value", "UNCHANGED", resultFromLarger[4]);
    }
}
