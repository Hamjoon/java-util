package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#informAdditionalUsage(Collection)}.
 */
public class TrackingMap_informAdditionalUsage_17_SDUTest {

    @Test
    public void testInformAdditionalUsage() {
        // -----------------------------------------------------------------
        // Arrange – create a source map and a TrackingMap that wraps it.
        // -----------------------------------------------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        TrackingMap<String, Integer> tm = new TrackingMap<>(source);

        // -----------------------------------------------------------------
        // Act – access a couple of keys through the TrackingMap itself.
        // This should record the accessed keys.
        // -----------------------------------------------------------------
        tm.get("a");
        tm.get("b");

        // -----------------------------------------------------------------
        // Assert – the initial set of accessed keys is exactly {a, b}.
        // -----------------------------------------------------------------
        Set<String> initialKeys = tm.keysUsed();
        assertThat("Initial accessed keys", initialKeys,
                Matchers.containsInAnyOrder("a", "b"));

        // -----------------------------------------------------------------
        // Act – merge additional usage information from a collection.
        // The collection contains an already‑used key ("b"), a new key
        // that exists in the underlying map ("c") and a key that does not
        // exist in the map ("d").
        // -----------------------------------------------------------------
        Collection<String> additional = Arrays.asList("b", "c", "d");
        tm.informAdditionalUsage(additional);

        // -----------------------------------------------------------------
        // Assert – the accessed‑key set now contains a, b, c and d.
        // -----------------------------------------------------------------
        Set<String> mergedKeys = tm.keysUsed();
        assertThat("Merged accessed keys", mergedKeys,
                Matchers.containsInAnyOrder("a", "b", "c", "d"));

        // -----------------------------------------------------------------
        // Act – call the method with an empty collection.
        // -----------------------------------------------------------------
        tm.informAdditionalUsage(Collections.emptyList());

        // -----------------------------------------------------------------
        // Assert – the set of accessed keys is unchanged.
        // -----------------------------------------------------------------
        assertThat("After empty collection", tm.keysUsed(),
                Matchers.containsInAnyOrder("a", "b", "c", "d"));
    }
}
