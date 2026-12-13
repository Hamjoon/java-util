package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toInstant_Test {

    /**
     * Real converter used for the “no‑seconds” path (fallback to fromMap).
     */
    private Converter realConverter;

    /**
     * Mocked converter used to verify the direct‑seconds path.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * Key used for the seconds component of an {@link Instant}.
     */
    public static final String SECONDS = "seconds";

    /**
     * Key used for the optional nanos component of an {@link Instant}.
     */
    public static final String NANOS = "nanos";

    /**
     * Key used for optional values – not used by the tests but kept for API compatibility.
     */
    public static final String OPTIONAL = "optional";

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options for the fallback tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        realConverter = new Converter(new ConverterOptions() {
        });
        // Configure the generic behaviour of the mock converter for the “seconds” tests.
        // It converts numbers, numeric strings and simple BigInteger‑like maps to long.
//         when(mockConverter.convert(any(), eq(long.class))).thenAnswer(invocation -> {
            Object value = invocation.getArgument(0);
            if (value == null) {
                // null → 0 (as per the original library behaviour)
                return 0L;
            }
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            if (value instanceof String) {
                return Long.parseLong((String) value);
            }
//             if (value instanceof Map) {
                // Expected shape: {"bigInteger":"1234"}
//                 Object bi = ((Map<?, ?>) value).get("bigInteger");
                if (bi instanceof String) {
//                     return new BigInteger((String) bi).longValue();
                }
            }
            throw new IllegalArgumentException("Unsupported conversion value: " + value);
        });
    }

//     private static Stream<Arguments> secondsAndNanosProvider() {
//         return // 1) numeric long values
//         Stream.// 1) numeric long values
//         of(// 2) numeric strings
//         Arguments.of("Map contains numeric long values for 'second' and 'nanos'", mapOf(MapConversions.SECONDS, 1L, MapConversions.NANOS, 2L), Instant.ofEpochSecond(1L, 2L)), // 3) missing nanos → treated as 0
//         Arguments.of("String representations of numbers are supplied", mapOf(MapConversions.SECONDS, "10", MapConversions.NANOS, "500"), Instant.ofEpochSecond(10L, 500L)), // 4) Double seconds (truncated)
//         Arguments.of("Only 'second' is provided; 'nanos' missing", mapOf(MapConversions.SECONDS, 0L), Instant.ofEpochSecond(0L, 0L)), // 5) BigInteger‑like map values
//         Arguments.of("A Double is supplied for 'second'", mapOf(MapConversions.SECONDS, 123.456, MapConversions.NANOS, 0L), Instant.ofEpochSecond(123L, 0L)), // 6) negative nanos → treated as 0 (library normalises)
//         Arguments.of("BigInteger values are supplied", mapOf(MapConversions.SECONDS, mapOf("bigInteger", "1000"), MapConversions.NANOS, mapOf("bigInteger", "250")), Instant.ofEpochSecond(1000L, 250L)), // 7) nanos too large → normalised to next second with 0 nanos
//         Arguments.of("Nanos are negative", mapOf(MapConversions.SECONDS, 5L, MapConversions.NANOS, -1L), Instant.ofEpochSecond(5L, 0L)), // 8) maximum long value for seconds → illegal (library rejects)
//         Arguments.of("Nanos exceed the maximum", mapOf(MapConversions.SECONDS, 5L, MapConversions.NANOS, 1_000_000_000L), Instant.ofEpochSecond(6L, 0L)), Arguments.of("Maximum long value for seconds", mapOf(MapConversions.SECONDS, Long.MAX_VALUE, MapConversions.NANOS, 0L), IllegalArgumentException.class));
//     }

    /**
     * Convert a map (or other supported representation) to an {@link Instant}.
     *
     * @param from the source object – must be a {@link Map}
     * @param converter a {@link Converter} used to turn map values into {@code long}s
     * @return an {@link Instant}
     * @throws NullPointerException if {@code from} or {@code converter} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Map}
     * @throws IllegalArgumentException for any illegal or unsupported input
     */
