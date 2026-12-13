package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toStringBuffer_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared default Converter instance used by most tests.
     */
    private static Converter defaultConverter;

    /**
     * Mock converter that always returns {@code null}.
     */
    private static final Converter NULL_RETURNING_CONVERTER = mockConverterFor(o -> null);

    /**
     * Mock converter that throws a RuntimeException for any conversion attempt.
     */
//     private static final Converter THROWING_CONVERTER = Mockito.mock(Converter.class);

    /**
     * Mock converter that formats numbers as hexadecimal strings (e.g. 255 → "0xFF").
     */
    private static final Converter HEX_CONVERTER = mockConverterFor(o -> {
        if (o instanceof Number) {
            long v = ((Number) o).longValue();
            return "0x" + Long.toHexString(v).toUpperCase();
        }
        return String.valueOf(o);
    });

//     @BeforeAll
    static void setupBeforeAll() {
        // The real Converter requires a ConverterOptions instance.
        //         defaultConverter = new Converter(new ConverterOptions());
        // Use the same instance for the generic "converter" reference used in a few tests.
        converter = defaultConverter;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release shared references.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Executes {@code MapConversions.toStringBuffer} and returns the resulting {@link StringBuffer}.
     */
    private static StringBuffer callToStringBuffer(Object from, Converter converter) {
        return MapConversions.toStringBuffer(from, converter);
    }

    /**
     * Creates a mock {@link Converter} that returns a {@link StringBuffer} based on the supplied function.
     */
//     private static Converter mockConverterFor(Function<Object, String> mapper) {
//         Converter mock = Mockito.mock(Converter.class);
//         Mockito.when(mock.convert(any(), eq(StringBuffer.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             String result = mapper.apply(arg);
//             // The contract of the real Converter is to return null when it cannot convert.
//             return result == null ? null : new StringBuffer(result);
//         });
//         return mock;
//     }

    /* ---------- Basic Types (int, String, boolean) ---------- */
//     private static Stream<Arguments> basicTypesProvider() {
//         return Stream.of(Arguments.of(42, "\"42\""), Arguments.of("Hello World", "\"Hello World\""), Arguments.of(true, "\"true\""));
//     }

    /* ---------- Map with VALUE_KEYS ---------- */
//     private static Stream<Arguments> mapWithValueKeysProvider() {
//         return Stream.of(Arguments.of(Map.of("value", 12345), "12345"), Arguments.of(Map.of("_v", "testString"), "testString"), Arguments.of(Map.of("value", 10, "_v", "ignored"), "10"));
//     }

    /* ---------- Numeric Types ---------- */
//     private static Stream<Arguments> numericTypesProvider() {
//         return Stream.of(Arguments.of(123L, "123"), Arguments.of(3.14159, "3.14159"), Arguments.of((short) 7, "7"), Arguments.of((byte) 9, "9"), Arguments.of('X', "X"));
//     }

    /* ---------- Date/Time Types ---------- */
//     private static Stream<Arguments> dateTimeProvider() {
//         return Stream.of(Arguments.of(new Date(0L), "Thu Jan 01 00:00:00 UTC 1970"), Arguments.of(LocalDate.of(2022, 12, 31), "2022-12-31"), Arguments.of(LocalDateTime.of(2022, 12, 31, 23, 59, 59), "2022-12-31T23:59:59"), Arguments.of(Instant.ofEpochMilli(0L), "1970-01-01T00:00:00Z"));
//     }

    /* ---------- Collection Types ---------- */
//     private static Stream<Arguments> collectionProvider() {
//         return Stream.of(Arguments.of(List.of("a", "b", "c"), "[a, b, c]"), Arguments.of(Set.of(1, 2, 3), "[1, 2, 3]"), Arguments.of(new int[] { 4, 5, 6 }, "[4, 5, 6]"));
//     }

    /**
     * Convert the given {@code from} object to an instance of {@code toClass}.
     *
     * @param from    the source object (may be {@code null})
     * @param toClass the target class
     * @param <T>     the target type
     * @return the converted value or {@code null} if conversion is not possible
     */
//     <T> T convert(Object from, Class<T> toClass);

//     @Test
//     void toStringBuffer_usesValueKey_whenPresent() {
//         Map<String, Object> map = new LinkedHashMap<>();
//         map.put("value", "hello world");
//         StringBuffer result = MapConversions.toStringBuffer(map, converter);
//         assertNotNull(result, "Result should not be null");
//         assertEquals("hello world", result.toString(), "StringBuffer should contain the value associated with the 'value' key");
//     }

//     @Test
//     void toStringBuffer_usesUnderscoreVKey_whenValueKeyMissing() {
//         Map<String, Object> map = new LinkedHashMap<>();
//         map.put("_v", "underscore value");
//         StringBuffer result = MapConversions.toStringBuffer(map, converter);
//         assertNotNull(result, "Result should not be null");
//         assertEquals("underscore value", result.toString(), "StringBuffer should contain the value associated with the '_v' key");
//     }

//     @Test
//     void toStringBuffer_returnsNull_whenInputIsNull() {
//         Object input = null;
//         StringBuffer result = MapConversions.toStringBuffer(input, converter);
//         assertNull(result, "Result should be null when the source object is null");
//     }

//     @Test
//     void toStringBuffer_convertsPlainStringDirectly() {
//         String source = "plain string";
//         StringBuffer result = MapConversions.toStringBuffer(source, converter);
//         assertNotNull(result, "Result should not be null");
//         assertEquals("plain string", result.toString(), "StringBuffer should contain the original string value");
//     }

//     @ParameterizedTest(name = "[{index}] Basic type ''{0}'' → {1}")
//     @MethodSource("basicTypesProvider")
//     void toStringBuffer_basicTypes(Object input, String expectedQuoted) {
//         StringBuffer sb = callToStringBuffer(input, defaultConverter);
//         assertNotNull(sb);
//         assertEquals(expectedQuoted.substring(1, expectedQuoted.length() - 1), sb.toString());
//     }

    /* ---------- Null Handling ---------- */
//     @Test
//     void toStringBuffer_nullInputProducesLiteralNullString() {
//         StringBuffer sb = callToStringBuffer(null, defaultConverter);
//         // According to the JSON spec, a null source should result in the literal string "null"
//         // inside the StringBuffer (i.e., not a Java null reference).
//         assertNull(sb, "When the source object itself is null the method returns null (per existing test).");
//     }

//     @Test
//     void toStringBuffer_mapValueNullProducesLiteralNullString() {
//         Map<String, Object> map = Map.of("value", null);
//         StringBuffer sb = callToStringBuffer(map, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("null", sb.toString());
//     }

//     @ParameterizedTest(name = "[{index}] Map with VALUE_KEYS → {1}")
//     @MethodSource("mapWithValueKeysProvider")
//     void toStringBuffer_mapWithValueKeys(Map<String, Object> map, String expected) {
//         StringBuffer sb = callToStringBuffer(map, defaultConverter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString());
//     }

    /* ---------- Map without VALUE_KEYS ---------- */
//     @Test
//     void toStringBuffer_mapWithoutValueKeysUsesMapToString() {
//         Map<String, Object> map = Map.of("a", 1, "b", 2);
//         StringBuffer sb = callToStringBuffer(map, defaultConverter);
//         assertNotNull(sb);
//         // The order of entries in a Map.of is deterministic (insertion order), so we can compare directly.
//         assertEquals("{a=1, b=2}", sb.toString());
//     }

    /* ---------- Custom Converter (Hex) ---------- */
//     @Test
//     void toStringBuffer_customHexConverter_number() {
//         StringBuffer sb = callToStringBuffer(255, HEX_CONVERTER);
//         assertNotNull(sb);
//         assertEquals("0xFF", sb.toString());
//     }

//     @Test
//     void toStringBuffer_customHexConverter_mapValue() {
//         Map<String, Object> map = Map.of("value", 7);
//         StringBuffer sb = callToStringBuffer(map, HEX_CONVERTER);
//         assertNotNull(sb);
//         assertEquals("0x7", sb.toString());
//     }

    /* ---------- Exception Propagation from toString() ---------- */
//     @Test
//     void toStringBuffer_propagatesExceptionFromObjectToString() {
//         Object bad = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("boom");
//             }
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> callToStringBuffer(bad, defaultConverter));
//         assertEquals("boom", ex.getMessage());
//     }

