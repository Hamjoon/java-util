package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_SBTest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // Prepare a custom cache map
        Map<Object, Collection<Field>> customCache = new HashMap<>();
        // Use a dummy key (the test class itself) and an empty field collection
        customCache.put(this.getClass(), Collections.emptyList());

        // Invoke the method under test
        ReflectionUtils.setClassFieldsCache(customCache);

        // Use reflection to read the private static field FIELDS_CACHE inside ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Field>> actualCache = (Map<Object, Collection<Field>>) cacheField.get(null);

        // Verify that the internal cache reference is exactly the map we supplied
        assertSame("ReflectionUtils should store the exact map instance passed to setClassFieldsCache",
                customCache, actualCache);

        // Additionally verify that the content matches what we put in
        assertEquals("Cache content should match the supplied map", customCache, actualCache);
    }
}
