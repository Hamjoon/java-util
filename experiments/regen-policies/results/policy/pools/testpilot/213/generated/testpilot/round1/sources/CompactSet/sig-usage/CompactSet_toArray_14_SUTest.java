package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class CompactSet_toArray_14_SUTest {

    @Test
    public void testToArray() {
        // Arrange – create a CompactSet with a known ordering
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act – request an array that is exactly the right size
        String[] exactSize = new String[3];
        String[] returnedExact = set.toArray(exactSize);

        // Assert – the same array instance is returned and it contains all elements
        assertSame("When the supplied array is large enough, the same instance must be returned",
                exactSize, returnedExact);
        String[] expected = {"alpha", "beta", "gamma"};
        // CompactSet does not guarantee ordering, so compare after sorting
        String[] sortedReturned = returnedExact.clone();
        Arrays.sort(sortedReturned);
        Arrays.sort(expected);
        assertArrayEquals("Array contents must match the set elements", expected, sortedReturned);

        // Act – request an array that is too small
        String[] tooSmall = new String[1];
        String[] returnedNew = set.toArray(tooSmall);

        // Assert – a new array is created, its length matches the set size, and it contains the elements
        assertNotSame("When the supplied array is too small, a new array must be created",
                tooSmall, returnedNew);
        assertEquals("New array length must equal the set size", set.size(), returnedNew.length);
        String[] sortedReturnedNew = returnedNew.clone();
        Arrays.sort(sortedReturnedNew);
        assertArrayEquals("New array must contain the same elements as the set",
                expected, sortedReturnedNew);
    }
}
