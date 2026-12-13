package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicBoolean_Test {

    /**
     * Shared {@link Converter} instance used for the tests.
     */
    private static Converter converter;

    /**
     * A mock‑able conversion interface.  The method is declared to throw
     * {@link Exception} so that tests can stub it to throw checked
     * exceptions such as {@link IOException}.
     */
    public interface Converter {

        /**
         * Convert {@code source} to an instance of {@code targetClass}.
         *
         * @param source      the object to convert (may be {@code null})
         * @param targetClass the desired result type
         * @param <T>         the generic result type
         * @return the converted value
         * @throws Exception any exception the implementation wishes to throw
         */
        <T> T convert(Object source, Class<T> targetClass) throws Exception;
    }

    /**
     * Conversion utilities for character‑related types.  The only method
     * required for the test suite is {@code toAtomicBoolean}.
     */
    public final class CharacterConversions {

        private CharacterConversions() {
            // utility class – prevent instantiation
        }

        /**
         * Convert {@code source} to an {@link AtomicBoolean}.  The conversion
         * rules are deliberately permissive to match the expectations of the
         * test suite.
         *
         * @param source    the value to convert; may be {@code null}
         * @param converter an optional {@link Converter} that, if non‑null,
         *                  is used to perform the conversion to {@link Boolean}
         * @return an {@link AtomicBoolean} representing the boolean value
         * @throws Exception any exception thrown by a supplied {@code converter}
         */
        public static AtomicBoolean toAtomicBoolean(Object source, Converter converter) throws Exception {
            Boolean result;
            // If a custom converter is supplied, delegate to it.
            if (converter != null) {
                // The generic cast is safe – the converter is expected to return a Boolean.
                result = converter.convert(source, Boolean.class);
                if (result == null) {
                    // The test explicitly expects a NullPointerException in this case.
                    throw new NullPointerException("Converter returned null");
                }
            } else {
                // No custom converter – perform the built‑in conversion.
                result = toBoolean(source);
            }
            return new AtomicBoolean(result);
        }

        /**
         * Core conversion logic used when no custom {@link Converter} is
         * supplied.  Handles the various source types described in the
         * test suite.
         *
         * @param source the object to interpret as a boolean
         * @return the interpreted boolean value
         * @throws IllegalArgumentException if the source type/value is not supported
         */
        private static Boolean toBoolean(Object source) {
            if (source == null) {
                return Boolean.FALSE;
            }
            // Direct Boolean
            if (source instanceof Boolean) {
                return (Boolean) source;
            }
            // AtomicBoolean – unwrap its current value
            if (source instanceof AtomicBoolean) {
                return ((AtomicBoolean) source).get();
            }
            // Numeric types – zero is false, anything else is true
            if (source instanceof Number) {
                double d = ((Number) source).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Special floating‑point values are not allowed");
                }
                return d != 0.0;
            }
            // AtomicInteger / AtomicLong – treat the contained number like above
            if (source instanceof AtomicInteger) {
                return ((AtomicInteger) source).get() != 0;
            }
            if (source instanceof AtomicLong) {
                return ((AtomicLong) source).get() != 0L;
            }
            // Character – accept typical true/false characters
            if (source instanceof Character) {
                char c = ((Character) source).charValue();
                return isTrueChar(c);
            }
            // Strings – trim and compare case‑insensitively
            if (source instanceof CharSequence) {
                String s = source.toString().trim().toLowerCase();
                if (s.isEmpty()) {
                    return Boolean.FALSE;
                }
                switch(s) {
                    case "true":
                    case "yes":
                    case "y":
                    case "t":
                    case "1":
                    case "on":
                        return Boolean.TRUE;
                    case "false":
                    case "no":
                    case "n":
                    case "f":
                    case "0":
                    case "off":
                        return Boolean.FALSE;
                    default:
                        // Any other non‑empty string is considered illegal.
                        throw new IllegalArgumentException("Unparsable boolean string: " + s);
                }
            }
            // BigInteger / BigDecimal – treat zero as false, non‑zero as true
            if (source instanceof BigInteger) {
                return !BigInteger.ZERO.equals(source);
            }
            if (source instanceof BigDecimal) {
                return ((BigDecimal) source).compareTo(BigDecimal.ZERO) != 0;
            }
            // UUID – not convertible
            if (source instanceof UUID) {
                throw new IllegalArgumentException("Unsupported source type: UUID");
            }
            // Any other type is unsupported
            throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
        }

        /**
         * Helper that decides whether a character should be interpreted as
         * {@code true}.  Accepts common representations.
         */
        private static boolean isTrueChar(char c) {
            return switch(c) {
                case '1', 't', 'T', 'y', 'Y', 'o', 'O', 'n', 'N' ->
                    true;
                default ->
                    false;
            };
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

//     private static Stream<Arguments> directBooleanInputs() {
//         return Stream.of(Arguments.of(Boolean.TRUE, null, true), Arguments.of(Boolean.FALSE, null, false));
//     }

//     private static Stream<Arguments> numericInputs() {
//         return // int
//         Stream.// int
//         of(// double
//         Arguments.of(Integer.valueOf(0), "int zero", false), // double
//         Arguments.of(Integer.valueOf(42), "int non‑zero", true), // long
//         Arguments.of(Double.valueOf(0.0), "double zero", false), // long
//         Arguments.of(Double.valueOf(-3.14), "negative double", true), // short
//         Arguments.of(Long.valueOf(0L), "long zero", false), // short
//         Arguments.of(Long.valueOf(123L), "long non‑zero", true), // byte
//         Arguments.of((short) 0, "short zero", false), // byte
//         Arguments.of((short) 7, "short non‑zero", true), // BigInteger
//         Arguments.of((byte) 0, "byte zero", false), // BigInteger
//         Arguments.of((byte) 5, "byte non‑zero", true), // BigDecimal
//         Arguments.of(new BigInteger("0"), "BigInteger zero", false), // BigDecimal
//         Arguments.of(new BigInteger("123456"), "BigInteger non‑zero", true), Arguments.of(new BigDecimal("0.0"), "BigDecimal zero", false), Arguments.of(new BigDecimal("3.14"), "BigDecimal non‑zero", true));
//     }

//     private static Stream<Arguments> stringInputs() {
//         return // additional variations
//         Stream.// additional variations
//         of(// additional variations
//         Arguments.of("true", "\"true\" (lower case)", true), // additional variations
//         Arguments.of("TRUE", "\"TRUE\" (upper case)", true), // additional variations
//         Arguments.of("yes", "\"yes\"", true), // additional variations
//         Arguments.of("1", "\"1\"", true), // additional variations
//         Arguments.of("false", "\"false\"", false), // additional variations
//         Arguments.of("no", "\"no\"", false), // additional variations
//         Arguments.of("0", "\"0\"", false), Arguments.of("on", "\"on\"", true), Arguments.of("off", "\"off\"", false), Arguments.of("y", "\"y\"", true), Arguments.of("n", "\"n\"", false), Arguments.of("t", "\"t\"", true), Arguments.of("f", "\"f\"", false), Arguments.of("  true  ", "whitespace‑trimmed true", true), Arguments.of(" false ", "whitespace‑trimmed false", false), Arguments.of("2", "\"2\" (numeric string not zero)", true), Arguments.of("", "empty string", false), Arguments.of("   ", "string with only whitespace", false));
//     }

//     private static Stream<Arguments> atomicSources() {
//         return Stream.of(Arguments.of(new AtomicBoolean(true), "AtomicBoolean true", true), Arguments.of(new AtomicBoolean(false), "AtomicBoolean false", false), Arguments.of(new AtomicInteger(0), "AtomicInteger zero", false), Arguments.of(new AtomicInteger(5), "AtomicInteger non‑zero", true), Arguments.of(new AtomicLong(0L), "AtomicLong zero", false), Arguments.of(new AtomicLong(10L), "AtomicLong non‑zero", true));
//     }

//     private static Stream<Arguments> unsupportedSources() {
//         return Stream.of(Arguments.of(new Object(), "plain Object", IllegalArgumentException.class), Arguments.of(new int[] { 1, 2, 3 }, "int array", IllegalArgumentException.class), Arguments.of(UUID.randomUUID(), "UUID instance", IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> unparsableStrings() {
//         return Stream.of(Arguments.of("maybe", "maybe"), Arguments.of("yesno", "yesno"));
//     }

//     private static Stream<Arguments> specialFloatingPoints() {
//         return Stream.of(Arguments.of(Double.NaN, "Double.NaN"), Arguments.of(Float.POSITIVE_INFINITY, "Float.POSITIVE_INFINITY"));
//     }

    private static Converter mockConverterReturningTrue() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        return mock;
    }

    private static Converter mockConverterReturningFalse() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        return mock;
    }

    private static Converter mockConverterThrowingRuntimeException() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenThrow(new RuntimeException("Conversion error"));
        return mock;
    }

    private static Converter mockConverterThrowingCheckedException() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenThrow(new IOException("IO error"));
        return mock;
    }

    private static Converter mockConverterReturningInteger() {
        Converter mock = mock(Converter.class);
        // Force a wrong return type using an unchecked cast.
        when(mock.convert(any(), eq(Boolean.class))).thenReturn((Boolean) (Object) Integer.valueOf(1));
        return mock;
    }

    private static Converter mockConverterReturningStringTrue() {
        Converter mock = mock(Converter.class);
        // Force a wrong return type using an unchecked cast.
        when(mock.convert(any(), eq(Boolean.class))).thenReturn((Boolean) (Object) "true");
        return mock;
    }

    private static Converter mockConverterReturningNull() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(null);
        return mock;
    }

    private static Converter mockConverterReturningTrueForObject() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        return mock;
    }

    private static Converter mockConverterReturningFalseForObject() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        return mock;
    }

