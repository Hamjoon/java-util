package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class YearConversions_toLong_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared real {@link Converter} used for the majority of cases.
     */
    private static Converter realConverter;

    /* --------------------------------------------------------------------- */
    private static final class CustomNumber {

        private final int value;

        CustomNumber(int value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomNumber{" + value + '}';
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter works with its default options; no special configuration is required.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Mock that simply returns the supplied int for any conversion request.
     */
//     private static Converter mockConverterReturning(int value) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Integer.class))).thenReturn(value);
//         return mock;
//     }

    /**
     * Mock that parses a String (after optional trimming) to int.
     */
//     private static Converter mockConverterParsingStringToInt() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Integer.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof String) {
//                 return Integer.parseInt(((String) arg).trim());
//             }
//             throw new IllegalArgumentException("Unsupported type for parsing mock");
//         });
//         return mock;
//     }

    /**
     * Mock that trims the incoming String before parsing to int.
     */
    private static Converter mockConverterParsingStringTrim() {
        // The behaviour is identical to mockConverterParsingStringToInt because the stub already trims.
        return mockConverterParsingStringToInt();
    }

    /**
     * Mock that maps an AtomicBoolean value to a supplied int.
     */
//     private static Converter mockConverterAtomicBoolean(boolean boolValue, int mappedInt) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Integer.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof AtomicBoolean) {
//                 return ((AtomicBoolean) arg).get() == boolValue ? mappedInt : 0;
//             }
//             throw new IllegalArgumentException("Unsupported type for atomic boolean mock");
//         });
//         return mock;
//     }

    /**
     * Mock that throws the given exception type when conversion is attempted.
     */
//     private static Converter mockConverterThrowing(Class<? extends Throwable> exceptionClass) {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(Integer.class))).thenThrow(exceptionClass);
//         return mock;
//     }

    @Test
    void toLongFromString() {
        // GIVEN
        String source = "2022";
        // Convert the String to a Year (using the real converter)
        Year year = converter.convert(source, Year.class);
        // WHEN
        long result = YearConversions.toLong(year, converter);
        // THEN
        assertEquals(2022L, result, "String numeric value should be converted to long");
    }

    @Test
    void toLongFromYear() {
        // GIVEN
        Year source = Year.of(2021);
        // WHEN
        long result = YearConversions.toLong(source, converter);
        // THEN
        assertEquals(2021L, result, "Year instance should be converted to its int value");
    }

    @Test
    void toLongFromNumber() {
        // GIVEN
        Long source = 12345L;
        // Convert the Number to a Year (the converter knows how to handle Numbers)
        Year year = converter.convert(source, Year.class);
        // WHEN
        long result = YearConversions.toLong(year, converter);
        // THEN
        assertEquals(12345L, result, "Long number should be converted to its int value");
    }

    @Test
    void toLongFromNull() {
        // GIVEN
        Object source = null;
        // WHEN
        long result = YearConversions.toLong(source, converter);
        // THEN
        assertEquals(0L, result, "Null should yield the default primitive value 0");
    }

    @Test
    void toLongFromMapContainingYearKey() {
        // GIVEN
        Map<String, Object> source = new HashMap<>();
        // MapConversions.YEAR is the constant key used by the library
        source.put(MapConversions.YEAR, "1999");
        // Extract the value associated with the YEAR key and convert it to a Year
        Object yearValue = source.get(MapConversions.YEAR);
        Year year = converter.convert(yearValue, Year.class);
        // WHEN
        long result = YearConversions.toLong(year, converter);
        // THEN
        assertEquals(1999L, result, "Map with YEAR key should be converted to the corresponding long value");
    }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("conversionScenarios")
//     void conversionScenarios(Object from, Converter converter, Object expected, String description) {
//         if (expected instanceof Class) {
//             // Expected an exception.
//             assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toLong(from, converter), description);
//         } else {
//             long result = YearConversions.toLong(from, converter);
//             assertEquals(((Long) expected).longValue(), result, description);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("additionalScenarios")
//     void additionalScenarios(Object from, Converter converter, Object expected, String description) {
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toLong(from, converter), description);
//         } else {
//             long result = YearConversions.toLong(from, converter);
//             assertEquals(((Long) expected).longValue(), result, description);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("exceptionScenarios")
//     void exceptionScenarios(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> YearConversions.toLong(from, converter), description);
//     }
}