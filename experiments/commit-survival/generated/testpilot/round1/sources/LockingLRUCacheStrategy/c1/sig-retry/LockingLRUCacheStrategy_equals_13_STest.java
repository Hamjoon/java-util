package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_equals_13_STest {

    @Test
    public void testEquals() {
        try {
            // -----------------------------------------------------------------
            // Create two fresh instances using the (int maxSize) constructor.
            // The constructor is package‑private, so we obtain it via reflection.
            // -----------------------------------------------------------------
            Constructor<LockingLRUCacheStrategy> ctor =
                    LockingLRUCacheStrategy.class.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            LockingLRUCacheStrategy a = ctor.newInstance(5);
            LockingLRUCacheStrategy b = ctor.newInstance(5);

            // -----------------------------------------------------------------
            // Access the private fields that participate in equals()
            // -----------------------------------------------------------------
            Field maxSizeField = LockingLRUCacheStrategy.class.getDeclaredField("maxSize");
            maxSizeField.setAccessible(true);
            Field mapField = LockingLRUCacheStrategy.class.getDeclaredField("map");
            mapField.setAccessible(true);

            // -----------------------------------------------------------------
            // Initialise both objects with the same map content
            // -----------------------------------------------------------------
            @SuppressWarnings("unchecked")
            ConcurrentHashMapNullSafe<Object, Object> mapA =
                    (ConcurrentHashMapNullSafe<Object, Object>) mapField.get(a);
            @SuppressWarnings("unchecked")
            ConcurrentHashMapNullSafe<Object, Object> mapB =
                    (ConcurrentHashMapNullSafe<Object, Object>) mapField.get(b);

            mapA.put("key1", "value1");
            mapB.put("key1", "value1");

            // -----------------------------------------------------------------
            // Objects with identical internal state must be equal (both ways)
            // -----------------------------------------------------------------
            assertTrue("Objects with same maxSize and same map entries should be equal", a.equals(b));
            assertTrue("Symmetry: b should equal a", b.equals(a));

            // -----------------------------------------------------------------
            // Changing maxSize makes them unequal
            // -----------------------------------------------------------------
            maxSizeField.setInt(b, 9);
            assertFalse("Different maxSize values must break equality", a.equals(b));

            // -----------------------------------------------------------------
            // Restore maxSize, then diverge the map content – should be unequal
            // -----------------------------------------------------------------
            maxSizeField.setInt(b, 5);
            mapB.put("differentKey", "differentValue");
            assertFalse("Different map contents must break equality", a.equals(b));

            // -----------------------------------------------------------------
            // Verify that equals correctly handles null and unrelated types
            // -----------------------------------------------------------------
            assertFalse("Equals must return false for null", a.equals(null));
            assertFalse("Equals must return false for unrelated type", a.equals("some string"));
        } catch (Exception e) {
            fail("Unexpected exception during test execution: " + e);
        }
    }
}
