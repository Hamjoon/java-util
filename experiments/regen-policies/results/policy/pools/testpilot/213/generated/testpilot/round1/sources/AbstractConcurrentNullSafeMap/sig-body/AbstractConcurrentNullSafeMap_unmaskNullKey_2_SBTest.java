package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code unmaskNullKey(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test class resides in the same
 * package, therefore the protected method is directly accessible.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // 1. When the sentinel key is supplied the method must return null.
        Object resultNull = map.unmaskNullKey(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY);
        assertNull("unmaskNullKey should return null for the NULL_KEY sentinel", resultNull);

        // 2. For any other key the method must return the key unchanged (cast to K).
        String keyString = "testKey";
        Object resultString = map.unmaskNullKey(keyString);
        assertSame("unmaskNullKey should return the original key object for non‑sentinel keys",
                keyString, resultString);

        Integer keyInt = 42;
        Object resultInt = map.unmaskNullKey(keyInt);
        assertSame("unmaskNullKey should return the original Integer key unchanged",
                keyInt, resultInt);
    }
}
