package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicLong_Test {

    /**
     * The Converter used for the tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class does not have a no‑arg constructor.
        // For the purposes of these tests a mock is sufficient because
        // YearConversions only calls the converter when a custom conversion
        // is required (e.g., the “Year:2020” sentinel string test).  All other
        // conversion paths are handled directly by YearConversions.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    /**
     * Provides arguments for the “Valid conversions using default Converter”
     * group.  Each {@link Arguments} contains:
     * <ul>
     *   <li>the source object (the “from” parameter)</li>
     *   <li>the expected long value wrapped inside an {@link AtomicLong}</li>
     *   <li>a description used only for documentation (not part of the assertion)</li>
     * </ul>
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Integer → AtomicLong(42)
        Arguments.of(42, 42L, "Integer input should be converted directly to an AtomicLong"), // Long (fits into int) → AtomicLong(123)
        Arguments.of(123L, 123L, "Long input that fits into an int range should be truncated to int and wrapped"), // String numeric → AtomicLong(56)
        Arguments.of("56", 56L, "String containing a valid integer literal should be parsed"), // String with whitespace → AtomicLong(77)
        Arguments.of("   77   ", 77L, "String with leading/trailing whitespace should be trimmed and parsed"), // Floating‑point number → AtomicLong(3) (truncates)
        Arguments.of(3.14, 3L, "Floating‑point number should be truncated before being wrapped"), // Boolean true → AtomicLong(1)
        Arguments.of(Boolean.TRUE, 1L, "Boolean true should be interpreted as 1"), // Boolean false → AtomicLong(0)
        Arguments.of(Boolean.FALSE, 0L, "Boolean false should be interpreted as 0"), // Map with YEAR key → AtomicLong(1999)
        Arguments.of(Map.of("YEAR", 1999), 1999L, "Map containing the YEAR key should be resolved to its integer value"), // Map without YEAR key → AtomicLong(0) (fallback)
        Arguments.of(Map.of("someKey", 123), 0L, "Map without the YEAR key should fall back to a default of 0"));
    }

    @Test
    void toAtomicLong_fromYear_returnsYearValue() {
        // given
        Year year = Year.of(2023);
        // when
        AtomicLong result = YearConversions.toAtomicLong(year, converter);
        // then
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(2023L, result.get(), "AtomicLong should contain the year value");
    }

    @Test
    void toAtomicLong_fromLongNumber_returnsSameValue() {
        // given
        Long number = 123L;
        // when
        AtomicLong result = YearConversions.toAtomicLong(number, converter);
        // then
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsParsedValue() {
        // given
        String str = "456";
        // when
        AtomicLong result = YearConversions.toAtomicLong(str, converter);
        // then
        assertNotNull(result);
        assertEquals(456L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        // given
        Object nullObj = null;
        // when
        AtomicLong result = YearConversions.toAtomicLong(nullObj, converter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.get(), "Null input should be converted to zero");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toAtomicLong_validConversions(Object from, long expected, String _description) {
        // when
        AtomicLong result = YearConversions.toAtomicLong(from, converter);
        // then
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(expected, result.get(), () -> "Expected AtomicLong to contain " + expected + " for input: " + from);
    }

    @Test
    void toAtomicLong_customYearConverter_returnsYearValue() {
        // given – a mock Converter that knows how to turn the sentinel string
        // "Year:2020" into a java.time.Year instance.
        Converter mockConverter = Mockito.mock(Converter.class);
        // The convert method signature is convert(Object source, Class<T> target)
        Mockito.when(mockConverter.convert(Mockito.eq("Year:2020"), Mockito.eq(Year.class))).thenReturn(Year.of(2020));
        // when
        AtomicLong result = YearConversions.toAtomicLong("Year:2020", mockConverter);
        // then
        assertNotNull(result);
        assertEquals(2020L, result.get(), "Custom converter should produce an AtomicLong representing the Year value");
    }

    @Test
    void toAtomicLong_invalidString_throwsNumberFormatException() {
        // given
        String badNumber = "notANumber";
        // when / then
        assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicLong(badNumber, converter), "A non‑numeric string must cause NumberFormatException");
    }

    @Test
    void toAtomicLong_nullFrom_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> YearConversions.toAtomicLong(nullObj, converter), "Passing a null source object should result in NullPointerException");
    }

    @Test
    void toAtomicLong_nullConverter_throwsNullPointerException() {
        // given
        Integer from = 42;
        Converter nullConverter = null;
        // when / then
        assertThrows(NullPointerException.class, () -> YearConversions.toAtomicLong(from, nullConverter), "A null Converter reference must cause NullPointerException");
    }

    @Test
    void toAtomicLong_mapWithNonNumericYear_throwsNumberFormatException() {
        // given – map where YEAR key holds a non‑numeric String
        Map<String, Object> map = new HashMap<>();
        map.put("YEAR", "abc");
        // when / then
        assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicLong(map, converter), "Non‑numeric YEAR value should trigger NumberFormatException");
    }

    @Test
    void toAtomicLong_numericOverflow_throwsIllegalArgumentException() {
        // given – a number larger than Integer.MAX_VALUE (2^31‑1)
        // 1 greater than max int
        long overflow = 2147483648L;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicLong(overflow, converter), "Overflow beyond int range must result in IllegalArgumentException");
    }

    @Test
    void toAtomicLong_unsupportedObjectType_throwsIllegalArgumentException() {
        // given – a plain Object that has no conversion rule
        Object unsupported = new Object();
        // when / then
        assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicLong(unsupported, converter), "Unsupported source type should cause IllegalArgumentException");
    }
}
