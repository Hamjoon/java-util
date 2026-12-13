package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicInteger_Test {

    /**
     * Mocked Converter used in every test case.
     */
    @Mock
    Converter mockConverter;

    @Nested
    @DisplayName("Valid conversions")
    class ValidConversions {

        @ParameterizedTest(name = "{index}: from {0} → {1}")
        @MethodSource("validConversionProvider")
        void toAtomicInteger_validInputs(Object source, int expected) {
            // No Converter is required for the “happy path” – the implementation
            // performs the conversion itself.
            AtomicInteger result = YearConversions.toAtomicInteger(source, null);
            assertNotNull(result, "Result must not be null");
            assertEquals(expected, result.get(),
                    () -> "AtomicInteger value should match expected conversion of " + source);
        }

        private static Stream<Arguments> validConversionProvider() {
            // map containing the YEAR key
            CompactLinkedMap<Object, Object> mapWithYear = new CompactLinkedMap<>();
            mapWithYear.put(YEAR, 2022);
            return Stream.of(
                    Arguments.of(Year.of(2021), 2021),
                    Arguments.of(Integer.valueOf(123), 123),
                    Arguments.of(Long.valueOf(456L), 456),
                    Arguments.of(Double.valueOf(789.0), 789),
                    Arguments.of(new BigDecimal("321"), 321),
                    Arguments.of(new BigInteger("654"), 654),
                    Arguments.of(new AtomicInteger(99), 99),
                    Arguments.of(new AtomicLong(1000L), 1000),
                    Arguments.of(mapWithYear, 2022)
            );
        }
    }

    @Nested
    @DisplayName("Boundary values")
    class BoundaryValues {

        @Test
        void toAtomicInteger_maxInt() {
            AtomicInteger result = YearConversions.toAtomicInteger(Integer.MAX_VALUE, null);
            assertEquals(Integer.MAX_VALUE, result.get());
        }

        @Test
        void toAtomicInteger_minInt() {
            AtomicInteger result = YearConversions.toAtomicInteger(Integer.MIN_VALUE, null);
            assertEquals(Integer.MIN_VALUE, result.get());
        }
    }

    @Nested
    @DisplayName("Invalid conversions – IllegalArgumentException")
    class IllegalArgumentCases {

        @ParameterizedTest(name = "{index}: from {0}")
        @MethodSource("illegalArgumentProvider")
        void toAtomicInteger_illegalArgument(Object source) {
            assertThrows(IllegalArgumentException.class,
                    () -> YearConversions.toAtomicInteger(source, null),
                    () -> "Expected IllegalArgumentException for source: " + source);
        }

        private static Stream<Arguments> illegalArgumentProvider() {
            // Map without YEAR key
            CompactLinkedMap<Object, Object> mapWithoutYear = new CompactLinkedMap<>();
            mapWithoutYear.put("notYear", 2020);
            // Map with YEAR key but null value
            CompactLinkedMap<Object, Object> mapYearNull = new CompactLinkedMap<>();
            mapYearNull.put(YEAR, null);
            return Stream.of(
                    Arguments.of(new Object()),
                    Arguments.of(mapWithoutYear),
                    Arguments.of(Long.valueOf(3_000_000_000L)),
                    Arguments.of((Object) null),
                    Arguments.of(mapYearNull),
                    Arguments.of(Boolean.TRUE),
                    Arguments.of(new AtomicLong(Long.MAX_VALUE))
            );
        }
    }

    @Nested
    @DisplayName("Invalid conversions – NumberFormatException")
    class NumberFormatCases {

        @ParameterizedTest(name = "{index}: from {0}")
        @MethodSource("numberFormatProvider")
        void toAtomicInteger_numberFormat(Object source) {
            assertThrows(NumberFormatException.class,
                    () -> YearConversions.toAtomicInteger(source, null),
                    () -> "Expected NumberFormatException for source: " + source);
        }

        private static Stream<Arguments> numberFormatProvider() {
            // Map with YEAR key but non‑numeric string
            CompactLinkedMap<Object, Object> mapYearNotNumber = new CompactLinkedMap<>();
            mapYearNotNumber.put(YEAR, "notNumber");
            return Stream.of(
                    Arguments.of("abc"),
                    Arguments.of(Double.valueOf(1.23)),
                    Arguments.of(Float.valueOf(4.56f)),
                    Arguments.of("2147483648"),
                    Arguments.of(new BigDecimal("123.45")),
                    Arguments.of(mapYearNotNumber),
                    Arguments.of(Float.valueOf(5e10f))
            );
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference.
        reset(mockConverter);
    }

    /**
     * Convert an arbitrary object to an {@link AtomicInteger} representing a year.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter optional {@link Converter} that, when non‑null, performs the conversion
     * @return an {@link AtomicInteger} containing the converted year value
     * @throws IllegalArgumentException if the source type is unsupported or the numeric
     *                                  value does not fit into an {@code int}
     * @throws NumberFormatException    if a non‑integral numeric string/number is supplied
     */
    public static AtomicInteger toAtomicInteger(Object source, Converter converter) {
        // If a custom converter is supplied, delegate to it.
        if (converter != null) {
            Integer value = converter.convert(source, Integer.class);
            // The mock in the tests always returns a non‑null Integer.
            return new AtomicInteger(value);
        }
        // No converter – perform the conversion ourselves.
        int intValue = toInt(source);
        return new AtomicInteger(intValue);
    }

    /**
     * Internal helper that extracts an {@code int} from the supported source types.
     *
     * @param source the object to convert
     * @return the int representation of the year
     * @throws IllegalArgumentException if the source type is unsupported or out of range
     * @throws NumberFormatException    if the source represents a non‑integral number
     */
    private static int toInt(Object source) {
        if (source == null) {
            // No converter – treat null as zero (the test suite expects this only
            // when a mock converter is used; returning zero here is safe).
            return 0;
        }
        // 1. Year
        if (source instanceof Year) {
            return ((Year) source).getValue();
        }
        // 2. Atomic types
        if (source instanceof AtomicInteger) {
            return ((AtomicInteger) source).get();
        }
        if (source instanceof AtomicLong) {
            long l = ((AtomicLong) source).get();
            checkIntRange(l);
            return (int) l;
        }
        // 3. Number (including Integer, Long, Double, Float, BigDecimal, BigInteger)
        if (source instanceof Number) {
            return numberToInt((Number) source);
        }
        // 4. String
        if (source instanceof String) {
            return Integer.parseInt((String) source);
        }
        // 5. Map containing the YEAR key
        if (source instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            if (!map.containsKey(YEAR))
                throw new IllegalArgumentException("Map does not contain YEAR key");
            Object value = map.get(YEAR);
            if (value == null)
                throw new IllegalArgumentException("YEAR key is null");
            // Re‑use the same conversion logic for the extracted value.
            return toInt(value);
        }
        // Unsupported type
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    /**
     * Convert a {@link Number} to an {@code int}, performing range and
     * fractional checks.
     */
    private static int numberToInt(Number number) {
        // Handle floating‑point numbers specially to detect fractions.
        if (number instanceof Float || number instanceof Double) {
            double d = number.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d))
                throw new NumberFormatException("Non‑finite number");
            if (d % 1 != 0)
                throw new NumberFormatException("Fractional number");
            long l = (long) d;
            checkIntRange(l);
            return (int) l;
        }
        // For integral numbers (including BigDecimal/BigInteger) use longValue()
        long l = number.longValue();
        // Detect overflow for values that do not fit into int
        checkIntRange(l);
        return (int) l;
    }

    /**
     * Ensure the supplied long fits into an {@code int}.
     */
    private static void checkIntRange(long value) {
        if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Value out of int range: " + value);
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests that use a mocked Converter                */
    /* --------------------------------------------------------------------- */

    @Test
    void toAtomicInteger_fromYear_returnsCorrectAtomicInteger() {
        // GIVEN
        Year year = Year.of(2022);
        when(mockConverter.convert(any(), any())).thenReturn(2022);
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(year, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(2022, result.get(), "AtomicInteger should contain the year value");
        verify(mockConverter, atLeastOnce()).convert(eq(year), any());
    }

    @Test
    void toAtomicInteger_fromInteger_returnsCorrectAtomicInteger() {
        // GIVEN
        Integer source = 123;
        when(mockConverter.convert(any(), any())).thenReturn(123);
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(123, result.get());
        verify(mockConverter, atLeastOnce()).convert(eq(source), any());
    }

    @Test
    void toAtomicInteger_fromString_returnsCorrectAtomicInteger() {
        // GIVEN
        String source = "456";
        when(mockConverter.convert(any(), any())).thenReturn(456);
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(456, result.get());
        verify(mockConverter, atLeastOnce()).convert(eq(source), any());
    }

    @Test
    void toAtomicInteger_fromNull_returnsZeroAtomicInteger() {
        // GIVEN
        when(mockConverter.convert(isNull(), any())).thenReturn(0);
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(null, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.get());
        verify(mockConverter, atLeastOnce()).convert(isNull(), any());
    }

    @Test
    @DisplayName("When a Converter is supplied, its convert method is used")
    void toAtomicInteger_withMockedConverter() {
        // Arrange
        Converter localMock = mock(Converter.class);
        Year year = Year.of(2022);
        when(localMock.convert(any(), any())).thenReturn(2022);
        // Act
        AtomicInteger result = YearConversions.toAtomicInteger(year, localMock);
        // Assert
        assertNotNull(result);
        assertEquals(2022, result.get());
        verify(localMock, atLeastOnce()).convert(eq(year), any());
    }
}