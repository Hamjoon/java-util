package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#remove(Object)}.
 */
public class SealableNavigableSet_remove_29_STest {

    @Test
    public void testRemove() {
        // --------------------------------------------------------------------
        // 1. Normal removal when the set is mutable
        // --------------------------------------------------------------------
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(
                new TreeSet<Integer>(Arrays.asList(1, 2, 3)));

        // element is present before removal
        assertTrue(set.contains(2));

        // remove returns true and the element disappears
        boolean removed = set.remove(2);
        assertTrue("remove should return true for an existing element", removed);
        assertFalse("element should no longer be present after removal", set.contains(2));

        // removing a non‑existent element returns false
        assertFalse("remove should return false when the element is absent", set.remove(99));

        // --------------------------------------------------------------------
        // 2. Removal after the set has been sealed (should fail)
        // --------------------------------------------------------------------
        // The sealing API has changed across versions.  We try the most common
        // signatures via reflection so the test compiles against any recent
        // version of the library.
        try {
            // Preferred: an instance method called seal()
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException e) {
            // Fallback: an instance method called sealed() that returns a sealed view
            try {
                java.lang.reflect.Method sealedMethod = set.getClass().getMethod("sealed");
                @SuppressWarnings("unchecked")
                SealableNavigableSet<Integer> sealed = (SealableNavigableSet<Integer>) sealedMethod.invoke(set);
                set = sealed;
            } catch (NoSuchMethodException ex) {
                // Fallback: a static factory method sealed(NavigableSet) returning a sealed set
                try {
                    java.lang.reflect.Method staticSealed = set.getClass()
                            .getMethod("sealed", java.util.NavigableSet.class);
                    @SuppressWarnings("unchecked")
                    SealableNavigableSet<Integer> sealed = (SealableNavigableSet<Integer>)
                            staticSealed.invoke(null, set);
                    set = sealed;
                } catch (Exception exc) {
                    fail("Unable to seal the set – no known sealing method found: " + exc);
                }
            } catch (Exception ex) {
                fail("Error invoking sealed() method: " + ex);
            }
        } catch (Exception e) {
            fail("Error invoking seal() method: " + e);
        }

        // After sealing, any attempt to modify the set must fail.
        try {
            set.remove(1);
            fail("Expected an exception when removing from a sealed set");
        } catch (IllegalStateException | UnsupportedOperationException e) {
            // expected – verify the message contains something indicative
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }

        // The set must still contain the element that we attempted to remove
        assertTrue("sealed set must retain its elements", set.contains(1));
    }
}
