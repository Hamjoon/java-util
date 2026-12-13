package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_unmaskNullValue_4_SBTest {

    @Test
    public void testUnmaskNullValue() throws Exception {
        // Create a concrete instance of a subclass of AbstractConcurrentNullSafeMap
        ConcurrentNullSafeHashMap<String, String> map = new ConcurrentNullSafeHashMap<>();

        // Obtain the protected method via reflection
        Method unmask = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("unmaskNullValue", Object.class);
        unmask.setAccessible(true);

        // 1. When the sentinel value is supplied the method must return null
        Object resultSentinel = unmask.invoke(map,
                AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        assertNull("Sentinel should be unmasked to null", resultSentinel);

        // 2. A normal non‑null value must be returned unchanged (cast)
        String payload = "payload";
        Object resultPayload = unmask.invoke(map, payload);
        assertEquals("Non‑sentinel value should be returned unchanged", payload, resultPayload);

        // 3. Passing a true null should also result in null (no special handling)
        Object resultNull = unmask.invoke(map, (Object) null);
        assertNull("Explicit null should stay null", resultNull);
    }
}
