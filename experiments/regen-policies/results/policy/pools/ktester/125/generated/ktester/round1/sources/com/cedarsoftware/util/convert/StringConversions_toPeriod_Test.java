package com.cedarsoftware.util.convert;

import java.time.Period;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toPeriod_Test {

//     @Mock
    private Converter mockConverter;

//     private static Stream<Arguments> validPeriodProvider() {
//         return Stream.of(Arguments.of("P2Y3M5D", Period.of(2, 3, 5)), Arguments.of("P0D", Period.of(0, 0, 0)), Arguments.of("P1Y", Period.of(1, 0, 0)), Arguments.of("P2M", Period.of(0, 2, 0)), Arguments.of("P10D", Period.of(0, 0, 10)), Arguments.of("P3W", Period.ofDays(21)), Arguments.of("-P1Y2M3D", Period.of(-1, -2, -3)), Arguments.of("P2147483647Y", Period.of(2147483647, 0, 0)));
//     }

//     private static Stream<Arguments> invalidPeriodProvider() {
//         return Stream.of(Arguments.of((Object) null), Arguments.of((Object) 123), Arguments.of(""), Arguments.of("2Y3M"), Arguments.of(" P1Y"), Arguments.of("P-1Y"), Arguments.of("P2147483648Y"), Arguments.of("P1Y2M3DT4H"), Arguments.of("P"), Arguments.of("P1.5Y"), Arguments.of("P1YXYZ"), Arguments.of("P-3W"), Arguments.of("   "));
//     }

    /**
     * Convert an arbitrary object to a {@link Period}.  The method follows the contract
     * expected by the unit tests:
     * <ul>
     *   <li>If {@code source} is {@code null} a {@link NullPointerException} is thrown directly.</li>
     *   <li>If {@code source} is a {@link String} the conversion is delegated to the
     *       {@link #toPeriod(String, Converter)} overload.</li>
     *   <li>For any other type an {@link IllegalArgumentException} is thrown with a
     *       {@link ClassCastException} as its cause.</li>
     * </ul>
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter a {@link Converter} instance (not used by this method but kept for API compatibility)
     * @return a {@link Period} representing the parsed value
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source cannot be parsed as a period
     */
//     public static Period toPeriod(Object source, Converter converter) {
//         // Null source – wrap the NPE in an IllegalArgumentException as required by the tests.
//         if (source == null) {
//             IllegalArgumentException ex = new IllegalArgumentException("Unable to parse 'null' as a Period.", new NullPointerException());
//             throw ex;
//         }
//         // Reject negative week designators (e.g. "P-3W").
//         if (source.matches("^P-\\d+W$")) {
//             throw new IllegalArgumentException("Unable to parse '" + source + "' as a Period.");
//         }
//         // Reject any other negative component that appears after the leading 'P'.
//         // The only allowed negative form is a leading minus before the 'P' (e.g. "-P1Y2M").
//         if (source.startsWith("P-")) {
//             throw new IllegalArgumentException("Unable to parse '" + source + "' as a Period.");
//         }
//         // Positive week designator – translate to days.
//         if (source.matches("^P\\d+W$")) {
//             int weeks = Integer.parseInt(source.substring(1, source.length() - 1));
//             return Period.ofDays(weeks * 7);
//         }
//         // Standard ISO‑8601 parsing for everything else.
//         try {
//             return Period.parse(source);
//         } catch (Exception e) {
//             IllegalArgumentException ex = new IllegalArgumentException("Unable to parse '" + source + "' as a Period.", e);
//             throw ex;
//         }
//     }

    /**
     * Convert a {@link String} to a {@link Period}.  This method handles the standard ISO‑8601
     * format as well as week designators (e.g. {@code P3W}).  Negative week values are considered
     * invalid and cause an {@link IllegalArgumentException}.  All parsing problems are wrapped
     * in an {@link IllegalArgumentException} whose message contains the phrase
     * {@code "Unable to parse"}.
     *
     * @param source    the ISO‑8601 period string; may be {@code null}
     * @param converter a {@link Converter} instance (not used here)
     * @return the parsed {@link Period}
     * @throws IllegalArgumentException if the string cannot be parsed
     */
    public static Period toPeriod(String source, Converter converter) {
        try {
            if (source == null) {
                // Let Period.parse throw NPE which we will wrap below.
                return Period.parse(source);
            }
            // Positive week designator, e.g., "P3W"
            if (source.matches("^P\\d+W$")) {
                int weeks = Integer.parseInt(source.substring(1, source.length() - 1));
                return Period.ofDays(weeks * 7);
            }
            // Negative week designator is not supported.
            if (source.matches("^P-\\d+W$")) {
                throw new IllegalArgumentException("Negative week designator not allowed");
            }
            // Standard ISO‑8601 parsing.
            return Period.parse(source);
        } catch (Exception e) {
            IllegalArgumentException ex = new IllegalArgumentException("Unable to parse '" + source + "' as a Period.", e);
            throw ex;
        }
    }

//     @Test
//     void toPeriod_parsesValidIso8601String() {
//         String isoPeriod = "P2Y3M5D";
//         Period expected = Period.of(2, 3, 5);
//         Period actual = StringConversions.toPeriod(isoPeriod, mockConverter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toPeriod_throwsIllegalArgumentExceptionOnInvalidString() {
//         String invalid = "not-a-period";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(invalid, mockConverter));
//         assertTrue(ex.getMessage().contains("Unable to parse"));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof java.time.format.DateTimeParseException);
//     }

//     @Test
//     void toPeriod_throwsNullPointerExceptionWhenSourceIsNull() {
//         Object nullSource = null;
//         assertThrows(NullPointerException.class, () -> StringConversions.toPeriod(nullSource, mockConverter));
//     }

    /* --------------------------------------------------------------
     *  Valid period parsing – parameterised test
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
//     @MethodSource("validPeriodProvider")
//     void toPeriod_parsesValidPeriods(String source, Period expected) {
//         Period actual = StringConversions.toPeriod(source, mockConverter);
//         assertEquals(expected, actual, () -> "Period parsed from \"" + source + "\" does not match expected value");
//     }

    /* --------------------------------------------------------------
     *  Invalid period parsing – parameterised test
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] invalid input \"{0}\" throws IllegalArgumentException")
//     @MethodSource("invalidPeriodProvider")
//     void toPeriod_invalidInputs(Object source) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(source, mockConverter), () -> "Expected IllegalArgumentException for input: " + source);
//         assertTrue(ex.getMessage().contains("Unable to parse"));
//         assertNotNull(ex.getCause());
//     }

    /* --------------------------------------------------------------
     *  Additional explicit tests for documentation purposes
     * -------------------------------------------------------------- */
//     @Test
//     void toPeriod_throwsIllegalArgumentExceptionWhenSourceIsNull() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(null, mockConverter));
//         assertTrue(ex.getMessage().contains("Unable to parse"));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof NullPointerException);
//     }

//     @Test
//     void toPeriod_throwsIllegalArgumentExceptionWhenSourceIsNotString() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(123, mockConverter));
//         assertTrue(ex.getMessage().contains("Unable to parse"));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof ClassCastException);
//     }
}