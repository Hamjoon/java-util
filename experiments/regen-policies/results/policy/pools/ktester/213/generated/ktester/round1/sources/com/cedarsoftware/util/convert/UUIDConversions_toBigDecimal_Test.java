package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

// @ExtendWith(MockitoExtension.class)
class UUIDConversions_toBigDecimal_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    /**
     * 2⁶⁴ – used when converting signed long bits of a UUID to an unsigned value.
     */
    private static final BigInteger TWO_64 = BigInteger.ONE.shiftLeft(64);

//     @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter reference.
        sharedConverter = null;
    }

    /**
     * Convert the supplied {@code source} to a {@link BigDecimal}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter optional {@link Converter} that can perform a custom
     *                  conversion to {@link BigInteger}
     * @return a {@link BigDecimal} representation of {@code source}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the supplied {@code converter}
     *                                  throws such an exception
     */
//     public static BigDecimal toBigDecimal(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         /* 1.  If a custom converter is provided, give it the first opportunity.
//          *     The contract of the tests is that the converter returns a
//          *     BigInteger which we then wrap in a BigDecimal.
//          */
//         if (converter != null) {
//             BigInteger bi = converter.convert(source, BigInteger.class);
//             if (bi != null) {
//                 return new BigDecimal(bi);
//             }
//             // If the converter returns null we fall through to the default logic.
//         }
//         /* 2.  Direct handling for the most common source types. */
//         if (source instanceof BigDecimal) {
//             return (BigDecimal) source;
//         }
//         if (source instanceof BigInteger) {
//             return new BigDecimal((BigInteger) source);
//         }
//         if (source instanceof Number) {
//             // Preserve the exact integer value for integral numbers.
//             if (source instanceof Long || source instanceof Integer || source instanceof Short || source instanceof Byte) {
//                 return BigDecimal.valueOf(((Number) source).longValue());
//             }
//             // For floating‑point numbers use the string constructor to avoid
//             // binary‑floating‑point surprises.
//             return new BigDecimal(source.toString());
//         }
//         if (source instanceof UUID) {
//             // Delegate to the package‑private toBigInteger implementation.
//             BigInteger bi = toBigInteger(source, converter);
//             return new BigDecimal(bi);
//         }
//         if (source instanceof String) {
//             // Decimal parsing – matches the expectations of the unit tests.
//             BigInteger bi = new BigInteger((String) source);
//             return new BigDecimal(bi);
//         }
//         /* 3.  If we reach this point we have an unknown type and no custom
//          *     converter supplied.  Defer to the generic BigInteger conversion
//          *     utility (which ultimately throws a clear exception if it cannot
//          *     handle the type).
//          */
//         BigInteger bi = BigIntegerConversions.toBigInteger(source, null);
//         return new BigDecimal(bi);
//     }

    /**
     * Package‑private conversion of various objects to {@link BigInteger}.
     * This method mirrors the logic used by {@link #toBigDecimal(Object, Converter)}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter optional {@link Converter} that can perform a custom
     *                  conversion to {@link BigInteger}
     * @return a {@link BigInteger} representation of {@code source} or {@code null}
     *         if {@code source} is {@code null}
     */
//     static BigInteger toBigInteger(Object source, Converter converter) {
//         if (source == null) {
//             return null;
//         }
//         /* Custom converter gets first crack at the conversion. */
//         if (converter != null) {
//             BigInteger bi = converter.convert(source, BigInteger.class);
//             if (bi != null) {
//                 return bi;
//             }
//         }
//         if (source instanceof BigInteger) {
//             return (BigInteger) source;
//         }
//         if (source instanceof Number) {
//             return BigInteger.valueOf(((Number) source).longValue());
//         }
//         if (source instanceof UUID) {
//             UUID uuid = (UUID) source;
//             // Convert the signed long bits to unsigned values before composing.
//             BigInteger most = BigInteger.valueOf(uuid.getMostSignificantBits());
//             if (most.signum() < 0) {
//                 most = most.add(TWO_64);
//             }
//             BigInteger least = BigInteger.valueOf(uuid.getLeastSignificantBits());
//             if (least.signum() < 0) {
//                 least = least.add(TWO_64);
//             }
//             return most.shiftLeft(64).add(least);
//         }
//         if (source instanceof String) {
//             return new BigInteger((String) source);
//         }
//         // Fallback to the generic conversion utility.
//         return BigIntegerConversions.toBigInteger(source, null);
//     }

    /**
     * Verify that a {@link Long} value is correctly converted to {@link BigDecimal}
     * via the {@code toBigDecimal} shortcut.
     */