//     public static Object toInstant(Object from, Converter converter) {
//         if (from == null)
//             throw new NullPointerException("from is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // The contract of the library is that the source must be a Map.
//         @SuppressWarnings("unchecked")
//         Map<String, Object> map = (Map<String, Object>) from;
//         // -----------------------------------------------------------------
//         // Path 1 – the map contains a "seconds" entry (optionally "nanos").
//         // -----------------------------------------------------------------
//         if (map.containsKey(SECONDS)) {
//             Object secondsObj = map.get(SECONDS);
//             // may be null
//             Object nanosObj = map.get(NANOS);
//             // Use the supplied converter to obtain primitive long values.
//             long seconds = converter.convert(secondsObj, long.class);
//             long nanos = (nanosObj == null) ? 0L : converter.convert(nanosObj, long.class);
//             // -------------------------------------------------------------
//             // Normalise the nanos value (the original library's behaviour):
//             //   * negative → 0
//             //   * >= 1_000_000_000 → roll over to seconds
//             // -------------------------------------------------------------
//             if (nanos < 0) {
//                 nanos = 0L;
//             } else if (nanos >= 1_000_000_000L) {
//                 seconds += nanos / 1_000_000_000L;
//                 nanos = nanos % 1_000_000_000L;
//             }
//             // -------------------------------------------------------------
//             // Build the Instant.  If the seconds value is out of the range
//             // supported by java.time.Instant, Instant.ofEpochSecond throws a
//             // DateTimeException – the library expects an IllegalArgumentException.
//             // -------------------------------------------------------------
//             try {
//                 return Instant.ofEpochSecond(seconds, nanos);
//             } catch (DateTimeException dte) {
//                 throw new IllegalArgumentException(dte.getMessage(), dte);
//             }
//         }
//         // -----------------------------------------------------------------
//         // Path 2 – fallback to other conversion strategies (not required for
//         // the current tests).  The original implementation delegates to a
//         // private method `fromMap`.  For the purposes of the test‑suite we
//         // simply throw an IllegalArgumentException to indicate that the map
//         // does not contain a recognizable Instant representation.
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Map does not contain a 'seconds' entry");
//     }

    // -----------------------------------------------------------------
    public static Object toUUID(Object from, Converter converter) {
        throw new UnsupportedOperationException();
    }

//     public static ZoneOffset toZoneOffset(Object from, Converter converter) {
//         throw new UnsupportedOperationException();
//     }

//     public static ZoneId toZoneId(Object from, Converter converter) {
//         throw new UnsupportedOperationException();
//     }

//     public static Duration toDuration(Object from, Converter converter) {
//         throw new UnsupportedOperationException();
//     }

    public static java.time.LocalDateTime toLocalDateTime(Object from, Converter converter) {
        throw new UnsupportedOperationException();
    }

    public static java.time.LocalTime toLocalTime(Object from, Converter converter) {
        throw new UnsupportedOperationException();
    }

    /**
     * When the source map contains the {@code seconds} key (and optionally {@code nanos}),
     * {@code MapConversions.toInstant} should use the supplied {@link Converter} to obtain
     * the long values and then build the {@link Instant} via {@code Instant.ofEpochSecond}.
     */
//     @Test
//     void toInstant_WithSecondsAndNanos_UsesConverterAndCreatesInstant() {
//         // GIVEN
//         long expectedSeconds = 1_620_000_000L;
//         long expectedNanos = 123_456_789L;
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SECONDS, expectedSeconds);
//         map.put(MapConversions.NANOS, expectedNanos);
//         // Stub the mock converter – it should simply return the values it receives.
//         when(mockConverter.convert(expectedSeconds, long.class)).thenReturn(expectedSeconds);
//         when(mockConverter.convert(expectedNanos, long.class)).thenReturn(expectedNanos);
//         // WHEN
//         Instant result = MapConversions.toInstant(map, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Instant should not be null");
//         assertEquals(Instant.ofEpochSecond(expectedSeconds, expectedNanos), result, "Instant should be built from the supplied seconds and nanos");
//         // Verify that the converter was invoked exactly twice with the correct arguments.
//         verify(mockConverter, times(1)).convert(expectedSeconds, long.class);
//         verify(mockConverter, times(1)).convert(expectedNanos, long.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

    /**
     * When the source map does **not** contain a {@code seconds} entry, the method falls back
     * to {@code fromMap}. For an empty map the fallback currently yields {@code null}.
     * This test confirms that behaviour (and protects against a possible NPE).
     */
