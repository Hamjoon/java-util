package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Calendar;
import java.util.TimeZone;
import java.sql.Timestamp;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toOffsetDateTime_Test {

    @Mock
    private Converter mockConverter;   // a dummy Converter – its behaviour is not exercised here

    /**
     * Common ZonedDateTime used by the tests.
     */
    private static final ZonedDateTime SAMPLE_ZDT =
            ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneOffset.ofHoursMinutes(2, 30));

    /**
     * The expected OffsetDateTime derived from {@link #SAMPLE_ZDT}.
     */
    private static final OffsetDateTime EXPECTED_ODT = SAMPLE_ZDT.toOffsetDateTime();

    /**
     * Original default time‑zone – restored after the suite finishes.
     */
    private static TimeZone originalDefaultZone;

    @BeforeAll
    static void beforeAll() {
        // Fix the default zone to UTC for deterministic expectations.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void afterAll() {
        // Restore the original default zone.
        TimeZone.setDefault(originalDefaultZone);
    }

    private static Stream<Arguments> validConversionProvider() {
        // 1. java.util.Date (epoch)
        Date epochDate = new Date(0L);
        OffsetDateTime epochOdt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault());

        // 2. java.time.Instant
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        OffsetDateTime instantOdt = OffsetDateTime.ofInstant(instant, ZoneId.systemDefault());

        // 3. java.time.LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        ZoneOffset ldtOffset = ZoneId.systemDefault().getRules().getOffset(ldt);
        OffsetDateTime ldtOdt = OffsetDateTime.of(ldt, ldtOffset);

        // 4. java.time.ZonedDateTime with explicit offset +02:00
        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 10, 8, 30, 0, 0, ZoneOffset.ofHours(2));
        OffsetDateTime zdtOdt = zdt.toOffsetDateTime();

        // 5. java.sql.Timestamp
        Timestamp ts = new Timestamp(Instant.parse("2020-01-01T00:00:00Z").toEpochMilli());
        OffsetDateTime tsOdt = OffsetDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault());

        // 6. java.util.Calendar (America/New_York) set to a known instant
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        Instant calInstant = Instant.parse("2022-06-01T12:00:00Z");
        cal.setTimeInMillis(calInstant.toEpochMilli());
        OffsetDateTime calOdt = OffsetDateTime.ofInstant(calInstant, ZoneId.of("America/New_York"));

        return Stream.of(
                Arguments.of("Convert java.util.Date (epoch) to OffsetDateTime", epochDate, epochOdt),
                Arguments.of("Convert Instant to OffsetDateTime", instant, instantOdt),
                Arguments.of("Convert LocalDateTime to OffsetDateTime using system default offset", ldt, ldtOdt),
                Arguments.of("Convert ZonedDateTime with explicit offset to OffsetDateTime", zdt, zdtOdt),
                Arguments.of("Convert java.sql.Timestamp to OffsetDateTime", ts, tsOdt),
                Arguments.of("Convert Calendar (America/New_York) to OffsetDateTime", cal, calOdt)
        );
    }

    /**
     * Verifies that a non‑null source object is correctly delegated to
     * {@code NumberConversions.toZonedDateTime} and that the resulting
     * {@link OffsetDateTime} matches the one produced by the underlying
     * {@link ZonedDateTime}.
     */
    @Test
    void toOffsetDateTime_delegatesToToZonedDateTime_andConvertsResult() {
        // Arrange – mock the static method to return a known ZonedDateTime.
        try (MockedStatic<NumberConversions> mocked = mockStatic(NumberConversions.class)) {
            mocked.when(() -> NumberConversions.toZonedDateTime(any(), any()))
                  .thenReturn(SAMPLE_ZDT);

            Object dummySource = new Object();

            // Act
            OffsetDateTime result = NumberConversions.toOffsetDateTime(dummySource, mockConverter);

            // Assert
            assertNotNull(result, "Result should not be null for a non‑null conversion");
            assertEquals(EXPECTED_ODT, result, "OffsetDateTime should be derived from the mocked ZonedDateTime");

            // Verify that the static method was called exactly once with the supplied arguments.
            mocked.verify(() -> NumberConversions.toZonedDateTime(eq(dummySource), eq(mockConverter)), times(1));
        }
    }

    /**
     * Ensures that a {@code null} source value results in a {@code null}
     * {@link OffsetDateTime}.  The static conversion method is stubbed to return
     * {@code null}, mimicking the behaviour of the real implementation.
     */
    @Test
    void toOffsetDateTime_nullSource_returnsNull() {
        try (MockedStatic<NumberConversions> mocked = mockStatic(NumberConversions.class)) {
            mocked.when(() -> NumberConversions.toZonedDateTime(isNull(), any()))
                  .thenReturn(null);

            // Act
            OffsetDateTime result = NumberConversions.toOffsetDateTime(null, mockConverter);

            // Assert
            assertNull(result, "Result should be null when the source object is null");
            mocked.verify(() -> NumberConversions.toZonedDateTime(isNull(), eq(mockConverter)), times(1));
        }
    }

    /* -------------------------------------------------------------
     *  Parameterised happy‑path tests – real conversion logic.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toOffsetDateTime_validConversions(String description, Object source, OffsetDateTime expected) {
        // Act
        OffsetDateTime result = NumberConversions.toOffsetDateTime(source, null);
        // Assert
        assertNotNull(result, description + " – result must not be null");
        assertEquals(expected, result, description + " – unexpected OffsetDateTime");
    }

    /* -------------------------------------------------------------
     *  Error handling tests.
     * ------------------------------------------------------------- */
    @Test
    void toOffsetDateTime_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> NumberConversions.toOffsetDateTime(null, null),
                "Passing a null 'from' argument should throw NullPointerException");
    }

    @Test
    void toOffsetDateTime_unsupportedObject_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class,
                () -> NumberConversions.toOffsetDateTime(unsupported, null),
                "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toOffsetDateTime_malformedString_throwsIllegalArgumentException() {
        String badString = "not-a-date-time";
        assertThrows(IllegalArgumentException.class,
                () -> NumberConversions.toOffsetDateTime(badString, null),
                "Malformed date‑time string should cause IllegalArgumentException");
    }

    @Test
    void toOffsetDateTime_localDateOnly_throwsIllegalArgumentException() {
        LocalDate localDate = LocalDate.of(2023, 1, 1);
        assertThrows(IllegalArgumentException.class,
                () -> NumberConversions.toOffsetDateTime(localDate, null),
                "LocalDate (date‑only) should cause IllegalArgumentException");
    }

    @Test
    void toOffsetDateTime_sqlDateOnly_throwsIllegalArgumentException() {
        java.sql.Date sqlDate = new java.sql.Date(Instant.parse("2023-01-01T00:00:00Z").toEpochMilli());
        assertThrows(IllegalArgumentException.class,
                () -> NumberConversions.toOffsetDateTime(sqlDate, null),
                "java.sql.Date (date‑only) should cause IllegalArgumentException");
    }
}