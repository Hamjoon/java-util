package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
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

//     public static final Class<? extends Map> DEFAULT_MAP_TYPE = HashMap.class;

    /**
     * Expose the name used to store the original backing‑map type
     * when a {@code CaseInsensitiveMap} wrapper is inserted.
     */
    public static final String INNER_MAP_TYPE = "innerMapType";

    /* -----------------------------------------------------------------
 *  Stub utilities used by the test suite.
 * ----------------------------------------------------------------- */
    class MapUtilities {

        /**
         * Detects the ordering of a map.  The real library contains a fairly
         * sophisticated implementation; for the purposes of the tests we
         * simply recognise the three concrete types used in the test data.
         */
//         static String detectMapOrdering(Map<?, ?> map) {
//             if (map instanceof LinkedHashMap)
//                 return CompactMap.INSERTION;
//             if (map instanceof TreeMap)
//                 return CompactMap.SORTED;
//             // HashMap and any other map are treated as unordered.
//             return CompactMap.UNORDERED;
//         }

        /**
         * Returns a string representation of the map's structure – used only
         * for the exception message in the conflict test.
         */
//         static String getMapStructureString(Map<?, ?> map) {
//             // A simple deterministic representation is sufficient.
//             return "Map[size=" + map.size() + "]";
//         }
    }

    /* -----------------------------------------------------------------
 *  Minimal case‑insensitive map wrapper required for the tests.
 * ----------------------------------------------------------------- */
//     class CaseInsensitiveMap<K, V> extends HashMap<K, V> {
        // The implementation details are irrelevant for the unit‑tests.
    }

    /**
     * Validates and finalises the configuration options for creating a
     * CompactMap.  The method mutates the supplied {@code options} map,
     * inserting defaults and performing all checks required by the test
     * suite.
     *
     * @param options the configuration map (must not be {@code null})
     * @throws IllegalArgumentException if any validation fails
     */
