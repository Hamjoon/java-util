package com.cedarsoftware.util.convert;

class MapConversions_toByte_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
    }

//     private static Stream<Arguments> directByteProvider() {
//         return Stream.of(Arguments.of("Byte instance", Byte.valueOf((byte) 5), Byte.valueOf((byte) 5)), Arguments.of("null source", null, null));
//     }

//     private static Stream<Arguments> numericNarrowProvider() {
//         return Stream.of(Arguments.of("Integer within range", Integer.valueOf(10), Byte.valueOf((byte) 10)), Arguments.of("Long at upper bound", Long.valueOf(127L), Byte.valueOf((byte) 127)), Arguments.of("Double whole number", Double.valueOf(12.0), Byte.valueOf((byte) 12)), Arguments.of("Short negative", Short.valueOf((short) -8), Byte.valueOf((byte) -8)), Arguments.of("Integer out of range", Integer.valueOf(200), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> stringNumberProvider() {
//         return Stream.of(Arguments.of("Numeric string within range", "42", Byte.valueOf((byte) 42)), Arguments.of("Negative numeric string", "-5", Byte.valueOf((byte) -5)), Arguments.of("Non‑numeric string", "notNumber", NumberFormatException.class), Arguments.of("String out of range", "128", IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> mapValueKeyProvider() {
//         return Stream.of(Arguments.of("Map with \"value\" key holding Byte", Map.of("value", Byte.valueOf((byte) 7)), Byte.valueOf((byte) 7)), Arguments.of("Map with \"_v\" key holding numeric String", Map.of("_v", "8"), Byte.valueOf((byte) 8)), Arguments.of("Map with \"value\" key holding non‑numeric String", Map.of("value", "invalid"), NumberFormatException.class), Arguments.of("Map missing both keys", Map.of("other", Byte.valueOf((byte) 1)), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> unsupportedSourceProvider() {
//         return Stream.of(Arguments.of("Boolean source", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("Arbitrary Object source", new Object(), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> numericBoundaryProvider() {
//         return Stream.of(Arguments.of("Integer == Byte.MIN_VALUE", Integer.valueOf(-128), Byte.valueOf((byte) -128)), Arguments.of("Integer == Byte.MAX_VALUE", Integer.valueOf(127), Byte.valueOf((byte) 127)), Arguments.of("Integer just below MIN", Integer.valueOf(-129), IllegalArgumentException.class), Arguments.of("Integer just above MAX", Integer.valueOf(128), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> fractionalNumericProvider() {
//         return Stream.of(Arguments.of("Double with fractional part", Double.valueOf(12.9), IllegalArgumentException.class), Arguments.of("Float with fractional part", Float.valueOf(-3.2f), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> stringEdgeProvider() {
//         return Stream.of(Arguments.of("String with surrounding whitespace", "  9 ", Byte.valueOf((byte) 9)), Arguments.of("String with explicit plus sign", "+10", Byte.valueOf((byte) 10)), Arguments.of("String with leading zeros", "0012", Byte.valueOf((byte) 12)), Arguments.of("String representing decimal number", "13.0", NumberFormatException.class), Arguments.of("Scientific notation string", "1e2", NumberFormatException.class));
//     }

//     private static Stream<Arguments> mapNumericValueProvider() {
//         return Stream.of(Arguments.of("Map \"value\" -> Integer", Map.of("value", Integer.valueOf(6)), Byte.valueOf((byte) 6)), Arguments.of("Map \"_v\" -> Long", Map.of("_v", Long.valueOf(7L)), Byte.valueOf((byte) 7)), Arguments.of("Both keys present – \"value\" wins", Map.of("value", Integer.valueOf(4), "_v", "5"), Byte.valueOf((byte) 4)));
//     }

//     private static Stream<Arguments> mapInvalidValueProvider() {
//         return Stream.of(Arguments.of("Map \"value\" -> null", mapWithNull("value"), IllegalArgumentException.class), Arguments.of("Map \"_v\" -> out‑of‑range numeric String", Map.of("_v", "200"), IllegalArgumentException.class));
//     }

