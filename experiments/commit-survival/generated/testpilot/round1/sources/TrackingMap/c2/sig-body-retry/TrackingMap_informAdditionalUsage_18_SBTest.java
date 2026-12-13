package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests the {@code informAdditionalUsage} method of {@link TrackingMap}.
 */
public class TrackingMap_informAdditionalUsage_18_SBTest {

    @Test
    public void testInformAdditionalUsage() throws Exception {
        // primary map – the one that will receive the additional usage information
        TrackingMap<String, Integer> primary = new TrackingMap<String, Integer>();
        primary.put("a", 1);               // put does NOT count as a read

        // additional map – we will read from it so its internal read‑keys set is populated
        TrackingMap<String, Integer> additional = new TrackingMap<String, Integer>();
        additional.put("b", 2);
        additional.put("c", 3);

        // Access keys on the additional map – this should populate its readKeys set
        assertEquals(Integer.valueOf(2), additional.get("b"));
        assertTrue(additional.containsKey("c"));

        // Use reflection to obtain the private readKeys set from both maps
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<String> primaryReadKeys = (Set<String>) readKeysField.get(primary);
        @SuppressWarnings("unchecked")
        Set<String> additionalReadKeys = (Set<String>) readKeysField.get(additional);

        // Verify that the additional map has recorded the two reads
        assertThat(additionalReadKeys, Matchers.containsInAnyOrder("b", "c"));
        // Primary map should have no read keys yet
        assertTrue(primaryReadKeys.isEmpty());

        // Inform the primary map about the additional usage
        primary.informAdditionalUsage(additional);

        // After the call, primary's readKeys must contain the keys from the additional map
        assertThat(primaryReadKeys, Matchers.containsInAnyOrder("b", "c"));
    }
}
