package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CompactMap_validateAndFinalizeOptions_Test {

    // -----------------------------------------------------------------------
    private static final int DEFAULT_COMPACT_SIZE_VAL;

    private static final boolean DEFAULT_CASE_SENSITIVE_VAL;

    private static final String INNER_MAP_TYPE_KEY;

    /**
     * Test data for ordering compatibility when no source map is supplied.
     */
    private static Stream<Map<String, Object>> noSourceMapOptions() {
        return // unordered (default)
        // unordered (default)
        Stream.of(new HashMap<String, Object>() {

            {
                put(CompactMap.ORDERING, CompactMap.UNORDERED);
            }
        }, // insertion ordering
        new HashMap<String, Object>() {

            {
                put(CompactMap.ORDERING, CompactMap.INSERTION);
            }
        }, // sorted ordering
        new HashMap<String, Object>() {

            {
                put(CompactMap.ORDERING, CompactMap.SORTED);
            }
        }, // reverse ordering
        new HashMap<String, Object>() {

            {
                put(CompactMap.ORDERING, CompactMap.REVERSE);
            }
        });
    }

    /**
     * Test data for valid source‑map compatibility cases.
     */
    private static Stream<Map<String, Object>> compatibleSourceMapOptions() {
        // unordered source (HashMap) with any requested ordering
        Map<String, Object> unorderedSource = new HashMap<>();
        unorderedSource.put(CompactMap.SOURCE_MAP, new HashMap<>());
        // request sorted – should be allowed
        unorderedSource.put(CompactMap.ORDERING, CompactMap.SORTED);
        // sorted source (TreeMap) with unordered request – allowed per spec
        Map<String, Object> sortedSource = new HashMap<>();
        sortedSource.put(CompactMap.SOURCE_MAP, new TreeMap<>());
        sortedSource.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        return Stream.of(unorderedSource, sortedSource);
    }

    /**
     * 1. Default handling – options map is empty **
     */
    @Test
    void defaultOptionsAreApplied() {
        Map<String, Object> options = new HashMap<>();
        // invoke the method under test
        CompactMap.validateAndFinalizeOptions(options);
        // defaults must be present
        assertEquals(DEFAULT_COMPACT_SIZE_VAL, options.get(CompactMap.COMPACT_SIZE), "Default compactSize should be inserted");
        assertEquals(DEFAULT_CASE_SENSITIVE_VAL, options.get(CompactMap.CASE_SENSITIVE), "Default caseSensitive should be inserted");
        // MAP_TYPE is always set (determineMapType always returns a class)
        assertNotNull(options.get(CompactMap.MAP_TYPE), "MAP_TYPE must be resolved and stored");
    }

    /**
     * 2. compactSize less than 2 must cause IllegalArgumentException **
     */
    @Test
    void compactSizeBelowMinimumThrows() {
        Map<String, Object> options = new HashMap<>();
        // invalid value
        options.put(CompactMap.COMPACT_SIZE, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CompactMap.validateAndFinalizeOptions(options));
        assertTrue(ex.getMessage().contains("compactSize"), "Exception message should mention compactSize");
    }

    /**
     * 3. Ordering conflict between source map and requested ordering **
     */
    @Test
    void sourceMapOrderingConflictThrows() {
        Map<String, Object> options = new HashMap<>();
        // source map is a TreeMap → ordered as "sorted"
        Map<String, String> source = new TreeMap<>();
        source.put("a", "1");
        source.put("b", "2");
        options.put(CompactMap.SOURCE_MAP, source);
        // request unordered
        options.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CompactMap.validateAndFinalizeOptions(options));
        // message should contain both the requested and source ordering
        assertTrue(ex.getMessage().contains(CompactMap.UNORDERED));
        assertTrue(ex.getMessage().contains(CompactMap.SORTED));
    }

    /**
     * 4. caseSensitive = false with unordered ordering should wrap in CaseInsensitiveMap **
     */
    @Test
    void caseInsensitiveWrappingWhenUnordered() {
        Map<String, Object> options = new HashMap<>();
        // request unordered ordering (the default) and disable case sensitivity
        options.put(CompactMap.CASE_SENSITIVE, false);
        options.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        // explicitly set a backing map type to make the expectation clear
        options.put(CompactMap.MAP_TYPE, HashMap.class);
        CompactMap.validateAndFinalizeOptions(options);
        // After processing, MAP_TYPE must be CaseInsensitiveMap.class
        assertEquals(CaseInsensitiveMap.class, options.get(CompactMap.MAP_TYPE), "When caseSensitive is false and ordering is unordered, MAP_TYPE should become CaseInsensitiveMap");
        // The original map type must be stored under the private key "innerMapType"
        assertEquals(HashMap.class, options.get(INNER_MAP_TYPE_KEY), "Original map type must be saved as innerMapType");
    }

    /**
     * 5. caseSensitive = false with sorted ordering must NOT wrap (sorted maps handle case itself) **
     */
    @Test
    void caseInsensitiveNotWrappedWhenSorted() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.CASE_SENSITIVE, false);
        options.put(CompactMap.ORDERING, CompactMap.SORTED);
        options.put(CompactMap.MAP_TYPE, TreeMap.class);
        CompactMap.validateAndFinalizeOptions(options);
        // MAP_TYPE should stay as the originally determined type (TreeMap) because sorted maps already handle ordering
        assertEquals(TreeMap.class, options.get(CompactMap.MAP_TYPE), "Sorted ordering should keep the original MAP_TYPE");
        // No innerMapType entry should be added
        assertNull(options.get(INNER_MAP_TYPE_KEY), "innerMapType must not be set when ordering is sorted");
    }

    @ParameterizedTest
    @MethodSource("noSourceMapOptions")
    void orderingWithoutSourceMapIsAccepted(Map<String, Object> options) {
        // The method should not throw and must populate MAP_TYPE and defaults.
        CompactMap.validateAndFinalizeOptions(options);
        assertNotNull(options.get(CompactMap.MAP_TYPE), "MAP_TYPE must be set");
        assertEquals(DEFAULT_COMPACT_SIZE_VAL, options.get(CompactMap.COMPACT_SIZE), "Default compactSize should be present");
        assertEquals(DEFAULT_CASE_SENSITIVE_VAL, options.get(CompactMap.CASE_SENSITIVE), "Default caseSensitive should be present");
    }

    @ParameterizedTest
    @MethodSource("compatibleSourceMapOptions")
    void compatibleSourceMapDoesNotThrow(Map<String, Object> options) {
        // Mock MapUtilities.detectMapOrdering to return the ordering that matches the source map.
        try (MockedStatic<MapUtilities> utilities = Mockito.mockStatic(MapUtilities.class)) {
            Map<?, ?> source = (Map<?, ?>) options.get(CompactMap.SOURCE_MAP);
            String detected = source instanceof TreeMap ? CompactMap.SORTED : CompactMap.UNORDERED;
            utilities.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(detected);
            utilities.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("dummyStructure");
            CompactMap.validateAndFinalizeOptions(options);
        }
        assertNotNull(options.get(CompactMap.MAP_TYPE), "MAP_TYPE must be resolved");
    }

    @Test
    void orderingConflictThrows() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.ORDERING, CompactMap.INSERTION);
        TreeMap<String, String> source = new TreeMap<>();
        source.put("a", "1");
        source.put("b", "2");
        options.put(CompactMap.SOURCE_MAP, source);
        try (MockedStatic<MapUtilities> utilities = Mockito.mockStatic(MapUtilities.class)) {
            utilities.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(CompactMap.SORTED);
            utilities.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("dummy");
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CompactMap.validateAndFinalizeOptions(options));
            assertTrue(ex.getMessage().contains(CompactMap.INSERTION));
            assertTrue(ex.getMessage().contains(CompactMap.SORTED));
        }
    }

    @Test
    void caseInsensitiveWrapWhenUnordered() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.CASE_SENSITIVE, false);
        options.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        // explicit backing map
        options.put(CompactMap.MAP_TYPE, HashMap.class);
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(CaseInsensitiveMap.class, options.get(CompactMap.MAP_TYPE), "MAP_TYPE should be replaced with CaseInsensitiveMap");
        assertEquals(HashMap.class, options.get(INNER_MAP_TYPE_KEY), "Original map type must be stored under INNER_MAP_TYPE");
    }

    @Test
    void caseInsensitiveNoWrapWhenSorted() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.CASE_SENSITIVE, false);
        options.put(CompactMap.ORDERING, CompactMap.SORTED);
        options.put(CompactMap.MAP_TYPE, TreeMap.class);
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(TreeMap.class, options.get(CompactMap.MAP_TYPE), "Sorted ordering must keep original MAP_TYPE");
        assertNull(options.get(INNER_MAP_TYPE_KEY), "INNER_MAP_TYPE must not be set for sorted ordering");
    }

