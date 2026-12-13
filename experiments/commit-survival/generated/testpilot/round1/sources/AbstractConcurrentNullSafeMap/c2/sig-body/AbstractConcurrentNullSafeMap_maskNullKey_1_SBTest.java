package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullKey_1_SBTest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create an instance of the class (anonymous subclass works even if the class is abstract)
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {};

        // Obtain the protected method via reflection
        Method maskNullKey = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // 1. When the key is null the method must return the sentinel object
        Object nullResult = maskNullKey.invoke(map, (Object) null);
        assertSame("maskNullKey(null) should return NullSentinel.NULL_KEY", NullSentinel.NULL_KEY, nullResult);

        // 2. When the key is non‑null the method must return the key itself
        String key = "testKey";
        Object nonNullResult = maskNullKey.invoke(map, key);
        assertSame("maskNullKey(non‑null) should return the original key", key, nonNullResult);
    }
}
