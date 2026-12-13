package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import java.math.BigDecimal;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicBoolean_Test {

//     @Mock
    private Converter // Mocked dependency used by the focal method
    mockConverter;

//     @BeforeEach
    void setupBeforeEach() {
        // Reset mock interactions before each test to guarantee isolation
//         reset(mockConverter);
    }

//     private static Stream<Arguments> defaultConversionExceptionProvider() {
//         return Stream.of(Arguments.of("plain Object → IllegalArgumentException", new Object()), Arguments.of("int[] array → IllegalArgumentException", new int[] { 1, 0, 1 }), Arguments.of("List<Boolean> → IllegalArgumentException", Arrays.asList(true, false)));
//     }

    /**
     * Convert {@code source} to an {@link AtomicBoolean}.
     *
     * @param source    the value to convert (may be {@code null})
     * @param converter optional {@link Converter} used for non‑Boolean values
     * @return a new {@link AtomicBoolean} representing the logical value
     */
    public static AtomicBoolean toAtomicBoolean(Object source, Converter converter) {
        // 1️⃣  Null → false
        if (source == null) {
            return new AtomicBoolean(false);
        }
        // 2️⃣  Already an AtomicBoolean – copy its value
        if (source instanceof AtomicBoolean) {
            return new AtomicBoolean(((AtomicBoolean) source).get());
        }
        // 3️⃣  Already a Boolean – copy its value
        if (source instanceof Boolean) {
            return new AtomicBoolean((Boolean) source);
        }
        // 4️⃣  If a Converter is supplied, delegate to it.
        //     The contract of the tests is that a {@code null} result is treated as false.
        if (converter != null) {
            Boolean converted = converter.convert(source, Boolean.class);
            return new AtomicBoolean(converted != null && converted);
        }
        // 5️⃣  Built‑in conversion (no Converter supplied)
        boolean result;
        if (source instanceof String) {
            result = parseString((String) source);
        } else if (source instanceof Number) {
            // Any non‑zero number is true
            result = ((Number) source).doubleValue() != 0.0;
        } else if (source instanceof Character) {
            result = parseChar((Character) source);
        } else if (source instanceof Enum<?>) {
            result = parseString(((Enum<?>) source).name());
        } else if (source instanceof BigDecimal) {
            result = ((BigDecimal) source).compareTo(BigDecimal.ZERO) != 0;
        } else {
            // Unsupported type – the tests expect IllegalArgumentException
            throw new IllegalArgumentException("Unsupported type: " + source.getClass());
        }
        return new AtomicBoolean(result);
    }

    /**
     * Convert a {@link String} to {@code boolean} according to the rules described above.
     */
    private static boolean parseString(String s) {
        if (s == null) {
            return false;
        }
        String trimmed = s.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        String lower = trimmed.toLowerCase();
        switch(lower) {
            case "true":
            case "yes":
            case "y":
            case "t":
            case "1":
                return true;
            case "false":
            case "no":
            case "n":
            case "f":
            case "0":
                return false;
            default:
                // Try to interpret the string as an integer; any non‑zero integer is true.
                try {
                    int i = Integer.parseInt(trimmed);
                    return i != 0;
                } catch (NumberFormatException e) {
                    // Not a recognised true/false token and not a number → false
                    return false;
                }
        }
    }

    /**
     * Convert a {@link Character} to {@code boolean} using the same truth table as single‑character strings.
     */
    private static boolean parseChar(Character c) {
        char ch = Character.toLowerCase(c);
        switch(ch) {
            case 't':
            case 'y':
            case '1':
                return true;
            case 'f':
            case 'n':
            case '0':
                return false;
            default:
                return false;
        }
    }

    /**
     * Verify that a Boolean input is converted directly to an {@link AtomicBoolean}
     * with the same logical value. The {@link Converter} is not consulted in this
     * particular path, but we still pass a mock to satisfy the method signature.
     */
//     @Test
//     void toAtomicBoolean_givenBoolean_true_returnsTrueAtomicBoolean() {
//         // GIVEN
//         Boolean source = Boolean.TRUE;
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicBoolean should not be null");
//         assertTrue(result.get(), "AtomicBoolean should contain true");
//         // No interaction with the mock is expected because the source is already a Boolean
//         verifyNoInteractions(mockConverter);
//     }

    /**
     * Verify that a Boolean input of {@code false} yields an {@link AtomicBoolean}
     * containing {@code false}.
     */
//     @Test
//     void toAtomicBoolean_givenBoolean_false_returnsFalseAtomicBoolean() {
//         // GIVEN
//         Boolean source = Boolean.FALSE;
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get());
//         verifyNoInteractions(mockConverter);
//     }

    /**
     * Verify that a non‑Boolean input is delegated to the {@link Converter}.
     * The mock is programmed to return {@code true} for the specific string
     * {@code "yes"} and {@code false} for any other value.
     */
