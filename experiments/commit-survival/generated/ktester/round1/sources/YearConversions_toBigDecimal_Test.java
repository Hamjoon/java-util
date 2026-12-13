package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Year;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class YearConversions_toBigDecimal_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    private static Stream<Arguments> yearConversionProvider() {
        return Stream.of(Arguments.of(Year.of(1995), "1995"), Arguments.of(Year.of(0), "0"), Arguments.of(Year.of(-500), "-500"));
    }

    private static Stream<Arguments> numericWrapperProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(2021), "2021"), Arguments.of(Double.valueOf(2022.0), "2022"), Arguments.of(Integer.valueOf(Integer.MAX_VALUE), String.valueOf(Integer.MAX_VALUE)), Arguments.of(Integer.valueOf(Integer.MIN_VALUE), String.valueOf(Integer.MIN_VALUE)));
    }

    private static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(1999), "1999"), Arguments.of(new AtomicLong(2000L), "2000"), Arguments.of(new AtomicBoolean(true), "1"), Arguments.of(new AtomicBoolean(false), "0"));
    }

    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(Arguments.of("2023", "2023"), Arguments.of("   2024   ", "2024"), Arguments.of("-1500", "-1500"), Arguments.of("notANumber", "NumberFormatException"));
    }

    private static Stream<Arguments> stringEdgeProvider() {
        return Stream.of(Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), Arguments.of("2023.5", NumberFormatException.class));
    }

    private static Stream<Arguments> mapConversionProvider() {
        // Simple map with integer YEAR value
        Map<String, Object> map1 = Map.of(YEAR, 2025);
        // CompactLinkedMap with YEAR as numeric string
        CompactLinkedMap<Object, Object> map2 = new CompactLinkedMap<>();
        map2.put(YEAR, "2026");
        // Map missing YEAR key
        Map<String, Object> map3 = Map.of("otherKey", 1234);
        // Map with YEAR value null
        Map<String, Object> map4 = Map.of(YEAR, (Object) null);
        // Map with YEAR value non‑numeric string
        Map<String, Object> map5 = Map.of(YEAR, "abc");
        return Stream.of(Arguments.of(map1, "2025"), Arguments.of(map2, "2026"), Arguments.of(map3, "IllegalArgumentException"), Arguments.of(map4, "IllegalArgumentException"), Arguments.of(map5, "NumberFormatException"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of(new Object(), ClassCastException.class), Arguments.of(Double.NaN, IllegalArgumentException.class), Arguments.of(Boolean.TRUE, ClassCastException.class));
    }

    private static Stream<Arguments> overflowProvider() {
        return Stream.of(// long > Integer.MAX_VALUE
        Arguments.of(3000000000L, IllegalArgumentException.class), // BigInteger > int range
        Arguments.of(new BigInteger("5000000000"), IllegalArgumentException.class), // BigDecimal > int range
        Arguments.of(new BigDecimal("5000000000"), IllegalArgumentException.class), // Float NaN / Infinity
        Arguments.of(Float.NaN, IllegalArgumentException.class), Arguments.of(Float.POSITIVE_INFINITY, IllegalArgumentException.class));
    }

    @Test
    void toBigDecimal_fromInteger_returnsSameValue() {
        Integer source = 42;
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(42), result, "BigDecimal conversion of Integer should match the integer value");
    }

    @Test
    void toBigDecimal_fromLong_returnsSameValue() {
        Long source = 123L;
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(123), result, "BigDecimal conversion of Long should match the long value");
    }

    @Test
    void toBigDecimal_fromYear_returnsYearNumber() {
        Year source = Year.of(2023);
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(2023), result, "BigDecimal conversion of Year should be the numeric year");
    }

    @Test
    void toBigDecimal_fromStringNumeric_returnsParsedValue() {
        String source = "77";
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(BigDecimal.valueOf(77), result, "BigDecimal conversion of a numeric String should parse the number");
    }

    @Test
    void toBigDecimal_fromNull_returnsZero() {
        // According to the Converter contract, converting null to a primitive yields
        // the default value (0 for numeric types).  The same behaviour is expected here.
        BigDecimal result = YearConversions.toBigDecimal(null, converter);
        assertEquals(BigDecimal.ZERO, result, "BigDecimal conversion of null should yield zero");
    }

    @Test
    void toBigDecimal_fromUnsupportedType_throwsException() {
        // Passing an object that cannot be converted to an int should cause the
        // underlying conversion to fail, which we assert via an exception.
        Object source = new Object();
        assertThrows(RuntimeException.class, () -> YearConversions.toBigDecimal(source, converter), "Converting an unsupported type should result in a RuntimeException");
    }

    @Test
    void toBigDecimal_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> YearConversions.toBigDecimal(null, converter), "Passing a null source object should result in a NullPointerException.");
    }

    @Test
    void toBigDecimal_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> YearConversions.toBigDecimal(10, null), "A null Converter reference should cause a NullPointerException.");
    }

    @ParameterizedTest(name = "{index}: Year {0} → {1}")
    @MethodSource("yearConversionProvider")
    void toBigDecimal_fromYear_returnsExpected(Year source, String expected) {
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(new BigDecimal(expected), result, () -> "Year " + source + " should be converted to BigDecimal " + expected);
    }

    @ParameterizedTest(name = "{index}: {0} → {1}")
    @MethodSource("numericWrapperProvider")
    void toBigDecimal_fromNumericWrappers(Object source, String expected) {
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(new BigDecimal(expected), result, () -> source + " should be converted to BigDecimal " + expected);
    }

    @ParameterizedTest(name = "{index}: {0} → {1}")
    @MethodSource("atomicProvider")
    void toBigDecimal_fromAtomicTypes(Object source, String expected) {
        BigDecimal result = YearConversions.toBigDecimal(source, converter);
        assertEquals(new BigDecimal(expected), result, () -> source + " should be converted to BigDecimal " + expected);
    }

    @ParameterizedTest(name = "{index}: \"{0}\" → {1}")
    @MethodSource("stringParsingProvider")
    void toBigDecimal_fromString_parsesCorrectly(String source, String expectedOrException) {
        if ("NumberFormatException".equals(expectedOrException)) {
            assertThrows(NumberFormatException.class, () -> YearConversions.toBigDecimal(source, converter), "Parsing non‑numeric string should throw NumberFormatException");
        } else {
            BigDecimal result = YearConversions.toBigDecimal(source, converter);
            assertEquals(new BigDecimal(expectedOrException), result, () -> "String \"" + source + "\" should be parsed to " + expectedOrException);
        }
    }

    @ParameterizedTest(name = "{index}: Edge string \"{0}\"")
    @MethodSource("stringEdgeProvider")
    void toBigDecimal_stringEdgeCases(String source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toBigDecimal(source, converter), "Edge case string \"" + source + "\" should throw " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "{index}: Map {0} → {1}")
    @MethodSource("mapConversionProvider")
    void toBigDecimal_fromMap_convertsCorrectly(Map<?, ?> source, String expectedOrException) {
        if ("IllegalArgumentException".equals(expectedOrException)) {
            assertThrows(IllegalArgumentException.class, () -> YearConversions.toBigDecimal(source, converter), "Map without YEAR key should throw IllegalArgumentException");
        } else if ("NumberFormatException".equals(expectedOrException)) {
            assertThrows(NumberFormatException.class, () -> YearConversions.toBigDecimal(source, converter), "Map YEAR value non‑numeric should throw NumberFormatException");
        } else {
            BigDecimal result = YearConversions.toBigDecimal(source, converter);
            assertEquals(new BigDecimal(expectedOrException), result, () -> "Map should be converted to BigDecimal " + expectedOrException);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidTypeProvider")
    void toBigDecimal_invalidTypes(Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toBigDecimal(source, converter), () -> "Converting " + source + " should throw " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("overflowProvider")
    void toBigDecimal_overflowValues(Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toBigDecimal(source, converter), () -> "Overflow conversion of " + source + " should throw " + expectedException.getSimpleName());
    }
}
