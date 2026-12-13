package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#toArray(T[])}.
 */
public class CaseInsensitiveSet_toArray_8_SDTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with differing case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate (case‑insensitive) – should not increase size

        assertEquals("Set should contain only two distinct elements", 2, set.size());

        // 1. toArray with a zero‑length array – should allocate a correctly‑typed array.
        String[] arr = set.toArray(new String[0]);
        assertEquals("Returned array length must match set size", 2, arr.length);
        assertThat("Array must contain the original‑case strings, order not significant",
                Arrays.asList(arr), Matchers.containsInAnyOrder("Hello", "world"));

        // 2. toArray with a larger pre‑allocated array – should reuse the array and null‑terminate.
        String[] larger = new String[5];
        larger[0] = "placeholder";
        String[] result = set.toArray(larger);
        assertSame("Method should return the supplied array when it is large enough", larger, result);

        // Collect the non‑null elements to verify they are the set contents.
        List<String> nonNull = new ArrayList<>();
        for (String s : result) {
            if (s != null) {
                nonNull.add(s);
            }
        }
        assertThat("Non‑null elements must be the set contents (original case)",
                nonNull, Matchers.containsInAnyOrder("Hello", "world"));
        assertNull("First element after the set contents must be null", result[2]);

        // 3. toArray with an incompatible array type – should throw ArrayStoreException.
        try {
            Integer[] intArray = new Integer[2];
            set.toArray(intArray);
            fail("Expected ArrayStoreException when array type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected outcome
        }

        // 4. toArray with a null array – should throw NullPointerException.
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when array argument is null");
        } catch (NullPointerException expected) {
            // expected outcome
        }
    }
}
