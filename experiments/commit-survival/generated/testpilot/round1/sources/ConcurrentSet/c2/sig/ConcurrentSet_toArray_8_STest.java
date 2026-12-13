package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // First snapshot
        Object[] snapshot1 = set.toArray();
        assertNotNull(snapshot1);
        assertEquals(3, snapshot1.length);
        // Order is not guaranteed – verify contents only
        assertThat(snapshot1, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Ensure a new array is returned on each call
        Object[] snapshot2 = set.toArray();
        assertNotSame(snapshot1, snapshot2);
        assertEquals(3, snapshot2.length);
        assertThat(snapshot2, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Modify the set after taking the first snapshot
        set.add("delta");

        // New snapshot reflects the change
        Object[] snapshot3 = set.toArray();
        assertEquals(4, snapshot3.length);
        assertThat(snapshot3, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma", "delta"));

        // The earlier snapshot remains unchanged
        assertEquals(3, snapshot1.length);
        assertThat(snapshot1, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));
    }
}
