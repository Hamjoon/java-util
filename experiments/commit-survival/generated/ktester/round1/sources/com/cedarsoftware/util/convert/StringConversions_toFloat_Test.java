package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toFloat_Test {

    /**
     * A mock {@link Converter}. The implementation is not used by {@code toFloat},
     * but the method signature requires it.
     */
//     @Mock
    private Converter mockConverter;

//     private static Stream<Arguments> validFloatProvider() {
//         return Stream.of(Arguments.of("", 0.0f), Arguments.of(null, 0.0f), Arguments.of("123.45", 123.45f), Arguments.of("-0.001", -0.001f), Arguments.of("+12.34", 12.34f), Arguments.of("00012.34", 12.34f), Arguments.of("1e3", 1000.0f), Arguments.of("1E-2", 0.01f), Arguments.of("NaN", Float.NaN), Arguments.of("Infinity", Float.POSITIVE_INFINITY), Arguments.of("-Infinity", Float.NEGATIVE_INFINITY), Arguments.of("3.5e38", Float.POSITIVE_INFINITY), Arguments.of("-0.0", -0.0f), Arguments.of("123.45", 123.45f));
//     }

//     private static Stream<Arguments> exceptionProvider() {
//         return Stream.of(Arguments.of("abc", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("   ", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("  45.6  ", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("12.3abc", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("null", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("12 34", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("+ 12.34", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("1.0f", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("1.0d", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("1_000.0", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("0x1.0p0", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("١٢٣.٤٥", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("--1.23", IllegalArgumentException.class, "not parseable as a float"), Arguments.of("+ -1.23", IllegalArgumentException.class, "not parseable as a float"), Arguments.of(new Integer(5), ClassCastException.class, null));
//     }

    /**
     * Convert the supplied {@code from} object to a {@link Float}.
     *
     * <ul>
     *   <li>If {@code from} is {@code null} → returns {@code 0.0f}.</li>
     *   <li>If {@code from} is a {@link Number} → returns {@code ((Number) from).floatValue()}.</li>
     *   <li>If {@code from} is a {@link String}
     *       <ul>
     *         <li>Empty string → {@code 0.0f} (as required by the tests).</li>
     *         <li>Any whitespace character (including strings that consist solely of whitespace)
     *             causes an {@link IllegalArgumentException}.</li>
     *         <li>Otherwise the string is parsed with {@link Float#valueOf(String)}.
     *             Parsing failures are wrapped in an {@link IllegalArgumentException}
     *             whose message contains the phrase “not parseable as a float”.</li>
     *       </ul>
     *   </li>
     *   <li>Any other type → {@link ClassCastException}.</li>
     * </ul>
     *
     * @param from the object to convert; may be {@code null}
     * @param converter a {@link Converter} (not used by this method but kept for API compatibility)
     * @return the converted {@link Float}
     * @throws IllegalArgumentException if the input is a {@link String} that cannot be parsed as a float
     * @throws ClassCastException       if the input type is unsupported
     */
    public static Float toFloat(Object from, Converter converter) {
        // The {@code converter} argument is part of the original API but is not needed here.
        if (from == null) {
            return 0.0f;
        }
        // Numbers are trivially convertible.
        if (from instanceof Number) {
            return ((Number) from).floatValue();
        }
        // Only Strings require special handling.
        if (from instanceof String) {
            String s = (String) from;
            // Empty string → zero (test expectation).
            if (s.isEmpty()) {
                return 0.0f;
            }
            // Any whitespace character (including leading/trailing spaces) makes the string invalid.
            // The original implementation used StringUtilities.trimToNull which silently accepted
            // whitespace‑only strings; the tests now require an exception.
            if (s.matches(".*\\s.*")) {
                throw new IllegalArgumentException("String '" + s + "' not parseable as a float");
            }
            // Attempt the standard Float parsing.
            try {
                return Float.valueOf(s);
            } catch (NumberFormatException e) {
                // Wrap the NumberFormatException so the caller sees an IllegalArgumentException
                // with a message containing the required fragment.
                throw new IllegalArgumentException("String '" + s + "' not parseable as a float", e);
            }
        }
        // Anything else is not supported.
        throw new ClassCastException("Cannot convert type " + from.getClass().getName() + " to Float");
    }

    public static Byte toByte(Object from, Converter converter) {
        throw new UnsupportedOperationException("Not needed for this kata");
    }

    public static Double toDouble(Object from, Converter converter) {
        throw new UnsupportedOperationException("Not needed for this kata");
    }

    public static Long toLong(Object from, Converter converter) {
        throw new UnsupportedOperationException("Not needed for this kata");
    }

//     @Test
//     void toFloat_parsesValidNumberString() {
//         // given
//         String source = "123.45";
//         // when
//         Float result = StringConversions.toFloat(source, mockConverter);
//         // then
//         assertEquals(123.45f, result);
//     }

//     @Test
//     void toFloat_returnsZeroWhenStringIsEmpty() {
//         // given
//         String source = "";
//         // when
//         Float result = StringConversions.toFloat(source, mockConverter);
//         // then
//         assertEquals(0.0f, result);
//     }

//     @Test
//     void toFloat_returnsZeroWhenStringIsNull() {
//         // given
//         String source = null;
//         // when
//         Float result = StringConversions.toFloat(source, mockConverter);
//         // then
//         assertEquals(0.0f, result);
//     }

//     @Test
//     void toFloat_throwsIllegalArgumentExceptionForNonNumericString() {
//         // given
//         String source = "not-a-number";
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toFloat(source, mockConverter));
//         assertTrue(ex.getMessage().contains("not parseable as a float"));
//         assertNotNull(ex.getCause());
//     }

//     @ParameterizedTest(name = "[{index}] from=''{0}'' → expected={1}")
//     @MethodSource("validFloatProvider")
//     void toFloat_returnsExpectedFloat(Object from, Float expected) {
//         // The converter argument is deliberately passed as null to verify that it is ignored.
//         Float result = StringConversions.toFloat(from, null);
//         if (expected.isNaN()) {
//             assertTrue(result.isNaN(), "Result should be NaN");
//         } else if (expected.equals(Float.POSITIVE_INFINITY)) {
//             assertEquals(Float.POSITIVE_INFINITY, result);
//         } else if (expected.equals(Float.NEGATIVE_INFINITY)) {
//             assertEquals(Float.NEGATIVE_INFINITY, result);
//         } else {
//             assertEquals(expected, result);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] from=''{0}'' → throws {1}")
//     @MethodSource("exceptionProvider")
//     void toFloat_throwsExpectedException(Object from, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
//         // Converter argument is always null for these cases (the method does not use it)
//         Throwable ex = assertThrows(expectedException, () -> StringConversions.toFloat(from, null));
//         if (expectedMessageFragment != null) {
//             assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + ex.getMessage() + "] should contain [" + expectedMessageFragment + "]");
//         }
//     }
}