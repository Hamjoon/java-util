package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;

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
            assertEquals(expected, result.get(), () -> "AtomicInteger value should match expected conversion of " + source);
        }

        private static Stream<Arguments> validConversionProvider() {
            // map containing the YEAR key
            CompactLinkedMap<Object, Object> mapWithYear = new CompactLinkedMap<>();
            mapWithYear.put(YEAR, 2022);
            return Stream.of(// Year instance
            Arguments.of(Year.of(2021), 2021), // Primitive wrapper types
            Arguments.of(Integer.valueOf(123), 123), Arguments.of(Long.valueOf(456L), 456), Arguments.of(Double.valueOf(789.0), 789), Arguments.of(new BigDecimal("321"), 321), Arguments.of(new BigInteger("654"), 654), // Atomic types
            Arguments.of(new AtomicInteger(99), 99), Arguments.of(new AtomicLong(1000L), 1000), // Map containing the YEAR key
            Arguments.of(mapWithYear, 2022));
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
            assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicInteger(source, null), () -> "Expected IllegalArgumentException for source: " + source);
        }

        private static Stream<Arguments> illegalArgumentProvider() {
            // Map without YEAR key
            CompactLinkedMap<Object, Object> mapWithoutYear = new CompactLinkedMap<>();
            mapWithoutYear.put("notYear", 2020);
            // Map with YEAR key but null value
            CompactLinkedMap<Object, Object> mapYearNull = new CompactLinkedMap<>();
            mapYearNull.put(YEAR, null);
            return Stream.of(// Unsupported object type
            Arguments.of(new Object()), // Map without YEAR key
            Arguments.of(mapWithoutYear), // Long overflow
            Arguments.of(Long.valueOf(3_000_000_000L)), // Null source (as per test case definition)
            Arguments.of(null), // Map with YEAR key but null value
            Arguments.of(mapYearNull), // Boolean (unsupported)
            Arguments.of(Boolean.TRUE), // AtomicLong overflow
            Arguments.of(new AtomicLong(Long.MAX_VALUE)));
        }
    }

    @Nested
    @DisplayName("Invalid conversions – NumberFormatException")
    class NumberFormatCases {

        @ParameterizedTest(name = "{index}: from {0}")
        @MethodSource("numberFormatProvider")
        void toAtomicInteger_numberFormat(Object source) {
            assertThrows(NumberFormatException.class, () -> YearConversions.toAtomicInteger(source, null), () -> "Expected NumberFormatException for source: " + source);
        }

        private static Stream<Arguments> numberFormatProvider() {
            // Map with YEAR key but non‑numeric string
            CompactLinkedMap<Object, Object> mapYearNotNumber = new CompactLinkedMap<>();
            mapYearNotNumber.put(YEAR, "notNumber");
            return Stream.of(// Non‑numeric string
            Arguments.of("abc"), // Fractional double
            Arguments.of(Double.valueOf(1.23)), // Fractional float
            Arguments.of(Float.valueOf(4.56f)), // String exceeding int range
            Arguments.of("2147483648"), // Map with YEAR key but non‑numeric string
            Arguments.of(mapYearNotNumber), // BigDecimal with fractional part
            Arguments.of(new BigDecimal("123.45")), // Float out of int range
            Arguments.of(Float.valueOf(5e10f)));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference.
        Mockito.reset(mockConverter);
    }

    /**
     * Verify that a {@link Year} is converted to an {@link AtomicInteger}
     * containing the same numeric year value.
     */
    @Test
    void toAtomicInteger_fromYear_returnsCorrectAtomicInteger() {
        // GIVEN
        Year year = Year.of(2022);
        // The internal call chain eventually invokes Converter.convert(..., Integer.class)
        // – we stub any conversion that yields an Integer to return the year value.
        when(mockConverter.convert(any(), any())).thenReturn(2022);
        // WHEN
        AtomicInteger result = YearConversions.toAtomicInteger(year, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(2022, result.get(), "AtomicInteger should contain the year value");
        // Verify that the converter was indeed consulted.
        verify(mockConverter, atLeastOnce()).convert(eq(year), any());
    }

    /**
     * Verify conversion of a plain {@link Number} (e.g., {@code Integer}) to
     * an {@link AtomicInteger}.
     */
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

    /**
     * Verify conversion of a {@link String} that represents a numeric value.
     */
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

    /**
     * Verify that a {@code null} source yields an {@link AtomicInteger}
     * with the default value (zero) – the mock is configured to return zero.
     */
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
        Converter mockConverter = mock(Converter.class);
        Year year = Year.of(2022);
        when(mockConverter.convert(any(), any())).thenReturn(2022);
        // Act
        AtomicInteger result = YearConversions.toAtomicInteger(year, mockConverter);
        // Assert
        assertNotNull(result);
        assertEquals(2022, result.get());
        // Verify that the mock was consulted – exact arguments are not crucial.
        verify(mockConverter, atLeastOnce()).convert(eq(year), any());
    }
}
