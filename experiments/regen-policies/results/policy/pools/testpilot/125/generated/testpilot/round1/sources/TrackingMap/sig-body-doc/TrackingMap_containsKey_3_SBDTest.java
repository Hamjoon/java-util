package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 * Verifies both the return value and the side‑effect of recording the accessed key.
 */
public class TrackingMap_containsKey_3_SBDTest {

    @Test
    public void testContainsKey() throws Exception {
        // Arrange – create a TrackingMap with a single entry.
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("present", 42);

        // Act – query for an existing key and a missing key.
        boolean presentResult = map.containsKey("present");
        boolean missingResult = map.containsKey("absent");

        // Assert – return values are correct.
        assertTrue("containsKey should return true for an existing key", presentResult);
        assertFalse("containsKey should return false for a non‑existing key", missingResult);

        // Assert – both keys have been recorded as read.
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) getPrivateField(map, "readKeys");
        assertThat("Both queried keys must be recorded in readKeys",
                readKeys, Matchers.containsInAnyOrder("present", "absent"));
    }

    /**
     * Utility to obtain a private field value via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
