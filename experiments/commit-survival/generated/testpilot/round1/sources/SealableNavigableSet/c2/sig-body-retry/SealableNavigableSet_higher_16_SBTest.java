package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

/**
 * Test the {@code higher} method of {@link SealableNavigableSet}.
 * <p>
 * The test is written to be compatible with versions of {@code SealableNavigableSet}
 * that may or may not expose a {@code seal()} method. If the method exists it is
 * invoked via reflection; otherwise the test simply verifies the normal behaviour
 * of {@code higher()}.
 * </p>
 */
public class SealableNavigableSet_higher_16_SBTest {

    @Test
    public void testHigher() {
        // Create a SealableNavigableSet with natural ordering.
        // Explicit generic arguments are used to avoid diamond‑operator inference issues.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set.
        set.add(1);
        set.add(3);
        set.add(5);

        // Basic higher() behavior.
        assertEquals(Integer.valueOf(3), set.higher(1));
        assertEquals(Integer.valueOf(5), set.higher(3));
        assertNull(set.higher(5));          // no element greater than 5
        assertNull(set.higher(6));          // element outside the range

        // If the implementation provides a seal() method, invoke it via reflection
        // and verify that higher() continues to work after sealing.
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
            // After sealing, higher() should still return the same results.
            assertEquals(Integer.valueOf(3), set.higher(1));
            assertEquals(Integer.valueOf(5), set.higher(3));
            assertNull(set.higher(5));
        } catch (NoSuchMethodException ignored) {
            // The current version of SealableNavigableSet does not have a seal() method.
            // This is acceptable; the test proceeds without the sealing step.
        } catch (Exception e) {
            fail("Unexpected exception while invoking seal(): " + e);
        }

        // higher(null) should behave like TreeSet – NPE for natural ordering.
        try {
            set.higher(null);
            fail("Expected NullPointerException when calling higher(null)");
        } catch (NullPointerException expected) {
            // Expected path.
        }
    }
}
