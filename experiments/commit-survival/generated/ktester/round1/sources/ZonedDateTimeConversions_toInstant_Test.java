package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.*;
import java.util.Date;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toInstant_Test {

    /**
     * Mocked Converter – the method under test does not use it, but it must be supplied.
     */
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh mock before each test.
        mockConverter = mock(Converter.class);
    }

    /**
     * Provides all successful conversion cases.
     */
    Stream<Arguments> validInstantProvider() {
        return Stream.of(// 1. UTC ZonedDateTime
        Arguments.of("UTC ZonedDateTime", ZonedDateTime.parse("2023-03-15T10:15:30Z"), null, Instant.parse("2023-03-15T10:15:30Z")), // 2. America/New_York (UTC‑4 at the given date)
        Arguments.of("America/New_York conversion", ZonedDateTime.of(2023, 3, 15, 5, 15, 30, 0, ZoneId.of("America/New_York")), mockConverter, Instant.parse("2023-03-15T09:15:30Z")), // 3. Extreme past instant (minimum representable)
        Arguments.of("Extreme past instant", ZonedDateTime.ofInstant(Instant.parse("-999999999-01-01T00:00:00Z"), ZoneId.of("UTC")), null, Instant.parse("-999999999-01-01T00:00:00Z")), // 4. Extreme future instant (maximum representable)
        Arguments.of("Extreme future instant", ZonedDateTime.ofInstant(Instant.parse("+1000000000-12-31T23:59:59.999999999Z"), ZoneId.of("UTC")), null, Instant.parse("+1000000000-12-31T23:59:59.999999999Z")), // 5. Maximum positive offset (+14:00) – Kiritimati
        Arguments.of("Maximum positive offset (+14:00)", ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("Pacific/Kiritimati")), null, Instant.parse("2022-12-31T22:00:00Z")), // 6. Maximum negative offset (‑12:00)
        Arguments.of("Maximum negative offset (‑12:00)", ZonedDateTime.of(2023, 1, 2, 0, 0, 0, 0, ZoneOffset.of("-12:00")), null, Instant.parse("2023-01-02T12:00:00Z")), // 7. Nanosecond precision preserved
        Arguments.of("Nanosecond precision", ZonedDateTime.of(2023, 3, 15, 10, 15, 30, 123_456_789, ZoneOffset.UTC), null, Instant.ofEpochSecond(1678878930L, 123_456_789L)), // 8. Converter argument ignored (Europe/Paris in May = UTC+2)
        Arguments.of("Converter argument ignored", ZonedDateTime.of(2023, 5, 10, 8, 30, 0, 0, ZoneId.of("Europe/Paris")), mockConverter, Instant.parse("2023-05-10T06:30:00Z")));
    }

    /**
     * Provides all cases that must result in an exception.
     */
    Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null source object – leads to NullPointerException when .toInstant() is invoked.
        Arguments.of("Null source object", null, null, NullPointerException.class), // Wrong type – ClassCastException from the cast to ZonedDateTime.
        Arguments.of("Non‑ZonedDateTime source", new Date(), null, ClassCastException.class));
    }

    @Test
    void toInstant_WithValidZonedDateTime_ReturnsCorrectInstant() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 123_456_789, ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();
        // WHEN
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, mockConverter);
        // THEN
        assertEquals(expected, actual, "The Instant returned should match the ZonedDateTime's instant");
    }

    @Test
    void toInstant_WithNonZonedDateTime_ThrowsClassCastException() {
        // GIVEN
        // any object that is not a ZonedDateTime
        Object notZoned = LocalDate.now();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toInstant(notZoned, mockConverter), "A non‑ZonedDateTime argument should cause a ClassCastException");
    }

    /**
     * Successful conversions – the expected {@link Instant} is compared
     * with the actual result.  The {@code converter} argument is either
     * {@code null} or the mocked instance to demonstrate that it is ignored.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("validInstantProvider")
    void toInstant_ValidConversions(String description, ZonedDateTime from, Converter converter, Instant expected) {
        // WHEN
        Instant actual = ZonedDateTimeConversions.toInstant(from, converter);
        // THEN
        assertEquals(expected, actual, () -> "Failed conversion for case: " + description);
    }

    /**
     * Scenarios that must throw an exception (null source or wrong type).
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionProvider")
    void toInstant_ExceptionCases(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toInstant(from, converter), () -> "Expected exception not thrown for case: " + description);
    }
}