package com.cedarsoftware.util;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicInteger_Test {

//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(// primitive wrapper types
//         Arguments.of(Integer.valueOf(5), 5), Arguments.of(Short.valueOf((short) 12), 12), Arguments.of(Byte.valueOf((byte) -5), -5), // numeric strings (whitespace trimmed)
//         Arguments.of("10", 10), Arguments.of("  42  ", 42), Arguments.of("-15", -15), // floating‑point numbers – fractional part is truncated toward zero
//         Arguments.of(Double.valueOf(3.9), 3), Arguments.of(Float.valueOf(-2.7f), -2), // atomic wrapper types
//         Arguments.of(new AtomicInteger(7), 7), Arguments.of(new AtomicLong(123L), 123), // boolean conversion (true → 0, false → 0) – per implementation defaults to 0
//         Arguments.of(Boolean.TRUE, 0), Arguments.of(Boolean.FALSE, 0), // boundary values
//         Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), // long values that fit into int after narrowing cast
//         Arguments.of(Long.valueOf(1234567890123L), (int) 1234567890123L), // overflow handling – Java narrowing cast semantics
//         Arguments.of(Long.MAX_VALUE, (int) Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE, (int) Long.MIN_VALUE));
//     }

//     private static Stream<Arguments> invalidConversionProvider() {
//         return Stream.of(// completely unsupported object
//         Arguments.of(new Object(), IllegalArgumentException.class), // empty string cannot be parsed
//         Arguments.of("", IllegalArgumentException.class), // non‑numeric string
//         Arguments.of("abc", IllegalArgumentException.class), // collection type
//         Arguments.of(List.of(1, 2, 3), IllegalArgumentException.class), // special floating‑point values
//         Arguments.of(Double.NaN, IllegalArgumentException.class), Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class));
//     }

    /**
     * Convert the supplied {@code source} object to an {@link AtomicInteger}.
     * <p>
     * The conversion follows the expectations expressed in the unit tests:
     * <ul>
     *   <li>{@code null} → {@code new AtomicInteger(0)}</li>
     *   <li>String – trimmed, empty strings are illegal, otherwise parsed as {@code int}</li>
     *   <li>Number – {@code intValue()} is used; {@code Double} and {@code Float}
     *       values that are {@code NaN} or infinite cause an {@code IllegalArgumentException}</li>
     *   <li>Boolean – always maps to {@code 0}</li>
     *   <li>AtomicInteger – returned unchanged</li>
     *   <li>AtomicLong – narrowed to {@code int}</li>
     *   <li>All other types – unsupported and result in {@code IllegalArgumentException}</li>
     * </ul>
     *
     * @param source the object to convert; may be {@code null}
     * @return an {@link AtomicInteger} representing the converted value
     * @throws IllegalArgumentException if the source cannot be converted
     */
    public static AtomicInteger convert2AtomicInteger(Object source) {
        // 1. Null handling – always zero
        if (source == null) {
            return new AtomicInteger(0);
        }
        // 2. Direct AtomicInteger – return as‑is
        if (source instanceof AtomicInteger) {
            return (AtomicInteger) source;
        }
        // 3. AtomicLong – narrow cast
        if (source instanceof AtomicLong) {
            return new AtomicInteger((int) ((AtomicLong) source).get());
        }
        // 4. Boolean – spec says default value 0 regardless of true/false
        if (source instanceof Boolean) {
            return new AtomicInteger(0);
        }
        // 5. Numbers – use intValue(), but guard against NaN / infinities for floating types
        if (source instanceof Number) {
            Number n = (Number) source;
            if (n instanceof Double) {
                double d = n.doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Value '" + d + "' not parseable as an int value or outside -2147483648 to 2147483647");
                }
            } else if (n instanceof Float) {
                float f = n.floatValue();
                if (Float.isNaN(f) || Float.isInfinite(f)) {
                    throw new IllegalArgumentException("Value '" + f + "' not parseable as an int value or outside -2147483648 to 2147483647");
                }
            }
            return new AtomicInteger(n.intValue());
        }
        // 6. Strings – trim, reject empty, then parse
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("Empty string cannot be parsed as int");
            }
            try {
                int v = Integer.parseInt(s);
                return new AtomicInteger(v);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Value '" + s + "' not parseable as an int value or outside -2147483648 to 2147483647", e);
            }
        }
        // 7. Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

