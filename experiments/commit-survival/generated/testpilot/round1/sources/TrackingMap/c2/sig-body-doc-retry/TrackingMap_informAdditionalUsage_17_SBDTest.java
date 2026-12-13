package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 *
 * The original test relied on a non‑existent {@code getReadKeys()} method.
 * This version obtains the internal read‑keys collection via reflection,
 * which works regardless of the visibility of the underlying field.
 */
public class TrackingMap_informAdditionalUsage_17_SBDTest {

    /**
     * Retrieves the internal read‑keys collection from a {@link TrackingMap}
     * instance using reflection. The field name used by the current
     * implementation is {@code readKeys}. If the implementation changes,
     * this helper will need to be updated accordingly.
     *
     * @param map the TrackingMap instance
     * @return the collection of keys that have been recorded as read
     */
    @SuppressWarnings("unchecked")
    private static Collection<String> getReadKeysViaReflection(TrackingMap<?, ?> map) {
        try {
            Field f = TrackingMap.class.getDeclaredField("readKeys");
            f.setAccessible(true);
            Object value = f.get(map);
            // The field is expected to be a Collection (most likely a Set)
            return (Collection<String>) value;
        } catch (NoSuchFieldException e) {
            fail("TrackingMap does not contain a field named 'readKeys': " + e);
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'readKeys' field: " + e);
        }
        // Unreachable – fail() always throws an AssertionError
        return null;
    }

    @Test
    public void testInformAdditionalUsage() {
        // Arrange – create a backing map with a couple of entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);

        // Create the TrackingMap wrapper
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Act – read a key normally so the internal read‑keys collection is not empty
        trackingMap.get("alpha"); // should record "alpha" as a read key

        // Verify the initial state of the read‑keys collection
        Collection<String> initialReadKeys = getReadKeysViaReflection(trackingMap);
        assertThat(initialReadKeys, Matchers.containsInAnyOrder("alpha"));

        // Act – inform the map of additional usage for keys that are not present in the backing map
        Collection<String> additional = Arrays.asList("gamma", "delta");
        trackingMap.informAdditionalUsage(additional);

        // Assert – the internal read‑keys collection now contains the original key plus the additional ones
        Collection<String> finalReadKeys = getReadKeysViaReflection(trackingMap);
        assertThat(finalReadKeys, Matchers.containsInAnyOrder("alpha", "gamma", "delta"));
    }
}
