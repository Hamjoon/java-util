package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for the protected {@code determineBackingMap} method of {@link CaseInsensitiveMap}.
 */
public class CaseInsensitiveMap_determineBackingMap_4_SBDTest {

    @Test
    public void testDetermineBackingMap() {
        // Instance of the class under test (protected method is accessible because we are in the same package)
        CaseInsensitiveMap<String, Integer> caseInsensitiveMap = new CaseInsensitiveMap<>();

        // --------------------------------------------------------------------
        // 1. Verify that an IdentityHashMap source causes an IllegalArgumentException
        // --------------------------------------------------------------------
        Map<String, Integer> identitySource = new IdentityHashMap<>();
        try {
            caseInsensitiveMap.determineBackingMap(identitySource);
            fail("Expected IllegalArgumentException when source map is an IdentityHashMap");
        } catch (IllegalArgumentException e) {
            // Expected path – check that the message mentions IdentityHashMap
            assertTrue("Exception message should mention IdentityHashMap",
                    e.getMessage().contains("IdentityHashMap"));
        }

        // --------------------------------------------------------------------
        // 2. Verify that a regular map (HashMap) yields a LinkedHashMap with the same entries
        // --------------------------------------------------------------------
        Map<String, Integer> hashSource = new HashMap<>();
        hashSource.put("One", 1);
        hashSource.put("Two", 2);
        hashSource.put("Three", 3);

        Map<String, Integer> backingMap = caseInsensitiveMap.determineBackingMap(hashSource);

        // The fallback implementation should be a LinkedHashMap
        assertThat("Backing map should be a LinkedHashMap", backingMap,
                Matchers.instanceOf(LinkedHashMap.class));

        // The contents must be identical to the source map
        assertEquals("Backing map should contain the same entries as the source map",
                hashSource, backingMap);
    }
}
