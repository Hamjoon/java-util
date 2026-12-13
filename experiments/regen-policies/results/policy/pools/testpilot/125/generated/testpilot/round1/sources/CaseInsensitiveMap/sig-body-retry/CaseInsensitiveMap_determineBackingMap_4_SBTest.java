package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for the protected {@code determineBackingMap} method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_determineBackingMap_4_SBTest {

    /**
     * Subclass that exposes the protected {@code determineBackingMap} method for testing.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {
        public Map<K, V> exposeDetermineBackingMap(Map<K, V> source) {
            return super.determineBackingMap(source);
        }
    }

    @Test
    public void testDetermineBackingMap() {
        // ----- Normal map handling -------------------------------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);

        TestableCaseInsensitiveMap<String, Integer> ciMap = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> backing = ciMap.exposeDetermineBackingMap(source);

        // The backing map should be a new instance, not the original source map
        assertNotSame("Backing map should be a different instance", source, backing);

        // It should contain the same entries (order‑independent check)
        assertEquals("Backing map should contain the same number of entries as source",
                     source.size(), backing.size());
        assertTrue("Backing map should contain all entries from source",
                   backing.entrySet().containsAll(source.entrySet()));
        assertTrue("Source map should contain all entries from backing map",
                   source.entrySet().containsAll(backing.entrySet()));

        // By default (no registry match) it should be a LinkedHashMap
        assertTrue("Backing map should be a LinkedHashMap", backing instanceof LinkedHashMap);

        // ----- IdentityHashMap handling (exception) -------------------------------
        Map<String, Integer> identityMap = new IdentityHashMap<>();
        try {
            ciMap.exposeDetermineBackingMap(identityMap);
            fail("Expected IllegalArgumentException when source is an IdentityHashMap");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions IdentityHashMap
            assertThat(e.getMessage(), Matchers.containsString("IdentityHashMap"));
        }
    }
}
