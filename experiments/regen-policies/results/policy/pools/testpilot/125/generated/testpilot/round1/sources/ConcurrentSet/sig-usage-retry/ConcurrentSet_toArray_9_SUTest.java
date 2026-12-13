package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#toArray(Object[])}.
 */
public class ConcurrentSet_toArray_9_SUTest {

    @Test
    public void testToArray() {
        // Prepare a set with known elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1) Exact‑size array – should be filled and returned unchanged
        String[] exact = set.toArray(new String[3]);
        assertEquals(3, exact.length);
        // Order is not guaranteed, so compare as collections after sorting
        String[] expectedElements = {"alpha", "beta", "gamma"};
        Arrays.sort(expectedElements);
        Arrays.sort(exact);
        assertArrayEquals(expectedElements, exact);
        assertSame("When the supplied array is exactly the right size, the same instance must be returned",
                exact, set.toArray(exact));

        // 2) Larger array – should be returned unchanged, extra slots set to null
        String[] larger = new String[5];
        larger[3] = "shouldBeCleared1";
        larger[4] = "shouldBeCleared2";
        String[] resultFromLarger = set.toArray(larger);
        assertSame("When the supplied array is larger than needed, the same instance must be returned",
                larger, resultFromLarger);
        // The first three positions contain the set elements (order irrelevant)
        List<String> firstThree = Arrays.asList(resultFromLarger[0], resultFromLarger[1], resultFromLarger[2]);
        assertTrue("All set elements must appear in the first part of the returned array",
                firstThree.containsAll(set));
        // The remaining slots must be null per Collection contract
        assertNull(resultFromLarger[3]);
        assertNull(resultFromLarger[4]);

        // 3) Smaller array – a new array of the same runtime component type must be created
        String[] smaller = new String[1];
        String[] newArray = set.toArray(smaller);
        assertNotSame("A new array must be created when the supplied one is too small", smaller, newArray);
        assertEquals("The new array must have the exact size of the set", set.size(), newArray.length);
        // Verify contents (order irrelevant)
        List<String> newArrayContents = Arrays.asList(newArray);
        assertTrue("All set elements must be present in the newly created array", newArrayContents.containsAll(set));

        // 4) Null argument – should throw NullPointerException
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when passing null to toArray(T[])");
        } catch (NullPointerException npe) {
            // expected path
        }
    }
}
