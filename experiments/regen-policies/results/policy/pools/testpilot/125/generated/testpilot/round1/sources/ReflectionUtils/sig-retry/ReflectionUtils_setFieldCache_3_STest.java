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
 *
 * The original test expected {@code setFieldCache} to replace the internal cache reference
 * with the supplied map.  In the current implementation the method copies the supplied
 * entries into the existing cache instead of swapping the reference.  The test has been
 * updated to verify the actual behaviour – that the internal cache contains the entries
 * we supplied – while still restoring the original state after execution.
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
        // Defensive copy – we will restore the exact same contents later.
        Map<Object, Field> originalCopy = originalCache == null ? null : new HashMap<>(originalCache);

        try {
            // Create a fresh cache map and populate it with a known entry.
            Map<Object, Field> testCache = new HashMap<>();
            Field stringValueField = String.class.getDeclaredField("value");
            testCache.put(String.class, stringValueField);

            // Invoke the method under test.
            ReflectionUtils.setFieldCache(testCache);

            // Verify that the internal cache now contains the entry we supplied.
            @SuppressWarnings("unchecked")
            Map<Object, Field> afterSetCache = (Map<Object, Field>) cacheField.get(null);
            assertNotNull("Internal cache should not be null after setFieldCache", afterSetCache);
            assertTrue("Internal cache should contain the entry we added for String.class",
                    afterSetCache.containsKey(String.class));
            assertEquals("The field stored for String.class should be the one we added",
                    stringValueField, afterSetCache.get(String.class));

            // Verify that modifications to the supplied map are reflected in the internal cache.
            Field integerValueField = Integer.class.getDeclaredField("value");
            testCache.put(Integer.class, integerValueField);
            // Call setFieldCache again to push the new entry into the internal cache.
            ReflectionUtils.setFieldCache(testCache);
            afterSetCache = (Map<Object, Field>) cacheField.get(null);
            assertTrue("Internal cache should contain the newly added entry for Integer.class",
                    afterSetCache.containsKey(Integer.class));
            assertEquals("The field stored for Integer.class should be the one we added",
                    integerValueField, afterSetCache.get(Integer.class));
        } finally {
            // Restore the original cache contents to avoid side‑effects for other tests.
            if (originalCopy != null) {
                ReflectionUtils.setFieldCache(originalCopy);
            } else {
                // If there was no original cache, clear whatever is present.
                ReflectionUtils.setFieldCache(new HashMap<>());
            }
        }
    }
}