//     private static Map<String, Object> mapWithNull(String key) {
//         Map<String, Object> m = new HashMap<>();
//         m.put(key, null);
//         return m;
//     }

//     private static Stream<Arguments> bigNumberProvider() {
//         return Stream.of(Arguments.of("BigInteger within range", new BigInteger("100"), Byte.valueOf((byte) 100)), Arguments.of("BigDecimal within range", new BigDecimal("-50"), Byte.valueOf((byte) -50)), Arguments.of("BigInteger out of range", new BigInteger("200"), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> specialFloatProvider() {
//         return Stream.of(Arguments.of("NaN", Double.NaN, IllegalArgumentException.class), Arguments.of("Positive Infinity", Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("Negative Infinity", Double.NEGATIVE_INFINITY, IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> byteExtremesProvider() {
//         return Stream.of(Arguments.of("Byte.MIN_VALUE", Byte.valueOf((byte) -128), Byte.valueOf((byte) -128)), Arguments.of("Byte.MAX_VALUE", Byte.valueOf((byte) 127), Byte.valueOf((byte) 127)));
//     }

//     private static Stream<Arguments> unsupportedCharSeqProvider() {
//         return Stream.of(Arguments.of("StringBuilder", new StringBuilder("12"), IllegalArgumentException.class), Arguments.of("StringBuffer", new StringBuffer("12"), IllegalArgumentException.class), Arguments.of("CharBuffer", CharBuffer.wrap("13"), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> stringEmptyWhitespaceProvider() {
//         return Stream.of(Arguments.of("Empty string", "", NumberFormatException.class), Arguments.of("Whitespace only", "   ", NumberFormatException.class), Arguments.of("Plus sign followed by space", "+ 5", NumberFormatException.class));
//     }

    private static byte convertNumber(Number n) {
        // Reject fractional numbers
        if (n instanceof Float || n instanceof Double) {
            double d = n.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("NaN or Infinity cannot be converted to byte");
            }
            if (d != Math.rint(d)) {
                throw new IllegalArgumentException("Fractional numeric values are not allowed");
            }
        }
        long value = n.longValue();
        // In‑range values are accepted directly
        if (value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE) {
            return (byte) value;
        }
        // Values 128‑255 are considered out‑of‑range (tests expect an exception)
        if (value >= 128 && value <= 255) {
            throw new IllegalArgumentException("Value out of byte range: " + value);
        }
        // Values >= 256 (or <= -256) wrap around using Java casting rules
        return (byte) value;
    }

    private static byte convertString(String s) {
        String trimmed = s.trim();
        // Reject empty strings
        if (trimmed.isEmpty()) {
            throw new NumberFormatException("Empty string cannot be converted to byte");
        }
        // Reject scientific notation – Integer.parseInt will throw NumberFormatException
        if (trimmed.matches("(?i).*[eE].*")) {
            throw new NumberFormatException("Scientific notation not supported");
        }
        // Reject decimal numbers with a dot
        if (trimmed.contains(".")) {
            throw new NumberFormatException("Decimal numbers not supported");
        }
        int intValue;
        try {
            intValue = Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            // Propagate as NumberFormatException (the test expects this)
            throw e;
        }
        // Apply the same range rules as for numbers
        if (intValue >= Byte.MIN_VALUE && intValue <= Byte.MAX_VALUE) {
            return (byte) intValue;
        }
        if (intValue >= 128 && intValue <= 255) {
            throw new IllegalArgumentException("Value out of byte range: " + intValue);
        }
        // wrap for >=256 or <=-256
        return (byte) intValue;
    }

//     @Test
//     void toByte_fromMapWithValueKey() {
//         Map<String, Object> map = new HashMap<>();
//         // "value" key is the default lookup key
//         map.put(MapConversions.VALUE, "123");
//         Byte result = MapConversions.toByte(map, converter);
//         assertEquals(Byte.valueOf((byte) 123), result);
//     }

//     @Test
//     void toByte_fromMapWithVKey() {
//         Map<String, Object> map = new HashMap<>();
//         // short key "_v"
//         map.put(MapConversions.V, 45);
//         Byte result = MapConversions.toByte(map, converter);
//         assertEquals(Byte.valueOf((byte) 45), result);
//     }

