package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class TrackingMap_informAdditionalUsage_17_STest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Create a TrackingMap with an explicit backing map (the default constructor is not available).
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate it with two entries.
        map.put("a", 1);
        map.put("b", 2);

        // Simulate a normal usage of key "a" via get().
        // This should increment the internal usage count for "a" by one.
        assertEquals(Integer.valueOf(1), map.get("a"));

        // Prepare a collection that contains an existing key ("a") and a non‑existing key ("c").
        Collection<String> additional = Arrays.asList("a", "c");

        // Call the method under test.
        map.informAdditionalUsage(additional);

        // Use reflection to obtain the private usage‑tracking map.
        // Prefer a field whose name hints at usage tracking; otherwise fall back to the first Map field.
        Field usageField = null;
        Class<?> cls = map.getClass();
        while (cls != null && usageField == null) {
            for (Field f : cls.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    if (f.getName().toLowerCase().contains("usage")) {
                        usageField = f;
                        break;
                    }
                }
            }
            // If we didn't find a "usage" field, pick the first Map field we encounter.
            if (usageField == null) {
                for (Field f : cls.getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(f.getType())) {
                        usageField = f;
                        break;
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        assertNotNull("Unable to locate internal usage map via reflection", usageField);
        usageField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Integer> usageMap = (Map<String, Integer>) usageField.get(map);

        // Verify that the usage count for "a" is now 2 (one from get(), one from informAdditionalUsage).
        assertEquals("Usage count for key 'a' should be incremented twice",
                Integer.valueOf(2), usageMap.get("a"));

        // Verify that the usage count for "b" is unchanged (still null or zero).
        Integer bCount = usageMap.get("b");
        assertTrue("Usage count for key 'b' should be null or zero",
                bCount == null || bCount == 0);

        // Verify that the non‑existing key "c" was ignored and does not appear in the usage map.
        assertFalse("Non‑existing key 'c' should not be present in usage map",
                usageMap.containsKey("c"));
    }
}
