package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_SDTest {

    @Test
    public void testToArray() {
        // --------------------------------------------------------------------
        // 1. Basic functionality – elements are returned preserving original case
        // --------------------------------------------------------------------
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");               // duplicate, different case – should be ignored

        assertEquals("Set should contain exactly two distinct elements", 2, set.size());

        String[] exactFit = new String[2];
        String[] result = set.toArray(exactFit);

        // The method should return the same array instance when it fits.
        assertSame("Returned array should be the same instance when it fits", exactFit, result);
        // The array must contain the original‑case strings, order is not guaranteed.
        assertThat("Array should contain both elements preserving case",
                result, Matchers.arrayContainingInAnyOrder("Apple", "banana"));

        // --------------------------------------------------------------------
        // 2. Provided array larger than the set – extra slot(s) must be null
        // --------------------------------------------------------------------
        String[] larger = new String[5];
        String[] largerResult = set.toArray(larger);
        assertSame("Returned array should be the same larger array", larger, largerResult);
        // First two slots contain the elements (order not important)
        assertThat("First part of larger array must contain the set elements",
                new String[]{largerResult[0], largerResult[1]},
                Matchers.arrayContainingInAnyOrder("Apple", "banana"));
        // The element immediately after the last filled slot must be null
        assertNull("Slot after the last element must be null", largerResult[2]);

        // --------------------------------------------------------------------
        // 3. Array of incompatible component type – should throw ArrayStoreException
        // --------------------------------------------------------------------
        Integer[] intArray = new Integer[2];
        try {
            set.toArray(intArray);
            fail("Expected ArrayStoreException when array component type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected path
        }

        // --------------------------------------------------------------------
        // 4. Null array argument – should throw NullPointerException
        // --------------------------------------------------------------------
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when array argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
