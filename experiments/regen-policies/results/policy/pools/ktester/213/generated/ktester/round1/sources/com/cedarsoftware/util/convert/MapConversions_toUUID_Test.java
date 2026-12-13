package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toUUID_Test {

    private Converter converter;

    // used for the dispatch‑fallback path
    private Converter realConverter;

//     private static Stream<Arguments> provideDirectBitScenarios() {
//         // 1) Long literals
//         Map<String, Object> m1 = new HashMap<>();
//         m1.put("mostSigBits", 0x1L);
//         m1.put("leastSigBits", 0x2L);
//         Converter c1 = mock(Converter.class);
//         when(c1.convert(any(), eq(long.class))).thenAnswer(inv -> ((Number) inv.getArgument(0)).longValue());
//         // 2) String numbers with whitespace
//         Map<String, Object> m2 = new HashMap<>();
//         m2.put("mostSigBits", "  10 ");
//         m2.put("leastSigBits", "20");
//         Converter c2 = mock(Converter.class);
//         when(c2.convert(any(), eq(long.class))).thenAnswer(inv -> Long.parseLong(((String) inv.getArgument(0)).trim()));
//         return Stream.of(Arguments.of(m1, c1, new UUID(1L, 2L)), Arguments.of(m2, c2, new UUID(10L, 20L)));
//     }

//     @Test
//     void toUUID_usesMostAndLeastSigBits_whenPresent() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // strings are convertible to long by Converter
//         map.put("mostSigBits", "12345");
//         map.put("leastSigBits", "67890");
//         // WHEN
//         UUID result = (UUID) MapConversions.toUUID(map, converter);
//         // THEN
//         UUID expected = new UUID(12345L, 67890L);
//         assertEquals(expected, result, "UUID should be built from most/least sig bits");
//     }

//     @Test
//     void toUUID_fallsBackToDispatch_whenBitsMissing() {
//         // GIVEN
//         UUID original = UUID.randomUUID();
//         Map<String, Object> map = new HashMap<>();
//         // The dispatch method looks for a "value" (or "UUID") key; we provide "value".
//         map.put("value", original.toString());
//         // WHEN
//         UUID result = (UUID) MapConversions.toUUID(map, converter);
//         // THEN
//         assertEquals(original, result, "UUID should be obtained via the fallback dispatch logic");
//     }

//     @Test
//     @DisplayName("Direct UUID construction when mostSigBits and leastSigBits are present (hex literals)")
//     void toUUID_directBits_hexLiterals() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", 0x1234567890ABCDEFL);
//         map.put("leastSigBits", 0x0FEDCBA098765432L);
//         Converter mock = mock(Converter.class);
//         // Converter simply returns the supplied Number as a long.
//         when(mock.convert(any(), eq(long.class))).thenAnswer(inv -> {
//             Object v = inv.getArgument(0);
//             return ((Number) v).longValue();
//         });
//         // WHEN
//         UUID result = (UUID) MapConversions.toUUID(map, mock);
//         // THEN
//         UUID expected = new UUID(0x1234567890ABCDEFL, 0x0FEDCBA098765432L);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Direct UUID construction when mostSigBits/leastSigBits are numeric strings")
//     void toUUID_directBits_stringNumbers() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", "123");
//         map.put("leastSigBits", "456");
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(long.class))).thenAnswer(inv -> {
//             Object v = inv.getArgument(0);
//             return Long.parseLong(((String) v).trim());
//         });
//         UUID result = (UUID) MapConversions.toUUID(map, mock);
//         assertEquals(new UUID(123L, 456L), result);
//     }

//     @Test
//     @DisplayName("Direct UUID construction when mostSigBits/leastSigBits are Integer values")
//     void toUUID_directBits_integerValues() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", 42);
//         map.put("leastSigBits", 84);
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(long.class))).thenAnswer(inv -> {
//             Object v = inv.getArgument(0);
//             return ((Number) v).longValue();
//         });
//         UUID result = (UUID) MapConversions.toUUID(map, mock);
//         assertEquals(new UUID(42L, 84L), result);
//     }

//     @Test
//     @DisplayName("Direct UUID construction when mostSigBits/leastSigBits are large numeric strings (BigInteger path)")
//     void toUUID_directBits_bigIntegerStrings() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", "1234567890123456789");
//         map.put("leastSigBits", "9876543210987654321");
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(long.class))).thenAnswer(inv -> {
//             String s = (String) inv.getArgument(0);
//             return new java.math.BigInteger(s).longValue();
//         });
//         UUID result = (UUID) MapConversions.toUUID(map, mock);
//         long expectedLeast = new java.math.BigInteger("9876543210987654321").longValue();
//         assertEquals(new UUID(1234567890123456789L, expectedLeast), result);
//     }

//     @Test
//     @DisplayName("Direct UUID construction when mostSigBits/leastSigBits are strings with whitespace")
//     void toUUID_directBits_stringsWithWhitespace() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", "   555   ");
//         map.put("leastSigBits", "  666  ");
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(long.class))).thenAnswer(inv -> {
//             String s = (String) inv.getArgument(0);
//             return Long.parseLong(s.trim());
//         });
//         UUID result = (UUID) MapConversions.toUUID(map, mock);
//         assertEquals(new UUID(555L, 666L), result);
//     }

//     @Test
//     @DisplayName("When converter throws while converting mostSigBits, exception propagates")
//     void toUUID_converterThrowsOnMostSigBits() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", "notANumber");
//         map.put("leastSigBits", "123");
//         Converter mock = mock(Converter.class);
//         when(mock.convert(eq("notANumber"), eq(long.class))).thenThrow(NumberFormatException.class);
//         // leastSigBits conversion is irrelevant – it will never be reached, but we stub it anyway.
//         when(mock.convert(eq("123"), eq(long.class))).thenReturn(123L);
//         assertThrows(NumberFormatException.class, () -> MapConversions.toUUID(map, mock));
//     }

//     @Test
//     @DisplayName("Both mostSigBits and leastSigBits are null – fallback to dispatch")
//     void toUUID_nullBitsFallback() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", null);
//         map.put("leastSigBits", null);
//         // No special keys for dispatch – expect null result.
//         Object result = MapConversions.toUUID(map, realConverter);
//         assertNull(result, "When both bits are null and no other keys are present, dispatch should return null");
//     }

//     @Test
//     @DisplayName("Only leastSigBits present – fallback to dispatch")
//     void toUUID_onlyLeastSigBitsFallback() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("leastSigBits", 777);
//         // No other dispatchable keys – expect null.
//         Object result = MapConversions.toUUID(map, realConverter);
//         assertNull(result);
//     }

//     @Test
//     @DisplayName("Only mostSigBits present (leastSigBits null) – fallback to dispatch")
//     void toUUID_onlyMostSigBitsNullLeastFallback() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", 42);
//         map.put("leastSigBits", null);
//         // No other keys – expect null.
//         Object result = MapConversions.toUUID(map, realConverter);
//         assertNull(result);
//     }

//     @Test
//     @DisplayName("Converter returns non‑numeric type – ClassCastException")
//     void toUUID_converterReturnsNonNumeric() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", 123);
//         map.put("leastSigBits", 456);
//         Converter mock = mock(Converter.class);
//         // Return a String instead of a Number.
//         when(mock.convert(any(), eq(long.class))).thenAnswer(inv -> "not-a-long");
//         assertThrows(ClassCastException.class, () -> MapConversions.toUUID(map, mock));
//     }

//     @Test
//     @DisplayName("Null converter – NullPointerException")
//     void toUUID_nullConverter() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", 1);
//         map.put("leastSigBits", 2);
//         assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, null));
//     }

//     @Test
//     @DisplayName("Non‑Map 'from' argument – ClassCastException")
//     void toUUID_nonMapFrom() {
//         String notAMap = "just a string, not a map";
//         assertThrows(ClassCastException.class, () -> MapConversions.toUUID(notAMap, realConverter));
//     }

//     @Test
//     @DisplayName("Null 'from' argument – NullPointerException")
//     void toUUID_nullFrom() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toUUID(null, realConverter));
//     }

//     @Test
//     @DisplayName("Fallback using the \"value\" key")
//     void toUUID_fallbackValueKey() {
//         UUID original = UUID.randomUUID();
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", original.toString());
//         UUID result = (UUID) MapConversions.toUUID(map, realConverter);
//         assertEquals(original, result);
//     }

//     @Test
//     @DisplayName("Fallback using the \"UUID\" key")
//     void toUUID_fallbackUUIDKey() {
//         UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
//         Map<String, Object> map = new HashMap<>();
//         map.put("UUID", expected.toString());
//         UUID result = (UUID) MapConversions.toUUID(map, realConverter);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Fallback with malformed UUID string – IllegalArgumentException")
//     void toUUID_fallbackMalformedUUID() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("UUID", "not-a-valid-uuid");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toUUID(map, realConverter));
//     }

//     @ParameterizedTest(name = "{index}: bits={0}")
//     @MethodSource("provideDirectBitScenarios")
//     @DisplayName("Parameterized direct‑bits scenarios")
//     void toUUID_parameterizedDirectBits(Map<String, Object> map, Converter mock, UUID expected) {
//         UUID result = (UUID) MapConversions.toUUID(map, mock);
//         assertEquals(expected, result);
//     }

    /**
     * Convert {@code from} to the requested {@code toClass}.  Only the
     * conversions required by the test‑suite are supported.
     *
     * @param from    the source value
     * @param toClass the desired target type
     * @param <T>     target type
     * @return the converted value
     * @throws NullPointerException     if {@code toClass} is {@code null}
     * @throws IllegalArgumentException if the conversion is not supported
     */
    @SuppressWarnings("unchecked")
    public <T> T convert(Object from, Class<T> toClass) {
        if (toClass == null) {
            throw new NullPointerException("toClass is null");
        }
        // identity conversion
        if (toClass.isInstance(from)) {
            return (T) from;
        }
        // ---- long conversions -------------------------------------------------
        if (toClass == long.class || toClass == Long.class) {
            if (from instanceof Number) {
                return (T) Long.valueOf(((Number) from).longValue());
            }
            if (from instanceof String) {
                String s = ((String) from).trim();
                return (T) Long.valueOf(Long.parseLong(s));
            }
            throw new IllegalArgumentException("Cannot convert " + from + " to long");
        }
        // ---- UUID conversions -------------------------------------------------
        if (toClass == java.util.UUID.class) {
            if (from instanceof java.util.UUID) {
                return (T) from;
            }
            if (from instanceof String) {
                String s = ((String) from).trim();
                return (T) java.util.UUID.fromString(s);
            }
            throw new IllegalArgumentException("Cannot convert " + from + " to UUID");
        }
        // anything else is unsupported for this trimmed implementation
        throw new IllegalArgumentException("Unsupported conversion to " + toClass.getName());
    }
}