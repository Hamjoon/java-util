package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.is;
import java.util.Set;
import java.util.HashMap;

/**
 * Tests the {@code keysUsed()} method of {@link TrackingMap}.
 */
public class TrackingMap_keysUsed_19_SBDTest {

    @Test
    public void testKeysUsed() {
        // Arrange: create a TrackingMap and populate it with some entries.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Initially no keys have been read.
        Set<String> initial = map.keysUsed();
        assertTrue("keysUsed should be empty before any reads", initial.isEmpty());

        // Act: read a key via get().
        Integer valAlpha = map.get("alpha");
        assertEquals(Integer.valueOf(1), valAlpha);

        // Assert: keysUsed now contains only "alpha".
        Set<String> afterGet = map.keysUsed();
        assertThat(afterGet, Matchers.containsInAnyOrder("alpha"));
        assertThat(afterGet.size(), is(1));

        // Act: read another key via containsKey().
        boolean hasBeta = map.containsKey("beta");
        assertTrue(hasBeta);

        // Assert: keysUsed now contains both "alpha" and "beta".
        Set<String> afterContains = map.keysUsed();
        assertThat(afterContains, Matchers.containsInAnyOrder("alpha", "beta"));
        assertThat(afterContains.size(), is(2));

        // Act: read an already‑read key again.
        map.get("alpha");

        // Assert: the set does not grow – duplicates are not added.
        Set<String> afterDuplicateRead = map.keysUsed();
        assertThat(afterDuplicateRead, Matchers.containsInAnyOrder("alpha", "beta"));
        assertThat(afterDuplicateRead.size(), is(2));
    }
}
