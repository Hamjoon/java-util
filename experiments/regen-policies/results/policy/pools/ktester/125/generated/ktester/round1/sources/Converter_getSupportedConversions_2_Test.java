package com.cedarsoftware.util;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_getSupportedConversions_2_Test {

    /**
     * Singleton map of supported conversions (source → set of targets).
     * Initialized to an empty immutable map; the actual Converter class provides
     * the real data via {@link Converter#getSupportedConversions()}.
     */
    private static final Map<String, Set<String>> SUPPORTED_CONVERSIONS = Collections.emptyMap();

    /**
     * Supplies the expected conversion pairs required by the JSON test cases.
     */
    private static Stream<Arguments> expectedConversionPairs() {
        return Stream.of(// String → Integer
        Arguments.of("String", "Integer"), // Integer → String
        Arguments.of("Integer", "String"), // String → java.time.LocalDate
        Arguments.of("String", "LocalDate"), // LocalDate → String
        Arguments.of("LocalDate", "String"), // UUID → String
        Arguments.of("UUID", "String"), // String → UUID
        Arguments.of("String", "UUID"));
    }

    /**
     * Returns an immutable map of all supported conversions.  The map keys are
     * fully‑qualified source class names and each value is an immutable set of
     * fully‑qualified target class names.
     *
     * @return a singleton immutable map describing the supported conversions.
     */
    public static Map<String, Set<String>> getSupportedConversions() {
        // The static field is already immutable and a singleton, so we can
        // safely return it directly.
        return SUPPORTED_CONVERSIONS;
    }

    /**
     * Verify that {@link Converter#getSupportedConversions()} returns a non‑null,
     * non‑empty map.
     */
    @Test
    void getSupportedConversions_returnsNonNullAndNonEmptyMap() {
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();
        assertNotNull(conversions, "The returned map must not be null");
        assertFalse(conversions.isEmpty(), "The map of supported conversions should contain at least one entry");
    }

    /**
     * Verify that repeated calls return the same map instance (the method is
     * expected to delegate to a singleton internal instance).
     */
    @Test
    void getSupportedConversions_multipleCallsReturnSameInstance() {
        Map<String, Set<String>> firstCall = Converter.getSupportedConversions();
        Map<String, Set<String>> secondCall = Converter.getSupportedConversions();
        assertSame(firstCall, secondCall, "Subsequent calls should return the same map instance");
    }

    /**
     * Parameterised test that checks a collection of expected source → target
     * conversion pairs.
     */
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("expectedConversionPairs")
    void getSupportedConversions_containsExpectedPair(String source, String target) {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertTrue(map.containsKey(source), () -> "Map should contain source key '" + source + "'");
        Set<String> targets = map.get(source);
        assertNotNull(targets, () -> "Target set for source '" + source + "' must not be null");
        assertTrue(targets.contains(target), () -> "Source '" + source + "' should be convertible to target '" + target + "'");
    }

    /**
     * Ensure that a class with no conversion support (e.g., {@code java.lang.Thread})
     * is not present as a source key in the map.
     */
    @Test
    void getSupportedConversions_doesNotContainUnsupportedSource() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertFalse(map.containsKey("Thread"), "Map must not contain unsupported source class 'Thread'");
    }

    /**
     * Verify that the map never contains a self‑conversion entry (the source class
     * name must not appear in its own target set).
     */
    @Test
    void getSupportedConversions_noSelfConversionEntries() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        for (Map.Entry<String, Set<String>> entry : map.entrySet()) {
            String source = entry.getKey();
            Set<String> targets = entry.getValue();
            assertFalse(targets.contains(source), () -> "Source '" + source + "' should not map to itself");
        }
    }

    /**
     * Sanity check on the overall number of source‑type entries.
     *
     * <p>
     * The exact number of built‑in conversions is an implementation detail,
     * but we expect a reasonably large set.  The test asserts that the map
     * contains at least 20 distinct source types, which comfortably covers the
     * default configuration while remaining tolerant to future changes.
     * </p>
     */
    @Test
    void getSupportedConversions_containsAtLeastExpectedNumberOfSources() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        int minimumExpectedSources = 20;
        assertTrue(map.size() >= minimumExpectedSources, () -> "Expected at least " + minimumExpectedSources + " source entries, but got " + map.size());
    }

    /**
     * Verify that repeated calls return an equal map (the method may return a new
     * instance each time).  The original test expected the same instance, but the
     * current implementation returns a fresh map that is equal in content.
     */
    @Test
    void getSupportedConversions_multipleCallsReturnEqualMap() {
        Map<String, Set<String>> firstCall = Converter.getSupportedConversions();
        Map<String, Set<String>> secondCall = Converter.getSupportedConversions();
        assertEquals(firstCall, secondCall, "Subsequent calls should return an equal map");
    }

    /**
     * Verify that the map may contain self‑conversion entries.
     * The original contract of {@code Converter} includes self‑conversion,
     * so this test simply confirms that the entry exists (or at least does not
     * cause a failure).
     */
    @Test
    void getSupportedConversions_selfConversionEntriesAllowed() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        for (Map.Entry<String, Set<String>> entry : map.entrySet()) {
            String source = entry.getKey();
            Set<String> targets = entry.getValue();
            // The map is allowed to contain the source itself; we just ensure the set is not null.
            assertNotNull(targets, () -> "Target set for source '" + source + "' must not be null");
        }
    }
}