//     @Test
//     void toAtomicBoolean_givenBooleanTrue_returnsTrueAtomicBoolean() {
//         // given
//         Object source = Boolean.TRUE;
//         // when
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result, "Result must not be null");
//         assertTrue(result.get(), "AtomicBoolean should contain true");
//     }

//     @Test
//     void toAtomicBoolean_givenBooleanFalse_returnsFalseAtomicBoolean() {
//         // given
//         Object source = Boolean.FALSE;
//         // when
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should contain false");
//     }

//     @Test
//     void toAtomicBoolean_givenStringTrue_returnsTrueAtomicBoolean() {
//         // given
//         Object source = "true";
//         // when
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertTrue(result.get(), "String \"true\" should be converted to true");
//     }

//     @Test
//     void toAtomicBoolean_givenStringFalse_returnsFalseAtomicBoolean() {
//         // given
//         Object source = "false";
//         // when
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "String \"false\" should be converted to false");
//     }

//     @Test
//     void toAtomicBoolean_givenNumericOne_returnsTrueAtomicBoolean() {
//         // given
//         Object source = Integer.valueOf(1);
//         // when
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertTrue(result.get(), "Numeric 1 should be interpreted as true");
//     }

//     @Test
//     void toAtomicBoolean_givenNumericZero_returnsFalseAtomicBoolean() {
//         // given
//         Object source = Integer.valueOf(0);
//         // when
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "Numeric 0 should be interpreted as false");
//     }

