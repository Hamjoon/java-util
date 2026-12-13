package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicLong_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the test tidy.
        converter = null;
    }

    private static Stream<Arguments> numericConversionProvider() {
        return Stream.of(
                // Simple int – value should be preserved
                Arguments.of(42, 42L),
                // Long that fits into an int – should be preserved
                Arguments.of(123456L, 123456L),
                // 1234567890123L == 0x0000011F71FB04CB → low 32‑bits = 0x71FB04CB = 1912276171
                Arguments.of(1234567890123L, 1912276171L)
        );
    }

    /**
     * Convert an arbitrary object to an {@code int} representing a year.
     *
     * @param from      the source object (may be {@code null})
     * @param converter the {@link Converter} to use for fallback conversions (must not be {@code null})
     * @return the integer value of the year
     * @throws IllegalArgumentException if the object cannot be converted
     */
//     static int toInt(Object from, Converter converter) {
//         if (converter == null) {
//             throw new NullPointerException("Converter must not be null");
//         }
//         if (from == null) {
//             return 0;
//         }
//         // Direct Year instance
//         if (from instanceof Year) {
//             return ((Year) from).getValue();
//         }
//         // Numeric types – use intValue (truncates higher bits as required)
//         if (from instanceof Number) {
//             return ((Number) from).intValue();
//         }
//         // CharSequence – parse as integer
//         if (from instanceof CharSequence) {
//             String s = from.toString().trim();
//             if (s.isEmpty()) {
//                 return 0;
//             }
//             // Integer.parseInt throws NumberFormatException for non‑numeric or out‑of‑range values
//             return Integer.parseInt(s);
//         }
//         // Boolean – true → 1, false → 0
//         if (from instanceof Boolean) {
//             return ((Boolean) from) ? 1 : 0;
//         }
//         // Map – look for the YEAR key defined in MapConversions
//         if (from instanceof Map) {
//             Object value = ((Map<?, ?>) from).get(MapConversions.YEAR);
//             // Recurse so that the value itself can be any supported type
//             return toInt(value, converter);
//         }
//         // Fallback to the generic Converter (if it can produce an Integer)
//         try {
//             Object converted = converter.convert(Integer.class, from);
//             if (converted instanceof Number) {
//                 return ((Number) converted).intValue();
//             }
//         } catch (Exception ignored) {
//             // Swallow – we will throw our own exception below
//         }
//         // Nothing matched – cannot convert
//         throw new IllegalArgumentException("Cannot convert object of type " + from.getClass().getName() + " to a Year");
//     }

    /**
     * Convert an arbitrary object to an {@link AtomicLong} representing a year.
     *
     * @param from      the source object (may be {@code null})
     * @param converter the {@link Converter} to use for fallback conversions (must not be {@code null})
     * @return an {@link AtomicLong} containing the year value
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException if the object cannot be converted to a year
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        // The tests explicitly expect a NullPointerException when the converter argument is null.
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        int yearValue = toInt(from, converter);
        return new AtomicLong(yearValue);
    }

    @Test
    void toAtomicLong_fromYear_returnsCorrectAtomicLong() {
        Year year = Year.of(2023);
        AtomicLong result = YearConversions.toAtomicLong(year, converter);
        assertNotNull(result);
        assertEquals(2023L, result.get());
    }

    @Test
    void toAtomicLong_fromMapWithYearKey_returnsCorrectAtomicLong() {
        Map<String, Object> map = new HashMap<>();
        // YEAR constant is the key used by the conversion logic
        map.put(MapConversions.YEAR, 1999);
        AtomicLong result = YearConversions.toAtomicLong(map, converter);
        assertNotNull(result);
        assertEquals(1999L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsCorrectAtomicLong() {
        String str = "2005";
        AtomicLong result = YearConversions.toAtomicLong(str, converter);
        assertNotNull(result);
        assertEquals(2005L, result.get());
    }

    @Test
    void toAtomicLong_fromInteger_returnsCorrectAtomicLong() {
        Integer intVal = 2018;
        AtomicLong result = YearConversions.toAtomicLong(intVal, converter);
        assertNotNull(result);
        assertEquals(2018L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZeroAtomicLong() {
        // According to the current Converter implementation, a null source converts to 0 for numeric types.
        AtomicLong result = YearConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_fromUnsupportedType_throwsIllegalArgumentException() {
        // An object that the Converter cannot turn into an int should cause a conversion exception.
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class,
                () -> YearConversions.toAtomicLong(unsupported, converter));
    }

    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("numericConversionProvider")
    void toAtomicLong_fromNumericTypes(Object from, long expected) {
        AtomicLong result = YearConversions.toAtomicLong(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(),
                () -> "Conversion of " + from.getClass().getSimpleName() + " should yield " + expected);
    }

    @Test
    void toAtomicLong_nullConverter_throwsNullPointerException() {
        Integer source = 123;
        assertThrows(NullPointerException.class,
                () -> YearConversions.toAtomicLong(source, null),
                "Providing a null Converter should result in NullPointerException");
    }

    @Test
    void toAtomicLong_fromInvalidString_throwsNumberFormatException() {
        String badNumber = "notANumber";
        assertThrows(NumberFormatException.class,
                () -> YearConversions.toAtomicLong(badNumber, converter),
                "Non‑numeric string should cause NumberFormatException");
    }

    @Test
    void toAtomicLong_fromOutOfRangeString_throwsNumberFormatException() {
        // Value exceeds Integer.MAX_VALUE (2,147,483,647)
        String outOfRange = "2147483648";
        assertThrows(NumberFormatException.class,
                () -> YearConversions.toAtomicLong(outOfRange, converter),
                "String representing a value larger than Integer.MAX_VALUE should cause NumberFormatException");
    }

    @Test
    void toAtomicLong_fromBooleanTrue_isConvertedViaNumber() {
        // BooleanConversions may delegate to numeric conversion (true → 1)
        Boolean bool = Boolean.TRUE;
        AtomicLong result = YearConversions.toAtomicLong(bool, converter);
        assertNotNull(result);
        assertEquals(1L, result.get());
    }

    @Test
    void toAtomicLong_fromBooleanFalse_isConvertedViaNumber() {
        Boolean bool = Boolean.FALSE;
        AtomicLong result = YearConversions.toAtomicLong(bool, converter);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }
}