//     public static void validateAndFinalizeOptions(Map<String, Object> options) {
//         Objects.requireNonNull(options, "options map must not be null");
//         /* -------------------------------------------------------------
//          *  1. Apply defaults for missing entries.
//          * ------------------------------------------------------------- */
//         if (!options.containsKey(COMPACT_SIZE)) {
//             options.put(COMPACT_SIZE, DEFAULT_COMPACT_SIZE);
//         }
//         if (!options.containsKey(CASE_SENSITIVE)) {
//             options.put(CASE_SENSITIVE, DEFAULT_CASE_SENSITIVE);
//         }
//         if (!options.containsKey(ORDERING)) {
//             options.put(ORDERING, UNORDERED);
//         }
//         // -----------------------------------------------------------------
//         // 2. Validate compactSize
//         // -----------------------------------------------------------------
//         int compactSize = (int) options.get(COMPACT_SIZE);
//         if (compactSize < 2) {
//             throw new IllegalArgumentException("compactSize must be >= 2");
//         }
//         // -----------------------------------------------------------------
//         // 3. Determine ordering (already stored as a String)
//         // -----------------------------------------------------------------
//         String ordering = (String) options.get(ORDERING);
//         if (!UNORDERED.equals(ordering) && !SORTED.equals(ordering) && !REVERSE.equals(ordering) && !INSERTION.equals(ordering)) {
//             throw new IllegalArgumentException("Invalid ordering: " + ordering);
//         }
//         // -----------------------------------------------------------------
//         // 4. Resolve map type (either supplied or derived from ordering)
//         // -----------------------------------------------------------------
//         Class<? extends Map> mapType;
//         if (options.containsKey(MAP_TYPE)) {
//             // The caller supplied a map type – trust it for now; later we will
//             // verify compatibility with the ordering.
//             mapType = (Class<? extends Map>) options.get(MAP_TYPE);
//         } else {
//             // No explicit map type – infer a sensible default.
//             switch(ordering) {
//                 case INSERTION:
//                     mapType = LinkedHashMap.class;
//                     break;
//                 case SORTED:
//                 case REVERSE:
//                     mapType = TreeMap.class;
//                     break;
//                 case UNORDERED:
//                 default:
//                     mapType = HashMap.class;
//                     break;
//             }
//             options.put(MAP_TYPE, mapType);
//         }
//         // -----------------------------------------------------------------
//         // 5. Validate map type compatibility with ordering
//         // -----------------------------------------------------------------
//         if (SORTED.equals(ordering) || REVERSE.equals(ordering)) {
//             // Sorted/reverse ordering requires a SortedMap implementation.
//             if (!SortedMap.class.isAssignableFrom(mapType)) {
//                 throw new IllegalArgumentException("Map type " + mapType.getSimpleName() + " is not compatible with ordering '" + ordering + "'");
//             }
//         } else if (INSERTION.equals(ordering)) {
//             // Insertion ordering requires a LinkedHashMap (or subclass).
//             if (!LinkedHashMap.class.isAssignableFrom(mapType)) {
//                 throw new IllegalArgumentException("Map type " + mapType.getSimpleName() + " is not compatible with ordering 'insertion'");
//             }
//         }
//         // UNORDERED has no special requirements.
//         // -----------------------------------------------------------------
//         // 6. Source‑map compatibility (if a source map is supplied)
//         // -----------------------------------------------------------------
//         if (options.containsKey(SOURCE_MAP)) {
//             Object srcObj = options.get(SOURCE_MAP);
//             if (!(srcObj instanceof Map)) {
//                 throw new IllegalArgumentException("sourceMap must be a Map");
//             }
//             Map<?, ?> sourceMap = (Map<?, ?>) srcObj;
//             // Detect the source map's ordering via the utility class.
//             String sourceOrdering = MapUtilities.detectMapOrdering(sourceMap);
//             // If the requested ordering is not UNORDERED and it differs from the
//             // source map's ordering we must reject it.
//             if (!UNORDERED.equals(ordering) && !ordering.equals(sourceOrdering)) {
//                 String structure = MapUtilities.getMapStructureString(sourceMap);
//                 throw new IllegalArgumentException("Requested ordering '" + ordering + "' conflicts with source map's ordering '" + sourceOrdering + "'. Source map: " + structure);
//             }
//         }
//         // -----------------------------------------------------------------
//         // 7. Case‑insensitivity handling
//         // -----------------------------------------------------------------
//         boolean caseSensitive = (boolean) options.get(CASE_SENSITIVE);
//         if (!caseSensitive && !(SORTED.equals(ordering) || REVERSE.equals(ordering))) {
//             // Remember the original map type and replace it with the wrapper.
//             options.put(INNER_MAP_TYPE, mapType);
//             options.put(MAP_TYPE, CaseInsensitiveMap.class);
//         }
//         // All defaults are now present and the configuration is validated.
//     }

    /* -----------------------------------------------------------------
     *  1. Validation of compactSize – must be >= 2
     * ----------------------------------------------------------------- */
//     @Test
//     void compactSizeBelowMinimumThrows() {
//         Map<String, Object> options = new HashMap<>();
//         // illegal value
//         options.put(COMPACT_SIZE, 1);
//         // ordering required for later checks
//         options.put(ORDERING, UNORDERED);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CompactMap.validateAndFinalizeOptions(options));
//         assertTrue(ex.getMessage().contains("compactSize must be >= 2"));
//     }

    /* -----------------------------------------------------------------
     *  2. Default values are added when absent
     * ----------------------------------------------------------------- */
//     @Test
//     void defaultValuesAreAdded() {
//         Map<String, Object> options = new HashMap<>();
//         // No entries – let the method fill defaults
//         CompactMap.validateAndFinalizeOptions(options);
//         // defaults for compactSize and caseSensitive
//         assertEquals(DEFAULT_COMPACT_SIZE, options.get(COMPACT_SIZE));
//         assertEquals(DEFAULT_CASE_SENSITIVE, options.get(CASE_SENSITIVE));
//         // MAP_TYPE should be the default map type (HashMap) when no ordering is supplied
//         assertEquals(DEFAULT_MAP_TYPE, options.get(MAP_TYPE));
//     }

    /* -----------------------------------------------------------------
     *  3. Source‑map ordering conflict produces an IllegalArgumentException
     * ----------------------------------------------------------------- */
