package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class CompactMap_newMap_Test {

//     private MockedStatic<ReflectionUtils> reflectionMock;

//     @BeforeEach
    void setupBeforeEach() {
        // By default, pretend the Java compiler is present.
//         reflectionMock = mockStatic(ReflectionUtils.class);
        reflectionMock.when(ReflectionUtils::isJavaCompilerAvailable).thenReturn(true);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid side‑effects on other tests.
        reflectionMock.close();
    }

//     private static Stream<Arguments> orderingProvider() {
//         return Stream.of(Arguments.of(TreeMap.class, SORTED, Arrays.asList(1, 2, 3)), Arguments.of(TreeMap.class, REVERSE, Arrays.asList(3, 2, 1)));
//     }

    public static boolean isJavaCompilerAvailable() {
        try {
            // The ToolProvider returns null when the compiler is not present
            // (e.g., when running on a JRE without the JDK tools).
            return javax.tools.ToolProvider.getSystemJavaCompiler() != null;
        } catch (Throwable ignored) {
            // Any error (SecurityException, NoClassDefFoundError, etc.) means
            // the compiler cannot be used.
            return false;
        }
    }

//     @Test
//     void testNewMapCreatesMapAndCopiesSource() {
//         // GIVEN – a fully‑populated options map
//         Map<String, Object> options = new HashMap<>();
//         options.put(CASE_SENSITIVE, true);
//         options.put(COMPACT_SIZE, 3);
//         options.put(MAP_TYPE, HashMap.class);
//         options.put(SINGLE_KEY, "id");
//         options.put(ORDERING, UNORDERED);
//         Map<String, Integer> source = new HashMap<>();
//         source.put("alpha", 1);
//         source.put("beta", 2);
//         options.put(SOURCE_MAP, source);
//         // WHEN – a CompactMap is created via the static factory
//         CompactMap<String, Integer> map = CompactMap.newMap(options);
//         // THEN – the result respects the contract
//         assertNotNull(map, "newMap should never return null");
//         assertInstanceOf(CompactMap.class, map, "Result must be a CompactMap (or subclass)");
//         assertEquals(2, map.size(), "All entries from the source map must be copied");
//         assertEquals(1, map.get("alpha"));
//         assertEquals(2, map.get("beta"));
//         // The returned map must be a distinct instance – modifications to it must not affect the source.
//         map.put("gamma", 3);
//         assertEquals(2, source.size(), "Source map must remain unchanged after modifications to the CompactMap");
//     }

//     @Test
//     void testNewMapThrowsWhenCompilerUnavailable() {
//         // GIVEN – compiler availability is forced to false
//         reflectionMock.reset();
//         reflectionMock.when(ReflectionUtils::isJavaCompilerAvailable).thenReturn(false);
//         Map<String, Object> options = new HashMap<>();
//         // minimal valid options
//         options.put(MAP_TYPE, HashMap.class);
//         // WHEN / THEN – an IllegalStateException is thrown
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options), "When the compiler is unavailable newMap must throw IllegalStateException");
//         assertTrue(ex.getMessage().contains("CompactMap dynamic subclassing requires the Java Compiler"), "Exception message should explain the missing compiler");
//     }

//     @Test
//     void testNewMapUsesDefaultsWhenOptionsEmpty() {
//         // GIVEN – an empty options map
//         Map<String, Object> options = new HashMap<>();
//         // WHEN – a CompactMap is created
//         CompactMap<String, Object> map = CompactMap.newMap(options);
//         // THEN – defaults are applied (case‑sensitive, HashMap backing, etc.)
//         assertNotNull(map);
//         assertInstanceOf(CompactMap.class, map);
//         // The generated class name encodes the default configuration.
//         String className = map.getClass().getName();
//         assertTrue(className.contains("HashMap_CS_S50_id_Unord"), "Generated class name should reflect default options: " + className);
//     }

//     @Test
//     void testNewMapSucceedsWhenCompilerAvailableEvenIfOptionsEmpty() {
//         // GIVEN – compiler is available (default) and options map is empty
//         Map<String, Object> options = new HashMap<>();
//         // WHEN – newMap is invoked
//         CompactMap<String, Object> map = CompactMap.newMap(options);
//         // THEN – a non‑null CompactMap instance is returned
//         assertNotNull(map);
//         assertInstanceOf(CompactMap.class, map);
//     }

//     @Test
//     void testNewMapCopiesEntriesFromSourceMap() {
//         Map<String, Object> options = new HashMap<>();
//         Map<String, Integer> source = new LinkedHashMap<>();
//         source.put("a", 1);
//         source.put("b", 2);
//         options.put(SOURCE_MAP, source);
//         CompactMap<String, Integer> map = CompactMap.newMap(options);
//         assertEquals(2, map.size());
//         assertEquals(1, map.get("a"));
//         assertEquals(2, map.get("b"));
//     }

//     @Test
//     void testLinkedHashMapPreservesInsertionOrder() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(MAP_TYPE, LinkedHashMap.class);
//         // explicit ordering to avoid defaults
//         options.put(ORDERING, INSERTION);
//         CompactMap<String, Integer> map = CompactMap.newMap(options);
//         map.put("x", 1);
//         map.put("y", 2);
//         map.put("z", 3);
//         List<String> keys = new ArrayList<>(map.keySet());
//         assertEquals(Arrays.asList("x", "y", "z"), keys, "Insertion order must be preserved for LinkedHashMap backing");
//     }

