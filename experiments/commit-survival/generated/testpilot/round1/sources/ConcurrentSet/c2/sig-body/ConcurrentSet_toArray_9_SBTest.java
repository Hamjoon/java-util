package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#toArray(Object[])}.
 */
public class ConcurrentSet_toArray_9_SBTest {

    @Test
    public void testToArray() {
        // Prepare a set with three elements, including a null value.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add(null);
        set.add("c");

        // 1. Pass an array of length 0 – a new array should be allocated.
        String[] resultZero = set.toArray(new String[0]);
        assertEquals("Array length should match set size", 3, resultZero.length);
        List<String> listZero = Arrays.asList(resultZero);
        assertThat("Contents must match (any order)", listZero,
                Matchers.containsInAnyOrder("a", null, "c"));

        // 2. Pass an array larger than the set – the same array should be returned,
        //    and the element immediately after the last filled slot must be null.
        String[] larger = new String[5];
        String[] resultLarger = set.toArray(larger);
        assertSame("Should return the supplied larger array", larger, resultLarger);
        assertEquals("Returned array should retain its original length", 5, resultLarger.length);
        assertNull("Element after the last populated slot must be null", resultLarger[3]);

        List<String> listLarger = Arrays.asList(Arrays.copyOf(resultLarger, 3));
        assertThat("Contents of the filled portion must match (any order)", listLarger,
                Matchers.containsInAnyOrder("a", null, "c"));

        // 3. Pass an array exactly the size of the set – the same array should be returned.
        String[] exact = new String[3];
        String[] resultExact = set.toArray(exact);
        assertSame("Should return the supplied exact‑size array", exact, resultExact);
        List<String> listExact = Arrays.asList(resultExact);
        assertThat("Contents must match (any order)", listExact,
                Matchers.containsInAnyOrder("a", null, "c"));
    }
}
