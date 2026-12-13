package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a ConcurrentSet and populate it with distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // First call to toArray()
        Object[] firstArray = set.toArray();
        assertEquals("Array length should match set size", 3, firstArray.length);
        // Verify that the array contains exactly the elements added, order is not important
        assertThat(firstArray, arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Second call should return a different array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray() must return a new array instance", firstArray, secondArray);
        assertThat(secondArray, arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Mutate the set after the first two arrays have been captured
        set.remove("beta");

        // The previously captured arrays must remain unchanged
        assertThat(firstArray, arrayContainingInAnyOrder("alpha", "beta", "gamma"));
        assertThat(secondArray, arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // A new array after mutation should reflect the current state of the set
        Object[] thirdArray = set.toArray();
        assertEquals("Array length should reflect the new set size", 2, thirdArray.length);
        assertThat(thirdArray, arrayContainingInAnyOrder("alpha", "gamma"));
    }
}
