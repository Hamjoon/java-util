package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;
import java.util.Arrays;
import org.hamcrest.Matchers;

/**
 * Tests for {@link SealableNavigableSet#pollLast()}.
 */
public class SealableNavigableSet_pollLast_33_SBTest {

    @Test
    public void testPollLast() throws Exception {
        // ----- set up an unsealed SealableNavigableSet with known elements -----
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3));
        // Explicit generic type arguments are required for the constructor
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // pollLast should return the highest element and remove it from the set
        Integer last = set.pollLast();
        assertEquals(Integer.valueOf(3), last);
        assertFalse("Element 3 should have been removed", set.contains(3));
        assertEquals(2, set.size());

        // ----- seal the set and verify that pollLast now fails -----
        // Use reflection to call seal() so the test compiles even if the method
        // is not directly visible in the compiled version of SealableNavigableSet.
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException e) {
            fail("SealableNavigableSet does not have a seal() method");
        }

        try {
            set.pollLast();
            fail("Expected an IllegalStateException when calling pollLast on a sealed set");
        } catch (IllegalStateException e) {
            // expected – the set is sealed
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }
    }
}
