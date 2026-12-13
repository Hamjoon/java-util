package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#hashCode()}.
 *
 * The test verifies three basic contracts of {@code hashCode}:
 * <ul>
 *   <li>Determinism – repeated calls return the same value.</li>
 *   <li>Equality – two distinct instances that are configured identically produce the same hash code.</li>
 *   <li>Difference – instances with different internal state (here the {@code maxSize} field) are very likely to produce different hash codes.</li>
 * </ul>
 *
 * The test uses reflection to manipulate the private {@code maxSize} field because the
 * class does not expose a public mutator for it. This approach keeps the test independent
 * of any particular constructor signature while still exercising the hash‑code logic.
 */
public class LockingLRUCacheStrategy_hashCode_15_STest {

    @Test
    public void testHashCode() throws Exception {
        // --------------------------------------------------------------------
        // 1. Determinism – the same instance returns the same hash code each call
        // --------------------------------------------------------------------
        // The constructor requires an initial maxSize; we pass a dummy value
        // and then overwrite it via reflection.
        LockingLRUCacheStrategy instanceA = new LockingLRUCacheStrategy(10);
        setPrivateIntField(instanceA, "maxSize", 10);
        int hashA1 = instanceA.hashCode();
        int hashA2 = instanceA.hashCode();
        assertEquals("hashCode should be deterministic for the same instance", hashA1, hashA2);

        // --------------------------------------------------------------------
        // 2. Equality – two separate instances with identical state have equal hash codes
        // --------------------------------------------------------------------
        LockingLRUCacheStrategy instanceB = new LockingLRUCacheStrategy(5);
        setPrivateIntField(instanceB, "maxSize", 10);
        int hashB = instanceB.hashCode();
        assertEquals("Instances with identical internal state must have equal hash codes", hashA1, hashB);

        // --------------------------------------------------------------------
        // 3. Difference – changing a significant field should (very likely) change the hash code
        // --------------------------------------------------------------------
        LockingLRUCacheStrategy instanceC = new LockingLRUCacheStrategy(5);
        setPrivateIntField(instanceC, "maxSize", 20);
        int hashC = instanceC.hashCode();
        // It is theoretically possible for a hash collision, but extremely unlikely for this simple change.
        assertNotEquals("Different internal state should result in a different hash code", hashA1, hashC);
    }

    /**
     * Utility method that uses reflection to set a private {@code int} field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the int value to set
     * @throws Exception if the field cannot be accessed or set
     */
    private static void setPrivateIntField(Object target, String fieldName, int value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.setInt(target, value);
    }
}
