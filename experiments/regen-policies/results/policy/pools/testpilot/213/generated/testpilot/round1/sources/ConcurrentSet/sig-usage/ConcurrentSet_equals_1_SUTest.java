package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConcurrentSet_equals_1_SUTest {

    @Test
    public void testEquals() {
        // Two ConcurrentSet instances with identical elements (different insertion order)
        ConcurrentSet<String> set1 = new ConcurrentSet<>();
        ConcurrentSet<String> set2 = new ConcurrentSet<>();
        set1.addAll(Arrays.asList("alpha", "beta", "gamma"));
        set2.addAll(Arrays.asList("gamma", "beta", "alpha"));

        // Equality between two ConcurrentSet objects
        assertTrue(set1.equals(set2));
        assertTrue(set2.equals(set1));

        // Equality with a standard HashSet containing the same elements
        Set<String> hashSet = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        assertTrue(set1.equals(hashSet));
        // HashSet's own equals should also consider set1 equal
        assertTrue(hashSet.equals(set1));

        // Inequality when element collections differ
        ConcurrentSet<String> different = new ConcurrentSet<>();
        different.addAll(Arrays.asList("alpha", "beta"));
        assertFalse(set1.equals(different));

        // Equality after mutating the differing set to match
        different.add("gamma");
        assertTrue(set1.equals(different));
        assertEquals(set1.hashCode(), different.hashCode());

        // Null and unrelated type comparisons must be false
        assertFalse(set1.equals(null));
        assertFalse(set1.equals("not a set"));

        // Hamcrest style assertions for readability
        assertThat(set1, is(equalTo(hashSet)));
        assertThat(set1, not(equalTo(Collections.singleton("alpha"))));
    }
}
