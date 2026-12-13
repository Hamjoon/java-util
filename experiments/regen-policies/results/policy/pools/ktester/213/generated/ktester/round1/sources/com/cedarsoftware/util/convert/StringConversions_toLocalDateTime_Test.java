package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalDateTime_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} used by the happy‑path tests.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library provides a no‑arg constructor that creates a Converter with default options.
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to release; method provided for symmetry.
        defaultConverter = null;
    }

    @Test
    void toLocalDateTime_fromZonedDateTime_returnsLocalDateTime() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneId.of("Europe/Paris"));
        LocalDateTime expected = source.toLocalDateTime();
        // WHEN
        LocalDateTime actual = StringConversions.toLocalDateTime(source, defaultConverter);
        // THEN
        assertEquals(expected, actual, "Conversion from ZonedDateTime should yield its LocalDateTime component");
    }

    @Test
    void toLocalDateTime_fromIsoString_returnsLocalDateTime() {
        // GIVEN
        String isoString = "2023-08-15T12:34:56+02:00[Europe/Paris]";
        ZonedDateTime parsed = ZonedDateTime.parse(isoString);
        LocalDateTime expected = parsed.toLocalDateTime();
        // WHEN
        LocalDateTime actual = StringConversions.toLocalDateTime(isoString, defaultConverter);
        // THEN
        assertEquals(expected, actual, "Conversion from an ISO‑8601 string with zone should produce the correct LocalDateTime");
    }

    @Test
    void toLocalDateTime_nullInput_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDateTime actual = StringConversions.toLocalDateTime(source, defaultConverter);
        // THEN
        assertNull(actual, "Null source should result in a null LocalDateTime");
    }

    @Test
    void toLocalDateTime_invalidString_throwsDateTimeParseException() {
        // GIVEN
        String badString = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toLocalDateTime(badString, defaultConverter), "An unparsable string should propagate DateTimeParseException");
    }

    /**
     * When the supplied {@link Converter} cannot convert the input value,
     * {@code toZonedDateTime} returns {@code null}, and consequently this method
     * must also return {@code null}.
     */
    @Test
    void toLocalDateTime_converterReturnsNull_propagatesNull(@Mock Converter nullReturningConverter) {
        // GIVEN: a mock converter that always returns null for any conversion request
        doReturn(null).when(nullReturningConverter).convert(any(), any());
        String unconvertible = "unconvertible";
        // WHEN
        LocalDateTime actual = StringConversions.toLocalDateTime(unconvertible, nullReturningConverter);
        // THEN
        assertNull(actual, "If the Converter cannot produce a ZonedDateTime, the result should be null");
    }

    /**
     * Passing a {@code null} {@link Converter} should result in a
     * {@link NullPointerException} bubbling up from the internal call to
     * {@code toZonedDateTime}.
     */
    @Test
    void toLocalDateTime_nullConverter_throwsNullPointerException() {
        // GIVEN
        String isoString = "2020-01-01T12:00:00Z";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toLocalDateTime(isoString, null), "A null Converter argument must cause a NullPointerException");
    }

    /**
     * Supplying a string that does not conform to any recognised date‑time format
     * must cause {@link DateTimeParseException} to propagate.
     */
    @Test
    void toLocalDateTime_invalidStringFormat_throwsDateTimeParseException() {
        // GIVEN
        String badString = "not-a-date-time";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toLocalDateTime(badString, defaultConverter), "An unparsable string should trigger DateTimeParseException");
    }

    /**
     * Providing a source type that {@code toZonedDateTime} does not know how to handle
     * (e.g., {@link Integer}) must result in {@link IllegalArgumentException}.
     */
    @Test
    void toLocalDateTime_unsupportedSourceType_throwsIllegalArgumentException() {
        // GIVEN
        Integer unsupported = 12345;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toLocalDateTime(unsupported, defaultConverter), "Unsupported source types should cause IllegalArgumentException");
    }

    /**
     * If the supplied {@link Converter} throws a runtime exception during conversion,
     * the exception must propagate unchanged.
     */
    @Test
    void toLocalDateTime_converterThrowsRuntimeException_propagatesException(@Mock Converter throwingConverter) {
        // GIVEN: a mock converter that throws a RuntimeException for any conversion attempt
        RuntimeException runtimeEx = new RuntimeException("Converter failure");
        doThrow(runtimeEx).when(throwingConverter).convert(any(), any());
        String isoString = "2020-01-01T12:00:00Z";
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toLocalDateTime(isoString, throwingConverter), "RuntimeException from the Converter must propagate");
        assertSame(runtimeEx, ex, "The original RuntimeException should be re‑thrown");
    }
}