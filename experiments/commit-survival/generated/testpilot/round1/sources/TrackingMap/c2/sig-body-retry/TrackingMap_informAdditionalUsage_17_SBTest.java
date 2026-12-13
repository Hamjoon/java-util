package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_17_SBTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Arrange: create a TrackingMap (delegating to a plain HashMap) and a collection of keys to inform about.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        Collection<String> initialKeys = Arrays.asList("alpha", "beta", "gamma");

        // Act: inform the map about the additional usage.
        map.informAdditionalUsage(initialKeys);

        // Use reflection to obtain the private readKeys field.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Assert: the readKeys set now contains exactly the keys we passed.
        assertThat(readKeys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(3, readKeys.size());

        // Act again with a collection that contains a duplicate and an empty collection.
        map.informAdditionalUsage(Collections.singleton("beta"));
        map.informAdditionalUsage(Collections.emptyList());

        // The set should still contain only the original three distinct keys.
        assertThat(readKeys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(3, readKeys.size());
    }
}