//     @Test
//     void alreadyCaseInsensitiveMapIsNotWrappedAgain() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(CompactMap.CASE_SENSITIVE, false);
//         options.put(CompactMap.ORDERING, CompactMap.INSERTION);
//         options.put(CompactMap.MAP_TYPE, CaseInsensitiveMap.class);
//         // pre‑existing inner type
//         options.put(CompactMap.INNER_MAP_TYPE, HashMap.class);
//         CompactMap.validateAndFinalizeOptions(options);
//         assertEquals(CaseInsensitiveMap.class, options.get(CompactMap.MAP_TYPE), "MAP_TYPE should remain CaseInsensitiveMap");
//         // INNER_MAP_TYPE should stay unchanged (method does not overwrite when already CI)
//         assertEquals(HashMap.class, options.get(CompactMap.INNER_MAP_TYPE));
//     }

    @Test
    void existingDefaultsAreNotOverwritten() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.COMPACT_SIZE, 100);
        options.put(CompactMap.CASE_SENSITIVE, false);
        options.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(100, options.get(CompactMap.COMPACT_SIZE), "Provided compactSize must be retained");
        assertEquals(false, options.get(CompactMap.CASE_SENSITIVE), "Provided caseSensitive must be retained");
        assertNotNull(options.get(CompactMap.MAP_TYPE));
    }

    @Test
    void compactSizeAtMinimumIsAccepted() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.COMPACT_SIZE, 2);
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(2, options.get(CompactMap.COMPACT_SIZE));
        assertNotNull(options.get(CompactMap.MAP_TYPE));
    }

    @Test
    void defaultCompactSizeIsInsertedWhenMissing() {
        Map<String, Object> options = new HashMap<>();
        // No compactSize entry
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(DEFAULT_COMPACT_SIZE_VAL, options.get(CompactMap.COMPACT_SIZE));
    }

    @Test
    void defaultCaseSensitiveIsInsertedWhenMissing() {
        Map<String, Object> options = new HashMap<>();
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(DEFAULT_CASE_SENSITIVE_VAL, options.get(CompactMap.CASE_SENSITIVE));
    }

    @Test
    void sortedSourceAndSortedOrderingAreCompatible() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.ORDERING, CompactMap.SORTED);
        TreeMap<String, String> source = new TreeMap<>();
        source.put("x", "1");
        options.put(CompactMap.SOURCE_MAP, source);
        try (MockedStatic<MapUtilities> utilities = Mockito.mockStatic(MapUtilities.class)) {
            utilities.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(CompactMap.SORTED);
            utilities.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("dummy");
            CompactMap.validateAndFinalizeOptions(options);
        }
        assertNotNull(options.get(CompactMap.MAP_TYPE));
    }

    @Test
    void unorderedSourceAllowsSortedOrderingRequest() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.ORDERING, CompactMap.SORTED);
        HashMap<String, String> source = new HashMap<>();
        source.put("k", "v");
        options.put(CompactMap.SOURCE_MAP, source);
        try (MockedStatic<MapUtilities> utilities = Mockito.mockStatic(MapUtilities.class)) {
            utilities.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(CompactMap.UNORDERED);
            utilities.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("dummy");
            CompactMap.validateAndFinalizeOptions(options);
        }
        assertNotNull(options.get(CompactMap.MAP_TYPE));
    }