//     @Test
//     void testCaseInsensitiveMapWrapsInnerMap() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(MAP_TYPE, CaseInsensitiveMap.class);
//         // innerMapType is not a public constant; use the literal key expected by the implementation
//         options.put("innerMapType", HashMap.class);
//         // ensure case‑insensitivity
//         options.put(CASE_SENSITIVE, false);
//         CompactMap<String, Integer> map = CompactMap.newMap(options);
//         map.put("Key", 10);
//         // Access with different case – should resolve to the same entry
//         assertEquals(10, map.get("key"));
//         assertEquals(10, map.get("KEY"));
//     }

//     @Test
//     void testSortedOrderingWithTreeMap() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(MAP_TYPE, TreeMap.class);
//         options.put(ORDERING, SORTED);
//         CompactMap<Integer, String> map = CompactMap.newMap(options);
//         map.put(3, "c");
//         map.put(1, "a");
//         map.put(2, "b");
//         List<Integer> keys = new ArrayList<>(map.keySet());
//         assertEquals(Arrays.asList(1, 2, 3), keys, "Keys must be sorted in natural order when ORDERING=sorted");
//     }

//     @Test
//     void testReverseOrderingWithTreeMap() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(MAP_TYPE, TreeMap.class);
//         options.put(ORDERING, REVERSE);
//         CompactMap<Integer, String> map = CompactMap.newMap(options);
//         map.put(1, "a");
//         map.put(3, "c");
//         map.put(2, "b");
//         List<Integer> keys = new ArrayList<>(map.keySet());
//         assertEquals(Arrays.asList(3, 2, 1), keys, "Keys must be in descending order when ORDERING=reverse");
//     }

//     @Test
//     void testInvalidMapTypeNonMapClass() {
//         Map<String, Object> options = new HashMap<>();
//         // not a Map implementation
//         options.put(MAP_TYPE, String.class);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
//         assertTrue(ex.getMessage().contains("mapType must be a Map class"), "Exception must mention that mapType must be a Map class");
//     }

//     @Test
//     void testCustomSingleKeyAndCompactSizeAreStoredInConfig() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(SINGLE_KEY, "uid");
//         options.put(COMPACT_SIZE, 10);
//         CompactMap<String, Object> map = CompactMap.newMap(options);
//         Map<String, Object> config = map.getConfig();
//         assertEquals("uid", config.get(SINGLE_KEY));
//         assertEquals(10, config.get(COMPACT_SIZE));
//     }

//     @Test
//     void testCaseInsensitiveFlagFalseMakesMapCaseInsensitive() {
//         Map<String, Object> options = new HashMap<>();
//         // disable case sensitivity
//         options.put(CASE_SENSITIVE, false);
//         // Use default HashMap backing
//         CompactMap<String, Integer> map = CompactMap.newMap(options);
//         map.put("AbC", 42);
//         assertEquals(42, map.get("abc"));
//         assertEquals(42, map.get("ABC"));
//     }

//     @Test
//     void testNullSourceMapIsIgnored() {
//         Map<String, Object> options = new HashMap<>();
//         // explicit null
//         options.put(SOURCE_MAP, null);
//         CompactMap<String, Object> map = CompactMap.newMap(options);
//         assertTrue(map.isEmpty(), "Map should be empty when SOURCE_MAP is null");
//     }

//     @Test
//     void testNullOptionsMapThrowsException() {
//         // The method is expected to reject a null argument early.
//         assertThrows(NullPointerException.class, () -> CompactMap.newMap(null), "Passing null options should result in NullPointerException");
//     }

//     @Test
//     void testInvalidMapTypeInterfaceFailsCompilation() {
//         Map<String, Object> options = new HashMap<>();
//         // interface, not concrete
//         options.put(MAP_TYPE, Map.class);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
//         assertTrue(ex.getMessage().contains("Compilation failed"), "Compilation should fail when MAP_TYPE is an interface");
//     }

//     @Test
//     void testEnumMapWithoutKeyTypeFailsCompilation() {
//         Map<String, Object> options = new HashMap<>();
//         // requires enum key type
//         options.put(MAP_TYPE, EnumMap.class);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
//         assertTrue(ex.getMessage().contains("Compilation failed"), "Compilation should fail for EnumMap without key type");
//     }

//     @Test
//     void testNegativeCompactSizeIsRejected() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(COMPACT_SIZE, -5);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CompactMap.newMap(options));
//         assertTrue(ex.getMessage().toLowerCase().contains("compactsize"), "Exception message should mention compactSize");
//     }

//     @Test
//     void testNonBooleanCaseSensitiveThrowsClassCastException() {
//         Map<String, Object> options = new HashMap<>();
//         // not a Boolean
//         options.put(CASE_SENSITIVE, "yes");
//         // The failure occurs during option processing when casting to boolean.
//         assertThrows(ClassCastException.class, () -> CompactMap.newMap(options), "Providing a non‑boolean CASE_SENSITIVE should cause ClassCastException");
//     }

//     @Test
//     void testCaseInsensitiveMapWithInvalidInnerMapFailsCompilation() {
//         Map<String, Object> options = new HashMap<>();
//         options.put(MAP_TYPE, CaseInsensitiveMap.class);
//         // not a Map
//         options.put("innerMapType", String.class);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CompactMap.newMap(options));
//         assertTrue(ex.getMessage().contains("Compilation failed"), "Compilation should fail when innerMapType is not a Map");
//     }
}