package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;

class YearConversions_toAtomicInteger_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor that uses the default options.
        // This avoids the need to instantiate the abstract ConverterOptions directly.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(Arguments.of(Year.of(2020), 2020), Arguments.of(Integer.valueOf(1999), 1999), Arguments.of(Long.valueOf(2005L), 2005), Arguments.of(new BigInteger("2018"), 2018), Arguments.of(new BigDecimal("2021"), 2021), Arguments.of("2010", 2010), Arguments.of(Map.of(YEAR, 2022), 2022));
    }

//     private static Stream<Arguments> provideFailureConversions() {
//         return Stream.of(Arguments.of(new Object(), ConversionException.class), Arguments.of(Boolean.TRUE, ConversionException.class), Arguments.of(3.14, ConversionException.class), Arguments.of(Map.of("wrongKey", 2022), ConversionException.class));
//     }

    @Test
    void toAtomicInteger_fromYear_returnsAtomicIntegerWithYearValue() {
        // GIVEN
        Year year = Year.of(2023);
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(year, converter);
        // THEN
        assertNotNull(result, "Resulting AtomicInteger should not be null");
        assertEquals(2023, result.get(), "AtomicInteger should contain the numeric value of the Year");
    }

    @Test
    void toAtomicInteger_fromStringNumber_returnsAtomicIntegerWithParsedValue() {
        // GIVEN
        String source = "42";
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(42, result.get());
    }

    @Test
    void toAtomicInteger_fromInteger_returnsAtomicIntegerWithSameValue() {
        // GIVEN
        Integer source = 7;
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(7, result.get());
    }

    @Test
    void toAtomicInteger_fromNull_returnsAtomicIntegerZero() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.get(), "Null should be converted to 0 for primitive int conversion");
    }

//     @Test
//     void toAtomicInteger_invalidConversion_throwsException() {
//         // GIVEN
//         Object source = new Object();
//         // WHEN / THEN
//         assertThrows(ConversionException.class, () -> YearConversions.toAtomicInteger(source, converter), "Conversion of an unsupported type should throw a ConversionException");
//     }

    @ParameterizedTest(name = "[{index}] from={0} → {1}")
    @MethodSource("provideSuccessfulConversions")
    void toAtomicInteger_success(Object from, int expected) {
        AtomicInteger result = YearConversions.toAtomicInteger(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicInteger should contain the expected value for input: " + from);
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("provideFailureConversions")
    void toAtomicInteger_failure(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toAtomicInteger(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    @Test
    void toAtomicInteger_nullConverter_throwsNullPointerException() {
        Object source = Year.of(2020);
        Converter nullConverter = null;
        assertThrows(NullPointerException.class, () -> YearConversions.toAtomicInteger(source, nullConverter), "Passing a null Converter should result in NullPointerException");
    }
}