//     @Test
//     void caseSensitiveTrueNeverWraps() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(CompactMap.CASE_SENSITIVE, true);
//         options.put(CompactMap.ORDERING, CompactMap.INSERTION);
//         options.put(CompactMap.MAP_TYPE, LinkedHashMap.class);
//         CompactMap.validateAndFinalizeOptions(options);
//         assertEquals(LinkedHashMap.class, options.get(CompactMap.MAP_TYPE), "When caseSensitive is true, MAP_TYPE must stay unchanged");
//         assertNull(options.get(CompactMap.INNER_MAP_TYPE), "INNER_MAP_TYPE must not be set when caseSensitive is true");
//     }

    @Test
    void mapTypeOptionIsAlwaysRecomputed() {
        Map<String, Object> options = new HashMap<>();
        // pre‑existing value
        options.put(CompactMap.MAP_TYPE, LinkedHashMap.class);
        // default ordering
        options.put(CompactMap.ORDERING, CompactMap.UNORDERED);
        CompactMap.validateAndFinalizeOptions(options);
        // The actual class returned by determineMapType for UNORDERED is expected to be HashMap.
        // We only assert that the value has been replaced (i.e., not the original LinkedHashMap).
        assertNotEquals(LinkedHashMap.class, options.get(CompactMap.MAP_TYPE), "MAP_TYPE must be recomputed and replace the pre‑existing entry");
    }

