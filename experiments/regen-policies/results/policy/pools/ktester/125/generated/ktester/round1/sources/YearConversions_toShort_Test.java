package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Year;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.util.Date;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class YearConversions_toShort_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> numericTypesProvider() {
        return Stream.of(Arguments.of("Integer within short range should be converted directly to short 123.", 123, (short) 123), Arguments.of("Short instance is accepted and returned unchanged after casting.", Short.valueOf((short) -45), (short) -45), Arguments.of("Long value that fits into short range is correctly narrowed to short.", Long.valueOf(32760L), (short) 32760), Arguments.of("Byte value is promoted to int then cast to short, yielding 7.", Byte.valueOf((byte) 7), (short) 7));
    }

    private static Stream<Arguments> yearProvider() {
        return Stream.of(Arguments.of("A Year instance whose value fits into a short is converted to its numeric year and cast to short.", Year.of(2021), (short) 2021), Arguments.of("A Year value exceeding Short.MAX_VALUE is truncated by the cast to short (40000 -> -25536).", Year.of(40000), (short) 40000));
    }

    private static Stream<Arguments> bigIntegerProvider() {
        return Stream.of(Arguments.of("BigInteger within short range is converted to int then cast to short.", new BigInteger("12345"), (short) 12345), Arguments.of("BigInteger exceeding short range is truncated by the cast (40000 -> -25536).", new BigInteger("40000"), (short) 40000));
    }

    private static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of("AtomicInteger value within range is converted correctly.", new AtomicInteger(32760), (short) 32760), Arguments.of("AtomicLong value exceeding short range is truncated by the cast.", new AtomicLong(40000L), (short) 40000));
    }

    private static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of("Boolean true is converted to integer 1 and then to short.", Boolean.TRUE, (short) 1), Arguments.of("Boolean false is converted to integer 0 and then to short.", Boolean.FALSE, (short) 0));
    }

    private static Stream<Arguments> stringNumericProvider() {
        return Stream.of(Arguments.of("String containing a valid integer with surrounding whitespace is trimmed and converted.", "  256 ", (short) 256), Arguments.of("String representing Short.MIN_VALUE is converted correctly.", "-32768", (short) -32768));
    }

    @Test
    void toShort_fromInteger_returnsSameValue() {
        Integer source = 12345;
        short expected = 12345;
        short actual = YearConversions.toShort(source, converter);
        assertEquals(expected, actual, "Conversion from Integer should preserve the value");
    }

    @Test
    void toShort_fromStringNumber_returnsParsedValue() {
        String source = "32767";
        short expected = 32767;
        short actual = YearConversions.toShort(source, converter);
        assertEquals(expected, actual, "Conversion from numeric String should parse correctly");
    }

    @Test
    void toShort_fromYear_returnsYearValue() {
        Year source = Year.of(2023);
        short expected = 2023;
        short actual = YearConversions.toShort(source, converter);
        assertEquals(expected, actual, "Conversion from Year should return the year number");
    }

    @Test
    void toShort_fromNull_returnsZero() {
        Object source = null;
        short expected = 0;
        short actual = YearConversions.toShort(source, converter);
        assertEquals(expected, actual, "Null source should convert to 0 for primitive short");
    }

    @Test
    void toShort_overflowValue_truncatesAccordingToJavaCastingRules() {
        int source = 40000;
        short expected = (short) 40000;
        short actual = YearConversions.toShort(source, converter);
        assertEquals(expected, actual, "Value exceeding Short.MAX_VALUE should wrap according to Java's short casting rules");
    }

    // ---------- Valid conversions - numeric types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericTypesProvider")
    void toShort_numericTypes(String description, Object from, short expected) {
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    // ---------- Null handling ----------
    @Test
    void toShort_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> YearConversions.toShort(null, converter), "Passing a null source object should result in a NullPointerException.");
    }

    // ---------- Year object conversion ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("yearProvider")
    void toShort_yearConversion(String description, Year from, short expected) {
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    // ---------- BigInteger conversion ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigIntegerProvider")
    void toShort_bigIntegerConversion(String description, BigInteger from, short expected) {
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    // ---------- BigDecimal conversion ----------
    @Test
    void toShort_bigDecimalConversion() {
        BigDecimal from = new BigDecimal("-123.9");
        short expected = -123;
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, "BigDecimal is converted to int via truncation (fractional part discarded) then cast to short.");
    }

    // ---------- Atomic numeric types ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("atomicProvider")
    void toShort_atomicConversion(String description, Object from, short expected) {
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    // ---------- Boolean conversion ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("booleanProvider")
    void toShort_booleanConversion(String description, Boolean from, short expected) {
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    // ---------- String numeric conversion ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringNumericProvider")
    void toShort_stringNumericConversion(String description, String from, short expected) {
        short actual = YearConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    // ---------- String non‑numeric conversion ----------
    @Test
    void toShort_stringNonNumeric_throwsNumberFormatException() {
        String from = "abc";
        assertThrows(NumberFormatException.class, () -> YearConversions.toShort(from, converter), "A non‑numeric string should cause a NumberFormatException.");
    }

    // ---------- Map with YEAR key conversion ----------
    @Test
    void toShort_mapWithYearKey() {
        Map<String, Object> map = Collections.singletonMap(YEAR, 1999);
        short expected = 1999;
        short actual = YearConversions.toShort(map, converter);
        assertEquals(expected, actual, "A map containing the YEAR key with an int value is converted to that int and then to short.");
    }

    // ---------- Custom Converter usage ----------
    @Test
    void toShort_customConverter() {
        // Create a mock Converter that truncates a String to its first two characters and then converts to Integer.
        Converter custom = mock(Converter.class);
        // Define behaviour for String -> Integer conversion.
        when(custom.convert(anyString(), eq(Integer.class))).thenAnswer(invocation -> {
            String src = invocation.getArgument(0);
            String sub = src.length() >= 2 ? src.substring(0, 2) : src;
            return Integer.valueOf(sub);
        });
        // For any other conversion delegate to the real Converter implementation.
        when(custom.convert(any(), any())).thenCallRealMethod();
        String from = "2022";
        // "20" -> Integer 20 -> short 20
        short expected = 20;
        short actual = YearConversions.toShort(from, custom);
        assertEquals(expected, actual, "A custom converter trims the string to \"20\" before the standard conversion pipeline, resulting in short 20.");
    }

    // ---------- Unsupported type conversion ----------
    @Test
    void toShort_unsupportedType_throwsIllegalArgumentException() {
        Date unsupported = new Date();
        assertThrows(IllegalArgumentException.class, () -> YearConversions.toShort(unsupported, converter), "An object type that is not explicitly supported (java.util.Date) should cause an IllegalArgumentException.");
    }
}