package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSet_toArray_8_SBDTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with mixed case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");
        // Adding a duplicate with different case must not increase the size.
        set.add("apple");
        assertEquals(3, set.size());

        // 1. Supplying a correctly‑sized array – the same array should be returned.
        String[] exact = new String[3];
        String[] returnedExact = set.toArray(exact);
        assertSame("When the supplied array is large enough the same instance must be returned",
                exact, returnedExact);
        // The array must contain the original‑case strings, order is not defined.
        assertThat(java.util.Arrays.asList(returnedExact),
                containsInAnyOrder("Apple", "banana", "Cherry"));

        // 2. Supplying a too‑small array – a new array of the proper size must be created.
        String[] tooSmall = new String[2];
        String[] returnedNew = set.toArray(tooSmall);
        assertNotSame("A new array must be allocated when the supplied one is too small",
                tooSmall, returnedNew);
        assertEquals("The new array must have the exact size of the set", 3, returnedNew.length);
        assertThat(java.util.Arrays.asList(returnedNew),
                containsInAnyOrder("Apple", "banana", "Cherry"));

        // 3. Supplying an array of an incompatible type must throw ArrayStoreException.
        Integer[] intArray = new Integer[3];
        try {
            //noinspection unchecked
            set.toArray(intArray);
            fail("Expected ArrayStoreException when the target array type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected
        }

        // 4. Supplying a null array must throw NullPointerException.
        try {
            // Cast null to the expected array type to avoid overload ambiguity.
            set.toArray((String[]) null);
            fail("Expected NullPointerException when the target array is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
