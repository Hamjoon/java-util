package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_SBDTest {

    @Test
    public void testToArray() {
        // --------------------------------------------------------------------
        // 1. Basic functionality – elements are returned preserving the case
        //    of the first inserted value and duplicates (case‑insensitive) are
        //    ignored.
        // --------------------------------------------------------------------
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate, should not create a new entry

        // toArray with a zero‑length array – a new array of the correct type is created
        String[] arr = set.toArray(new String[0]);
        assertEquals(2, arr.length);
        // order is not guaranteed, so we use a matcher that ignores ordering
        assertThat(arr, Matchers.arrayContainingInAnyOrder("Hello", "world"));

        // --------------------------------------------------------------------
        // 2. Providing a larger pre‑allocated array – the same array instance
        //    must be returned and the element after the last populated slot
        //    must be set to null.
        // --------------------------------------------------------------------
        String[] larger = new String[5];
        String[] returned = set.toArray(larger);
        assertSame("The supplied array should be returned when it is large enough",
                larger, returned);
        // first two slots contain the set elements (order not important)
        assertThat(new String[]{returned[0], returned[1]},
                Matchers.arrayContainingInAnyOrder("Hello", "world"));
        // remaining slots must be null
        assertNull(returned[2]);
        assertNull(returned[3]);
        assertNull(returned[4]);

        // --------------------------------------------------------------------
        // 3. Passing an array of an incompatible component type must throw
        //    ArrayStoreException.
        // --------------------------------------------------------------------
        try {
            set.toArray(new Integer[0]);
            fail("Expected ArrayStoreException when array component type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected path
        }

        // --------------------------------------------------------------------
        // 4. Passing a null array must throw NullPointerException.
        // --------------------------------------------------------------------
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when the supplied array is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