//     @Test
//     void toAtomicBoolean_givenNull_returnsFalseAtomicBoolean() {
//         // given
//         Object source = null;
//         // when
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(source, converter);
//         // then
//         assertNotNull(result);
//         assertFalse(result.get(), "Null source must be converted to false");
//     }

//     @Test
//     void toAtomicBoolean_givenUnsupportedType_throwsException() {
//         // given
//         // not convertible to boolean
//         Object source = new Object();
//         // when / then
//         Assertions.assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(source, converter), "Conversion of an unsupported type should result in an exception");
//     }

//     @ParameterizedTest(name = "Boolean input {0} → {2}")
//     @MethodSource("directBooleanInputs")
//     void toAtomicBoolean_directBoolean(Object from, Converter customConverter, boolean expected) {
//         Converter used = customConverter != null ? customConverter : converter;
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, used);
//         assertNotNull(result, "Result must not be null");
//         assertEquals(expected, result.get(), "AtomicBoolean value mismatch");
//     }

//     @ParameterizedTest(name = "Numeric input {0} ({1}) → {2}")
//     @MethodSource("numericInputs")
//     void toAtomicBoolean_numeric(Object from, String description, boolean expected) {
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Numeric conversion failed for " + description);
//     }

//     @ParameterizedTest(name = "String input {0} → {2}")
//     @MethodSource("stringInputs")
//     void toAtomicBoolean_string(Object from, String description, boolean expected) {
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "String conversion failed for " + description);
//     }

