package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class CollectionUtilities_listOf_4_SBTest {

    @Test
    public void testListOf() {
        // 1. Null var‑args should yield an empty, unmodifiable list
        List<String> nullList = CollectionUtilities.listOf((String[]) null);
        assertTrue("List from null should be empty", nullList.isEmpty());
        try {
            nullList.add("shouldFail");
            fail("List from null must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. Empty array should also yield an empty, unmodifiable list
        List<Integer> emptyList = CollectionUtilities.listOf(new Integer[0]);
        assertTrue("List from empty array should be empty", emptyList.isEmpty());
        try {
            emptyList.remove(0);
            fail("Empty list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 3. Non‑empty var‑args should produce a list containing the same elements in order
        String first = "first";
        String second = "second";
        List<String> populated = CollectionUtilities.listOf(first, second);
        assertThat("List should contain the supplied elements in order",
                populated, Matchers.contains(first, second));
        assertEquals("List size should match number of supplied items", 2, populated.size());

        // 4. The returned list must be immutable
        try {
            populated.set(0, "changed");
            fail("Returned list must be unmodifiable (set)");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        try {
            populated.add("extra");
            fail("Returned list must be unmodifiable (add)");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 5. Modifying the original array after the call must not affect the returned list
        String[] source = new String[] { "alpha", "beta" };
        List<String> fromArray = CollectionUtilities.listOf(source);
        source[0] = "gamma"; // mutate source
        assertThat("Returned list must be a copy, not a view",
                fromArray, Matchers.contains("alpha", "beta"));
    }
}
