package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

public class CompactSet_toArray_13_SBUTest {

    @Test
    public void testToArray() {
        // Prepare a CompactSet with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // 1. Pass an empty array – a new array of exact size should be returned
        String[] empty = set.toArray(new String[0]);
        assertEquals(3, empty.length);
        List<String> emptyList = Arrays.asList(empty);
        assertThat(emptyList, Matchers.containsInAnyOrder("a", "b", "c"));

        // 2. Pass an array whose size exactly matches the set size – the same array should be returned
        String[] exact = new String[3];
        String[] exactResult = set.toArray(exact);
        assertSame("Should return the supplied array when it fits exactly", exact, exactResult);
        List<String> exactList = Arrays.asList(exactResult);
        assertThat(exactList, Matchers.containsInAnyOrder("a", "b", "c"));

        // 3. Pass a larger array – the same array should be returned, extra element set to null
        String[] larger = new String[5];
        larger[3] = "x"; // pre‑populate to ensure it gets cleared
        larger[4] = "y";
        String[] largerResult = set.toArray(larger);
        assertSame("Should return the supplied larger array", larger, largerResult);
        List<String> firstThree = Arrays.asList(larger).subList(0, 3);
        assertThat(firstThree, Matchers.containsInAnyOrder("a", "b", "c"));
        assertNull("Element after the last should be null per Collection.toArray contract", larger[3]);

        // 4. Pass a smaller array – a new array of the correct size should be created
        String[] smaller = new String[2];
        String[] smallerResult = set.toArray(smaller);
        assertNotSame("Should not reuse the supplied array when it is too small", smaller, smallerResult);
        assertEquals(3, smallerResult.length);
        List<String> smallerList = Arrays.asList(smallerResult);
        assertThat(smallerList, Matchers.containsInAnyOrder("a", "b", "c"));
    }
}
