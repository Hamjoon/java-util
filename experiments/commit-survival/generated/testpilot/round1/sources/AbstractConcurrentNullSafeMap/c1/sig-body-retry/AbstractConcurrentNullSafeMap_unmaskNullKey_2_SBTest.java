package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the protected {@code unmaskNullKey(Object)} method of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a mock of the abstract class that delegates to real implementations for non‑abstract methods.
        AbstractConcurrentNullSafeMap<Object, Object> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullKey", Object.class);
        unmaskMethod.setAccessible(true);

        // Retrieve the sentinel object used for null keys via reflection.
        Field nullKeyField = AbstractConcurrentNullSafeMap.class.getDeclaredField("NULL_KEY");
        nullKeyField.setAccessible(true);
        Object nullSentinel = nullKeyField.get(null); // static field

        // 1. When the sentinel key is supplied the method must return null.
        Object resultForSentinel = unmaskMethod.invoke(map, nullSentinel);
        assertNull("unmaskNullKey should return null for the internal NULL_KEY sentinel", resultForSentinel);

        // 2. For a regular (non‑sentinel) key the method must return the key unchanged.
        String stringKey = "regularKey";
        Object resultForString = unmaskMethod.invoke(map, stringKey);
        assertEquals("unmaskNullKey should return the original key when not the NULL_KEY sentinel",
                     stringKey, resultForString);

        // 3. Verify with a different object type (e.g., Integer) to ensure generic casting works.
        Integer intKey = 42;
        Object resultForInt = unmaskMethod.invoke(map, intKey);
        assertEquals("unmaskNullKey should correctly return non‑sentinel keys of any type",
                     intKey, resultForInt);
    }
}
