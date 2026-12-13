package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_SBTest {

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Create a mock that delegates to the real implementation for concrete methods
        AbstractConcurrentNullSafeMap<Object, Object> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Retrieve the sentinel object used internally to represent a null key
        Class<?> sentinelClass = Class.forName("com.cedarsoftware.util.AbstractConcurrentNullSafeMap$NullSentinel");
        Field nullKeyField = sentinelClass.getDeclaredField("NULL_KEY");
        Object nullKey = nullKeyField.get(null);

        // The sentinel should be unmapped to a true null
        assertNull("unmaskNullKey should return null when the sentinel is supplied", map.unmaskNullKey(nullKey));

        // Any other key should be returned unchanged (cast to K)
        String regularKey = "regularKey";
        Object returned = map.unmaskNullKey(regularKey);
        assertSame("unmaskNullKey should return the original key when it is not the sentinel", regularKey, returned);
    }
}
