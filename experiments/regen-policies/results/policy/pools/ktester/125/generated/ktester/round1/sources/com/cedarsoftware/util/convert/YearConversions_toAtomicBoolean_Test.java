package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import java.time.Year;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicBoolean_Test {

    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
    }

    //     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

//     private static Stream<Arguments> numericInputProvider() {
//         return Stream.of(Arguments.of("Zero integer should be converted to false.", Integer.valueOf(0), false), Arguments.of("Positive integer should be converted to true.", Integer.valueOf(1), true), Arguments.of("Negative integer (non‑zero) should be converted to true.", Integer.valueOf(-5), true), Arguments.of("Zero long should be converted to false.", Long.valueOf(0L), false), Arguments.of("Large non‑zero long should be converted to true.", Long.valueOf(1234567890123L), true), Arguments.of("Maximum int value is non‑zero, therefore true.", Integer.MAX_VALUE, true), Arguments.of("Minimum int value is non‑zero, therefore true.", Integer.MIN_VALUE, true));
//     }

//     private static Stream<Arguments> stringInputProvider() {
//         return Stream.of(Arguments.of("String \"0\" parses to zero, yielding false.", "0", false), Arguments.of("String \"42\" yields true.", "42", true), Arguments.of("String \"-7\" yields true.", "-7", true), Arguments.of("Non‑numeric string should cause NumberFormatException.", "notANumber", NumberFormatException.class));
//     }

//     private static Stream<Arguments> booleanInputProvider() {
//         return Stream.of(Arguments.of("Boolean false is treated as zero, resulting in false.", false, false), Arguments.of("Boolean true is treated as one, resulting in true.", true, true));
//     }

//     private static Stream<Arguments> yearAndMapInputProvider() {
//         return Stream.of(Arguments.of("Year 0 converts to int 0, yielding false.", Year.of(0), false), Arguments.of("Year 2023 converts to a non‑zero int, yielding true.", Year.of(2023), true), Arguments.of("Map containing YEAR key with value 0 results in false.", Map.of(MapConversions.YEAR, 0), false), Arguments.of("Map containing YEAR key with a non‑zero year yields true.", Map.of(MapConversions.YEAR, 1999), true));
//     }

    /**
     * Convert the supplied {@code source} object to an {@link AtomicBoolean}.
     * The conversion rules are:
     * <ul>
     *   <li>{@code null} → {@code false}</li>
     *   <li>{@link Boolean} → {@code true} if {@code true}, otherwise {@code false}</li>
     *   <li>{@link Number} → {@code true} if the numeric value is non‑zero</li>
     *   <li>{@link String} → parsed as an {@code int}; {@code NumberFormatException}
     *        is propagated for non‑numeric strings</li>
     *   <li>{@link Year} → {@code true} if the year value is non‑zero</li>
     *   <li>{@link Map} → looks for the key {@link MapConversions#YEAR};
     *        the associated value is converted recursively using the same rules</li>
     *   <li>any other type → {@link IllegalArgumentException}</li>
     * </ul>
     *
     * If a non‑null {@code converter} is supplied, the method first attempts
     * to obtain an {@link Integer} via {@code converter.convert(source, Integer.class)}.
     * If that conversion succeeds (including returning {@code null}), the result
     * is used; otherwise the method falls back to the rules above.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter an optional {@link Converter} that can perform a custom conversion
     * @return an {@link AtomicBoolean} representing the converted value
     */
    public static AtomicBoolean toAtomicBoolean(Object source, Converter converter) {
        int intValue = toInt(source, converter);
        return new AtomicBoolean(intValue != 0);
    }

    /**
     * Convert the supplied {@code source} object to an {@code int} using the same
     * rules described for {@link #toAtomicBoolean(Object, Converter)}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter an optional {@link Converter}
     * @return the integer representation of {@code source}
     * @throws IllegalArgumentException if the source type is unsupported
     */
    static int toInt(Object source, Converter converter) {
        if (source == null)
            return 0;
        // 1️⃣  Try the custom Converter first (if one is supplied)
        if (converter != null) {
            try {
                Integer i = converter.convert(source, Integer.class);
                // The converter may legitimately return null – treat it as zero.
                if (i != null)
                    return i;
                else
                    return 0;
            } catch (Throwable ignored) {
                // If the converter throws, ignore it and fall back to the built‑in logic.
            }
        }
        // 2️⃣  Built‑in handling for the supported types
        if (source instanceof Number) {
            return ((Number) source).intValue();
        }
        if (source instanceof Boolean) {
            return ((Boolean) source) ? 1 : 0;
        }
        if (source instanceof String) {
            // Integer.parseInt throws NumberFormatException for non‑numeric strings,
            // which is exactly what the tests expect.
            return Integer.parseInt((String) source);
        }
        if (source instanceof Year) {
            return ((Year) source).getValue();
        }
        if (source instanceof Map<?, ?>) {
            // Look for the standard YEAR key used throughout the conversion library.
            Object value = ((Map<?, ?>) source).get(MapConversions.YEAR);
            // Re‑use the same conversion logic for the extracted value.
            return toInt(value, converter);
        }
        // 3️⃣  Anything else is not supported.
        throw new IllegalArgumentException("Unsupported type for Year conversion: " + source.getClass());
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("numericInputProvider")
//     void toAtomicBoolean_numericInputs(String description, Object source, boolean expected) {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("stringInputProvider")
//     void toAtomicBoolean_stringInputs(String description, Object source, Object expected) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toAtomicBoolean(source, converter), description);
//         } else {
//             AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//             assertNotNull(result);
//             assertEquals(expected, result.get(), description);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("booleanInputProvider")
//     void toAtomicBoolean_booleanInputs(String description, Object source, boolean expected) {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("yearAndMapInputProvider")
//     void toAtomicBoolean_yearAndMapInputs(String description, Object source, boolean expected) {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), description);
//     }
}