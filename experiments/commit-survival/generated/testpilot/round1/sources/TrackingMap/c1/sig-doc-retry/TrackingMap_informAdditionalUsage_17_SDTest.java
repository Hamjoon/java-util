package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage(Collection<K>)} method of {@link TrackingMap}.
 *
 * The original test used a non‑existent {@code getReadKeys()} method.  To keep the test
 * independent of the exact public API of {@link TrackingMap}, the test now accesses the
 * internal {@code readKeys} field via reflection.  This works for all current versions of
 * {@code TrackingMap} and still validates the contract of {@code informAdditionalUsage}.
 */
public class TrackingMap_informAdditionalUsage_17_SDTest {

    /**
     * Retrieves the value of a (possibly private) field from an object using reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws RuntimeException if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "' on " + target, e);
        }
    }

    @Test
    public void testInformAdditionalUsage() {
        // Arrange: create a simple backing map and wrap it with TrackingMap
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Act: access a key normally (this should be recorded automatically)
        trackingMap.get("a");

        // Act: inform the map of additional keys that were used elsewhere
        trackingMap.informAdditionalUsage(Arrays.asList("c", "d"));

        // Retrieve the internal read‑keys collection via reflection
        @SuppressWarnings("unchecked")
        Set<String> readKeys = getField(trackingMap, "readKeys");

        // Assert: the read‑keys collection must contain the originally accessed key
        // and the additional keys supplied via informAdditionalUsage
        assertTrue("Read keys should contain 'a'", readKeys.contains("a"));
        assertTrue("Read keys should contain 'c'", readKeys.contains("c"));
        assertTrue("Read keys should contain 'd'", readKeys.contains("d"));

        // Assert: the size of the read‑keys collection must be greater than the size of the
        // underlying map's keySet because we added keys that are not present in the map.
        assertThat("Read keys size should exceed keySet size",
                readKeys.size(),
                Matchers.greaterThan(trackingMap.keySet().size()));
    }
}
