package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.*;

public class TrackingMap_informAdditionalUsage_17_SBDTest {

    /**
     * Helper that uses reflection to obtain the internal {@code readKeys} set from a {@link TrackingMap}.
     * The production {@code TrackingMap} does not expose this information via a public API, so the test
     * accesses the private field directly.  This approach keeps the test independent of the exact
     * public method names while still verifying the behaviour of {@code informAdditionalUsage}.
     */
    @SuppressWarnings("unchecked")
    private static <K> Set<K> getReadKeysViaReflection(TrackingMap<K, ?> map) throws Exception {
        Field field = map.getClass().getDeclaredField("readKeys");
        field.setAccessible(true);
        return (Set<K>) field.get(map);
    }

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Prepare a backing map with a couple of entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> trackingMap = new TrackingMap<>(backing);

        // At this point no keys have been read
        assertTrue(getReadKeysViaReflection(trackingMap).isEmpty());

        // Inform additional usage with a collection that contains
        //   - a key that exists in the map ("one")
        //   - a key that does NOT exist in the map ("three")
        Collection<String> additional = Arrays.asList("one", "three");
        trackingMap.informAdditionalUsage(additional);

        // Verify that the internal read‑keys collection now contains both keys
        Set<String> readKeys = getReadKeysViaReflection(trackingMap);
        assertEquals(2, readKeys.size());
        assertTrue(readKeys.containsAll(additional));

        // Calling informAdditionalUsage again with overlapping keys should not duplicate entries
        trackingMap.informAdditionalUsage(Collections.singleton("one"));
        assertEquals(2, getReadKeysViaReflection(trackingMap).size()); // still only two distinct keys
    }
}
