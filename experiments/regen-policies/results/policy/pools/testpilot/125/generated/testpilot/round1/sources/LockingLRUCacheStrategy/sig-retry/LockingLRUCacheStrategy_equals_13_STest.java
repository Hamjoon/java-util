package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link LockingLRUCacheStrategy#equals(Object)}.
 */
public class LockingLRUCacheStrategy_equals_13_STest {

    @Test
    public void testEquals() throws Exception {
        // The strategy requires an initial capacity (or max size) argument.
        // Use a modest value that is safe for the test environment.
        LockingLRUCacheStrategy a = new LockingLRUCacheStrategy(16);
        LockingLRUCacheStrategy b = new LockingLRUCacheStrategy(16);

        // Reflexivity
        assertTrue("Object must be equal to itself", a.equals(a));

        // Null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // Different type comparison
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));

        // Equality of two default‑constructed instances
        assertTrue("Two default instances should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // Find a non‑static int field to perturb – this works even if the internal
        // implementation changes (as long as there is at least one int field).
        Field intField = null;
        for (Field f : LockingLRUCacheStrategy.class.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && f.getType() == int.class) {
                intField = f;
                break;
            }
        }
        assertNotNull("Expected at least one non‑static int field in LockingLRUCacheStrategy", intField);
        intField.setAccessible(true);

        // Store original value, then change it in 'b' to make the objects differ.
        int original = (int) intField.get(a);
        intField.set(b, original + 1);

        // Now the two instances should no longer be equal.
        assertFalse("Instances with different internal int field must not be equal", a.equals(b));
        assertFalse("Symmetry after mutation", b.equals(a));

        // Restore the original value and verify equality again.
        intField.set(b, original);
        assertTrue("After restoring the field, instances must be equal again", a.equals(b));
    }
}
