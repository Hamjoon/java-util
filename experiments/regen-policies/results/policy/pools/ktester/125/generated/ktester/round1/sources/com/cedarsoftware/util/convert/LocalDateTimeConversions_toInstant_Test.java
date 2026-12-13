package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toInstant_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; use an anonymous subclass for testing.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up.
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        // 1️⃣ ZonedDateTime with +02:00 offset
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneOffset.ofHours(2));
        Instant instantFromZdt = zdt.toInstant();
        // 2️⃣ OffsetDateTime with -05:00 offset
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneOffset.ofHours(-5));
        Instant instantFromOdt = odt.toInstant();
        // 3️⃣ LocalDateTime interpreted as UTC via a custom Converter stub
        LocalDateTime ldtUtc = LocalDateTime.of(2023, 5, 10, 15, 30);
        Instant instantFromLdtUtc = ldtUtc.atZone(ZoneOffset.UTC).toInstant();
        // 4️⃣ java.util.Date
        Date date = new Date(1_683_718_200_000L);
        Instant instantFromDate = date.toInstant();
        // 5️⃣ java.sql.Timestamp
        Timestamp ts = Timestamp.valueOf("2023-05-10 15:30:00");
        Instant instantFromTs = ts.toInstant();
        // 6️⃣ Calendar (UTC)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_683_718_200_000L);
        Instant instantFromCal = Instant.ofEpochMilli(1_683_718_200_000L);
        // 7️⃣ Long epoch‑millis
        Long epochMillis = 1_683_718_200_000L;
        Instant instantFromLong = Instant.ofEpochMilli(epochMillis);
        // 8️⃣ ISO‑8601 string
        String isoString = "2023-05-10T15:30:00Z";
        Instant instantFromString = Instant.parse(isoString);
        // Mock converter that returns ZoneOffset.UTC for a LocalDateTime request
        Converter utcConverter = mock(Converter.class);
        when(utcConverter.convert(eq(ldtUtc), eq(ZoneId.class))).thenReturn(ZoneOffset.UTC);
        return Stream.of(Arguments.of(zdt, null, instantFromZdt, "Convert a ZonedDateTime with +02:00 offset to Instant; should match ZonedDateTime.toInstant()"), Arguments.of(odt, null, instantFromOdt, "Convert an OffsetDateTime with -05:00 offset to Instant; verifies handling of OffsetDateTime."), Arguments.of(ldtUtc, utcConverter, instantFromLdtUtc, "Convert a LocalDateTime using a Converter that supplies ZoneOffset.UTC; ensures LocalDateTime is interpreted in UTC."), Arguments.of(date, null, instantFromDate, "Convert a java.util.Date to Instant; should match Date.toInstant()."), Arguments.of(ts, null, instantFromTs, "Convert a java.sql.Timestamp to Instant; verifies handling of Timestamp."), Arguments.of(cal, null, instantFromCal, "Convert a java.util.Calendar (UTC) to Instant."), Arguments.of(epochMillis, null, instantFromLong, "Convert a Long representing epoch milliseconds to Instant."), Arguments.of(isoString, null, instantFromString, "Convert an ISO‑8601 string to Instant."));
    }

    @Test
    void toInstant_fromZonedDateTime_returnsSameInstant() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 30, 45, 123_456_789, ZoneId.of("Europe/Paris"));
        Instant expected = zdt.toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(zdt, converter);
        assertEquals(expected, actual, "Instant derived from ZonedDateTime should match");
    }

    @Test
    void toInstant_fromOffsetDateTime_returnsSameInstant() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        Instant expected = odt.toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(odt, converter);
        assertEquals(expected, actual, "Instant derived from OffsetDateTime should match");
    }

    @Test
    void toInstant_fromDate_returnsSameInstant() {
        // 2022‑01‑01T00:00:00Z
        Date date = new Date(1_640_995_200_000L);
        Instant expected = date.toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(date, converter);
        assertEquals(expected, actual, "Instant derived from java.util.Date should match");
    }

    @Test
    void toInstant_fromTimestamp_returnsSameInstant() {
        Timestamp ts = Timestamp.valueOf("2021-07-15 10:20:30.123456789");
        Instant expected = ts.toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(ts, converter);
        assertEquals(expected, actual, "Instant derived from java.sql.Timestamp should match");
    }

    @Test
    void toInstant_fromLocalDateTime_usesSystemDefaultZone() {
        // LocalDateTime has no zone – the conversion falls back to the JVM default zone.
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 6, 15, 0);
        ZoneId defaultZone = ZoneId.systemDefault();
        Instant expected = ldt.atZone(defaultZone).toInstant();
        Instant actual = LocalDateTimeConversions.toInstant(ldt, converter);
        assertEquals(expected, actual, "Instant derived from LocalDateTime should use system default zone");
    }

    @Test
    void toInstant_fromNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toInstant(null, converter), "Passing null should result in a NullPointerException");
    }

    /**
     * Parameterised test that covers the remaining “valid conversion” cases described
     * in the JSON test matrix.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toInstant_validConversions(Object from, Converter providedConverter, Instant expected, String description) {
        Instant actual = LocalDateTimeConversions.toInstant(from, providedConverter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toInstant_LocalDateTimeWithNullConverter_throwsNullPointerException() {
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30);
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toInstant(ldt, null), "LocalDateTime with a null Converter should throw NullPointerException");
    }

    @Test
    void toInstant_unsupportedBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toInstant(Boolean.TRUE, converter), "Boolean input should cause IllegalArgumentException");
    }

    @Test
    void toInstant_unsupportedObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toInstant(new Object(), converter), "Arbitrary Object input should cause IllegalArgumentException");
    }

    @Test
    void toInstant_invalidStringFormat_throwsDateTimeParseException() {
        String badString = "2023/05/10 15:30:00";
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toInstant(badString, converter), "Malformed date‑time string should cause DateTimeParseException");
    }

    @Test
    void toInstant_nonDateString_throwsDateTimeParseException() {
        String nonsense = "not-a-date";
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toInstant(nonsense, converter), "Non‑date string should cause DateTimeParseException");
    }

    @Test
    void toInstant_LocalDateTimeMissingZone_throwsIllegalArgumentException() {
        // Mock converter that returns null for a ZoneId request
        Converter nullZoneConverter = mock(Converter.class);
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30);
        when(nullZoneConverter.convert(eq(ldt), eq(ZoneId.class))).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toInstant(ldt, nullZoneConverter), "When Converter returns null for ZoneId, method should throw IllegalArgumentException");
    }

    @Test
    void toInstant_LocalDateTimeWrongConverterReturnType_throwsClassCastException() {
        // Mock converter that returns a String instead of a ZoneId
        Converter wrongTypeConverter = mock(Converter.class);
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30);
        // Force a wrong type via an unchecked cast
        when(wrongTypeConverter.convert(eq(ldt), eq(ZoneId.class))).thenReturn((ZoneId) (Object) "UTC");
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toInstant(ldt, wrongTypeConverter), "When Converter returns non‑ZoneId, a ClassCastException should be thrown");
    }

    @Test
    void toInstant_numericOverflow_throwsDateTimeException() {
        // Value larger than Long.MAX_VALUE (epoch‑millis)
        BigInteger tooBig = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);
        assertThrows(DateTimeException.class, () -> LocalDateTimeConversions.toInstant(tooBig, converter), "Epoch‑millis exceeding Long.MAX_VALUE should cause DateTimeException");
    }
}
