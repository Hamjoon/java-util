package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toInt_Test {

    @Mock
    private Converter // Converter is required by the method signature but not used
    mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never interacts with the Converter
        verifyNoInteractions(mockConverter);
    }

    /**
     * Provides a stream of arguments representing the various test scenarios
     * described in the JSON test case list.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the {@code from} object to pass to {@code toInt}</li>
     *   <li>a {@link Converter} instance (may be {@code null})</li>
     *   <li>the expected outcome – either an {@code Integer} result or a
     *       {@link Class} representing the expected exception type</li>
     * </ul>
     * </p>
     */
    static Stream<Arguments> provideToIntCases() {
        // A Converter that would throw if any method were invoked.
        // The method under test never calls it, so no exception will be raised.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter method should not be called");
        });
        return Stream.of(// Valid Year instances
        Arguments.of(Year.of(2020), null, 2020), Arguments.of(Year.of(1999), mock(Converter.class), 1999), Arguments.of(Year.of(-500), null, -500), Arguments.of(Year.of(0), null, 0), Arguments.of(Year.of(999_999_999), null, 999_999_999), Arguments.of(Year.of(-999_999_999), null, -999_999_999), Arguments.of(Year.of(2022), throwingConverter, 2022), // Exceptional cases
        Arguments.of(null, null, NullPointerException.class), Arguments.of(12345, null, ClassCastException.class), Arguments.of(new Object(), mock(Converter.class), ClassCastException.class));
    }

    @Test
    void toInt_returnsYearValue() {
        // GIVEN
        Year year = Year.of(2023);
        // WHEN
        int result = YearConversions.toInt(year, mockConverter);
        // THEN
        assertEquals(2023, result, "YearConversions.toInt should return the Year value");
    }

    @Test
    void toInt_throwsClassCastExceptionWhenNotYear() {
        // GIVEN
        Object notAYear = "2023";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> YearConversions.toInt(notAYear, mockConverter), "YearConversions.toInt should throw ClassCastException for non-Year input");
    }

    @Test
    void toInt_throwsNullPointerExceptionWhenNull() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> YearConversions.toInt(nullObj, mockConverter), "YearConversions.toInt should throw NullPointerException when source is null");
    }

    @ParameterizedTest(name = "[{index}] toInt({0}, {1}) ⇒ {2}")
    @MethodSource("provideToIntCases")
    void toInt_parameterisedScenarios(Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, () -> YearConversions.toInt(from, converter), () -> "Expected " + exceptionClass.getSimpleName() + " for input: " + from);
        } else {
            // Expected a successful conversion to int
            int actual = YearConversions.toInt(from, converter);
            assertEquals(expected, actual, () -> "Expected integer value " + expected + " but got " + actual);
        }
    }
}
