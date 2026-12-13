package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toDouble_Test {

    /**
     * A real {@link Converter} instance used for the delegation test.
     */
    private static Converter converter;

    /**
     * A real {@link Converter} instance used for the null‑input test.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter is only needed for the null‑input test where we do not mock
        // the static {@code InstantConversions} method.
        // ConverterOptions is abstract, so we create an anonymous subclass.
        realConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none for this test).
        converter = null;
    }

    /**
     * Supplies the valid conversion test data.
     *
     * <p>Each {@link Arguments} consists of:
     * <ol>
     *   <li>The {@code ZonedDateTime} to convert.</li>
     *   <li>The double value that the mocked {@code InstantConversions.toDouble}
     *       should return.</li>
     *   <li>A human‑readable description for the test case.</li>
     * </ol>
     */
    private static Stream<Arguments> provideValidConversions() {
        return Stream.of(// UTC zone – simple epoch‑seconds value.
        Arguments.of(ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC")), 1684138245.0, "Converts a valid UTC ZonedDateTime to an Instant and then to double using the supplied Converter; the mock Converter returns the epoch seconds as double."), // Non‑UTC zone – New York (UTC‑5) with nanosecond component.
        Arguments.of(ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 999_999_999, ZoneId.of("America/New_York")), 1704067199.9999999, "Ensures that a ZonedDateTime with a non‑UTC zone is correctly converted to its Instant representation before being passed to the Converter."));
    }

    @Test
    void toDouble_delegatesToInstantConversions() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneOffset.UTC);
        // WHEN
        double actual = ZonedDateTimeConversions.toDouble(zdt, converter);
        // THEN
        double expected = InstantConversions.toDouble(zdt.toInstant(), converter);
        assertEquals(expected, actual, 0.0, "ZonedDateTimeConversions.toDouble should delegate to InstantConversions.toDouble");
    }

    @Test
    void toDouble_invalidSourceType_throwsClassCastException() {
        // GIVEN
        // any non‑ZonedDateTime type
        Object notAZonedDateTime = java.time.LocalDate.now();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toDouble(notAZonedDateTime, realConverter), "Passing a non‑ZonedDateTime should result in a ClassCastException.");
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the *valid* conversion scenarios.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideValidConversions")
    void toDouble_validConversions(ZonedDateTime from, double expected, String description) {
        // Arrange – a mock Converter (its behaviour is irrelevant because we mock the
        // static InstantConversions method that receives it).
        Converter mockConverter = Mockito.mock(Converter.class);
        // Mock the static delegation method.
        try (MockedStatic<InstantConversions> mocked = Mockito.mockStatic(InstantConversions.class)) {
            mocked.when(() -> InstantConversions.toDouble(from.toInstant(), mockConverter)).thenReturn(expected);
            // Act
            double actual = ZonedDateTimeConversions.toDouble(from, mockConverter);
            // Assert
            assertEquals(expected, actual, 0.0, description);
        }
    }

    /* --------------------------------------------------------------
     *  Test for a null source object.
     * -------------------------------------------------------------- */
    @Test
    void toDouble_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toDouble(nullSource, realConverter), "When the source object is null the method attempts to call toInstant() on a null ZonedDateTime and should throw NullPointerException.");
    }
}