//     @Test
//     void innerMapTypeIsOverwrittenDuringWrap() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(CompactMap.CASE_SENSITIVE, false);
//         options.put(CompactMap.ORDERING, CompactMap.INSERTION);
//         // original map type
//         options.put(CompactMap.MAP_TYPE, TreeMap.class);
//         // stale entry
//         options.put(CompactMap.INNER_MAP_TYPE, LinkedHashMap.class);
//         CompactMap.validateAndFinalizeOptions(options);
//         assertEquals(CaseInsensitiveMap.class, options.get(CompactMap.MAP_TYPE), "MAP_TYPE must become CaseInsensitiveMap after wrap");
//         assertEquals(TreeMap.class, options.get(CompactMap.INNER_MAP_TYPE), "INNER_MAP_TYPE must be overwritten with the actual original map type");
//     }

    @Test
    void nullOptionsMapThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CompactMap.validateAndFinalizeOptions(null));
    }

    @Test
    void invalidOrderingTypeThrowsClassCastException() {
        Map<String, Object> options = new HashMap<>();
        // not a String
        options.put(CompactMap.ORDERING, 123);
        assertThrows(ClassCastException.class, () -> CompactMap.validateAndFinalizeOptions(options));
    }

    @Test
    void invalidCompactSizeTypeThrowsClassCastException() {
        Map<String, Object> options = new HashMap<>();
        // not an int
        options.put(CompactMap.COMPACT_SIZE, "large");
        assertThrows(ClassCastException.class, () -> CompactMap.validateAndFinalizeOptions(options));
    }

    @Test
    void invalidCaseSensitiveTypeThrowsClassCastException() {
        Map<String, Object> options = new HashMap<>();
        // not a boolean
        options.put(CompactMap.CASE_SENSITIVE, "yes");
        assertThrows(ClassCastException.class, () -> CompactMap.validateAndFinalizeOptions(options));
    }

    @Test
    void invalidSourceMapTypeThrowsClassCastException() {
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.SOURCE_MAP, "not a map");
        assertThrows(ClassCastException.class, () -> CompactMap.validateAndFinalizeOptions(options));
    }

    @Test
    void unmodifiableOptionsMapThrowsUnsupportedOperationException() {
        Map<String, Object> modifiable = new HashMap<>();
        Map<String, Object> options = Collections.unmodifiableMap(modifiable);
        // The method will attempt to put entries; an UnsupportedOperationException is expected.
        assertThrows(UnsupportedOperationException.class, () -> CompactMap.validateAndFinalizeOptions(options));
    }
}