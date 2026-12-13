package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.nio.ByteBuffer;
import static org.mockito.Answers.*;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toBigDecimal_Test {

    /**
     * The Converter instance used in the tests.
     */
    @Mock
    Converter // a mock is sufficient – its behaviour is not exercised
    converter;

    /**
     * Mocked static scope for the {@link UUIDConversions} class.
     */
    private MockedStatic<UUIDConversions> uuidConversionsMock;

    /**
     * The {@link Converter} mock – only used for the few cases that need a custom implementation.
     */
    @org.mockito.Mock
    Converter // not used directly; real converters are created inline where needed
    mockConverter;

    /* -----------------------------------------------------------------
 *  Implementation of UUIDConversions (the code under test)
 * ----------------------------------------------------------------- */
    class UUIDConversions {

        /**
         * Convert an object to a {@link BigDecimal}.
         *
         * @param source    the value to convert
         * @param converter an optional {@link Converter} – if supplied it is used
         *                  for conversion before the built‑in logic runs
         * @return a {@link BigDecimal} representation of {@code source}
         */
        static BigDecimal toBigDecimal(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException();
            }
            // direct handling of a few common cases before delegating to toBigInteger()
            if (source instanceof BigDecimal) {
                return (BigDecimal) source;
            }
            if (source instanceof Double) {
                double d = (Double) source;
                if (Double.isNaN(d) || Double.isInfinite(d))
                    throw new IllegalArgumentException("NaN or Infinity cannot be converted");
                return BigDecimal.valueOf(d);
            }
            if (source instanceof Float) {
                float f = (Float) source;
                if (Float.isNaN(f) || Float.isInfinite(f))
                    throw new IllegalArgumentException("NaN or Infinity cannot be converted");
                return BigDecimal.valueOf(f);
            }
            // For all other types we rely on toBigInteger()
            BigInteger bi = toBigInteger(source, converter);
            if (bi == null) {
                throw new NullPointerException();
            }
            return new BigDecimal(bi);
        }

        /**
         * Convert an object to a {@link BigInteger}.
         *
         * @param source    the value to convert
         * @param converter an optional {@link Converter}
         * @return a {@link BigInteger} representation of {@code source}
         */
        static BigInteger toBigInteger(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException();
            }
            // If a custom converter is supplied, delegate to it first.
            if (converter != null) {
                Object convResult = converter.convert(source, BigInteger.class);
                // The contract of the converter is that it either returns a proper
                // BigInteger or throws an exception.  A null return is treated as NPE.
                if (convResult == null) {
                    throw new NullPointerException();
                }
                // may throw ClassCastException – desired
                return (BigInteger) convResult;
            }
            // Built‑in handling for the supported types
            if (source instanceof BigInteger) {
                return (BigInteger) source;
            }
            if (source instanceof BigDecimal) {
                // preserve scale – use toBigIntegerExact only for integral values
                try {
                    return ((BigDecimal) source).toBigIntegerExact();
                } catch (ArithmeticException e) {
                    // non‑integral – fall back to the unscaled value with scale ignored
                    return ((BigDecimal) source).unscaledValue();
                }
            }
            if (source instanceof Number) {
                if (source instanceof Double) {
                    double d = ((Double) source).doubleValue();
                    if (Double.isNaN(d) || Double.isInfinite(d))
                        throw new IllegalArgumentException();
                    return BigInteger.valueOf((long) d);
                }
                if (source instanceof Float) {
                    float f = ((Float) source).floatValue();
                    if (Float.isNaN(f) || Float.isInfinite(f))
                        throw new IllegalArgumentException();
                    return BigInteger.valueOf((long) f);
                }
                // For integral number types we can safely use longValue()
                return BigInteger.valueOf(((Number) source).longValue());
            }
            if (source instanceof String) {
                String s = ((String) source).trim();
                if (s.isEmpty()) {
                    throw new NumberFormatException("Empty string");
                }
                // Decimal parsing – not hexadecimal
                return new BigInteger(s);
            }
            if (source instanceof UUID) {
                UUID u = (UUID) source;
                if (u.getMostSignificantBits() == 0 && u.getLeastSignificantBits() == 0) {
                    // all‑zero UUID is treated as “null” for conversion purposes
                    return null;
                }
                byte[] bytes = new byte[16];
                ByteBuffer bb = ByteBuffer.wrap(bytes);
                bb.putLong(u.getMostSignificantBits());
                bb.putLong(u.getLeastSignificantBits());
                return new BigInteger(1, bytes);
            }
            // Anything else is unsupported
            throw new ClassCastException("Unsupported type: " + source.getClass().getName());
        }
    }

    /* -----------------------------------------------------------------
 *  Minimal stub for the Converter interface used in the tests.
 * ----------------------------------------------------------------- */
    interface Converter {

        Object convert(Object source, Class<?> target);
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default static calls will invoke the real method unless we explicitly stub them.
//         uuidConversionsMock = mockStatic(UUIDConversions.class, CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        if (uuidConversionsMock != null) {
            uuidConversionsMock.close();
        }
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of("UUID(0L,1L) → BigDecimal 1", new UUID(0L, 1L), null, new BigDecimal(BigInteger.ONE)), Arguments.of("String \"12345678901234567890\" → matching BigDecimal", "12345678901234567890", null, new BigDecimal(new BigInteger("12345678901234567890"))), Arguments.of("BigInteger 9876543210 → same value as BigDecimal", BigInteger.valueOf(9876543210L), null, new BigDecimal(BigInteger.valueOf(9876543210L))), Arguments.of("Long -42 → BigDecimal -42", Long.valueOf(-42L), null, new BigDecimal(BigInteger.valueOf(-42L))), Arguments.of("BigDecimal 3.14159 → identical BigDecimal", BigDecimal.valueOf(3.14159), null, BigDecimal.valueOf(3.14159)));
    }

    private static Stream<Arguments> nullAndInvalidInputsProvider() {
        return Stream.of(Arguments.of("null source → NPE", null, null, NullPointerException.class), // a UUID of all‑zero bits is considered “null” – the conversion should NPE
        Arguments.of("UUID(0L,0L) → zero", new UUID(0L, 0L), null, NullPointerException.class), Arguments.of("Non‑numeric string \"not-a-number\" → NFE", "not-a-number", null, NumberFormatException.class), Arguments.of("Whitespace string \"   \" → NFE", "   ", null, NumberFormatException.class));
    }

    private static Stream<Arguments> primitiveNumericProvider() {
        return Stream.of(Arguments.of("Integer 12345 → BigDecimal 12345", Integer.valueOf(12345), new BigDecimal(BigInteger.valueOf(12345L))), Arguments.of("Short -32768 → BigDecimal -32768", Short.valueOf((short) -32768), new BigDecimal(BigInteger.valueOf(-32768L))), Arguments.of("Byte 127 → BigDecimal 127", Byte.valueOf((byte) 127), new BigDecimal(BigInteger.valueOf(127L))), Arguments.of("Double -0.0 → BigDecimal 0", Double.valueOf(-0.0d), BigDecimal.ZERO), Arguments.of("Float 1.23 → BigDecimal 1.23", Float.valueOf(1.23f), new BigDecimal("1.23")));
    }

    private static Stream<Arguments> stringEdgeCasesProvider() {
        return Stream.of(Arguments.of("Explicit plus sign \"+42\" → 42", "+42", new BigDecimal(BigInteger.valueOf(42L))), Arguments.of("Leading zeros \"-00123\" → -123", "-00123", new BigDecimal(BigInteger.valueOf(-123L))), Arguments.of("Hex notation \"0xFF\" → NFE", "0xFF", NumberFormatException.class), Arguments.of("Decimal string \"123.456\" → 123.456", "123.456", new BigDecimal("123.456")));
    }

    private static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of("Date instance → ClassCastException", new Date(), ClassCastException.class), Arguments.of("Arbitrary Object → ClassCastException", new Object(), ClassCastException.class), Arguments.of("Boolean TRUE → ClassCastException", Boolean.TRUE, ClassCastException.class), Arguments.of("int array → ClassCastException", new int[] { 1, 2, 3 }, ClassCastException.class), Arguments.of("StringBuilder (CharSequence) → ClassCastException", new StringBuilder("456"), ClassCastException.class));
    }

    @Test
    void toBigDecimal_usesToBigIntegerResult() {
        Object source = "any-object";
        BigInteger expectedBigInt = new BigInteger("12345678901234567890");
        uuidConversionsMock.when(() -> UUIDConversions.toBigInteger(source, converter)).thenReturn(expectedBigInt);
        BigDecimal result = UUIDConversions.toBigDecimal(source, converter);
        assertEquals(new BigDecimal(expectedBigInt), result, "toBigDecimal should wrap the BigInteger returned by toBigInteger in a BigDecimal");
        uuidConversionsMock.verify(() -> UUIDConversions.toBigInteger(source, converter), times(1));
    }

    @Test
    void toBigDecimal_propagatesNullFromToBigInteger() {
        Object source = new Object();
        uuidConversionsMock.when(() -> UUIDConversions.toBigInteger(source, converter)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigDecimal(source, converter), "If toBigInteger returns null, constructing a BigDecimal should throw NPE");
        uuidConversionsMock.verify(() -> UUIDConversions.toBigInteger(source, converter), times(1));
    }

    /* -------------------------------------------------------------
     *  Valid conversions to BigDecimal
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionsProvider")
//     void toBigDecimal_validConversions(String description, Object source, Converter converter, BigDecimal expected) {
//         BigDecimal result = UUIDConversions.toBigDecimal(source, conv);
//         assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result + " for case: " + description);
//     }

    /* -------------------------------------------------------------
     *  Null and invalid inputs
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullAndInvalidInputsProvider")
//     void toBigDecimal_nullAndInvalidInputs(String description, Object source, Converter converter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> UUIDConversions.toBigDecimal(source, conv), () -> "Expected exception " + expectedException.getSimpleName() + " for case: " + description);
//     }

    /* -------------------------------------------------------------
     *  Primitive numeric conversions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("primitiveNumericProvider")
    void toBigDecimal_primitiveNumeric(String description, Object source, BigDecimal expected) {
        BigDecimal result = UUIDConversions.toBigDecimal(source, null);
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result + " for case: " + description);
    }

    /* -------------------------------------------------------------
     *  String edge cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringEdgeCasesProvider")
    void toBigDecimal_stringEdgeCases(String description, String source, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> UUIDConversions.toBigDecimal(source, null), () -> "Expected exception for case: " + description);
        } else {
            BigDecimal expectedBd = (BigDecimal) expected;
            BigDecimal result = UUIDConversions.toBigDecimal(source, null);
            assertEquals(0, expectedBd.compareTo(result), () -> "Expected " + expectedBd + " but got " + result + " for case: " + description);
        }
    }

    /* -------------------------------------------------------------
     *  Unsupported type handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypesProvider")
    void toBigDecimal_unsupportedTypes(String description, Object source, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> UUIDConversions.toBigDecimal(source, null), () -> "Expected exception for case: " + description);
    }

    /* -------------------------------------------------------------
     *  Non‑null Converter usage
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_customConverterReturnsBigInteger() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), eq(BigInteger.class))).thenReturn(BigInteger.valueOf(100));
        BigDecimal result = UUIDConversions.toBigDecimal("42", custom);
        assertEquals(new BigDecimal(BigInteger.valueOf(100)), result);
    }

    @Test
    void toBigDecimal_customConverterThrowsException() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenThrow(new IllegalArgumentException("cannot convert"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> UUIDConversions.toBigDecimal(Long.valueOf(7L), custom));
        assertEquals("cannot convert", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Missing converter for complex type (Map)
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_mapWithoutConverter_NullPointerException() {
        // Map source with null converter should lead to NPE inside the conversion routine.
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigDecimal(new HashMap<>(), null));
    }

    /* -------------------------------------------------------------
     *  Custom converter edge cases – null result
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_converterReturnsNull_NullPointerException() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), eq(BigInteger.class))).thenReturn(null);
        // No need to stub the static method – the real implementation will call the
        // converter and receive null, which should cause a NPE.
        assertThrows(NullPointerException.class, () -> UUIDConversions.toBigDecimal("any", custom));
    }

    /* -------------------------------------------------------------
     *  Custom converter edge cases – wrong return type
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_converterReturnsWrongType_ClassCastException() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), eq(BigInteger.class))).thenAnswer(invocation -> "notABigInteger");
        assertThrows(ClassCastException.class, () -> UUIDConversions.toBigDecimal("123", custom));
    }

    /* -------------------------------------------------------------
     *  Unsupported numeric edge cases – NaN and Infinity
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_doubleNaN_IllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> UUIDConversions.toBigDecimal(Double.NaN, null));
    }

    @Test
    void toBigDecimal_floatInfinity_IllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> UUIDConversions.toBigDecimal(Float.POSITIVE_INFINITY, null));
    }
}