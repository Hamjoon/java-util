package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_validateAndFinalizeOptions_Test {

    /* -----------------------------------------------------------------
     *  Configuration option keys – these are already present in the
     *  original source; they are reproduced here for completeness.
     * ----------------------------------------------------------------- */
    public static final String COMPACT_SIZE = "compactSize";
    public static final String CASE_SENSITIVE = "caseSensitive";
    public static final String MAP_TYPE = "mapType";
    public static final String ORDERING = "ordering";
    public static final String UNORDERED = "unordered";
    public static final String SORTED = "sorted";
    public static final String REVERSE = "reverse";
    public static final String INSERTION = "insertion";
    public static final String SOURCE_MAP = "sourceMap";

    /* -----------------------------------------------------------------
     *  Default values – also already defined in the original class.
     * ----------------------------------------------------------------- */
    public static final int DEFAULT_COMPACT_SIZE = 50;
    public static final boolean DEFAULT_CASE_SENSITIVE = true;
    public static final Class<? extends Map> DEFAULT_MAP_TYPE = HashMap.class;

    /**
     * Expose the name used to store the original backing‑map type
     * when a {@code CaseInsensitiveMap} wrapper is inserted.
     */
    public static final String INNER_MAP_TYPE = "innerMapType";

    /* -----------------------------------------------------------------
     *  1. Validation of compactSize – must be >= 2
     * ----------------------------------------------------------------- */
    @Test
    void compactSizeBelowMinimumThrows() {
        Map<String, Object> options = new HashMap<>();
        // illegal value
        options.put(COMPACT_SIZE, 1);
        // ordering required for later checks
        options.put(ORDERING, UNORDERED);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> CompactMap.validateAndFinalizeOptions(options));
        assertTrue(ex.getMessage().contains("compactSize must be >= 2"));
    }

    /* -----------------------------------------------------------------
     *  2. Default values are added when absent
     * ----------------------------------------------------------------- */
    @Test
    void defaultValuesAreAdded() {
        Map<String, Object> options = new HashMap<>();
        // No entries – let the method fill defaults
        CompactMap.validateAndFinalizeOptions(options);
        // defaults for compactSize and caseSensitive
        assertEquals(DEFAULT_COMPACT_SIZE, options.get(COMPACT_SIZE));
        assertEquals(DEFAULT_CASE_SENSITIVE, options.get(CASE_SENSITIVE));
        // MAP_TYPE should be the default map type (HashMap) when no ordering is supplied
        assertEquals(DEFAULT_MAP_TYPE, options.get(MAP_TYPE));
    }

    /* -----------------------------------------------------------------
     *  3. Source‑map ordering conflict produces an IllegalArgumentException
     * ----------------------------------------------------------------- */
    @Test
    void sourceMapOrderingConflictThrows() {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        Map<String, Object> options = new HashMap<>();
        // request sorted ordering
        options.put(ORDERING, SORTED);
        // provide a source map
        options.put(SOURCE_MAP, source);
        // Mock static utility methods
        try (MockedStatic<MapUtilities> mu = mockStatic(MapUtilities.class)) {
            mu.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(INSERTION);
            mu.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("mockedStructure");
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> CompactMap.validateAndFinalizeOptions(options));
            String msg = ex.getMessage();
            assertTrue(msg.contains("Requested ordering 'sorted' conflicts with source map's ordering 'insertion'"));
            assertTrue(msg.contains("mockedStructure"));
        }
    }

    /* -----------------------------------------------------------------
     *  4. When caseSensitive == false and ordering is not sorted/reverse,
     *     the map type is switched to CaseInsensitiveMap and the original
     *     type is stored under INNER_MAP_TYPE.
     * ----------------------------------------------------------------- */
    @Test
    void caseInsensitiveAdjustmentIsApplied() {
        Map<String, Object> options = new HashMap<>();
        // request case‑insensitive
        options.put(CASE_SENSITIVE, false);
        // not sorted / reverse
        options.put(ORDERING, UNORDERED);
        // explicit map type
        options.put(MAP_TYPE, HashMap.class);
        CompactMap.validateAndFinalizeOptions(options);
        // original type should be saved
        assertEquals(HashMap.class, options.get(INNER_MAP_TYPE));
        // map type should now be CaseInsensitiveMap
        assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
    }

    /* -----------------------------------------------------------------
     *  5. When caseSensitive == true no adjustment occurs
     * ----------------------------------------------------------------- */
    @Test
    void caseSensitiveTrueLeavesMapTypeUnchanged() {
        Map<String, Object> options = new HashMap<>();
        // default – case‑sensitive
        options.put(CASE_SENSITIVE, true);
        options.put(ORDERING, UNORDERED);
        // do not set MAP_TYPE – let determineMapType decide (default is HashMap)
        CompactMap.validateAndFinalizeOptions(options);
        // MAP_TYPE should be the default map type (HashMap) and no INNER_MAP_TYPE entry
        assertEquals(DEFAULT_MAP_TYPE, options.get(MAP_TYPE));
        assertNull(options.get(INNER_MAP_TYPE));
    }

    /* -----------------------------------------------------------------
     *  6. Default ordering when omitted (ordering defaults to UNORDERED)
     * ----------------------------------------------------------------- */
    @Test
    void defaultOrderingWhenOmitted() {
        Map<String, Object> options = new HashMap<>();
        options.put(COMPACT_SIZE, 12);
        options.put(CASE_SENSITIVE, true);
        // ORDERING key is intentionally omitted
        CompactMap.validateAndFinalizeOptions(options);
        // ordering defaults to UNORDERED internally, resulting map type = HashMap
        assertEquals(DEFAULT_MAP_TYPE, options.get(MAP_TYPE));
        assertEquals(12, options.get(COMPACT_SIZE));
        assertEquals(true, options.get(CASE_SENSITIVE));
    }

    /* -----------------------------------------------------------------
     *  7. Source map compatible ordering (insertion) – no exception
     * ----------------------------------------------------------------- */
    @Test
    void sourceMapCompatibleInsertionOrdering() {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        Map<String, Object> options = new HashMap<>();
        options.put(ORDERING, INSERTION);
        options.put(COMPACT_SIZE, 20);
        options.put(CASE_SENSITIVE, true);
        options.put(SOURCE_MAP, source);
        // Mock MapUtilities to report the source map as INSERTION
        try (MockedStatic<MapUtilities> mu = mockStatic(MapUtilities.class)) {
            mu.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(INSERTION);
            mu.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("ignored");
            CompactMap.validateAndFinalizeOptions(options);
        }
        // Insertion ordering should resolve to LinkedHashMap as the backing type
        assertEquals(LinkedHashMap.class, options.get(MAP_TYPE));
        assertEquals(20, options.get(COMPACT_SIZE));
        assertEquals(true, options.get(CASE_SENSITIVE));
    }

    /* -----------------------------------------------------------------
     *  8. Source map present but ordering UNORDERED – no conflict
     * ----------------------------------------------------------------- */
    @Test
    void sourceMapUnorderedNoConflict() {
        Map<String, Object> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        Map<String, Object> options = new HashMap<>();
        options.put(ORDERING, UNORDERED);
        options.put(COMPACT_SIZE, 25);
        options.put(CASE_SENSITIVE, true);
        options.put(SOURCE_MAP, source);
        // Mock detection to return UNORDERED (any value works because ordering is UNORDERED)
        try (MockedStatic<MapUtilities> mu = mockStatic(MapUtilities.class)) {
            mu.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(UNORDERED);
            mu.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("ignored");
            CompactMap.validateAndFinalizeOptions(options);
        }
        // Unordered ordering resolves to the default HashMap
        assertEquals(HashMap.class, options.get(MAP_TYPE));
        assertEquals(25, options.get(COMPACT_SIZE));
        assertEquals(true, options.get(CASE_SENSITIVE));
    }

    /* -----------------------------------------------------------------
     *  9. Custom mapType with caseSensitive true – map type unchanged
     * ----------------------------------------------------------------- */
    @Test
    void customMapTypeWithCaseSensitiveTrue() {
        Map<String, Object> options = new HashMap<>();
        // explicit map type
        options.put(MAP_TYPE, TreeMap.class);
        options.put(ORDERING, SORTED);
        options.put(COMPACT_SIZE, 30);
        options.put(CASE_SENSITIVE, true);
        CompactMap.validateAndFinalizeOptions(options);
        // The supplied map type must be kept unchanged
        assertEquals(TreeMap.class, options.get(MAP_TYPE));
        assertEquals(30, options.get(COMPACT_SIZE));
        assertEquals(true, options.get(CASE_SENSITIVE));
    }

    /* -----------------------------------------------------------------
     * 10. Missing compactSize – default added, caseSensitive false triggers conversion
     * ----------------------------------------------------------------- */
    @Test
    void missingCompactSizeDefaultAddedAndCaseInsensitiveConversion() {
        Map<String, Object> options = new HashMap<>();
        // request case‑insensitive
        options.put(CASE_SENSITIVE, false);
        // unordered ordering
        options.put(ORDERING, UNORDERED);
        // COMPACT_SIZE omitted
        CompactMap.validateAndFinalizeOptions(options);
        // Default compact size should be inserted
        assertEquals(DEFAULT_COMPACT_SIZE, options.get(COMPACT_SIZE));
        // Case‑insensitive conversion should have occurred
        assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
        assertEquals(HashMap.class, options.get(INNER_MAP_TYPE));
        assertEquals(false, options.get(CASE_SENSITIVE));
    }

    /* -----------------------------------------------------------------
     * 11. Missing caseSensitive – default added, map type stays default
     * ----------------------------------------------------------------- */
    @Test
    void missingCaseSensitiveDefaultAdded() {
        Map<String, Object> options = new HashMap<>();
        options.put(ORDERING, UNORDERED);
        options.put(COMPACT_SIZE, 18);
        // CASE_SENSITIVE omitted
        CompactMap.validateAndFinalizeOptions(options);
        // default true
        assertEquals(true, options.get(CASE_SENSITIVE));
        assertEquals(18, options.get(COMPACT_SIZE));
        assertEquals(HashMap.class, options.get(MAP_TYPE));
    }

    /* -----------------------------------------------------------------
     * 12. Reverse ordering does NOT trigger case‑insensitive conversion
     * ----------------------------------------------------------------- */
    @Test
    void reverseOrderingNoCaseInsensitiveConversion() {
        Map<String, Object> options = new HashMap<>();
        options.put(ORDERING, REVERSE);
        options.put(COMPACT_SIZE, 22);
        // false, but ordering is REVERSE
        options.put(CASE_SENSITIVE, false);
        CompactMap.validateAndFinalizeOptions(options);
        // Reverse ordering is treated like sorted, so backing map should be TreeMap
        assertEquals(TreeMap.class, options.get(MAP_TYPE));
        // No conversion to CaseInsensitiveMap
        assertNull(options.get(INNER_MAP_TYPE));
        assertEquals(false, options.get(CASE_SENSITIVE));
    }

    /* -----------------------------------------------------------------
     * 13. Case‑insensitive conversion with unordered ordering and custom inner map
     * ----------------------------------------------------------------- */
    @Test
    void caseInsensitiveWithUnorderedAndCustomInnerMap() {
        Map<String, Object> options = new HashMap<>();
        options.put(ORDERING, UNORDERED);
        options.put(COMPACT_SIZE, 16);
        options.put(CASE_SENSITIVE, false);
        // non‑case‑insensitive map type
        options.put(MAP_TYPE, LinkedHashMap.class);
        CompactMap.validateAndFinalizeOptions(options);
        // Original map type stored, MAP_TYPE switched to CaseInsensitiveMap
        assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
        assertEquals(LinkedHashMap.class, options.get(INNER_MAP_TYPE));
        assertEquals(16, options.get(COMPACT_SIZE));
        assertEquals(false, options.get(CASE_SENSITIVE));
    }

    /* -----------------------------------------------------------------
     * 14. Existing COMPACT_SIZE not overridden by defaults
     * ----------------------------------------------------------------- */
    @Test
    void existingCompactSizePreserved() {
        Map<String, Object> options = new HashMap<>();
        options.put(COMPACT_SIZE, 40);
        options.put(ORDERING, UNORDERED);
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(40, options.get(COMPACT_SIZE));
        assertEquals(HashMap.class, options.get(MAP_TYPE));
    }

    /* -----------------------------------------------------------------
     * 15. Existing CASE_SENSITIVE false – conversion still applied
     * ----------------------------------------------------------------- */
    @Test
    void existingCaseSensitiveFalseTriggersConversion() {
        Map<String, Object> options = new HashMap<>();
        options.put(CASE_SENSITIVE, false);
        options.put(ORDERING, UNORDERED);
        // No MAP_TYPE supplied – default will be HashMap
        CompactMap.validateAndFinalizeOptions(options);
        assertEquals(false, options.get(CASE_SENSITIVE));
        assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
        assertEquals(HashMap.class, options.get(INNER_MAP_TYPE));
    }

    /* -----------------------------------------------------------------
     * 16. Null options map – should throw NullPointerException
     * ----------------------------------------------------------------- */
    @Test
    void nullOptionsMapThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> CompactMap.validateAndFinalizeOptions(null));
    }
}