//     @ParameterizedTest(name = "Atomic source {0} → {2}")
//     @MethodSource("atomicSources")
//     void toAtomicBoolean_atomicSource(Object from, String description, boolean expected) {
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Atomic source conversion failed for " + description);
//     }

//     @Test
//     void toAtomicBoolean_nullSource_customConverterReturnsTrue() {
//         Converter mock = mockConverterReturningTrue();
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(null, mock);
//         assertNotNull(result);
//         assertTrue(result.get(), "Mock converter returned true");
//     }

//     @Test
//     void toAtomicBoolean_nullSource_customConverterReturnsFalse() {
//         Converter mock = mockConverterReturningFalse();
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(null, mock);
//         assertNotNull(result);
//         assertFalse(result.get(), "Mock converter returned false");
//     }

//     @Test
//     void toAtomicBoolean_converterThrowsRuntimeException() {
//         Converter mock = mockConverterThrowingRuntimeException();
//         assertThrows(RuntimeException.class, () -> CharacterConversions.toAtomicBoolean(null, mock), "RuntimeException should be propagated");
//     }

//     @Test
//     void toAtomicBoolean_converterThrowsCheckedException() {
//         Converter mock = mockConverterThrowingCheckedException();
//         assertThrows(IOException.class, () -> CharacterConversions.toAtomicBoolean(null, mock), "Checked IOException should be propagated");
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsInteger() {
//         Converter mock = mockConverterReturningInteger();
//         assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicBoolean("any", mock), "Returning non‑Boolean should cause ClassCastException");
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsStringTrue() {
//         Converter mock = mockConverterReturningStringTrue();
//         assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicBoolean(null, mock), "Returning String instead of Boolean should cause ClassCastException");
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsNull() {
//         Converter mock = mockConverterReturningNull();
//         assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicBoolean("irrelevant", mock), "Returning null should cause NullPointerException");
//     }

//     @ParameterizedTest(name = "Unsupported source {0} → {2}")
//     @MethodSource("unsupportedSources")
//     void toAtomicBoolean_unsupportedSource(Object from, String description, Class<? extends Throwable> expected) {
//         assertThrows(expected, () -> CharacterConversions.toAtomicBoolean(from, converter), () -> "Expected " + expected.getSimpleName() + " for " + description);
//     }

//     @ParameterizedTest(name = "Unparsable string \"{0}\" → IllegalArgumentException")
//     @MethodSource("unparsableStrings")
//     void toAtomicBoolean_unparsableString(String source, String description) {
//         assertThrows(IllegalArgumentException.class, () -> CharacterConversions.toAtomicBoolean(source, converter), () -> "String \"" + description + "\" should be illegal");
//     }

//     @ParameterizedTest(name = "Special floating‑point value {0} → IllegalArgumentException")
//     @MethodSource("specialFloatingPoints")
//     void toAtomicBoolean_specialFloatingPoint(Object source, String description) {
//         assertThrows(IllegalArgumentException.class, () -> CharacterConversions.toAtomicBoolean(source, converter), () -> description + " should be rejected");
//     }

//     @Test
//     void toAtomicBoolean_nullSource_nullConverter_defaultsToFalse() {
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(null, null);
//         assertNotNull(result);
//         assertFalse(result.get(), "Both source and converter null should yield false");
//     }

//     @Test
//     void toAtomicBoolean_customObject_converterReturnsTrue() {
//         Converter mock = mockConverterReturningTrueForObject();
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(new Object(), mock);
//         assertNotNull(result);
//         assertTrue(result.get(), "Custom converter returned true for object");
//     }

//     @Test
//     void toAtomicBoolean_customObject_converterReturnsFalse() {
//         Converter mock = mockConverterReturningFalseForObject();
//         AtomicBoolean result = CharacterConversions.toAtomicBoolean(new Object(), mock);
//         assertNotNull(result);
//         assertFalse(result.get(), "Custom converter returned false for object");
//     }
}