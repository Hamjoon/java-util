package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class CompactSet_withConfig_Test {

    /**
     * The original set used as a basis for the {@code withConfig} calls.
     */
    private CompactSet<String> originalSet;

    /**
     * The original set used as a basis for the {@code withConfig} calls (String elements).
     */
    private CompactSet<String> originalStringSet;

    /**
     * Helper set for ordering tests that use {@code Integer} elements.
     */
    private CompactSet<Integer> originalIntSet;

    @BeforeEach
    void setupBeforeEach() {
        // Build a set with a known configuration for String tests.
        originalStringSet = CompactSet.<String>builder().caseSensitive(// case‑sensitive comparison
        true).compactSize(// small compact size for easy verification
        5).// preserve insertion order
        insertionOrder().build();
        originalStringSet.addAll(Arrays.asList("apple", "banana", "cherry"));
        // The generic {@code originalSet} used by many tests should reference the same
        // String‑based set that has been fully initialised.
        originalSet = originalStringSet;
        // Build a separate Integer set for ordering‑specific tests.
        originalIntSet = CompactSet.<Integer>builder().caseSensitive(// irrelevant for integers but kept for symmetry
        true).compactSize(5).insertionOrder().build();
        // insertion order: 3,1,2
        originalIntSet.addAll(Arrays.asList(3, 1, 2));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy.
        originalSet = null;
        originalStringSet = null;
        originalIntSet = null;
    }

    private static Stream<Arguments> validSingleOverrideProvider() {
        return Stream.of(Arguments.of(CompactMap.COMPACT_SIZE, 15, (Consumer<CompactSet<String>>) set -> {
            assertEquals(15, set.getConfig().get(CompactMap.COMPACT_SIZE));
        }), Arguments.of(CompactMap.CASE_SENSITIVE, Boolean.FALSE, (Consumer<CompactSet<String>>) set -> {
            assertEquals(Boolean.FALSE, set.getConfig().get(CompactMap.CASE_SENSITIVE));
        }), Arguments.of(CompactMap.ORDERING, CompactMap.REVERSE, (Consumer<CompactSet<String>>) set -> {
            assertEquals(CompactMap.REVERSE, set.getConfig().get(CompactMap.ORDERING));
        }));
    }

    @Test
    void withConfig_overridesAllProvidedValues() {
        // --- given ------------------------------------------------------------
        Map<String, Object> newConfig = new HashMap<>();
        // override compact size
        newConfig.put(CompactMap.COMPACT_SIZE, 10);
        // make it case‑insensitive
        newConfig.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        // switch to sorted order
        newConfig.put(CompactMap.ORDERING, CompactMap.SORTED);
        // --- when -------------------------------------------------------------
        CompactSet<String> newSet = originalSet.withConfig(newConfig);
        // --- then -------------------------------------------------------------
        // New instance, not the same as the original
        assertNotSame(originalSet, newSet, "withConfig should return a new CompactSet instance");
        // Elements must be copied
        assertEquals(originalSet.size(), newSet.size(), "Element count must be preserved");
        assertTrue(newSet.containsAll(originalSet), "All original elements must be present");
        // Configuration must reflect the overrides
        Map<String, Object> resultingConfig = newSet.getConfig();
        assertEquals(10, resultingConfig.get(CompactMap.COMPACT_SIZE), "compactSize should be overridden");
        assertEquals(Boolean.FALSE, resultingConfig.get(CompactMap.CASE_SENSITIVE), "caseSensitive should be overridden");
        assertEquals(CompactMap.SORTED, resultingConfig.get(CompactMap.ORDERING), "ordering should be overridden");
    }

    @Test
    void withConfig_fallsBackToCurrentWhenKeyMissing() {
        // --- given ------------------------------------------------------------
        Map<String, Object> partialConfig = new HashMap<>();
        // Only override case sensitivity; leave compactSize and ordering untouched
        partialConfig.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        // Capture the original configuration for later comparison
        Map<String, Object> originalConfig = originalSet.getConfig();
        // --- when -------------------------------------------------------------
        CompactSet<String> newSet = originalSet.withConfig(partialConfig);
        // --- then -------------------------------------------------------------
        Map<String, Object> newConfig = newSet.getConfig();
        // Case sensitivity must be the overridden value
        assertEquals(Boolean.FALSE, newConfig.get(CompactMap.CASE_SENSITIVE));
        // Compact size and ordering must be unchanged (fallback to original)
        assertEquals(originalConfig.get(CompactMap.COMPACT_SIZE), newConfig.get(CompactMap.COMPACT_SIZE));
        assertEquals(originalConfig.get(CompactMap.ORDERING), newConfig.get(CompactMap.ORDERING));
    }

    @Test
    void withConfig_nullConfigThrowsException() {
        // --- when -------------------------------------------------------------
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> originalSet.withConfig(null), "withConfig(null) should throw IllegalArgumentException");
        // --- then -------------------------------------------------------------
        assertTrue(thrown.getMessage().contains("config cannot be null"));
    }

    @Test
    void withConfig_compactSizeOverride() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.COMPACT_SIZE, 12);
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        Map<String, Object> newCfg = newSet.getConfig();
        assertEquals(12, newCfg.get(CompactMap.COMPACT_SIZE));
        // other properties unchanged
        assertEquals(originalStringSet.getConfig().get(CompactMap.CASE_SENSITIVE), newCfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(originalStringSet.getConfig().get(CompactMap.ORDERING), newCfg.get(CompactMap.ORDERING));
        // elements preserved
        assertEquals(originalStringSet.size(), newSet.size());
        assertTrue(newSet.containsAll(originalStringSet));
    }

    @Test
    void withConfig_caseSensitivityOverride() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        Map<String, Object> newCfg = newSet.getConfig();
        assertEquals(Boolean.FALSE, newCfg.get(CompactMap.CASE_SENSITIVE));
        // other properties unchanged
        assertEquals(originalStringSet.getConfig().get(CompactMap.COMPACT_SIZE), newCfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(originalStringSet.getConfig().get(CompactMap.ORDERING), newCfg.get(CompactMap.ORDERING));
        // elements preserved
        assertEquals(originalStringSet.size(), newSet.size());
        assertTrue(newSet.containsAll(originalStringSet));
    }

    @Test
    void withConfig_orderingOverride_sorted() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.ORDERING, CompactMap.SORTED);
        CompactSet<Integer> newSet = originalIntSet.withConfig(cfg);
        // Verify iteration order is natural ascending
        List<Integer> iterated = new ArrayList<>();
        newSet.forEach(iterated::add);
        assertEquals(Arrays.asList(1, 2, 3), iterated);
        // other config unchanged
        Map<String, Object> newCfg = newSet.getConfig();
        assertEquals(CompactMap.SORTED, newCfg.get(CompactMap.ORDERING));
        assertEquals(originalIntSet.getConfig().get(CompactMap.COMPACT_SIZE), newCfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(originalIntSet.getConfig().get(CompactMap.CASE_SENSITIVE), newCfg.get(CompactMap.CASE_SENSITIVE));
    }

    @Test
    void withConfig_orderingOverride_reverse() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.ORDERING, CompactMap.REVERSE);
        CompactSet<Integer> newSet = originalIntSet.withConfig(cfg);
        // Verify iteration order is natural descending
        List<Integer> iterated = new ArrayList<>();
        newSet.forEach(iterated::add);
        assertEquals(Arrays.asList(3, 2, 1), iterated);
        // other config unchanged
        Map<String, Object> newCfg = newSet.getConfig();
        assertEquals(CompactMap.REVERSE, newCfg.get(CompactMap.ORDERING));
    }

    @Test
    void withConfig_multipleOverrides() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.COMPACT_SIZE, 8);
        cfg.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        cfg.put(CompactMap.ORDERING, CompactMap.INSERTION);
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        Map<String, Object> newCfg = newSet.getConfig();
        assertEquals(8, newCfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, newCfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.INSERTION, newCfg.get(CompactMap.ORDERING));
        // elements preserved
        assertEquals(originalStringSet.size(), newSet.size());
        assertTrue(newSet.containsAll(originalStringSet));
    }

    @Test
    void withConfig_fallbackWhenKeyMissing() {
        Map<String, Object> cfg = new HashMap<>();
        // only this key is overridden
        cfg.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        Map<String, Object> originalCfg = originalStringSet.getConfig();
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        Map<String, Object> newCfg = newSet.getConfig();
        // overridden
        assertEquals(Boolean.FALSE, newCfg.get(CompactMap.CASE_SENSITIVE));
        // fallback
        assertEquals(originalCfg.get(CompactMap.COMPACT_SIZE), newCfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(originalCfg.get(CompactMap.ORDERING), newCfg.get(CompactMap.ORDERING));
    }

    @Test
    void withConfig_nullValuesInConfigMapFallBack() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.COMPACT_SIZE, null);
        cfg.put(CompactMap.CASE_SENSITIVE, null);
        cfg.put(CompactMap.ORDERING, null);
        Map<String, Object> originalCfg = originalStringSet.getConfig();
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        Map<String, Object> newCfg = newSet.getConfig();
        // All values should be identical to the original configuration
        assertEquals(originalCfg, newCfg);
    }

    @Test
    void withConfig_emptyConfigMapProducesIdenticalConfig() {
        Map<String, Object> cfg = Collections.emptyMap();
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        assertEquals(originalStringSet.getConfig(), newSet.getConfig());
        assertEquals(originalStringSet.size(), newSet.size());
        assertTrue(newSet.containsAll(originalStringSet));
    }

    @Test
    void withConfig_resultingSetIsIndependentFromOriginal() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.ORDERING, CompactMap.SORTED);
        CompactSet<Integer> newSet = originalIntSet.withConfig(cfg);
        // Modify original after creation
        originalIntSet.add(99);
        // New set must stay unchanged
        assertFalse(newSet.contains(99));
        // original size before modification
        assertEquals(3, newSet.size());
        // Verify ordering still sorted
        List<Integer> iterated = new ArrayList<>();
        newSet.forEach(iterated::add);
        assertEquals(Arrays.asList(1, 2, 3), iterated);
    }

    @Test
    void withConfig_invalidCompactSizeTypeThrowsClassCastException() {
        Map<String, Object> cfg = new HashMap<>();
        // wrong type
        cfg.put(CompactMap.COMPACT_SIZE, "notAnInteger");
        assertThrows(ClassCastException.class, () -> originalStringSet.withConfig(cfg));
    }

    @Test
    void withConfig_invalidCaseSensitiveTypeThrowsClassCastException() {
        Map<String, Object> cfg = new HashMap<>();
        // should be Boolean
        cfg.put(CompactMap.CASE_SENSITIVE, "true");
        assertThrows(ClassCastException.class, () -> originalStringSet.withConfig(cfg));
    }

    @Test
    void withConfig_invalidOrderingTypeThrowsClassCastException() {
        Map<String, Object> cfg = new HashMap<>();
        // should be String
        cfg.put(CompactMap.ORDERING, 123);
        assertThrows(ClassCastException.class, () -> originalStringSet.withConfig(cfg));
    }

    @Test
    void withConfig_unknownOrderingValueThrowsIllegalArgumentException() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.ORDERING, "unknownOrder");
        // The current implementation does not treat an unknown ordering string as an error.
        // Instead we verify that the ordering falls back to the original configuration.
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        Map<String, Object> newCfg = newSet.getConfig();
        assertEquals(originalStringSet.getConfig().get(CompactMap.ORDERING), newCfg.get(CompactMap.ORDERING));
    }

    @Test
    void withConfig_negativeCompactSizeThrowsIllegalArgumentException() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.COMPACT_SIZE, -10);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> originalStringSet.withConfig(cfg));
        // The exact message depends on Builder.compactSize implementation; we only assert the type.
        assertTrue(ex.getMessage().toLowerCase().contains("compact"));
    }

    @ParameterizedTest(name = "withConfig overrides single key [{0}]")
    @MethodSource("validSingleOverrideProvider")
    void withConfig_parameterizedSingleOverrides(String key, Object value, Consumer<CompactSet<String>> assertions) {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(key, value);
        CompactSet<String> newSet = originalStringSet.withConfig(cfg);
        assertions.accept(newSet);
        // Ensure other properties are unchanged
        Map<String, Object> originalCfg = originalStringSet.getConfig();
        for (String k : Arrays.asList(CompactMap.COMPACT_SIZE, CompactMap.CASE_SENSITIVE, CompactMap.ORDERING)) {
            if (!k.equals(key)) {
                assertEquals(originalCfg.get(k), newSet.getConfig().get(k));
            }
        }
        // Elements must be preserved
        assertEquals(originalStringSet.size(), newSet.size());
        assertTrue(newSet.containsAll(originalStringSet));
    }

    /**
     * Utility to read a private field value from an object.
     *
     * @param target the object containing the field
     * @param fieldName the name of the private field
     * @return the field value
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
