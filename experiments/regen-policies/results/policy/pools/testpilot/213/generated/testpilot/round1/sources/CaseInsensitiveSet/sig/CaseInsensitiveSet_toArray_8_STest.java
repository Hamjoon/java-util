package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with mixed case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("two");
        set.add("THREE");

        // 1. When the supplied array is larger than the set, the method must
        //    fill the first part with the elements (order is not guaranteed),
        //    set the element after the last to null and return the same array.
        String[] largerArray = new String[5];
        String[] resultLarge = set.toArray(largerArray);
        assertSame("Returned array should be the same instance when it is large enough",
                largerArray, resultLarge);
        // Verify the first three positions contain the set elements (any order)
        assertThat("Array should contain exactly the set elements",
                java.util.Arrays.asList(resultLarge[0], resultLarge[1], resultLarge[2]),
                containsInAnyOrder("One", "two", "THREE"));
        // The remaining positions must be null per the Collection contract
        assertNull("Element after the last populated slot must be null", resultLarge[3]);
        assertNull("Trailing element must be null", resultLarge[4]);

        // 2. When the supplied array is exactly the size of the set, the method
        //    must return the same array instance populated with the elements.
        String[] exactArray = new String[3];
        String[] resultExact = set.toArray(exactArray);
        assertSame("Returned array should be the same instance when it exactly fits",
                exactArray, resultExact);
        assertThat("Exact‑size array should contain exactly the set elements",
                java.util.Arrays.asList(resultExact),
                containsInAnyOrder("One", "two", "THREE"));

        // 3. When the supplied array is smaller than the set, a new array of the
        //    same runtime type must be created and returned.
        String[] smallArray = new String[1];
        String[] resultSmall = set.toArray(smallArray);
        assertNotSame("A new array should be created when the supplied one is too small",
                smallArray, resultSmall);
        assertEquals("New array should have the same length as the set",
                3, resultSmall.length);
        assertThat("Newly created array should contain exactly the set elements",
                java.util.Arrays.asList(resultSmall),
                containsInAnyOrder("One", "two", "THREE"));
    }
}
