package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#hashCode()}.
 */
public class TrackingMap_hashCode_9_SDUTest {

    @Test
    public void testHashCode() {
        // Create first map and populate it
        TrackingMap<String, Integer> map1 = new TrackingMap<>(new HashMap<>());
        map1.put("a", 1);
        map1.put("b", 2);
        map1.put(null, 0); // include a null key to exercise edge‑case handling

        int hash1 = map1.hashCode();

        // Create second map with the same entries but inserted in a different order
        TrackingMap<String, Integer> map2 = new TrackingMap<>(new HashMap<>());
        map2.put("b", 2);
        map2.put(null, 0);
        map2.put("a", 1);

        int hash2 = map2.hashCode();

        // The hash codes must be equal because the maps are equal (order‑independent)
        assertThat(hash1, Matchers.is(hash2));

        // Modify the second map – the hash code should now differ
        map2.put("c", 3);
        int hash3 = map2.hashCode();

        assertThat(hash3, Matchers.not(Matchers.is(hash1)));

        // An empty TrackingMap should have a stable hash code equal to that of an empty HashMap
        TrackingMap<String, Integer> emptyMap = new TrackingMap<>(new HashMap<>());
        int emptyHash = emptyMap.hashCode();
        assertThat(emptyHash, Matchers.is(new HashMap<String, Integer>().hashCode()));
    }
}
