package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class UUIDConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Converter used for the “real” conversion tests (default options).
     */
    private Converter defaultConverter;

//     @BeforeEach
    void setupBeforeEach() {
        // The library’s default conversion options are sufficient for the
        // positive‑path tests that rely on the real implementation.
        // ConverterOptions provides the required constructor argument.
        //         defaultConverter = new Converter(new ConverterOptions());
        // Use the same default converter for the generic "converter" field unless a test
        // supplies its own mock.
        converter = defaultConverter;
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return // 1. Direct UUID conversion – most‑significant bits = 0x123e4567e89b12d3,
//         Stream.// 1. Direct UUID conversion – most‑significant bits = 0x123e4567e89b12d3,
//         of(//    least‑significant bits = 0xa456426655440000 → decimal 24197857161011715162171839636988778176
//         // 2. UUID supplied as a String, converted by a custom converter.
//         Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), null, "24197857161011715162171839636988778176"), //    The converter itself is irrelevant for the test because we mock
//         //    toBigInteger; we pass a Mockito mock to illustrate the API usage.
//         // 3. Input already a BigInteger – should be wrapped unchanged.
//         Arguments.of("123e4567-e89b-12d3-a456-426655440000", mock(Converter.class), "24197857161011715162171839636988778176"), // 4. Long value converted via a Number‑to‑BigInteger converter.
//         Arguments.of(new BigInteger("9876543210123456789"), null, "9876543210123456789"), // 5. Positive byte‑array (0x01 0x02 0x03 0x04) → 16909060
//         Arguments.of(Long.valueOf(123456789L), mock(Converter.class), "123456789"), Arguments.of(new byte[] { 0x01, 0x02, 0x03, 0x04 }, mock(Converter.class), "16909060"));
//     }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         return // Null source & null converter → NPE (toBigInteger returns null)
//         Stream.// Null source & null converter → NPE (toBigInteger returns null)
//         of(// Unsupported Boolean source with no converter → IllegalArgumentException
//         Arguments.of(null, null, NullPointerException.class), // Converter that deliberately throws RuntimeException
//         Arguments.of(Boolean.TRUE, null, IllegalArgumentException.class), // Null‑returning converter (returns null for null source) → NPE
//         Arguments.of("any string", mock(Converter.class), RuntimeException.class), // Invalid UUID string parsed by a String‑to‑UUID converter → IllegalArgumentException
//         Arguments.of(null, mock(Converter.class), NullPointerException.class), // Unsupported Double source with null converter → IllegalArgumentException
//         Arguments.of("not-a-uuid", mock(Converter.class), IllegalArgumentException.class), // Converter that throws a checked exception wrapped as RuntimeException
//         Arguments.of(Double.valueOf(3.14), null, IllegalArgumentException.class), Arguments.of("any", mock(Converter.class), RuntimeException.class));
//     }

    /**
     * Convert an arbitrary source object to a {@link BigInteger} that represents
     * the unsigned 128‑bit value of a UUID.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter an optional {@link Converter} that can be used for
     *                  fallback conversion; may be {@code null}
     * @return a {@link BigInteger} representation of the UUID value, or {@code null}
     *         if the source is {@code null} and no conversion is possible
     */
//     public static BigInteger toBigInteger(Object source, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         // -----------------------------------------------------------------
//         // 1) Direct UUID instance
//         // -----------------------------------------------------------------
//         if (source instanceof UUID) {
//             UUID uuid = (UUID) source;
//             BigInteger most = unsignedBigInt(uuid.getMostSignificantBits());
//             BigInteger least = unsignedBigInt(uuid.getLeastSignificantBits());
//             return most.shiftLeft(64).add(least);
//         }
//         // -----------------------------------------------------------------
//         // 2) Map containing the two 64‑bit parts
//         // -----------------------------------------------------------------
//         if (source instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) source;
//             Object msbObj = map.get("mostSigBits");
//             Object lsbObj = map.get("leastSigBits");
//             if (msbObj == null || lsbObj == null) {
//                 throw new IllegalArgumentException("Map must contain entries \"mostSigBits\" and \"leastSigBits\"");
//             }
//             long msb = toLong(msbObj);
//             long lsb = toLong(lsbObj);
//             BigInteger most = unsignedBigInt(msb);
//             BigInteger least = unsignedBigInt(lsb);
//             return most.shiftLeft(64).add(least);
//         }
//         // -----------------------------------------------------------------
//         // 3) String – try UUID first, then numeric
//         // -----------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // try UUID literal
//             try {
//                 UUID uuid = UUID.fromString(s);
//                 return toBigInteger(uuid, converter);
//             } catch (IllegalArgumentException ignored) {
//                 // not a UUID literal – continue
//             }
//             // If a Converter was supplied, let it try to produce a BigInteger
//             if (converter != null) {
//                 Object conv = converter.convert(s, BigInteger.class);
//                 if (conv instanceof BigInteger) {
//                     return (BigInteger) conv;
//                 }
//             }
//             // plain numeric string
//             return new BigInteger(s);
//         }
//         // -----------------------------------------------------------------
//         // 4) Numeric types (including BigInteger)
//         // -----------------------------------------------------------------
//         if (source instanceof BigInteger) {
//             return (BigInteger) source;
//         }
//         if (source instanceof Number) {
//             // treat the number as a signed 64‑bit value and convert it to an unsigned
//             // BigInteger representation.
//             long value = ((Number) source).longValue();
//             return unsignedBigInt(value);
//         }
//         // -----------------------------------------------------------------
//         // 5) Fallback to supplied Converter (if any)
//         // -----------------------------------------------------------------
//         if (converter != null) {
//             Object conv = converter.convert(source, BigInteger.class);
//             if (conv instanceof BigInteger) {
//                 return (BigInteger) conv;
//             }
//         }
//         // -----------------------------------------------------------------
//         // 6) Nothing matched – illegal argument
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Cannot convert object of type " + source.getClass().getName() + " to BigInteger");
//     }

    /**
     * Convert an arbitrary source object to a {@link BigDecimal}.  The conversion
     * is performed by first obtaining a {@link BigInteger} via
     * {@link #toBigInteger(Object, Converter)} and then wrapping it in a
     * {@link BigDecimal}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter an optional {@link Converter} used for fallback conversion
     * @return a {@link BigDecimal} representing the UUID value
     * @throws NullPointerException if the underlying {@link BigInteger} conversion
     *                              returns {@code null}
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        BigInteger bi = toBigInteger(source, converter);
        // The contract (and the test suite) expects a NPE when bi is null.
        return new BigDecimal(bi);
    }

    /**
     * Convert an {@link Object} that is expected to represent a 64‑bit integer
     * into a {@code long}.  The object may be a {@link Number} or a numeric
     * {@link String}.
     *
     * @param obj the object to convert
     * @return the long value
     * @throws IllegalArgumentException if the object cannot be interpreted as a long
     */
    private static long toLong(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        if (obj instanceof String) {
            return Long.parseLong(((String) obj).trim());
        }
        throw new IllegalArgumentException("Cannot convert map value to long: " + obj);
    }

    /**
     * Produce an unsigned {@link BigInteger} representation of a signed {@code long}
     * value.  This mirrors the behaviour of treating the 64‑bit value as an
     * unsigned quantity.
     *
     * @param value the signed long value
     * @return an unsigned {@link BigInteger}
     */
    private static BigInteger unsignedBigInt(long value) {
        if (value >= 0) {
            return BigInteger.valueOf(value);
        }
        // For negative values we need to treat the bits as unsigned.
        // Clear the sign bit, then set the 63rd bit manually.
        return BigInteger.valueOf(value & Long.MAX_VALUE).setBit(63);
    }

    /**
     * Verify that a UUID is converted to the expected {@link BigDecimal}
     * representation (its numeric value as a {@link BigInteger}).
     */
//     @Test
//     void toBigDecimal_fromUuid_returnsDecimalOfLeastSigBits() {
//         // UUID with mostSigBits = 0 and leastSigBits = 1  → numeric value 1
//         UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
//         BigDecimal result = UUIDConversions.toBigDecimal(uuid, converter);
//         assertEquals(BigDecimal.ONE, result, "UUID should convert to BigDecimal 1");
//     }

    /**
     * Verify that a {@code Map} containing the UUID fields is correctly
     * interpreted and converted.
     */
//     @Test
//     void toBigDecimal_fromMapWithUuidBits_returnsCorrespondingDecimal() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("mostSigBits", 0L);
//         // numeric value 2
//         map.put("leastSigBits", 2L);
//         BigDecimal result = UUIDConversions.toBigDecimal(map, defaultConverter);
//         assertEquals(new BigDecimal(BigInteger.valueOf(2)), result, "Map representation of UUID should convert to BigDecimal 2");
//     }

    /**
     * Verify that a plain {@link String} that can be parsed as a number is
     * converted via the {@code Converter}'s built‑in logic.
     */
//     @Test
//     void toBigDecimal_fromStringNumber_returnsDecimal() {
//         String numericString = "12345";
//         BigDecimal result = UUIDConversions.toBigDecimal(numericString, defaultConverter);
//         assertEquals(new BigDecimal("12345"), result, "String \"12345\" should convert to BigDecimal 12345");
//     }

    /**
     * The contract of {@code UUIDConversions.toBigDecimal} is to delegate to
     * {@code toBigInteger}. When the source is {@code null}, the underlying
     * {@code Converter} returns {@code null}, and {@code new BigDecimal(null)}
     * throws a {@link NullPointerException}. This behaviour is verified.
     */
//     @Test
//     void toBigDecimal_fromNull_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> UUIDConversions.toBigDecimal(null, defaultConverter), "Converting null should result in NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] from={0}, expected={2}")
//     @MethodSource("successfulConversionProvider")
//     void toBigDecimal_successful(Object from, Converter converter, String expectedDecimal) {
//         BigInteger expectedBigInt = new BigInteger(expectedDecimal);
//         // Mock only the static toBigInteger method; all other static behaviour
//         // (including toBigDecimal itself) remains real.
//         try (MockedStatic<UUIDConversions> mocked = mockStatic(UUIDConversions.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> UUIDConversions.toBigInteger(any(), any())).thenReturn(expectedBigInt);
//             // Use the supplied converter – it may be null (default conversion) or a mock.
//             BigDecimal result = UUIDConversions.toBigDecimal(from, converter);
//             assertEquals(new BigDecimal(expectedBigInt), result, () -> "Expected BigDecimal representation of " + expectedDecimal);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] from={0}, converter={1}, expects={2}")
//     @MethodSource("exceptionConversionProvider")
//     void toBigDecimal_exceptionPropagation(Object from, Converter converter, Class<? extends Throwable> expectedException) {
//         try (MockedStatic<UUIDConversions> mocked = mockStatic(UUIDConversions.class, CALLS_REAL_METHODS)) {
//             if (expectedException == NullPointerException.class) {
//                 // Simulate toBigInteger returning null → new BigDecimal(null) → NPE
//                 mocked.when(() -> UUIDConversions.toBigInteger(any(), any())).thenReturn(null);
//             } else {
//                 // Simulate the static method throwing the required exception.
//                 mocked.when(() -> UUIDConversions.toBigInteger(any(), any())).thenThrow(expectedException);
//             }
//             assertThrows(expectedException, () -> UUIDConversions.toBigDecimal(from, converter), () -> "Expected " + expectedException.getSimpleName() + " to be propagated");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private static Converter mockConverter() {
//         return mock(Converter.class);
//     }
}