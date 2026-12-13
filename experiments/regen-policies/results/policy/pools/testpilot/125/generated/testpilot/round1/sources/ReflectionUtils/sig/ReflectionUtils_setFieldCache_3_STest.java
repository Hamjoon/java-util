package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(java.util.Map)}.
 */
public class ReflectionUtils_setFieldCache_3_STest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Locate the private static Map field inside ReflectionUtils that holds the cache.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("ReflectionUtils should contain a static Map field for the field cache", cacheField);
        cacheField.setAccessible(true);

        // Capture the original cache (if any) so we can restore it after the test.
        @SuppressWarnings("unchecked")
        Map<Object, Field> originalCache = (Map<Object, Field>) cacheField.get(null);

        try {
            // Create a fresh cache map and populate it with a known entry.
            Map<Object, Field> testCache = new HashMap<>();
            Field stringValueField = String.class.getDeclaredField("value");
            testCache.put(String.class, stringValueField);

            // Invoke the method under test.
            ReflectionUtils.setFieldCache(testCache);

            // Verify that the internal cache reference now points to the map we supplied.
            @SuppressWarnings("unchecked")
            Map<Object, Field> afterSetCache = (Map<Object, Field>) cacheField.get(null);
            assertSame("The internal field cache should be the exact map passed to setFieldCache", testCache, afterSetCache);

            // Verify that modifications to the supplied map are reflected in the internal cache.
            Field integerValueField = Integer.class.getDeclaredField("value");
            testCache.put(Integer.class, integerValueField);
            assertTrue("Internal cache should contain the newly added entry", afterSetCache.containsKey(Integer.class));
            assertEquals("The field stored for Integer.class should be the one we added", integerValueField, afterSetCache.get(Integer.class));
        } finally {
            // Restore the original cache to avoid side‑effects for other tests.
            ReflectionUtils.setFieldCache(originalCache);
        }
    }
}