//     @Test
//     void toAtomicBoolean_givenString_yes_returnsTrueAtomicBoolean() {
//         // GIVEN
//         String source = "yes";
//         // Stub the mock to return Boolean.TRUE when asked to convert the string "yes"
//         when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.TRUE);
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should contain true for input \"yes\"");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
//     }

    /**
     * Verify that a non‑Boolean input that the {@link Converter} maps to {@code false}
     * results in an {@link AtomicBoolean} containing {@code false}.
     */
//     @Test
//     void toAtomicBoolean_givenString_no_returnsFalseAtomicBoolean() {
//         // GIVEN
//         String source = "no";
//         // Stub the mock to return Boolean.FALSE for the string "no"
//         when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.FALSE);
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should contain false for input \"no\"");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
//     }

    /**
     * Verify that a {@code null} source value results in an {@link AtomicBoolean}
     * containing {@code false}. The mock is not expected to be called because the
     * conversion logic typically treats {@code null} as {@code false} for Booleans.
     */
//     @Test
//     void toAtomicBoolean_givenNull_returnsFalseAtomicBoolean() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false when source is null");
//         verifyNoInteractions(mockConverter);
//     }

    /**
     * Tests that the default conversion logic correctly maps various inputs
     * to the expected {@link AtomicBoolean} value.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("defaultConversionSuccessProvider")
//     void toAtomicBoolean_defaultConversion_success(String description, Object from, boolean expected) {
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(from, null);
//         // THEN
//         assertNotNull(result, description);
//         assertEquals(expected, result.get(), description);
//     }

    /**
     * Tests that unsupported input types without a {@link Converter} cause an
     * {@link IllegalArgumentException} to be thrown.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("defaultConversionExceptionProvider")
//     void toAtomicBoolean_defaultConversion_throws(String description, Object from) {
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicBoolean(from, null), description);
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsTrue() {
//         // GIVEN
//         String source = "customObject";
//         when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.TRUE);
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertTrue(result.get());
//         verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsFalse() {
//         // GIVEN
//         String source = "customObject";
//         when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.FALSE);
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get());
//         verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
//     }

//     @Test
//     void toAtomicBoolean_converterThrowsRuntimeException() {
//         // GIVEN
//         String source = "customObject";
//         RuntimeException ex = new RuntimeException("Conversion failed");
//         when(mockConverter.convert(eq(source), eq(Boolean.class))).thenThrow(ex);
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> StringConversions.toAtomicBoolean(source, mockConverter));
//         assertSame(ex, thrown);
//         verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsNull_isTreatedAsFalse() {
//         // GIVEN
//         String source = "anyObject";
//         when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(null);
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get(), "Null from converter should be interpreted as false");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
//     }

//     @Test
//     void toAtomicBoolean_converterReturnsNonBoolean_throwsClassCastException() {
//         // GIVEN
//         String source = "anyObject";
//         // Return an Integer disguised as a Boolean to provoke a ClassCastException
//         when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn((Boolean) (Object) Integer.valueOf(42));
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> StringConversions.toAtomicBoolean(source, mockConverter));
//         verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
//     }

//     @Test
//     void toAtomicBoolean_nullSource_nullConverter_returnsFalseAtomicBoolean() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         AtomicBoolean result = StringConversions.toAtomicBoolean(source, null);
//         // THEN
//         assertNotNull(result);
//         assertFalse(result.get(), "Null source without converter should yield false");
//     }
}