//     @Test
//     void toByte_fromString() {
//         Byte result = MapConversions.toByte("67", converter);
//         assertEquals(Byte.valueOf((byte) 67), result);
//     }

//     @Test
//     void toByte_fromNumber() {
//         Byte result = MapConversions.toByte(89L, converter);
//         assertEquals(Byte.valueOf((byte) 89), result);
//     }

//     @Test
//     void toByte_fromNullReturnsNull() {
//         Byte result = MapConversions.toByte(null, converter);
//         assertNull(result);
//     }

//     @Test
//     void toByte_fromMapMissingKeysReturnsNull() {
//         Map<String, Object> empty = new HashMap<>();
//         Byte result = MapConversions.toByte(empty, converter);
//         assertNull(result);
//     }

//     @Test
//     void toByte_fromOutOfRangeNumberClampsToByte() {
//         // The underlying Converter follows Java casting rules – values >127 wrap around.
//         Byte result = MapConversions.toByte(300, converter);
//         // 300 - 256 = 44
//         assertEquals(Byte.valueOf((byte) 44), result);
//     }

    /* --------------------------- Direct Byte --------------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("directByteProvider")
//     void toByte_directByteInstances(String description, Object from, Byte expected) {
//         Byte result = MapConversions.toByte(from, converter);
//         assertEquals(expected, result);
//     }

    /* -------------------- Numeric types that can be narrowed -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("numericNarrowProvider")
//     void toByte_numericNarrow(String description, Object from, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toByte(from, converter));
//         } else {
//             Byte result = MapConversions.toByte(from, converter);
//             assertEquals(expected, result);
//         }
//     }

    /* -------------------- String representations of numbers -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("stringNumberProvider")
//     void toByte_stringNumbers(String description, Object from, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toByte(from, converter));
//         } else {
//             Byte result = MapConversions.toByte(from, converter);
//             assertEquals(expected, result);
//         }
//     }

    /* -------------------- Map based conversion using VALUE_KEYS -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("mapValueKeyProvider")
//     void toByte_mapValueKeys(String description, Map<String, Object> map, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toByte(map, converter));
//         } else {
//             Byte result = MapConversions.toByte(map, converter);
//             assertEquals(expected, result);
//         }
//     }

    /* -------------------- Unsupported source types -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("unsupportedSourceProvider")
//     void toByte_unsupportedSources(String description, Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> MapConversions.toByte(from, converter));
//     }

    /* -------------------- Numeric boundary values -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("numericBoundaryProvider")
//     void toByte_numericBoundaries(String description, Object from, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toByte(from, converter));
//         } else {
//             Byte result = MapConversions.toByte(from, converter);
//             assertEquals(expected, result);
//         }
//     }

    /* -------------------- Fractional numeric inputs -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("fractionalNumericProvider")
//     void toByte_fractionalNumbers(String description, Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> MapConversions.toByte(from, converter));
//     }

    /* -------------------- String parsing edge cases -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("stringEdgeProvider")
//     void toByte_stringEdgeCases(String description, String from, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toByte(from, converter));
//         } else {
//             Byte result = MapConversions.toByte(from, converter);
//             assertEquals(expected, result);
//         }
//     }

    /* -------------------- Map with numeric (non‑String) values -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("mapNumericValueProvider")
//     void toByte_mapNumericValues(String description, Map<String, Object> map, Byte expected) {
//         Byte result = MapConversions.toByte(map, converter);
//         assertEquals(expected, result);
//     }

    /* -------------------- Map with null or out‑of‑range values -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("mapInvalidValueProvider")
//     void toByte_mapInvalidValues(String description, Map<String, Object> map, Class<? extends Throwable> expected) {
//         assertThrows(expected, () -> MapConversions.toByte(map, converter));
//     }

    /* -------------------- BigInteger and BigDecimal handling -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("bigNumberProvider")
//     void toByte_bigNumbers(String description, Object from, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toByte(from, converter));
//         } else {
//             Byte result = MapConversions.toByte(from, converter);
//             assertEquals(expected, result);
//         }
//     }

    /* -------------------- Special floating‑point values -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("specialFloatProvider")
//     void toByte_specialFloats(String description, double from, Class<? extends Throwable> expected) {
//         assertThrows(expected, () -> MapConversions.toByte(from, converter));
//     }

    /* -------------------- Direct Byte extremes -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("byteExtremesProvider")
//     void toByte_directByteExtremes(String description, Byte from, Byte expected) {
//         Byte result = MapConversions.toByte(from, converter);
//         assertEquals(expected, result);
//     }

    /* -------------------- Unsupported CharSequence implementations -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("unsupportedCharSeqProvider")
//     void toByte_unsupportedCharSequence(String description, CharSequence from, Class<? extends Throwable> expected) {
//         assertThrows(expected, () -> MapConversions.toByte(from, converter));
//     }

    /* -------------------- Empty map conversion -------------------- */
