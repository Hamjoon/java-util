package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class CollectionUtilities_listOf_4_SBDTest {

    @Test
    public void testListOf() {
        // 1. Null var‑args should yield an empty, unmodifiable list
        List<String> nullList = CollectionUtilities.listOf((String[]) null);
        assertNotNull("Result must not be null", nullList);
        assertTrue("List should be empty for null input", nullList.isEmpty());
        try {
            nullList.add("shouldFail");
            fail("Expected UnsupportedOperationException when adding to nullList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. Empty array should also yield an empty, unmodifiable list
        List<Integer> emptyList = CollectionUtilities.listOf(new Integer[0]);
        assertNotNull("Result must not be null", emptyList);
        assertTrue("List should be empty for empty array", emptyList.isEmpty());
        try {
            emptyList.add(42);
            fail("Expected UnsupportedOperationException when adding to emptyList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 3. Normal usage – elements are copied, order is preserved, list is unmodifiable
        String first = "first";
        String second = "second";
        List<String> list = CollectionUtilities.listOf(first, second);
        assertEquals("List should contain exactly 2 elements", 2, list.size());
        assertEquals("First element should match", first, list.get(0));
        assertEquals("Second element should match", second, list.get(1));
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 4. Modifications to the original array after the call must not affect the returned list
        String[] source = new String[] { "alpha", "beta" };
        List<String> listFromArray = CollectionUtilities.listOf(source);
        // mutate the source array
        source[0] = "changed";
        // the list must still hold the original value
        assertEquals("List must be independent of source array", "alpha", listFromArray.get(0));
        assertEquals("Second element must remain unchanged", "beta", listFromArray.get(1));
    }
}
