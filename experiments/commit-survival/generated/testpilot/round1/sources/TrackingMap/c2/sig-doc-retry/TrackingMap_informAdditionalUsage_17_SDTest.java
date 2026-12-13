package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TrackingMap_informAdditionalUsage_17_SDTest {

    /**
     * Helper that uses reflection to obtain the internal {@code readKeys} set from a {@link TrackingMap}.
     *
     * @param map the map to inspect
     * @param <K> key type
     * @param <V> value type
     * @return the (modifiable) set that the {@code TrackingMap} uses to store read‑keys
     * @throws RuntimeException if the internal field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static <K, V> Set<K> getReadKeysViaReflection(TrackingMap<K, V> map) {
        try {
            Field f = TrackingMap.class.getDeclaredField("readKeys");
            f.setAccessible(true);
            return (Set<K>) f.get(map);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access readKeys field in TrackingMap", e);
        }
    }

    @Test
    public void testInformAdditionalUsage() {
        // Arrange: create a simple backing map and wrap it with TrackingMap
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // Pre‑condition: no keys have been recorded as read yet
        Set<String> initialReadKeys = getReadKeysViaReflection(trackingMap);
        assertThat(initialReadKeys, is(empty()));

        // Act: inform the map that additional keys have been used
        Collection<String> additional = Arrays.asList("beta", "gamma");
        trackingMap.informAdditionalUsage(additional);

        // Assert: the additional keys are now part of the read‑keys collection
        Set<String> readKeys = getReadKeysViaReflection(trackingMap);
        assertThat(readKeys, hasSize(2));
        assertThat(readKeys, containsInAnyOrder("beta", "gamma"));

        // The read‑keys collection should now be larger than the actual key set of the wrapped map
        assertThat(readKeys.size(), greaterThan(backing.keySet().size()));
    }
}