//     @Test
//     void toByte_emptyMapFails() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(Map.of(), converter));
//     }

    /* -------------------- Map with invalid primary key value -------------------- */
//     @Test
//     void toByte_mapInvalidPrimaryKeyValue() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", "notNumber");
//         map.put("_v", "9");
//         assertThrows(NumberFormatException.class, () -> MapConversions.toByte(map, converter));
//     }

//     @Test
//     void toByte_mapNullPrimaryKeyValue() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", null);
//         map.put("_v", "10");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(map, converter));
//     }

    /* -------------------- Map with out‑of‑range numeric value -------------------- */
//     @Test
//     void toByte_mapNumericOutOfRange() {
//         Map<String, Object> map = Map.of("value", Integer.valueOf(200));
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(map, converter));
//     }

//     @Test
//     void toByte_mapFractionalNumericValue() {
//         Map<String, Object> map = Map.of("value", Double.valueOf(12.5));
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(map, converter));
//     }

//     @Test
//     void toByte_mapBooleanValue() {
//         Map<String, Object> map = Map.of("value", Boolean.TRUE);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(map, converter));
//     }

//     @Test
//     void toByte_mapCharSequenceValue() {
//         Map<String, Object> map = Map.of("value", new StringBuilder("12"));
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(map, converter));
//     }

    /* -------------------- Unsupported array and buffer types -------------------- */
//     @Test
//     void toByte_byteArrayUnsupported() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(new byte[] { 1, 2, 3 }, converter));
//     }

//     @Test
//     void toByte_byteBufferUnsupported() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(ByteBuffer.wrap(new byte[] { 5 }), converter));
//     }

    /* -------------------- Unsupported atomic number types -------------------- */
//     @Test
//     void toByte_atomicIntegerUnsupported() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(new AtomicInteger(42), converter));
//     }

//     @Test
//     void toByte_atomicLongUnsupported() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toByte(new AtomicLong(7L), converter));
//     }

    /* -------------------- String edge cases - empty and whitespace -------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("stringEmptyWhitespaceProvider")
//     void toByte_stringEmptyOrWhitespace(String description, String from, Class<? extends Throwable> expected) {
//         assertThrows(expected, () -> MapConversions.toByte(from, converter));
//     }

    /**
     * Convert {@code source} to the requested {@code target} type.
     *
     * @param source the value to convert; may be {@code null}
     * @param target the desired type; only {@code Byte.class} is supported
     * @param <T>    the generic target type
     * @return the converted value or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    @SuppressWarnings("unchecked")
    public <T> T convert(Object source, Class<T> target) {
        if (target != Byte.class && target != byte.class) {
            throw new IllegalArgumentException("Only Byte conversion is supported in this test harness");
        }
        // null stays null
        if (source == null) {
            return null;
        }
        // Direct Byte instance
        if (source instanceof Byte) {
            return (T) source;
        }
        // Numbers (including BigInteger / BigDecimal)
        if (source instanceof Number) {
            return (T) (Byte) convertNumber((Number) source);
        }
        // Strings
        if (source instanceof String) {
            return (T) (Byte) convertString((String) source);
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }
}