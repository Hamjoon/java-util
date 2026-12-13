package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for the {@code isCaseInsensitive()} method of {@link CompactLinkedMap}.
 *
 * <p>The method is {@code protected}, but because this test class CompactLinkedMap_isCaseInsensitive_Test* package it can invoke it directly. The default implementation in {@code CompactLinkedMap}
 * returns {@code false}, so the test simply verifies that contract.</p>
 */
@ExtendWith(MockitoExtension.class)
class CompactLinkedMap_isCaseInsensitive_Test {

    /** Shared fixture – not required for this simple test but kept for completeness. */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    /** Instance‑level fixture – creates a fresh map before each test. */
    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation needed at the moment.
    }

    /** Clean up after each test – placeholder for future resources. */
    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    /** Global teardown – placeholder for future resources. */
    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    /**
     * Verifies that the default {@code CompactLinkedMap} reports that it is not
     * case‑insensitive.
     */
    @Test
    void shouldReturnFalseForIsCaseInsensitive() {
        // GIVEN: a freshly constructed CompactLinkedMap (no entries needed)
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();

        // WHEN: invoking the protected method (accessible because test is in same package)
        boolean result = map.isCaseInsensitive();

        // THEN: the method must return false as per its contract
        assertFalse(result, "CompactLinkedMap.isCaseInsensitive() should return false by default");
    }

    /**
     * Verifies that constructing a CompactLinkedMap from another map does not
     * change the behaviour of {@code isCaseInsensitive()}.
     */
    @Test
    void shouldReturnFalseWhenCreatedFromExistingMap() {
        // GIVEN: an existing map with some entries
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);

        // WHEN: creating a CompactLinkedMap from the source map
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        boolean result = map.isCaseInsensitive();

        // THEN: the method still returns false
        assertFalse(result, "CompactLinkedMap created from another map should also return false for isCaseInsensitive()");
    }
}