package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Prepare a new cache map
        Map<Object, Method> newCache = new HashMap<>();

        // Call the method under test
        ReflectionUtils.setMethodCache(newCache);

        // Use reflection to obtain the private static METHOD_CACHE field
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);
        Object fieldValue = cacheField.get(null); // static field, so instance is null

        // Verify that the field now references the map we supplied
        assertSame("METHOD_CACHE should be set to the supplied map", newCache, fieldValue);
    }
}
