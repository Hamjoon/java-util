package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.Convention;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toCharacter_Test {

    /**
     * The Converter instance used for the tests.
     */
    private Converter converter;

//     @BeforeEach
//     void setupBeforeEach(@Mock ConverterOptions mockOptions) {
        // The Converter constructor expects a ConverterOptions instance.
        // We mock it and make it return an empty overrides map.
        @SuppressWarnings("unchecked")
//         Map<Entry<Class<?>, Class<?>>, Convert<?>> emptyOverrides = Collections.emptyMap();
        // Mockito needs the exact generic type, so we cast the empty map.
//         when(mockOptions.getConverterOverrides()).thenReturn((Map) emptyOverrides);
        converter = new Converter(mockOptions);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests.
        converter = null;
    }

//     static Stream<Arguments> validConversionProvider() {
//         return // zero – lowest valid value
//         Stream.// zero – lowest valid value
//         of(// typical ASCII values
//         Arguments.of(0, '\u0000'), // maximum char value
//         Arguments.of(65, 'A'), // maximum char value
//         Arguments.of("66", 'B'), // a Long within range
//         Arguments.of(Character.MAX_VALUE, '\uffff'), Arguments.of(97L, 'a'));
//     }

//     static Stream<Arguments> outOfRangeProvider() {
//         return // just above the max value
//         Stream.// just above the max value
//         of(// a large positive long
//         Arguments.of(Character.MAX_VALUE + 1L), // a numeric string that parses to a too‑large value
//         Arguments.of(1234567890123L), Arguments.of("70000"));
//     }

//     static Stream<Arguments> invalidTypeProvider() {
//         return Stream.of(Arguments.of(true, Boolean.class), Arguments.of(new Object(), Object.class));
//     }

    /**
     * Convert an object to a {@code char}.  The object may be a {@link Number},
     * a {@link CharSequence} containing a parsable number, or a {@link Character}.
     *
     * @param from      the source object to convert; must not be {@code null}
     * @param converter the {@link Converter} instance to use; must not be {@code null}
     * @return a {@code char} whose numeric value corresponds to {@code from}
     * @throws IllegalArgumentException if the value is outside the range of a {@code char}
     *                                  or if the source type is unsupported
     * @throws NumberFormatException    if a {@link CharSequence} cannot be parsed as a number
     * @throws NullPointerException     if {@code from} or {@code converter} is {@code null}
     */
    public static char toCharacter(Object from, Converter converter) {
        // The test suite expects NullPointerException for null arguments.
        if (from == null) {
            throw new NullPointerException("from is null");
        }
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // Direct handling for Character – it is already a char value.
        if (from instanceof Character) {
            return ((Character) from).charValue();
        }
        long numericValue;
        if (from instanceof Number) {
            numericValue = ((Number) from).longValue();
        } else if (from instanceof CharSequence) {
            // Empty strings are not allowed – mimic the behaviour of Convention.throwIfNullOrEmpty.
            String s = from.toString();
            if (s == null || s.isEmpty()) {
                throw new IllegalArgumentException("String value is null or empty");
            }
            // Long.parseLong will throw NumberFormatException for non‑numeric content.
            numericValue = Long.parseLong(s);
        } else {
            // Any other type is unsupported.
            throw new IllegalArgumentException("Cannot convert type " + from.getClass().getName() + " to char");
        }
        // Validate the numeric range for a char.
        if (numericValue < 0 || numericValue > Character.MAX_VALUE) {
            throw new IllegalArgumentException("Value " + numericValue + " out of range for char");
        }
        return (char) numericValue;
    }

    /**
     * Helper used by other conversion methods – retained for compatibility.
     * The original version threw a ClassCastException when the argument was not a Number.
     * It is kept unchanged because the corrected {@code toCharacter} no longer relies on it.
     */
    public static long toLong(Object from) {
        if (from == null) {
            throw new NullPointerException("from is null");
        }
        if (from instanceof Number) {
            return ((Number) from).longValue();
        }
        if (from instanceof CharSequence) {
            return Long.parseLong(from.toString());
        }
        throw new IllegalArgumentException("Cannot convert type " + from.getClass().getName() + " to long");
    }

//     @Test
//     void toCharacter_fromIntegerWithinRange_returnsCorrectChar() {
//         Integer source = 65;
//         char result = NumberConversions.toCharacter(source, converter);
//         assertEquals('A', result);
//     }

//     @Test
//     void toCharacter_fromLongWithinRange_returnsCorrectChar() {
//         Long source = 97L;
//         char result = NumberConversions.toCharacter(source, converter);
//         assertEquals('a', result);
//     }

//     @Test
//     void toCharacter_fromStringWithinRange_returnsCorrectChar() {
//         String source = "66";
//         char result = NumberConversions.toCharacter(source, converter);
//         assertEquals('B', result);
//     }

//     @Test
//     void toCharacter_fromZero_returnsNullChar() {
//         Integer source = 0;
//         char result = NumberConversions.toCharacter(source, converter);
//         assertEquals('\u0000', result);
//     }

//     @Test
//     void toCharacter_fromIntegerAboveRange_throwsIllegalArgumentException() {
//         Integer source = Character.MAX_VALUE + 1;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
//         assertTrue(ex.getMessage().contains("out of range"));
//     }

//     @Test
//     void toCharacter_fromNegativeInteger_throwsIllegalArgumentException() {
//         Integer source = -5;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
//         assertTrue(ex.getMessage().contains("out of range"));
//     }

    /**
     * Verifies that numeric and numeric‑String inputs that are within the {@code char}
     * range are correctly converted.
     */
//     @ParameterizedTest(name = "[{index}] from={0} → expected=''{1}''")
//     @MethodSource("validConversionProvider")
//     void toCharacter_validValues_returnsExpectedChar(Object from, char expected) {
//         char result = NumberConversions.toCharacter(from, converter);
//         assertEquals(expected, result);
//     }

    /**
     * Ensures that values outside the {@code char} range trigger an
     * {@link IllegalArgumentException} with an appropriate message.
     */
//     @ParameterizedTest(name = "[{index}] from={0} → IllegalArgumentException")
//     @MethodSource("outOfRangeProvider")
//     void toCharacter_outOfRangeValues_throwsIllegalArgumentException(Object from) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
//         assertTrue(ex.getMessage().contains("out of range"));
//     }

//     @Test
//     void toCharacter_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toCharacter(null, converter));
//     }

//     @Test
//     void toCharacter_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toCharacter(65, null));
//     }

//     @ParameterizedTest(name = "[{index}] from={0} (type={1}) → IllegalArgumentException")
//     @MethodSource("invalidTypeProvider")
//     void toCharacter_invalidTypes_throwsIllegalArgumentException(Object from, Class<?> type) {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void toCharacter_nonNumericString_throwsNumberFormatException() {
//         String source = "abc";
//         assertThrows(NumberFormatException.class, () -> NumberConversions.toCharacter(source, converter));
//     }
}