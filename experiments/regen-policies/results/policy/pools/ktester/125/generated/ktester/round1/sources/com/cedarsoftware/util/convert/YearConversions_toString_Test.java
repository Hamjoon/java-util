package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toString_Test {

    @Mock
    Converter // Converter is not used by the method but required for the signature
    mockConverter;

    /**
     * Simple {@link Converter} implementation that records whether its
     * {@code convert} method has been called. The method is never expected
     * to be invoked by {@code YearConversions.toString}.
     */
//     private static class SpyConverter extends Converter {

        private boolean called = false;

//         @Override
//         public Object convert(Object src, Class<?> dst) {
//             called = true;
//             return null;
//         }

        public boolean wasCalled() {
            return called;
        }
    }

    /**
     * Provides all successful conversion scenarios.
     *
     * Each argument consists of:
     *   1. the {@code from} object (always a {@link Year}),
     *   2. a {@link Converter} (may be {@code null}),
     *   3. the expected string result.
     */
    private static Stream<Arguments> validYearProvider() {
        return Stream.of(Arguments.of(Year.of(2023), null, "2023"), Arguments.of(Year.of(0), null, "0000"), Arguments.of(Year.of(-999999999), null, "-999999999"), Arguments.of(Year.of(1), null, "0001"), Arguments.of(Year.of(-1), null, "-0001"), Arguments.of(Year.of(999999999), null, "999999999"), Arguments.of(Year.of(-999999999), null, "-999999999"));
    }

    /**
     * Provides all scenarios that are expected to throw an exception.
     *
     * Each argument consists of:
     *   1. the {@code from} object,
     *   2. a {@link Converter} (may be {@code null}),
     *   3. the expected exception class.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class), Arguments.of(Integer.valueOf(2023), null, ClassCastException.class));
    }

    @Test
    void toString_WithValidYear_ReturnsYearString() {
        Year year = Year.of(2023);
        String result = YearConversions.toString(year, mockConverter);
        assertEquals("2023", result, "YearConversions.toString should return the Year’s ISO‑8601 string");
    }

    @Test
    void toString_WithNonYearObject_ThrowsClassCastException() {
        Object notAYear = "2023";
        assertThrows(ClassCastException.class, () -> YearConversions.toString(notAYear, mockConverter), "Passing a non‑Year object should result in a ClassCastException");
    }

    @Test
    void toString_WithNullObject_ThrowsNullPointerException() {
        Object nullObj = null;
        assertThrows(NullPointerException.class, () -> YearConversions.toString(nullObj, mockConverter), "Passing null should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validYearProvider")
    void toString_ValidYear_ReturnsExpectedString(Object from, Converter converter, String expected) {
        String result = YearConversions.toString(from, converter);
        assertEquals(expected, result, () -> "Expected YearConversions.toString to produce \"" + expected + "\"");
    }

    @ParameterizedTest(name = "[{index}] expects {2}")
    @MethodSource("exceptionProvider")
    void toString_InvalidInput_ThrowsException(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toString(from, converter), () -> "Expected exception " + expectedException.getSimpleName() + " for input: " + from);
    }
}