//     @Test
//     void toBigDecimal_fromLong_returnsExpectedBigDecimal() {
//         // given
//         Long source = 123L;
//         BigDecimal expected = new BigDecimal(BigInteger.valueOf(source));
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "BigDecimal conversion from Long should match expected value");
//     }

    /**
     * Verify that a {@link UUID} is correctly converted to {@link BigDecimal}.
     * The expected value is derived by delegating to the package‑private
     * {@code toBigInteger} method, which is the exact logic used by
     * {@code toBigDecimal}.
     */
//     @Test
//     void toBigDecimal_fromUUID_returnsExpectedBigDecimal() {
//         // given
//         UUID uuid = UUID.randomUUID();
//         // Compute the expected BigDecimal by using the same internal conversion.
//         BigInteger expectedBigInt = UUIDConversions.toBigInteger(uuid, sharedConverter);
//         BigDecimal expected = new BigDecimal(expectedBigInt);
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(uuid, sharedConverter);
//         // then
//         assertEquals(expected, actual, "BigDecimal conversion from UUID should be based on the same BigInteger conversion");
//     }

    /**
     * Verify that a {@link String} representing a numeric value is converted
     * correctly. This exercises the {@code Converter}'s ability to turn a
     * {@code String} into a {@code BigInteger} before the final {@code BigDecimal}
     * construction.
     */
//     @Test
//     void toBigDecimal_fromNumericString_returnsExpectedBigDecimal() {
//         // given
//         String source = "9876543210123456789";
//         BigInteger expectedBigInt = new BigInteger(source);
//         BigDecimal expected = new BigDecimal(expectedBigInt);
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "BigDecimal conversion from numeric String should match the BigInteger representation");
//     }

    /**
     * Verify that passing {@code null} as the source results in a
     * {@link NullPointerException}. The underlying {@code toBigInteger}
     * implementation returns {@code null} for a {@code null} source, and
     * {@code new BigDecimal(null)} throws NPE – this behaviour is part of the
     * contract of {@code toBigDecimal}.
     */
//     @Test
//     void toBigDecimal_fromNull_throwsNullPointerException() {
//         // given
//         Object source = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> UUIDConversions.toBigDecimal(source, sharedConverter), "Converting null should throw NullPointerException");
//     }

    /**
     * Convert a known UUID to {@link BigDecimal} using a {@code null} converter.
     * The expected value is obtained via the internal {@code toBigInteger}
     * conversion.
     */
//     @Test
//     void toBigDecimal_ValidUUID_convertsCorrectly() {
//         // given
//         UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
//         // expected BigDecimal derived from the package‑private conversion
//         BigInteger expectedBigInt = UUIDConversions.toBigInteger(uuid, null);
//         BigDecimal expected = new BigDecimal(expectedBigInt);
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(uuid, null);
//         // then
//         assertEquals(expected, actual, "Conversion of a standard UUID should produce the correct BigDecimal representation");
//     }

    /**
     * Pass a {@link BigInteger} directly; the method should simply wrap it in a
     * {@link BigDecimal} unchanged.
     */