//     @Test
//     void sourceMapOrderingConflictThrows() {
//         Map<String, Object> source = new LinkedHashMap<>();
//         source.put("a", 1);
//         source.put("b", 2);
//         Map<String, Object> options = new HashMap<>();
//         // request sorted ordering
//         options.put(ORDERING, SORTED);
//         // provide a source map
//         options.put(SOURCE_MAP, source);
//         // Mock static utility methods
//         try (MockedStatic<MapUtilities> mu = mockStatic(MapUtilities.class)) {
//             mu.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(INSERTION);
//             mu.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("mockedStructure");
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CompactMap.validateAndFinalizeOptions(options));
//             String msg = ex.getMessage();
//             assertTrue(msg.contains("Requested ordering 'sorted' conflicts with source map's ordering 'insertion'"));
//             assertTrue(msg.contains("mockedStructure"));
//         }
//     }

    /* -----------------------------------------------------------------
     *  4. When caseSensitive == false and ordering is not sorted/reverse,
     *     the map type is switched to CaseInsensitiveMap and the original
     *     type is stored under INNER_MAP_TYPE.
     * ----------------------------------------------------------------- */
//     @Test
//     void caseInsensitiveAdjustmentIsApplied() {
//         Map<String, Object> options = new HashMap<>();
//         // request case‑insensitive
//         options.put(CASE_SENSITIVE, false);
//         // not sorted / reverse
//         options.put(ORDERING, UNORDERED);
//         // explicit map type
//         options.put(MAP_TYPE, HashMap.class);
//         CompactMap.validateAndFinalizeOptions(options);
//         // original type should be saved
//         assertEquals(HashMap.class, options.get(INNER_MAP_TYPE));
//         // map type should now be CaseInsensitiveMap
//         assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
//     }

    /* -----------------------------------------------------------------
     *  5. When caseSensitive == true no adjustment occurs
     * ----------------------------------------------------------------- */
//     @Test
//     void caseSensitiveTrueLeavesMapTypeUnchanged() {
//         Map<String, Object> options = new HashMap<>();
//         // default – case‑sensitive
//         options.put(CASE_SENSITIVE, true);
//         options.put(ORDERING, UNORDERED);
//         // do not set MAP_TYPE – let determineMapType decide (default is HashMap)
//         CompactMap.validateAndFinalizeOptions(options);
//         // MAP_TYPE should be the default map type (HashMap) and no INNER_MAP_TYPE entry
//         assertEquals(DEFAULT_MAP_TYPE, options.get(MAP_TYPE));
//         assertNull(options.get(INNER_MAP_TYPE));
//     }

    /* -----------------------------------------------------------------
     *  6. Default ordering when omitted (ordering defaults to UNORDERED)
     * ----------------------------------------------------------------- */
//     @Test
//     void defaultOrderingWhenOmitted() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(COMPACT_SIZE, 12);
//         options.put(CASE_SENSITIVE, true);
//         // ORDERING key is intentionally omitted
//         CompactMap.validateAndFinalizeOptions(options);
//         // ordering defaults to UNORDERED internally, resulting map type = HashMap
//         assertEquals(DEFAULT_MAP_TYPE, options.get(MAP_TYPE));
//         assertEquals(12, options.get(COMPACT_SIZE));
//         assertEquals(true, options.get(CASE_SENSITIVE));
//     }

    /* -----------------------------------------------------------------
     *  7. Source map compatible ordering (insertion) – no exception
     * ----------------------------------------------------------------- */