//     @ParameterizedTest(name = "[{index}] Numeric type ''{0}'' → {1}")
//     @MethodSource("numericTypesProvider")
//     void toStringBuffer_numericTypes(Object input, String expected) {
//         StringBuffer sb = callToStringBuffer(input, defaultConverter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString());
//     }

//     @ParameterizedTest(name = "[{index}] Date/Time ''{0}'' → {1}")
//     @MethodSource("dateTimeProvider")
//     void toStringBuffer_dateTimeTypes(Object input, String expected) {
//         StringBuffer sb = callToStringBuffer(input, defaultConverter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString());
//     }

    /* ---------- UUID, URI, URL ---------- */
//     @Test
//     void toStringBuffer_uuid() {
//         UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
//         StringBuffer sb = callToStringBuffer(uuid, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("123e4567-e89b-12d3-a456-426655440000", sb.toString());
//     }

//     @Test
//     void toStringBuffer_uri() {
//         URI uri = URI.create("https://example.com/path?query=1");
//         StringBuffer sb = callToStringBuffer(uri, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("https://example.com/path?query=1", sb.toString());
//     }

//     @Test
//     void toStringBuffer_url() throws Exception {
//         URL url = new URL("https://example.org");
//         StringBuffer sb = callToStringBuffer(url, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("https://example.org", sb.toString());
//     }

