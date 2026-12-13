package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_SBDUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, different case – should not increase size

        // 1. toArray(T[]) with a zero‑length array – should return a new array containing the original case
        String[] arrZero = set.toArray(new String[0]);
        assertEquals("Array length must match set size", 2, arrZero.length);
        // The set preserves the case of the first inserted value for each key
        assertThat(arrZero, Matchers.arrayContainingInAnyOrder("Apple", "banana"));

        // 2. toArray(T[]) with a larger pre‑allocated array – the same array should be returned,
        //    populated up to size and the element at index size must be null.
        String[] larger = new String[5];
        // Fill with a sentinel to ensure we can detect the null insertion
        for (int i = 0; i < larger.length; i++) larger[i] = "SENTINEL";
        String[] result = set.toArray(larger);
        assertSame("When the supplied array is large enough, the same instance must be returned", larger, result);
        // Verify the first two entries contain the set elements (order is unspecified)
        assertThat(result, Matchers.arrayContainingInAnyOrder("Apple", "banana", null, "SENTINEL", "SENTINEL"));
        // The element immediately after the last populated slot must be null
        assertNull("Element after the last set element must be null", result[2]);

        // 3. Passing an array of an incompatible type must throw ArrayStoreException
        try {
            Integer[] intArray = new Integer[0];
            // The generic type erasure means the call compiles, but at runtime it should fail
            set.toArray(intArray);
            fail("Expected ArrayStoreException when using an incompatible array type");
        } catch (ArrayStoreException expected) {
            // expected path
        }

        // 4. Passing a null array must throw NullPointerException
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
