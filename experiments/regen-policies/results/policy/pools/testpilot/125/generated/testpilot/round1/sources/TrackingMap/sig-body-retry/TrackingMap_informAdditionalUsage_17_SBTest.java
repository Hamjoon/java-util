package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class TrackingMap_informAdditionalUsage_17_SBTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // Arrange: create a TrackingMap (delegating to a regular HashMap) and a collection of keys to add
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        Collection<String> additional = Arrays.asList("alpha", "beta", "gamma");

        // Act: invoke the method under test
        map.informAdditionalUsage(additional);

        // Use reflection to obtain the private 'readKeys' field
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> readKeys = (Set<String>) readKeysField.get(map);

        // Assert: the internal set must contain exactly the keys we added
        assertNotNull("readKeys should have been initialised", readKeys);
        assertEquals("readKeys should contain exactly three elements", 3, readKeys.size());
        assertTrue("readKeys must contain all supplied keys", readKeys.containsAll(additional));

        // Also verify that calling the method with an empty collection does not alter the set
        Set<String> snapshot = new HashSet<>(readKeys);
        map.informAdditionalUsage(Collections.emptyList());
        assertEquals("readKeys should remain unchanged after empty call", snapshot, readKeys);
    }
}
