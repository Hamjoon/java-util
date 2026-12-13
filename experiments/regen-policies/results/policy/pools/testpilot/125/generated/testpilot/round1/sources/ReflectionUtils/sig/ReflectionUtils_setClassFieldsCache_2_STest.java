package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_STest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // Prepare a new cache map with a known entry
        Map<Object, Collection<Field>> newCache = new HashMap<>();
        newCache.put(String.class, Arrays.asList(String.class.getDeclaredFields()));

        // Invoke the method under test
        ReflectionUtils.setClassFieldsCache(newCache);

        // Use reflection to read the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("classFieldsCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Field>> actualCache = (Map<Object, Collection<Field>>) cacheField.get(null);

        // Verify that the internal cache reference is exactly the map we supplied
        assertSame("ReflectionUtils should store the exact map passed to setClassFieldsCache",
                newCache, actualCache);
    }
}
