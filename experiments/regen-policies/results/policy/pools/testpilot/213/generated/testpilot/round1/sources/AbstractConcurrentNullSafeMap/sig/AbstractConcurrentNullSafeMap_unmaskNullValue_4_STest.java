package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for the protected {@code unmaskNullValue(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test creates a concrete anonymous
 * subclass of the abstract class, uses reflection to invoke the protected
 * methods, and verifies that the sentinel value used to mask {@code null}
 * is correctly unmasked.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_STest {

    @Test
    public void testUnmaskNullValue() throws Exception {
        // Create a concrete instance of the abstract class (type parameters are irrelevant for this test)
        AbstractConcurrentNullSafeMap<Object, Object> map = new AbstractConcurrentNullSafeMap<Object, Object>() {
            // No abstract methods to implement for the purpose of this test
        };

        // Obtain the protected maskNullValue method (used to generate the sentinel for null)
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);

        // Obtain the protected unmaskNullValue method (the method under test)
        Method unmaskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmaskMethod.setAccessible(true);

        // 1. Verify that a normal (non‑null) value is returned unchanged
        Object normal = "regularValue";
        Object unmaskedNormal = unmaskMethod.invoke(map, normal);
        assertEquals("Unmasking a non‑null value should return the same value",
                normal, unmaskedNormal);

        // 2. Verify that the sentinel produced by maskNullValue(null) is unmasked to null
        Object sentinel = maskMethod.invoke(map, null);
        Object unmaskedSentinel = unmaskMethod.invoke(map, sentinel);
        assertNull("Unmasking the sentinel should yield null", unmaskedSentinel);

        // 3. Directly passing null to unmaskNullValue should also yield null
        Object unmaskedNull = unmaskMethod.invoke(map, null);
        assertNull("Unmasking a literal null should yield null", unmaskedNull);
    }
}
