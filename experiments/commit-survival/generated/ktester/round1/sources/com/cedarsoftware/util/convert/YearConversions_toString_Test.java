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
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class YearConversions_toString_Test {

    /**
     * The mock Converter is not used by the method under test, but it is required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A sample Year instance used in the happy‑path test.
     */
    private Year sampleYear;

    /* --------------------------------------------------------------------- */
//     private static class MockConverter implements Converter {

        // No behaviour needed; the implementation is never called by YearConversions.toString.
//         @Override
//         public Object convert(Object src, Class<?> target) {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a deterministic Year instance before each test.
        sampleYear = Year.of(2023);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        sampleYear = null;
    }

    /**
     * Provider for all *valid* Year conversion cases.
     */
    private static Stream<Arguments> validYearProvider() {
        // a non‑null converter that does nothing (Mockito mock)
        Converter dummyConverter = Mockito.mock(Converter.class);
        return Stream.of(// group: Valid Year conversion
        Arguments.of(Year.of(2023), null, "2023", "When a valid Year instance is provided, toString should return the ISO‑8601 representation of the year regardless of the converter being null."), Arguments.of(Year.of(-5), dummyConverter, "-0005", "Year supports negative values (proleptic year). The method must forward the Year object's toString result unchanged."), Arguments.of(Year.of(0), dummyConverter, "0000", "Edge case: year zero should be formatted as \"0000\"."), // group: Extreme Year values
        Arguments.of(Year.of(Year.MAX_VALUE), null, "999999999", "Maximum supported ISO‑8601 year should be formatted without padding beyond 9 digits."), Arguments.of(Year.of(Year.MIN_VALUE), dummyConverter, "-999999999", "Minimum supported ISO‑8601 (proleptic) year should be formatted with a leading minus sign."), // group: Year values beyond four digits
        Arguments.of(Year.of(10000), null, "10000", "Positive year with more than four digits is returned as‑is, no zero‑padding required."), Arguments.of(Year.of(-10000), dummyConverter, "-10000", "Negative year with more than four digits retains the minus sign and full magnitude."));
    }

    /**
     * Provider for all *invalid* source object cases (null or non‑Year).
     */
    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(// group: Null or incompatible source object
        Arguments.of(null, null, NullPointerException.class, "Casting null to Year succeeds (result is null) but invoking toString on null throws NPE."), Arguments.of("2023", null, ClassCastException.class, "If the source object is not a Year (e.g., a String), the explicit cast triggers a ClassCastException."), Arguments.of(12345, Mockito.mock(Converter.class), ClassCastException.class, "Non‑Year numeric types also cause a ClassCastException."));
    }

    /**
     * Verify that the {@code toString(Object, Converter)} method correctly returns the
     * string representation of a {@link Year} instance.
     */
    @Test
    void toString_returnsYearString() {
        // given a valid Year object
        Object from = sampleYear;
        // when
        String result = YearConversions.toString(from, mockConverter);
        // then
        assertEquals(sampleYear.toString(), result, "The string returned by YearConversions.toString should match Year.toString()");
    }

    /**
     * Verify that passing {@code null} as the source object results in a {@link NullPointerException},
     * because the implementation casts to {@link Year} and then invokes {@code toString()} on it.
     */
    @Test
    void toString_nullSource_throwsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> YearConversions.toString(from, mockConverter), "Calling toString with a null source should throw NullPointerException");
    }

    /**
     * Verify that passing an object that is not a {@link Year} causes a {@link ClassCastException}.
     */
    @Test
    void toString_invalidSource_throwsClassCastException() {
        // given a non‑Year source
        Object from = "2023";
        // when / then
        assertThrows(ClassCastException.class, () -> YearConversions.toString(from, mockConverter), "Calling toString with a non-Year source should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validYearProvider")
    void toString_validYearConversions(Year from, Converter converter, String expected, String description) {
        // The method under test ignores the converter, so we can safely pass null or a mock.
        String result = YearConversions.toString(from, converter);
        assertEquals(expected, result, () -> "Unexpected string for Year " + from + ". " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidSourceProvider")
    void toString_invalidSources(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> YearConversions.toString(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from + ". " + description);
    }

    /**
     * Test that a Converter with side‑effects is never invoked.
     */
    @Test
    void toString_converterSideEffectsAreIgnored() {
        // given: a Converter that throws if its convert method is called
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("Should not be called")).when(throwingConverter).convert(Mockito.any(), Mockito.any());
        Year from = Year.of(2022);
        // when
        String result = YearConversions.toString(from, throwingConverter);
        // then
        assertEquals("2022", result, "YearConversions.toString must ignore the provided Converter and return Year.toString() unchanged.");
    }
}