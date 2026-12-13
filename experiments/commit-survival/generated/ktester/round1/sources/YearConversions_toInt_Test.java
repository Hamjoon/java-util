package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.time.Year;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class YearConversions_toInt_Test {

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter converter;

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A dummy Converter implementation – also not used.
     */
    private static Converter dummyConverter;

    /**
     * A Converter whose any method throws – used to verify that {@code toInt} never touches it.
     */
    private static Converter throwingConverter;

    /**
     * No global resources to initialise.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // harmless mock
        dummyConverter = mock(Converter.class);
        // any interaction with this mock will throw – helps to ensure the method never calls it
        throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
    }

    /**
     * Supplies the test data defined in the JSON document.
     */
    private static Stream<Arguments> toIntProvider() {
        return Stream.of(// Standard case
        Arguments.of(Year.of(2023), null, 2023, null), // Boundary cases (minimum and maximum supported Year values)
        Arguments.of(Year.of(-999_999_999), null, -999_999_999, null), Arguments.of(Year.of(999_999_999), null, 999_999_999, null), // Null input – should cause NPE
        Arguments.of(null, null, null, NullPointerException.class), // Invalid type – should cause ClassCastException
        Arguments.of(Integer.valueOf(2023), null, null, ClassCastException.class), // Parse case – Year.parse creates a Year from a string
        Arguments.of(Year.parse("2025"), null, 2025, null), // Small positive year
        Arguments.of(Year.of(1), null, 1, null), // Small negative year
        Arguments.of(Year.of(-1), null, -1, null), // Non‑null (dummy) converter – method must ignore it
        Arguments.of(Year.of(2022), dummyConverter, 2022, null), // Converter that throws if used – method must not invoke it
        Arguments.of(Year.of(2024), throwingConverter, 2024, null));
    }

    /**
     * Verify that a valid {@link Year} instance is correctly converted to its
     * integer representation.
     */
    @Test
    void toInt_givenYear_returnsYearValue() {
        // given
        Year year = Year.of(2023);
        // when
        int result = YearConversions.toInt(year, mockConverter);
        // then
        assertEquals(2023, result, "The integer value should match the Year value");
    }

    /**
     * Verify that passing {@code null} as the source object results in a
     * {@link NullPointerException}. The method directly casts the argument,
     * so the NPE is thrown by the JVM.
     */
    @Test
    void toInt_givenNull_throwsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> YearConversions.toInt(from, mockConverter), "A null source should cause NullPointerException");
    }

    /**
     * Verify that passing an object of an incompatible type results in a
     * {@link ClassCastException}. The method expects a {@link Year}.
     */
    @Test
    void toInt_givenNonYearObject_throwsClassCastException() {
        // given
        // String is not a Year
        Object from = "2023";
        // when / then
        assertThrows(ClassCastException.class, () -> YearConversions.toInt(from, mockConverter), "An object that is not a Year should cause ClassCastException");
    }

    /**
     * Parameterized test that covers all JSON‑defined scenarios.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code from} object</li>
     *   <li>the {@code converter} instance (may be {@code null})</li>
     *   <li>the expected integer result (if no exception is expected)</li>
     *   <li>the expected exception class (or {@code null} when a value is expected)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: toInt({0}, converter) => {2} {3}")
    @MethodSource("toIntProvider")
    void toInt_variousScenarios(Object from, Converter converter, Integer expectedValue, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // When an exception is expected, verify that it is thrown.
            assertThrows(expectedException, () -> YearConversions.toInt(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
        } else {
            // Normal successful conversion.
            int result = YearConversions.toInt(from, converter);
            assertEquals(expectedValue.intValue(), result, () -> "Result should match expected value for input: " + from);
        }
    }
}