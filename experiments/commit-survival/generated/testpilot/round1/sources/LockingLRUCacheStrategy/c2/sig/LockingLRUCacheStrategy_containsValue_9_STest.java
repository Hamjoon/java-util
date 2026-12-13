package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsValue_9_STest {

    /**
     * Verifies that {@link LockingLRUCacheStrategy#containsValue(Object)} correctly
     * reports the presence (or absence) of values in the cache, works with {@code null},
     * and respects {@code equals()} semantics rather than object identity.
     */
    @Test
    public void testContainsValue() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy(10);

        // Populate the cache with a few entries.
        cache.put("key1", "valueA");
        cache.put("key2", "valueB");
        cache.put("key3", null);               // explicit null value

        // Positive look‑ups.
        assertTrue("Cache should contain valueA", cache.containsValue("valueA"));
        assertTrue("Cache should contain valueB", cache.containsValue("valueB"));
        assertTrue("Cache should contain a null value", cache.containsValue(null));

        // Negative look‑ups.
        assertFalse("Cache should not contain an absent value", cache.containsValue("valueC"));
        assertFalse("Cache should not contain a different null after removal", cache.containsValue(null));

        // Remove the null entry and verify the change.
        cache.remove("key3");
        assertFalse("Cache should no longer contain null after removal", cache.containsValue(null));

        // Verify that equals() (not identity) is used.
        // Two distinct String objects with the same characters are equal.
        String equalButDistinct = new String("valueA");
        assertTrue("Cache should recognise equal but distinct objects", cache.containsValue(equalButDistinct));

        // A custom object with overridden equals().
        class Wrapper {
            final int id;
            Wrapper(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return (o instanceof Wrapper) && ((Wrapper) o).id == this.id;
            }
            @Override public int hashCode() { return Integer.hashCode(id); }
        }

        Wrapper w1 = new Wrapper(42);
        Wrapper w2 = new Wrapper(42); // equal to w1 but not the same instance
        cache.put("key4", w1);
        assertTrue("Cache should contain value equal to w2 via equals()", cache.containsValue(w2));
        assertFalse("Cache should not contain a different wrapper", cache.containsValue(new Wrapper(99)));
    }
}
