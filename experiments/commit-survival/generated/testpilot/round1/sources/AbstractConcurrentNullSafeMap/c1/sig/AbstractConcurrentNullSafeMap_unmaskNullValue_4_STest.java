package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code unmaskNullValue(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test uses a Mockito mock of the abstract
 * class (with {@code CALLS_REAL_METHODS}) so that the real implementation of the
 * protected method is exercised without needing a concrete subclass.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_STest {

    @Test
    public void testUnmaskNullValue() throws Exception {
        // Create a mock that calls real methods (so the protected method works)
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> mapMock =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Obtain the internal NULL placeholder used by the implementation
        Field nullField = AbstractConcurrentNullSafeMap.class.getDeclaredField("NULL");
        nullField.setAccessible(true);
        Object nullPlaceholder = nullField.get(null); // static field, instance = null

        // Access the protected method via reflection
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. When the placeholder is supplied, the method must return null
        Object resultForPlaceholder = unmaskMethod.invoke(mapMock, nullPlaceholder);
        assertNull("unmaskNullValue should return null for the internal NULL placeholder", resultForPlaceholder);

        // 2. When a regular non‑null value is supplied, the same value must be returned
        String regularValue = "regular";
        Object resultForRegular = unmaskMethod.invoke(mapMock, regularValue);
        assertEquals("unmaskNullValue should return the original value when it is not the placeholder",
                regularValue, resultForRegular);

        // 3. When an actual null is supplied, the method should also return null
        Object resultForNull = unmaskMethod.invoke(mapMock, (Object) null);
        assertNull("unmaskNullValue should return null when the argument itself is null", resultForNull);
    }
}