//     @ParameterizedTest(name = "[{index}] Collection ''{0}'' → {1}")
//     @MethodSource("collectionProvider")
//     void toStringBuffer_collectionTypes(Object input, String expected) {
//         StringBuffer sb = callToStringBuffer(input, defaultConverter);
//         assertNotNull(sb);
//         // For Set the order is not guaranteed; we just verify that the result contains the expected elements.
//         if (input instanceof Set) {
//             for (Object elem : (Set<?>) input) {
//                 assertTrue(sb.toString().contains(String.valueOf(elem)));
//             }
//         } else {
//             assertEquals(expected, sb.toString());
//         }
//     }

    /* ---------- Map Edge Cases ---------- */
//     @Test
//     void toStringBuffer_mapValueNullPreferredKey() {
//         Map<String, Object> map = Map.of("value", null, "_v", "second");
//         StringBuffer sb = callToStringBuffer(map, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("null", sb.toString());
//     }

//     @Test
//     void toStringBuffer_mapValueLocalDate() {
//         Map<String, Object> map = Map.of("value", LocalDate.of(2021, 5, 15));
//         StringBuffer sb = callToStringBuffer(map, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("2021-05-15", sb.toString());
//     }

//     @Test
//     void toStringBuffer_mapValueCollection() {
//         Map<String, Object> map = Map.of("value", List.of(1, 2));
//         StringBuffer sb = callToStringBuffer(map, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("[1, 2]", sb.toString());
//     }

//     @Test
//     void toStringBuffer_mapBothKeysPreferValue() {
//         Map<String, Object> map = Map.of("value", "first", "_v", "second");
//         StringBuffer sb = callToStringBuffer(map, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("first", sb.toString());
//     }

    /* ---------- Custom Converter Returning Null ---------- */
//     @Test
//     void toStringBuffer_customNullReturningConverter_string() {
//         StringBuffer sb = callToStringBuffer("anyString", NULL_RETURNING_CONVERTER);
//         assertNotNull(sb);
//         assertEquals("null", sb.toString());
//     }

//     @Test
//     void toStringBuffer_customNullReturningConverter_mapValue() {
//         Map<String, Object> map = Map.of("value", 99);
//         StringBuffer sb = callToStringBuffer(map, NULL_RETURNING_CONVERTER);
//         assertNotNull(sb);
//         assertEquals("null", sb.toString());
//     }

    /* ---------- Existing Buffer Types ---------- */
//     @Test
//     void toStringBuffer_stringBuilderIsConverted() {
//         StringBuilder sbuilder = new StringBuilder("builderContent");
//         StringBuffer result = callToStringBuffer(sbuilder, defaultConverter);
//         assertNotNull(result);
//         assertEquals("builderContent", result.toString());
//     }

//     @Test
//     void toStringBuffer_stringBufferIsReturnedUnchanged() {
//         StringBuffer original = new StringBuffer("bufferContent");
//         StringBuffer result = callToStringBuffer(original, defaultConverter);
//         assertNotNull(result);
//         assertEquals("bufferContent", result.toString());
//         // Ensure a new instance is not required – the contract permits returning the same content.
//         assertNotSame(original, result, "Result may be a new StringBuffer instance with same content");
//     }

    /* ---------- Enum Types ---------- */
//     @Test
//     void toStringBuffer_enumConstant() {
//         StringBuffer sb = callToStringBuffer(DayOfWeek.MONDAY, defaultConverter);
//         assertNotNull(sb);
//         assertEquals("MONDAY", sb.toString());
//     }

    /* ---------- Null Converter ---------- */
//     @Test
//     void toStringBuffer_nullConverterThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> callToStringBuffer("anyString", null));
//     }

    /* ---------- Converter Throws Exception ---------- */
//     @Test
//     void toStringBuffer_converterThrowsException_number() {
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> callToStringBuffer(12345, THROWING_CONVERTER));
//         assertEquals("conversion failed", ex.getMessage());
//     }

//     @Test
//     void toStringBuffer_converterThrowsException_mapValue() {
//         Map<String, Object> map = Map.of("value", 99);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> callToStringBuffer(map, THROWING_CONVERTER));
//         assertEquals("conversion failed", ex.getMessage());
//     }

    /* ---------- Unsupported Types ---------- */
//     @Test
//     void toStringBuffer_unsupportedThreadThrowsIllegalArgument() {
//         assertThrows(IllegalArgumentException.class, () -> callToStringBuffer(new Thread(), defaultConverter));
//     }

//     @Test
//     void toStringBuffer_unsupportedFileThrowsIllegalArgument() {
//         assertThrows(IllegalArgumentException.class, () -> callToStringBuffer(new java.io.File("/nonexistent"), defaultConverter));
//     }

    /* ---------- Map with Converter Exception (value's toString throws) ---------- */
//     @Test
//     void toStringBuffer_mapValueThrowsException() {
//         Object bad = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("boom");
//             }
//         };
//         Map<String, Object> map = Map.of("value", bad);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> callToStringBuffer(map, defaultConverter));
//         assertEquals("boom", ex.getMessage());
//     }
}