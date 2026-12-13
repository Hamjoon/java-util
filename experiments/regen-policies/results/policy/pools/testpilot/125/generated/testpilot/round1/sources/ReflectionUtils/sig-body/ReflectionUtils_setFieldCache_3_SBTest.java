package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class ReflectionUtils_setFieldCache_3_SBTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Prepare a new cache map
        Map<Object, Field> newCache = new HashMap<>();

        // Invoke the method under test
        ReflectionUtils.setFieldCache(newCache);

        // Use reflection to read the private static FIELD_NAME_CACHE field
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null); // static field, so instance is null

        // Verify that the static cache now references the map we supplied
        assertSame("FIELD_NAME_CACHE should be set to the provided map", newCache, actualCache);
    }
}
