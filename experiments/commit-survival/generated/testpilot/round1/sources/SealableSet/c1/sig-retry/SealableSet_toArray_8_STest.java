package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;

public class SealableSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a SealableSet and populate it
        SealableSet set = new SealableSet();               // raw type usage to avoid generic inference issue
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. toArray with a zero‑length array – a new array should be created
        String[] zeroLen = set.toArray(new String[0]);
        assertEquals("Array length should match set size", 3, zeroLen.length);
        assertThat("Array should contain exactly the set elements (any order)",
                Arrays.asList(zeroLen), containsInAnyOrder("alpha", "beta", "gamma"));

        // 2. toArray with a larger pre‑allocated array – the same array should be returned
        String[] larger = new String[5];
        Arrays.fill(larger, "placeholder");
        String[] returned = set.toArray(larger);
        assertSame("Returned array should be the same instance when it is large enough", larger, returned);
        // first three positions hold the set elements (order not guaranteed)
        assertThat("First three slots should contain the set elements",
                Arrays.asList(returned[0], returned[1], returned[2]),
                containsInAnyOrder("alpha", "beta", "gamma"));
        // the element immediately after the last should be null
        assertNull("Slot after the last element must be null", returned[3]);
        // remaining slots stay unchanged
        assertEquals("Remaining slots should retain their original value",
                "placeholder", returned[4]);

        // 3. toArray with an Object[] – should work and return an Object[] of correct size
        Object[] objArray = set.toArray(new Object[0]);
        assertEquals("Object array length should match set size", 3, objArray.length);
        assertThat("Object array should contain the set elements",
                Arrays.asList(objArray), containsInAnyOrder("alpha", "beta", "gamma"));

        // 4. toArray with an incompatible array type – should throw ArrayStoreException
        try {
            Integer[] intArray = set.toArray(new Integer[0]);
            fail("Expected ArrayStoreException when using an incompatible array type");
        } catch (ArrayStoreException expected) {
            // Expected exception
        }
    }
}