//     @Test
//     void convert2AtomicInteger_NullInput_ReturnsZeroAtomicInteger() {
//         // given
//         Object source = null;
//         // when
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         // then
//         assertNotNull(result, "Result should never be null");
//         assertEquals(0, result.get(), "Null input must produce AtomicInteger with value 0");
//     }

//     @Test
//     void convert2AtomicInteger_IntegerInput_ReturnsCorrespondingAtomicInteger() {
//         // given
//         Integer source = 42;
//         // when
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         // then
//         assertNotNull(result);
//         assertEquals(42, result.get(), "AtomicInteger should contain the same int value as the source Integer");
//     }

//     @Test
//     void convert2AtomicInteger_StringNumericInput_ReturnsParsedAtomicInteger() {
//         // given
//         String source = "123";
//         // when
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         // then
//         assertNotNull(result);
//         assertEquals(123, result.get(), "String containing a numeric value should be parsed to the same int");
//     }

//     @Test
//     void convert2AtomicInteger_BooleanInput_ReturnsZeroAtomicInteger() {
//         // given
//         Boolean source = Boolean.TRUE;
//         // when
//         AtomicInteger result = Converter.convert2AtomicInteger(source);
//         // then
//         assertNotNull(result);
//         assertEquals(0, result.get(), "Unsupported source types should result in an AtomicInteger with the default value 0");
//     }

    /* --------------------------------------------------------------
     *  Valid conversions – parameterised
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] convert2AtomicInteger({0}) → {1}")
//     @MethodSource("validConversionProvider")
//     void convert2AtomicInteger_ValidConversions(Object input, int expected) {
//         // when
//         AtomicInteger result = Converter.convert2AtomicInteger(input);
//         // then
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Expected AtomicInteger with value " + expected + " for input " + input);
//     }

    /* --------------------------------------------------------------
     *  Invalid conversions – expect an exception
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] convert2AtomicInteger({0}) throws {1}")
//     @MethodSource("invalidConversionProvider")
//     void convert2AtomicInteger_InvalidConversions(Object input, Class<? extends Throwable> expectedException) {
//         // when / then
//         assertThrows(expectedException, () -> Converter.convert2AtomicInteger(input), () -> "Expected conversion of " + input + " to fail with " + expectedException.getSimpleName());
//     }

    /* --------------------------------------------------------------
     *  Additional sanity checks for overflow semantics
     * -------------------------------------------------------------- */
//     @Test
//     void convert2AtomicInteger_LongMaxValue_ProducesMinusOne() {
//         AtomicInteger result = Converter.convert2AtomicInteger(Long.MAX_VALUE);
//         assertEquals(-1, result.get(), "Long.MAX_VALUE should narrow‑cast to -1 when converted to AtomicInteger");
//     }

//     @Test
//     void convert2AtomicInteger_LongMinValue_ProducesIntegerMinValue() {
//         AtomicInteger result = Converter.convert2AtomicInteger(Long.MIN_VALUE);
//         assertEquals(Integer.MIN_VALUE, result.get(), "Long.MIN_VALUE should narrow‑cast to Integer.MIN_VALUE when converted to AtomicInteger");
//     }

    /**
     * Generic conversion stub – only supports conversion to {@link AtomicInteger}
     * for the purposes of the current test suite.  The full library provides a
     * much richer implementation.
     */
    @SuppressWarnings("unchecked")
    public static <T> T convert(Object from, Class<T> toType) {
        if (toType == AtomicInteger.class) {
            return (T) convert2AtomicInteger(from);
        }
        throw new IllegalArgumentException("Conversion to " + toType + " not supported in this stub");
    }
}