package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

public class CompactSet_toArray_12_SUTest {

    @Test
    public void testToArray() {
        // 1. Empty set should return an empty array
        CompactSet<String> emptySet = new CompactSet<>();
        Object[] emptyArray = emptySet.toArray();
        assertEquals("Empty set should produce empty array", 0, emptyArray.length);

        // 2. Populate set with known elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 3. toArray should contain exactly the added elements (order not guaranteed)
        Object[] array = set.toArray();
        assertEquals("Array length should match set size", 3, array.length);
        List<Object> asList = Arrays.asList(array);
        assertThat("Array should contain all set elements", asList,
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 4. Subsequent calls must return a new array instance (defensive copy)
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray should return a new array instance", array, secondArray);
        // The contents must still match
        assertThat("Second array should contain the same elements", Arrays.asList(secondArray),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 5. Modifying the returned array must not affect the original set
        array[0] = "modified";
        assertTrue("Set should still contain original element 'alpha' after array mutation",
                set.contains("alpha"));
        assertFalse("Set should not contain the mutated value 'modified'",
                set.contains("modified"));
    }
}