//     @Test
//     void sourceMapCompatibleInsertionOrdering() {
//         Map<String, Object> source = new LinkedHashMap<>();
//         source.put("a", 1);
//         source.put("b", 2);
//         source.put("c", 3);
//         Map<String, Object> options = new HashMap<>();
//         options.put(ORDERING, INSERTION);
//         options.put(COMPACT_SIZE, 20);
//         options.put(CASE_SENSITIVE, true);
//         options.put(SOURCE_MAP, source);
//         // Mock MapUtilities to report the source map as INSERTION
//         try (MockedStatic<MapUtilities> mu = mockStatic(MapUtilities.class)) {
//             mu.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(INSERTION);
//             mu.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("ignored");
//             CompactMap.validateAndFinalizeOptions(options);
//         }
//         // Insertion ordering should resolve to LinkedHashMap as the backing type
//         assertEquals(LinkedHashMap.class, options.get(MAP_TYPE));
//         assertEquals(20, options.get(COMPACT_SIZE));
//         assertEquals(true, options.get(CASE_SENSITIVE));
//     }

    /* -----------------------------------------------------------------
     *  8. Source map present but ordering UNORDERED – no conflict
     * ----------------------------------------------------------------- */
//     @Test
//     void sourceMapUnorderedNoConflict() {
//         Map<String, Object> source = new HashMap<>();
//         source.put("x", 10);
//         source.put("y", 20);
//         Map<String, Object> options = new HashMap<>();
//         options.put(ORDERING, UNORDERED);
//         options.put(COMPACT_SIZE, 25);
//         options.put(CASE_SENSITIVE, true);
//         options.put(SOURCE_MAP, source);
//         // Mock detection to return UNORDERED (any value works because ordering is UNORDERED)
//         try (MockedStatic<MapUtilities> mu = mockStatic(MapUtilities.class)) {
//             mu.when(() -> MapUtilities.detectMapOrdering(source)).thenReturn(UNORDERED);
//             mu.when(() -> MapUtilities.getMapStructureString(source)).thenReturn("ignored");
//             CompactMap.validateAndFinalizeOptions(options);
//         }
//         // Unordered ordering resolves to the default HashMap
//         assertEquals(HashMap.class, options.get(MAP_TYPE));
//         assertEquals(25, options.get(COMPACT_SIZE));
//         assertEquals(true, options.get(CASE_SENSITIVE));
//     }

    /* -----------------------------------------------------------------
     *  9. Custom mapType with caseSensitive true – map type unchanged
     * ----------------------------------------------------------------- */
//     @Test
//     void customMapTypeWithCaseSensitiveTrue() {
//         Map<String, Object> options = new HashMap<>();
//         // explicit map type
//         options.put(MAP_TYPE, TreeMap.class);
//         options.put(ORDERING, SORTED);
//         options.put(COMPACT_SIZE, 30);
//         options.put(CASE_SENSITIVE, true);
//         CompactMap.validateAndFinalizeOptions(options);
//         // The supplied map type must be kept unchanged
//         assertEquals(TreeMap.class, options.get(MAP_TYPE));
//         assertEquals(30, options.get(COMPACT_SIZE));
//         assertEquals(true, options.get(CASE_SENSITIVE));
//     }

    /* -----------------------------------------------------------------
     * 10. Missing compactSize – default added, caseSensitive false triggers conversion
     * ----------------------------------------------------------------- */
//     @Test
//     void missingCompactSizeDefaultAddedAndCaseInsensitiveConversion() {
//         Map<String, Object> options = new HashMap<>();
//         // request case‑insensitive
//         options.put(CASE_SENSITIVE, false);
//         // unordered ordering
//         options.put(ORDERING, UNORDERED);
//         // COMPACT_SIZE omitted
//         CompactMap.validateAndFinalizeOptions(options);
//         // Default compact size should be inserted
//         assertEquals(DEFAULT_COMPACT_SIZE, options.get(COMPACT_SIZE));
//         // Case‑insensitive conversion should have occurred
//         assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
//         assertEquals(HashMap.class, options.get(INNER_MAP_TYPE));
//         assertEquals(false, options.get(CASE_SENSITIVE));
//     }

    /* -----------------------------------------------------------------
     * 11. Missing caseSensitive – default added, map type stays default
     * ----------------------------------------------------------------- */
