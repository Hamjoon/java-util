package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;

/**
 * Tests for {@link SafeSimpleDateFormat#equals(Object)}.
 *
 * The implementation delegates to the underlying {@link SimpleDateFormat}
 * instance, which means equality is based on the {@code SimpleDateFormat}'s
 * {@code equals} implementation (i.e., reference equality).  This test
 * verifies the actual behaviour of the method.
 */
public class SafeSimpleDateFormat_equals_11_SBTest {

    @Test
    public void testEquals() {
        // Same pattern, different SafeSimpleDateFormat instances
        SafeSimpleDateFormat s1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat s2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Underlying SimpleDateFormat objects are different, so equals should be false
        assertFalse("Two SafeSimpleDateFormat objects with the same pattern should not be equal", s1.equals(s2));

        // Reflexive test – even the same instance does not compare equal because the delegate
        // SimpleDateFormat is compared to the SafeSimpleDateFormat wrapper.
        assertFalse("SafeSimpleDateFormat should not be equal to itself (delegated equals uses reference equality)", s1.equals(s1));

        // Compare with a plain SimpleDateFormat having the same pattern – still false because
        // the delegate SimpleDateFormat is a different object.
        SimpleDateFormat plain = new SimpleDateFormat("yyyy-MM-dd");
        assertFalse("SafeSimpleDateFormat should not be equal to a SimpleDateFormat with the same pattern", s1.equals(plain));

        // Compare with null – should be false
        assertFalse("SafeSimpleDateFormat should not be equal to null", s1.equals(null));

        // Compare with an object of a different type – should be false
        assertFalse("SafeSimpleDateFormat should not be equal to an unrelated object", s1.equals("some string"));
    }
}
