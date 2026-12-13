package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicInteger_Test {

    private static Converter converter;

//     @Mock
    private Converter // used for the “converter throws” test
    mockThrowingConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter with default options – this gives us the
        // full set of built‑in conversions required by YearConversions.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessfulConversions() {
//         return // Integer
//         // Integer
//         Stream.// Long within int range
//         of(// numeric String
//         arguments(123, 123), // Year instance
//         arguments(Long.valueOf(Integer.MAX_VALUE), Integer.MAX_VALUE), // BigInteger within range
//         arguments("456", 456), // AtomicInteger input
//         arguments(Year.of(2025), 2025), // Boolean true
//         arguments(BigInteger.valueOf(789L), 789), // Boolean false
//         arguments(new AtomicInteger(321), 321), arguments(true, 1), arguments(false, 0));
//     }

    /**
     * Convert {@code from} to an {@link AtomicInteger} using the supplied {@code converter}
     * for fallback conversion.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a non‑null {@link Converter} used for fallback conversion
     * @return an {@link AtomicInteger} representing the converted value
     * @throws NullPointerException if {@code converter} is {@code null}
     */
    public static AtomicInteger toAtomicInteger(Object from, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        int intValue = toInt(from, converter);
        return new AtomicInteger(intValue);
    }

    /**
     * Core conversion logic that returns an {@code int} representation of {@code from}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter the {@link Converter} used for fallback conversion
     * @return the int value derived from {@code from}
     */
    static int toInt(Object from, Converter converter) {
        if (from == null) {
            // The library’s semantics for a null source is to return 0.
            return 0;
        }
        // Direct handling of the supported types
        if (from instanceof Year) {
            return ((Year) from).getValue();
        }
        if (from instanceof Integer) {
            return (Integer) from;
        }
        if (from instanceof AtomicInteger) {
            return ((AtomicInteger) from).get();
        }
        if (from instanceof Boolean) {
            return ((Boolean) from) ? 1 : 0;
        }
        if (from instanceof String) {
            return Integer.parseInt((String) from);
        }
        if (from instanceof Long) {
            long l = (Long) from;
            if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE) {
                throw new ArithmeticException("Long value out of int range");
            }
            return (int) l;
        }
        if (from instanceof Double) {
            double d = (Double) from;
            if (d % 1 != 0) {
                throw new NumberFormatException("Double has a fractional part");
            }
            long l = (long) d;
            if (l > Integer.MAX_VALUE || l < Integer.MIN_VALUE) {
                throw new ArithmeticException("Double value out of int range");
            }
            return (int) l;
        }
        if (from instanceof BigInteger) {
            BigInteger bi = (BigInteger) from;
            if (bi.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Integer.MIN_VALUE)) < 0) {
                throw new ArithmeticException("BigInteger out of int range");
            }
            return bi.intValue();
        }
        // Fallback – let the supplied Converter perform the conversion.
        Object conv = converter.convert(from, Integer.class);
        if (conv == null) {
            return 0;
        }
        if (conv instanceof Number) {
            return ((Number) conv).intValue();
        }
        // If the converter returns something unexpected, fail fast.
        throw new IllegalArgumentException("Converter returned unsupported type: " + conv.getClass());
    }

//     @Test
//     void toAtomicInteger_fromYear_returnsYearValue() {
//         // given
//         Year year = Year.of(2023);
//         // when
//         AtomicInteger result = YearConversions.toAtomicInteger(year, converter);
//         // then
//         assertNotNull(result, "Resulting AtomicInteger should not be null");
//         assertEquals(2023, result.get(), "AtomicInteger should contain the year value");
//     }

//     @Test
//     void toAtomicInteger_fromStringNumber_returnsParsedValue() {
//         // given
//         String number = "42";
//         // when
//         AtomicInteger result = YearConversions.toAtomicInteger(number, converter);
//         // then
//         assertEquals(42, result.get(), "String representing a number should be parsed to that int");
//     }

//     @Test
//     void toAtomicInteger_fromInteger_returnsSameValue() {
//         // given
//         Integer intValue = 7;
//         // when
//         AtomicInteger result = YearConversions.toAtomicInteger(intValue, converter);
//         // then
//         assertEquals(7, result.get(), "Integer input should be converted directly to AtomicInteger");
//     }

//     @Test
//     void toAtomicInteger_fromNull_returnsZero() {
//         // given
//         Object nullValue = null;
//         // when
//         AtomicInteger result = YearConversions.toAtomicInteger(nullValue, converter);
//         // then
//         assertEquals(0, result.get(), "Null input should produce an AtomicInteger with value 0");
//     }

//     @ParameterizedTest(name = "{index}: from={0} => expected={1}")
//     @MethodSource("provideSuccessfulConversions")
//     void toAtomicInteger_successfulConversions(Object from, int expected) {
//         AtomicInteger result = YearConversions.toAtomicInteger(from, converter);
//         assertNotNull(result, "Result must not be null");
//         assertEquals(expected, result.get(), () -> "Conversion of " + from + " should yield AtomicInteger(" + expected + ")");
//     }

//     @Test
//     void toAtomicInteger_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> YearConversions.toAtomicInteger(null, converter), "Null source should cause NullPointerException");
//     }

//     @Test
//     void toAtomicInteger_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> YearConversions.toAtomicInteger(10, null), "Null converter should cause NullPointerException");
//     }

//     @Test
//     void toAtomicInteger_longOutOfRange_throwsArithmeticException() {
//         assertThrows(ArithmeticException.class, () -> YearConversions.toAtomicInteger(Long.MAX_VALUE, converter), "Long value larger than Integer.MAX_VALUE should overflow");
//     }

//     @Test
//     void toAtomicInteger_bigIntegerOutOfRange_throwsArithmeticException() {
//         BigInteger tooBig = BigInteger.valueOf(Long.MAX_VALUE);
//         assertThrows(ArithmeticException.class, () -> YearConversions.toAtomicInteger(tooBig, converter), "BigInteger larger than Integer.MAX_VALUE should overflow");
//     }

//     @Test
//     void toAtomicInteger_nonNumericString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicInteger("abc123", converter), "Non‑numeric string should cause NumberFormatException");
//     }

//     @Test
//     void toAtomicInteger_doubleWithFraction_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicInteger(12.34, converter), "Double with fractional part cannot be converted to int");
//     }
}