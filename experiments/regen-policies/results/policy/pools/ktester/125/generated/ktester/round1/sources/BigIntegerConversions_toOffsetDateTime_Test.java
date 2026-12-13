package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import org.mockito.Mockito;
import java.time.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toOffsetDateTime_Test {

    /**
     * Shared Converter used by all tests.
     */
    private static Converter converter;

    /**
     * Shared real Converter used by most tests.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract, so we create a mock instance for the purpose of the tests.
        // The mock provides a concrete object that satisfies the constructor requirement without
        // influencing the conversion logic (the Converter does not depend on any specific
        // behaviour of the options for the methods exercised in these tests).
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        converter = new Converter(options);
        realConverter = new Converter(options);
    }

    @Test
    void toOffsetDateTime_givenZonedDateTime_returnsEquivalentOffsetDateTime() {
        // GIVEN
        ZonedDateTime zoned = ZonedDateTime.of(2023, 3, 25, 12, 30, 45, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expected = zoned.toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(zoned, realConverter);
        // THEN
        assertNotNull(actual, "Result should not be null");
        assertEquals(expected, actual, "OffsetDateTime should match the conversion of the supplied ZonedDateTime");
    }

    @Test
    void toOffsetDateTime_givenOffsetDateTime_returnsSameInstance() {
        // GIVEN
        OffsetDateTime offset = OffsetDateTime.of(2022, 11, 5, 8, 15, 0, 0, ZoneOffset.UTC);
        // WHEN
        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(offset, realConverter);
        // THEN
        assertNotNull(actual, "Result should not be null");
        assertEquals(offset, actual, "OffsetDateTime should be unchanged when already an OffsetDateTime");
    }

    @Test
    void toOffsetDateTime_givenBigIntegerEpochSeconds_returnsCorrectOffsetDateTime() {
        // GIVEN
        // 2021‑01‑01T00:00:00Z expressed as epoch seconds
        BigInteger epochSeconds = BigInteger.valueOf(1609459200L);
        // The conversion chain ends up using the system default zone; we normalise the expectation accordingly.
        ZonedDateTime zoned = ZonedDateTime.ofInstant(java.time.Instant.ofEpochSecond(epochSeconds.longValue()), ZoneId.systemDefault());
        OffsetDateTime expected = zoned.toOffsetDateTime();
        // WHEN
        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(epochSeconds, converter);
        // THEN
        assertNotNull(actual, "Result should not be null");
        assertEquals(expected, actual, "OffsetDateTime should represent the epoch seconds supplied as BigInteger");
    }

    @Test
    void toOffsetDateTime_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(source, converter);
        // THEN
        assertNull(result, "Converting null should yield null");
    }

    /**
     * GIVEN a {@code null} source object,
     * WHEN it is passed to {@code toOffsetDateTime},
     * THEN a {@link NullPointerException} is expected because the internal {@code toZonedDateTime}
     * cannot operate on {@code null}.
     *
     * A mocked {@link Converter} is used to emphasise that the exception originates from the
     * conversion logic, not from a real Converter implementation.
     */
    @Test
    void toOffsetDateTime_givenNullFrom_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        Converter mockConverter = Mockito.mock(Converter.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigIntegerConversions.toOffsetDateTime(source, mockConverter), "Converting a null source should throw NullPointerException");
    }
}