//     @Test
//     void missingCaseSensitiveDefaultAdded() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(ORDERING, UNORDERED);
//         options.put(COMPACT_SIZE, 18);
//         // CASE_SENSITIVE omitted
//         CompactMap.validateAndFinalizeOptions(options);
//         // default true
//         assertEquals(true, options.get(CASE_SENSITIVE));
//         assertEquals(18, options.get(COMPACT_SIZE));
//         assertEquals(HashMap.class, options.get(MAP_TYPE));
//     }

    /* -----------------------------------------------------------------
     * 12. Reverse ordering does NOT trigger case‑insensitive conversion
     * ----------------------------------------------------------------- */
//     @Test
//     void reverseOrderingNoCaseInsensitiveConversion() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(ORDERING, REVERSE);
//         options.put(COMPACT_SIZE, 22);
//         // false, but ordering is REVERSE
//         options.put(CASE_SENSITIVE, false);
//         CompactMap.validateAndFinalizeOptions(options);
//         // Reverse ordering is treated like sorted, so backing map should be TreeMap
//         assertEquals(TreeMap.class, options.get(MAP_TYPE));
//         // No conversion to CaseInsensitiveMap
//         assertNull(options.get(INNER_MAP_TYPE));
//         assertEquals(false, options.get(CASE_SENSITIVE));
//     }

    /* -----------------------------------------------------------------
     * 13. Case‑insensitive conversion with unordered ordering and custom inner map
     * ----------------------------------------------------------------- */
//     @Test
//     void caseInsensitiveWithUnorderedAndCustomInnerMap() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(ORDERING, UNORDERED);
//         options.put(COMPACT_SIZE, 16);
//         options.put(CASE_SENSITIVE, false);
//         // non‑case‑insensitive map type
//         options.put(MAP_TYPE, LinkedHashMap.class);
//         CompactMap.validateAndFinalizeOptions(options);
//         // Original map type stored, MAP_TYPE switched to CaseInsensitiveMap
//         assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
//         assertEquals(LinkedHashMap.class, options.get(INNER_MAP_TYPE));
//         assertEquals(16, options.get(COMPACT_SIZE));
//         assertEquals(false, options.get(CASE_SENSITIVE));
//     }

    /* -----------------------------------------------------------------
     * 14. Existing COMPACT_SIZE not overridden by defaults
     * ----------------------------------------------------------------- */
//     @Test
//     void existingCompactSizePreserved() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(COMPACT_SIZE, 40);
//         options.put(ORDERING, UNORDERED);
//         CompactMap.validateAndFinalizeOptions(options);
//         assertEquals(40, options.get(COMPACT_SIZE));
//         assertEquals(HashMap.class, options.get(MAP_TYPE));
//     }

    /* -----------------------------------------------------------------
     * 15. Existing CASE_SENSITIVE false – conversion still applied
     * ----------------------------------------------------------------- */
//     @Test
//     void existingCaseSensitiveFalseTriggersConversion() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(CASE_SENSITIVE, false);
//         options.put(ORDERING, UNORDERED);
//         // No MAP_TYPE supplied – default will be HashMap
//         CompactMap.validateAndFinalizeOptions(options);
//         assertEquals(false, options.get(CASE_SENSITIVE));
//         assertEquals(CaseInsensitiveMap.class, options.get(MAP_TYPE));
//         assertEquals(HashMap.class, options.get(INNER_MAP_TYPE));
//     }

    /* -----------------------------------------------------------------
     * 16. Null options map – should throw NullPointerException
     * ----------------------------------------------------------------- */
//     @Test
//     void nullOptionsMapThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> CompactMap.validateAndFinalizeOptions(null));
//     }
}