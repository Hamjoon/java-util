package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class CaseInsensitiveSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add values that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, should be ignored
        assertEquals("Set should contain only two distinct elements", 2, set.size());

        // 1. Exact‑size array – the same array should be returned
        String[] exact = new String[2];
        String[] retExact = set.toArray(exact);
        assertSame("Returned array must be the same instance when it fits", exact, retExact);
        assertThat("Array contents must match set elements (any order)",
                Arrays.asList(retExact),
                Matchers.containsInAnyOrder("Apple", "banana"));

        // 2. Larger array – the same array is returned and the element after the last is null
        String[] larger = new String[5];
        String[] retLarger = set.toArray(larger);
        assertSame("Returned array must be the same instance when it is larger", larger, retLarger);
        assertThat("First two slots must contain the set elements (any order)",
                Arrays.asList(larger[0], larger[1]),
                Matchers.containsInAnyOrder("Apple", "banana"));
        assertNull("Element following the last populated slot must be null", larger[2]);

        // 3. Smaller array – a new array of the correct size is allocated
        String[] smaller = new String[1];
        String[] retSmaller = set.toArray(smaller);
        assertNotSame("A new array must be created when the supplied one is too small", smaller, retSmaller);
        assertEquals("New array length must equal set size", 2, retSmaller.length);
        assertThat("New array must contain the set elements (any order)",
                Arrays.asList(retSmaller),
                Matchers.containsInAnyOrder("Apple", "banana"));

        // 4. Using a different component type (Object[]) – still works and returns the same array
        Object[] objArray = new Object[2];
        Object[] retObj = set.toArray(objArray);
        assertSame("Returned array must be the same instance for compatible component type", objArray, retObj);
        assertThat("Object array must contain the set elements (any order)",
                Arrays.asList(retObj),
                Matchers.containsInAnyOrder("Apple", "banana"));
    }
}
