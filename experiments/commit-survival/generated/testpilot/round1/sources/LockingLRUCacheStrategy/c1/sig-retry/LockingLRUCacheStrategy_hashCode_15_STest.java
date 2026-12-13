package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#hashCode()}.
 */
public class LockingLRUCacheStrategy_hashCode_15_STest {

    @Test
    public void testHashCode() throws Exception {
        // Two freshly constructed instances should be equal in hash code
        LockingLRUCacheStrategy<Object, Object> cacheA = new LockingLRUCacheStrategy<>(10);
        LockingLRUCacheStrategy<Object, Object> cacheB = new LockingLRUCacheStrategy<>(10);

        int hashA1 = cacheA.hashCode();
        int hashA2 = cacheA.hashCode(); // consistency check
        int hashB = cacheB.hashCode();

        assertEquals("hashCode should be consistent on repeated calls", hashA1, hashA2);
        assertEquals("Two default instances should have the same hashCode", hashA1, hashB);

        // Change an internal field (maxSize) of cacheB via reflection and verify hashCode changes
        // The field name is based on the current implementation of LockingLRUCacheStrategy.
        // If the field name changes, adjust accordingly.
        Field maxSizeField;
        try {
            maxSizeField = LockingLRUCacheStrategy.class.getDeclaredField("maxSize");
        } catch (NoSuchFieldException e) {
            // Fallback: some versions store the limit in a field called "capacity"
            maxSizeField = LockingLRUCacheStrategy.class.getDeclaredField("capacity");
        }
        maxSizeField.setAccessible(true);
        // Set a different value than the default (which is typically 0 or Integer.MAX_VALUE)
        maxSizeField.setInt(cacheB, 42);

        int hashBModified = cacheB.hashCode();

        // The modified instance should now have a different hash code
        assertNotEquals("Changing internal state should affect hashCode", hashA1, hashBModified);
    }
}
