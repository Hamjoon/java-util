package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSet_toArray_8_SBDUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, should be ignored

        // Verify logical size and that original case is preserved
        assertEquals(2, set.size());
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("banana"));
        assertTrue(set.contains("APPLE")); // contains works case‑insensitively

        // 1. toArray(T[]) with an array that is too small – a new array should be allocated
        String[] small = new String[0];
        String[] resultSmall = set.toArray(small);
        assertThat(resultSmall, arrayContainingInAnyOrder("Apple", "banana"));
        assertEquals(2, resultSmall.length);
        // the returned array must be a new instance (not the same as the supplied one)
        assertNotSame(small, resultSmall);

        // 2. toArray(T[]) with a larger pre‑allocated array – the same array should be returned,
        //    elements placed at the front and a null terminator after the last element
        String[] large = new String[5];
        // fill with a sentinel value to ensure we can detect the null terminator
        java.util.Arrays.fill(large, "sentinel");
        String[] resultLarge = set.toArray(large);
        assertSame(large, resultLarge);
        // first two slots contain the set elements (order not guaranteed)
        assertThat(java.util.Arrays.asList(resultLarge[0], resultLarge[1]),
                containsInAnyOrder("Apple", "banana"));
        // third slot must be null per Collection.toArray contract
        assertNull(resultLarge[2]);
        // remaining slots stay unchanged (still "sentinel")
        assertEquals("sentinel", resultLarge[3]);
        assertEquals("sentinel", resultLarge[4]);

        // 3. toArray(T[]) with an incompatible array type – should throw ArrayStoreException
        Integer[] intArray = new Integer[0];
        try {
            set.toArray(intArray);
            fail("Expected ArrayStoreException when array type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected path
        }

        // 4. toArray(T[]) with a null argument – should throw NullPointerException
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when array argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
