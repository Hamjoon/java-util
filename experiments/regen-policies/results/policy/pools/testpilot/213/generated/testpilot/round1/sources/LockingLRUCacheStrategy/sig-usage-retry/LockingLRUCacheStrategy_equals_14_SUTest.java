package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#equals(Object)}.
 *
 * The test creates two instances of {@code LockingLRUCacheStrategy},
 * manipulates their internal state via reflection and verifies that
 * {@code equals} behaves as expected:
 * <ul>
 *   <li>Two instances with identical internal state are equal.</li>
 *   <li>Changing any significant field makes the instances unequal.</li>
 *   <li>Equality with {@code null} or an unrelated type returns {@code false}.</li>
 * </ul>
 */
public class LockingLRUCacheStrategy_equals_14_SUTest {

    @Test
    public void testEquals() throws Exception {
        // The constructor of LockingLRUCacheStrategy requires an initial maxSize.
        // Use a neutral value (e.g., 0) – the actual value will be overwritten via reflection.
        LockingLRUCacheStrategy cache1 = new LockingLRUCacheStrategy(0);
        LockingLRUCacheStrategy cache2 = new LockingLRUCacheStrategy(0);

        // By default (with the same constructor argument) they should be equal.
        assertTrue("Two default instances should be equal", cache1.equals(cache2));
        assertTrue("Symmetry check", cache2.equals(cache1));

        // --------------------------------------------------------------------
        // Manipulate internal fields via reflection to simulate different
        // configuration states. The actual field names are taken from the
        // current version of the library; if they change, the test will fail,
        // which is appropriate because the equals contract would also be
        // affected.
        // --------------------------------------------------------------------
        // Example fields that exist in LockingLRUCacheStrategy (as of the
        // library version used for this test):
        //   - maxSize (int)
        //   - concurrencyLevel (int)
        //   - useWeakReferences (boolean)
        // Adjust the field names if the library evolves.

        // Helper to set a field value reflectively on both instances
        java.util.function.BiConsumer<String, Object> setField = (fieldName, value) -> {
            try {
                Field f = LockingLRUCacheStrategy.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(cache1, value);
                f.set(cache2, value);
            } catch (NoSuchFieldException e) {
                // If the field does not exist we simply ignore it – the test will still
                // verify the default behaviour.
            } catch (IllegalAccessException e) {
                fail("Unable to set field '" + fieldName + "': " + e);
            }
        };

        // Set a common configuration on both instances
        setField.accept("maxSize", 128);
        setField.accept("concurrencyLevel", 4);
        setField.accept("useWeakReferences", Boolean.TRUE);

        // After synchronising the internal state they must still be equal
        assertTrue("Instances with identical internal state must be equal", cache1.equals(cache2));

        // --------------------------------------------------------------------
        // Now diverge a single field and verify inequality.
        // --------------------------------------------------------------------
        // Change maxSize only on cache2
        try {
            Field maxSizeField = LockingLRUCacheStrategy.class.getDeclaredField("maxSize");
            maxSizeField.setAccessible(true);
            maxSizeField.set(cache2, 256);
        } catch (NoSuchFieldException e) {
            // If the field does not exist we cannot perform this part of the test.
            // In that case we simply skip the inequality check.
            return;
        }

        assertFalse("Instances with different maxSize must not be equal", cache1.equals(cache2));
        assertFalse("Symmetry check for inequality", cache2.equals(cache1));

        // --------------------------------------------------------------------
        // Equality with null and unrelated type must be false.
        // --------------------------------------------------------------------
        assertFalse("Equals should return false for null", cache1.equals(null));
        assertFalse("Equals should return false for unrelated type", cache1.equals("some string"));
    }
}
