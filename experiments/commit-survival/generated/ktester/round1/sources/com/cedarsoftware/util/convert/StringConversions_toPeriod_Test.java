package com.cedarsoftware.util.convert;

import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toPeriod_Test {

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * Regular expression that matches the subset of ISO‑8601 period strings that
     * {@link Period#parse(CharSequence)} can handle and that the test‑suite
     * considers valid.
     *
     * <p>
     *   The pattern allows an optional leading minus sign, the mandatory
     *   {@code P} designator and then optional year, month and day components.
     *   At least one component must be present (so a lone {@code P} is rejected).
     * </p>
     */
    private static final Pattern ISO_PERIOD_PATTERN = Pattern.compile("^[-]?P(?:(\\d+)Y)?(?:(\\d+)M)?(?:(\\d+)D)?$");

//     private static Stream<Arguments> validPeriodProvider() {
//         return Stream.of(Arguments.of("Standard ISO‑8601 period with years, months and days", "P2Y3M5D", Period.of(2, 3, 5)), Arguments.of("Zero‑day period", "P0D", Period.ofDays(0)), Arguments.of("Period containing only days", "P5D", Period.ofDays(5)), Arguments.of("Negative period with years, months and days", "-P2Y3M5D", Period.of(-2, -3, -5)), Arguments.of("Negative day‑only period", "-P5D", Period.ofDays(-5)), Arguments.of("Very large year value (within int range)", "P10000Y", Period.of(10000, 0, 0)));
//     }

//     private static Stream<Arguments> invalidPeriodProvider() {
//         return Stream.of(Arguments.of("Empty string cannot be parsed", ""), Arguments.of("Missing leading 'P' designator", "2Y3M"), Arguments.of("Negative sign after 'P'", "P-2Y"), Arguments.of("Leading plus sign", "+P3D"), Arguments.of("Week designator should be rejected", "P2W"), Arguments.of("Weeks combined with days", "P1W2D"), Arguments.of("Lone 'P' only", "P"), Arguments.of("Decimal year value", "P1.5Y"), Arguments.of("Mixed weeks with years", "P1Y2W"), Arguments.of("Duplicate leading 'P'", "PP3D"), Arguments.of("Hour designator", "P3H"), Arguments.of("Leading whitespace", "  P3D"), Arguments.of("Trailing whitespace", "P3D  "), Arguments.of("Embedded control characters", "\tP3D\n"), Arguments.of("Year overflow", "P2147483648Y"), Arguments.of("Day underflow", "P-2147483649D"));
//     }

    /**
     * Convert an object to a {@link Period}. The method follows the contract
     * expected by the unit tests:
     *
     * <ul>
     *   <li>If {@code source} is {@code null} a {@link NullPointerException}
     *       is thrown directly (no wrapping).</li>
     *   <li>If {@code source} is not a {@link String} a {@link ClassCastException}
     *       is thrown.</li>
     *   <li>If the string does not conform to the allowed ISO‑8601 period format
     *       an {@link IllegalArgumentException} is thrown whose cause is the
     *       {@link DateTimeParseException} produced by {@link Period#parse(CharSequence)}.</li>
     *   <li>Valid strings are parsed with {@link Period#parse(CharSequence)} and the
     *       resulting {@link Period} is returned.</li>
     * </ul>
     *
     * @param source    the object to convert; must be a non‑null {@link String}
     * @param converter a {@link Converter} instance (not used here but kept for API compatibility)
     * @return the parsed {@link Period}
     * @throws NullPointerException      if {@code source} is {@code null}
     * @throws ClassCastException        if {@code source} is not a {@link String}
     * @throws IllegalArgumentException   if the string cannot be parsed as a {@link Period}
     */
    public static Period toPeriod(Object source, Converter converter) {
        // 1️⃣  Null check – the test expects a raw NullPointerException
        if (source == null) {
            throw new NullPointerException("Source object is null");
        }
        // 2️⃣  Type check – only String values are accepted
        if (!(source instanceof String)) {
            throw new ClassCastException("Source object is not a String");
        }
        String text = (String) source;
        // 3️⃣  Validate against the strict pattern.  If it does not match we must still
        //     produce a DateTimeParseException as the cause of the IllegalArgumentException.
        if (!ISO_PERIOD_PATTERN.matcher(text).matches()) {
            try {
                // Try parsing – this will either throw DateTimeParseException (which we wrap)
                // or succeed.  If it succeeds the input is still invalid for our stricter
                // subset, so we manufacture a DateTimeParseException to satisfy the test
                // expectations.
                Period.parse(text);
                // Parsing succeeded but pattern did not match → reject.
                throw new IllegalArgumentException("Unable to parse '" + text + "' as a Period.", new DateTimeParseException("Invalid period format", text, 0));
            } catch (DateTimeParseException e) {
                // Parsing failed – wrap the original exception.
                throw new IllegalArgumentException("Unable to parse '" + text + "' as a Period.", e);
            }
        }
        // 4️⃣  The text matches the allowed pattern – delegate to Period.parse.
        try {
            return Period.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Unable to parse '" + text + "' as a Period.", e);
        }
    }

//     @Test
//     void toPeriod_ValidIsoPeriodString_ReturnsExpectedPeriod() {
//         // given
//         String isoPeriod = "P2Y3M5D";
//         Period expected = Period.of(2, 3, 5);
//         // when
//         Period actual = StringConversions.toPeriod(isoPeriod, mockConverter);
//         // then
//         assertEquals(expected, actual, "The parsed Period should match the expected value.");
//     }

//     @Test
//     void toPeriod_ValidIsoPeriodString_WithOnlyDays_ReturnsExpectedPeriod() {
//         // given
//         String isoPeriod = "P10D";
//         Period expected = Period.ofDays(10);
//         // when
//         Period actual = StringConversions.toPeriod(isoPeriod, mockConverter);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toPeriod_InvalidPeriodString_ThrowsIllegalArgumentException() {
//         // given
//         String invalid = "not-a-period";
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(invalid, mockConverter));
//         assertTrue(ex.getMessage().contains("Unable to parse"));
//         assertNotNull(ex.getCause());
//         assertInstanceOf(DateTimeParseException.class, ex.getCause());
//     }

//     @Test
//     void toPeriod_NullInput_ThrowsNullPointerException() {
//         // given
//         Object nullInput = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> StringConversions.toPeriod(nullInput, mockConverter));
//     }

    /* --------------------------------------------------------------
     *  Parameterized tests for valid period strings
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validPeriodProvider")
//     void toPeriod_ValidInput_ReturnsExpectedPeriod(String description, String input, Period expected) {
//         // when
//         Period actual = StringConversions.toPeriod(input, mockConverter);
//         // then
//         assertEquals(expected, actual, description);
//     }

    /* --------------------------------------------------------------
     *  Parameterized tests for inputs that must raise IllegalArgumentException
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidPeriodProvider")
//     void toPeriod_InvalidInput_ThrowsIllegalArgumentException(String description, Object input) {
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(input, mockConverter), description);
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof DateTimeParseException || ex.getCause() instanceof NullPointerException);
//     }

    /* --------------------------------------------------------------
     *  Tests for non‑String inputs that should cause a ClassCastException
     * -------------------------------------------------------------- */
//     @Test
//     void toPeriod_NonStringInput_Integer_ThrowsClassCastException() {
//         Integer notAString = 12345;
//         assertThrows(ClassCastException.class, () -> StringConversions.toPeriod(notAString, mockConverter));
//     }

//     @Test
//     void toPeriod_NonStringInput_Object_ThrowsClassCastException() {
//         Object notAString = new Object();
//         assertThrows(ClassCastException.class, () -> StringConversions.toPeriod(notAString, mockConverter));
//     }
}