package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class SealableNavigableSet_toArray_12_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableNavigableSet backed by a TreeSet (sorted order)
        SealableNavigableSet<String> set = new SealableNavigableSet<String>(new TreeSet<String>());
        set.add("c");
        set.add("a");
        set.add("b");

        // 1) Pass a zero‑length array – a new correctly‑sized array should be returned
        String[] zeroLen = set.toArray(new String[0]);
        assertArrayEquals(new String[]{"a", "b", "c"}, zeroLen);

        // 2) Pass a larger array – the method should fill the first elements,
        //    set the element after the last to null, and return the same array instance
        String[] larger = new String[5];
        larger[3] = "placeholder"; // ensure the method overwrites this position
        String[] returned = set.toArray(larger);
        assertSame("Returned array should be the same instance when it is large enough", larger, returned);
        assertEquals("Returned array length must remain unchanged", 5, returned.length);
        assertArrayEquals(new String[]{"a", "b", "c", null, null}, returned);

        // 3) Passing an array of an incompatible type must throw ArrayStoreException
        try {
            set.toArray(new Integer[0]);
            fail("Expected ArrayStoreException when array component type is incompatible");
        } catch (ArrayStoreException expected) {
            // expected outcome
        }
    }
}