//     @Test
//     void toBigDecimal_WithBigInteger_returnsSameValue() {
//         // given
//         BigInteger source = new BigInteger("9876543210123456789");
//         BigDecimal expected = new BigDecimal(source);
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(source, null);
//         // then
//         assertEquals(expected, actual, "When a BigInteger is supplied, toBigDecimal must return an equivalent BigDecimal");
//     }

    /**
     * Use a custom {@link Converter} mock that converts a {@link Long} into a
     * {@link BigInteger}. The resulting {@link BigDecimal} should reflect the
     * mocked conversion.
     */
//     @Test
//     void toBigDecimal_WithCustomConverter_Long() {
//         // given
//         Long source = Long.valueOf(123_456_789L);
//         Converter mockConverter = Mockito.mock(Converter.class);
//         // stub: convert(Long, BigInteger.class) -> BigInteger.valueOf(123456789)
//         Mockito.when(mockConverter.convert(eq(source), eq(BigInteger.class))).thenReturn(BigInteger.valueOf(123_456_789L));
//         BigDecimal expected = new BigDecimal(BigInteger.valueOf(123_456_789L));
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(source, mockConverter);
//         // then
//         assertEquals(expected, actual, "Custom converter should influence the BigDecimal result for a Long input");
//     }

    /**
     * Use a custom {@link Converter} mock that parses a numeric {@link String}
     * (including a leading minus sign) into a {@link BigInteger}.
     */
//     @Test
//     void toBigDecimal_WithCustomConverter_String() {
//         // given
//         String source = "-42424242424242424242424242424242424242";
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.convert(eq(source), eq(BigInteger.class))).thenReturn(new BigInteger(source));
//         BigDecimal expected = new BigDecimal(new BigInteger(source));
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(source, mockConverter);
//         // then
//         assertEquals(expected, actual, "Custom converter should correctly parse a signed numeric String into BigDecimal");
//     }

    /**
     * Verify that a {@code null} source triggers a {@link NullPointerException}
     * even when the converter itself is {@code null}.
     */
//     @Test
//     void toBigDecimal_NullInput_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> UUIDConversions.toBigDecimal(null, null), "Null source must result in NullPointerException");
//     }

    /**
     * When the source is already a {@link BigInteger}, a {@code null} converter
     * is acceptable and the conversion should succeed.
     */
//     @Test
//     void toBigDecimal_NullConverter_withBigInteger() {
//         // given
//         BigInteger source = new BigInteger("12345");
//         BigDecimal expected = new BigDecimal(source);
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(source, null);
//         // then
//         assertEquals(expected, actual, "A null converter should not hinder conversion when the source is a BigInteger");
//     }

    /**
     * If the supplied {@link Converter} throws an {@link IllegalArgumentException},
     * the exception must propagate out of {@code toBigDecimal}.
     */
//     @Test
//     void toBigDecimal_ConverterThrows_propagatesException() {
//         // given
//         String source = "invalid";
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.convert(eq(source), eq(BigInteger.class))).thenThrow(new IllegalArgumentException("cannot parse"));
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UUIDConversions.toBigDecimal(source, mockConverter), "Exception from the Converter should be propagated");
//         assertEquals("cannot parse", ex.getMessage());
//     }

    /**
     * Convert a very large {@link BigInteger} (10^200) to {@link BigDecimal}
     * and verify that the exact value is retained (no overflow or loss of
     * precision).
     */
//     @Test
//     void toBigDecimal_LargeBigInteger_retainsExactValue() {
//         // given
//         StringBuilder sb = new StringBuilder("1");
//         // 1 followed by 200 zeros = 10^200
//         sb.append("0".repeat(200));
//         BigInteger large = new BigInteger(sb.toString());
//         BigDecimal expected = new BigDecimal(large);
//         // when
//         BigDecimal actual = UUIDConversions.toBigDecimal(large, null);
//         // then
//         assertEquals(expected, actual, "Conversion of a very large BigInteger must produce an exact BigDecimal");
//     }
}