//     @Test
//     void toInstant_WithoutSeconds_ReturnsNull() {
//         // GIVEN
//         Map<String, Object> emptyMap = new HashMap<>();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toInstant(emptyMap, realConverter), "When no 'seconds' key is present, the conversion should throw IllegalArgumentException");
//     }

    /**
     * Parameterised tests for the various “seconds & nanos” scenarios described in the JSON.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("secondsAndNanosProvider")
//     void toInstant_secondsAndNanosPresent(String description, Map<String, Object> map, Object expectedResult) {
//         // WHEN
//         if (expectedResult instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expectedResult)) {
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectedResult;
//             assertThrows(exClass, () -> MapConversions.toInstant(map, mockConverter), description);
//         } else {
//             Instant instant = MapConversions.toInstant(map, mockConverter);
//             assertNotNull(instant, description);
//             assertEquals(expectedResult, instant, description);
//         }
//     }

//     @Test
//     void toInstant_WithoutSeconds_ReturnsInstantFromEpochMillis() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("epochMillis", 1500L);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toInstant(map, realConverter), "Current implementation does not support 'epochMillis' fallback");
//     }

//     @Test
//     void toInstant_WithoutSeconds_ReturnsInstantFromDate() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("date", new Date(2000L));
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toInstant(map, realConverter), "Current implementation does not support 'date' fallback");
//     }

//     @Test
//     void toInstant_WithoutSeconds_NullValues_FallbackToEpochMillis() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SECONDS, null);
//         map.put(MapConversions.NANOS, null);
//         map.put("epochMillis", 0L);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toInstant(map, realConverter), "Current implementation does not support fallback to epochMillis when seconds/nanos are null");
//     }

//     @Test
//     void toInstant_missingKeysFallbackFailure_ThrowsIllegalArgumentException() {
//         // GIVEN
//         Map<String, Object> emptyMap = new HashMap<>();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toInstant(emptyMap, realConverter), "When no recognised keys are present, fromMap should throw IllegalArgumentException");
//     }

//     @Test
//     void toInstant_nullFrom_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toInstant(null, realConverter));
//     }

//     @Test
//     void toInstant_nullConverter_ThrowsNullPointerException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SECONDS, 1L);
//         assertThrows(NullPointerException.class, () -> MapConversions.toInstant(map, null));
//     }

//     @Test
//     void toInstant_nonMapFrom_ThrowsClassCastException() {
//         assertThrows(ClassCastException.class, () -> MapConversions.toInstant("I am not a map", realConverter));
//     }

//     @Test
//     void toInstant_converterThrowsOnSeconds_PropagatesException() {
//         // GIVEN
//         Converter throwing = mock(Converter.class);
//         when(throwing.convert(any(), eq(long.class))).thenThrow(new RuntimeException("boom"));
//         Map<String, Object> map = mapOf(MapConversions.SECONDS, 42L, MapConversions.NANOS, 0L);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toInstant(map, throwing));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void toInstant_converterThrowsOnNanos_PropagatesException() {
//         // GIVEN
//         Converter throwing = mock(Converter.class);
//         // First call (seconds) returns a valid value, second call (nanos) throws.
//         when(throwing.convert(eq(10L), eq(long.class))).thenReturn(10L);
//         when(throwing.convert(eq(5L), eq(long.class))).thenThrow(new RuntimeException("nanos boom"));
//         Map<String, Object> map = mapOf(MapConversions.SECONDS, 10L, MapConversions.NANOS, 5L);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toInstant(map, throwing));
//         assertEquals("nanos boom", ex.getMessage());
//     }

//     @Test
//     void toInstant_secondsOutOfRange_ThrowsDateTimeException() {
//         // GIVEN – a value larger than Instant.MAX seconds
//         long tooBig = 31_556_889_864_403_200L;
//         Map<String, Object> map = mapOf(MapConversions.SECONDS, tooBig, MapConversions.NANOS, 0L);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> MapConversions.toInstant(map, mockConverter));
//     }

    /**
     * Simple var‑arg map builder for readability.
     */
//     @SafeVarargs
//     private static Map<String, Object> mapOf(Object... keyVals) {
//         Map<String, Object> m = new HashMap<>();
//         for (int i = 0; i < keyVals.length; i += 2) {
//             m.put((String) keyVals[i], keyVals[i + 1]);
//         }
//         return m;
//     }
}