package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_SDUTest {

    @Test
    public void testToArray() {
        // Prepare a case‑insensitive set with two distinct strings (different cases)
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");

        // 1. toArray(T[]) with a zero‑length array – a new array should be allocated
        String[] zeroLength = new String[0];
        String[] resultZero = set.toArray(zeroLength);
        assertNotSame("A new array must be allocated when the supplied array is too small",
                zeroLength, resultZero);
        assertEquals("Result array length must equal set size", 2, resultZero.length);
        assertThat("Result must contain the original elements (case preserved)",
                resultZero, Matchers.arrayContainingInAnyOrder("Apple", "banana"));

        // 2. toArray(T[]) with a larger array – the same array should be returned,
        //    and the element after the last populated slot must be null
        String[] larger = new String[5];
        String[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is large enough, it must be returned",
                larger, resultLarger);
        assertEquals("Returned array must keep its original length", 5, resultLarger.length);
        // first two slots contain the set elements (order not guaranteed)
        assertThat("First part of the larger array must contain the set elements",
                new String[]{resultLarger[0], resultLarger[1]},
                Matchers.arrayContainingInAnyOrder("Apple", "banana"));
        // the slot immediately after the last element must be null
        assertNull("The element following the last populated slot must be null", resultLarger[2]);

        // 3. toArray(T[]) with a null argument – must throw NullPointerException
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. toArray(T[]) with an incompatible array type – must throw ArrayStoreException
        try {
            set.toArray(new Integer[0]);
            fail("Expected ArrayStoreException when array type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected
        }
    }
}
