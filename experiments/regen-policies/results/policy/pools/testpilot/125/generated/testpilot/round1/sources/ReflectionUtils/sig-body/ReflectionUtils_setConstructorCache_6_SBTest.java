package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class ReflectionUtils_setConstructorCache_6_SBTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Prepare a custom cache with a known entry
        Map<Object, Constructor<?>> customCache = new HashMap<>();
        Constructor<?> objectCtor = Object.class.getConstructor();
        customCache.put("objectCtor", objectCtor);

        // Set the custom cache via the method under test
        ReflectionUtils.setConstructorCache(customCache);

        // Access the private static field CONSTRUCTOR_CACHE to verify it was replaced
        Field cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> fieldValue = (Map<Object, Constructor<?>>) cacheField.get(null);

        // The field should reference the exact map we supplied
        assertSame("CONSTRUCTOR_CACHE should be the same instance as the supplied map", customCache, fieldValue);
        // The entry we put in should be present
        assertEquals("Entry should be preserved in the cache", objectCtor, fieldValue.get("objectCtor"));

        // Now set the cache to null and verify the field becomes null
        ReflectionUtils.setConstructorCache(null);
        Object nullValue = cacheField.get(null);
        assertNull("CONSTRUCTOR_CACHE should be null after setting null", nullValue);
    }
}
