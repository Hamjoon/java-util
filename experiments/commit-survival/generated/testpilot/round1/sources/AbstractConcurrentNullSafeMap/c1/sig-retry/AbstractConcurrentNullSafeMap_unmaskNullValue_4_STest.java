package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code unmaskNullValue(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test uses a Mockito mock of the abstract
 * class (with {@code CALLS_REAL_METHODS}) so that the real implementation of the
 * protected method is exercised without needing a concrete subclass.
 *
 * The original test tried to obtain the internal {@code NULL} placeholder via a
 * reflective field lookup, but the field name is not part of the public API and
 * may differ between library versions.  Instead we obtain the placeholder by
 * invoking the protected {@code maskNullValue(Object)} method with a {@code null}
 * argument – this is the canonical way the map creates its internal placeholder.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_STest {

    @Test
    public void testUnmaskNullValue() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a mock that calls real methods (so the protected methods work)
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> mapMock =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // 2. Obtain the internal NULL placeholder by calling maskNullValue(null)
        // --------------------------------------------------------------------
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);
        Object nullPlaceholder = maskMethod.invoke(mapMock, (Object) null);

        // --------------------------------------------------------------------
        // 3. Access the protected unmaskNullValue method via reflection
        // --------------------------------------------------------------------
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmaskMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 4. When the placeholder is supplied, the method must return null
        // --------------------------------------------------------------------
        Object resultForPlaceholder = unmaskMethod.invoke(mapMock, nullPlaceholder);
        assertNull("unmaskNullValue should return null for the internal NULL placeholder",
                resultForPlaceholder);

        // --------------------------------------------------------------------
        // 5. When a regular non‑null value is supplied, the same value must be returned
        // --------------------------------------------------------------------
        String regularValue = "regular";
        Object resultForRegular = unmaskMethod.invoke(mapMock, regularValue);
        assertEquals("unmaskNullValue should return the original value when it is not the placeholder",
                regularValue, resultForRegular);

        // --------------------------------------------------------------------
        // 6. When an actual null is supplied, the method should also return null
        // --------------------------------------------------------------------
        Object resultForNull = unmaskMethod.invoke(mapMock, (Object) null);
        assertNull("unmaskNullValue should return null when the argument itself is null",
                resultForNull);
    }
}
