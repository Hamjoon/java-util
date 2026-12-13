package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toOffsetDateTime_Test {

    private static Converter converter;

    private static TimeZone originalDefaultZone;

//     private static final java.util.List<Arguments> argumentsArray = new java.util.ArrayList<>();

    @BeforeAll
    static void setupBeforeAll() {
        // Converter has a no‑arg constructor that creates a default options instance.
        // <-- initialise the converter
//         converter = new Converter();
        originalDefaultZone = TimeZone.getDefault();
    }

    @AfterEach
    void resetDefaultZone() {
        TimeZone.setDefault(originalDefaultZone);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        TimeZone.setDefault(originalDefaultZone);
    }

//     private static Stream<Arguments> provideTestCases() {
//         List<Arguments> args = new ArrayList<>();
//         // 1. ZonedDateTime instance
//         ZoneId paris = ZoneId.of("Europe/Paris");
//         ZonedDateTime zdtDirect = ZonedDateTime.of(2023, 3, 15, 10, 15, 30, 0, paris);
//         args.add(Arguments.of(zdtDirect, zdtDirect.toOffsetDateTime(), null, "ZonedDateTime instance"));
//         // 2. ISO string with offset and zone
//         String isoWithOffsetZone = "2023-03-15T10:15:30+02:00[Europe/Paris]";
//         ZonedDateTime zdtFromString1 = ZonedDateTime.parse(isoWithOffsetZone);
//         args.add(Arguments.of(isoWithOffsetZone, zdtFromString1.toOffsetDateTime(), null, "ISO string with offset and zone"));
//         // 3. ISO UTC string
//         String isoUtc = "2023-03-15T10:15:30Z";
//         ZonedDateTime zdtFromString2 = ZonedDateTime.parse(isoUtc);
//         args.add(Arguments.of(isoUtc, zdtFromString2.toOffsetDateTime(), null, "ISO UTC string"));
//         // 4. java.util.Date
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         Date date = Date.from(Instant.parse("2023-03-15T10:15:30Z"));
//         OffsetDateTime odFromDate = OffsetDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC);
//         args.add(Arguments.of(date, odFromDate, null, "java.util.Date"));
//         // 5. Calendar instance (America/New_York)
//         ZoneId newYork = ZoneId.of("America/New_York");
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.set(2023, Calendar.MARCH, 15, 10, 15, 30);
//         cal.set(Calendar.MILLISECOND, 0);
//         Instant calInstant = cal.toInstant();
//         ZoneOffset nyOffset = newYork.getRules().getOffset(calInstant);
//         OffsetDateTime odFromCal = OffsetDateTime.ofInstant(calInstant, nyOffset);
//         args.add(Arguments.of(cal, odFromCal, null, "Calendar instance"));
//         // 6. OffsetDateTime input (should be returned unchanged)
//         OffsetDateTime odInput = OffsetDateTime.of(2023, 5, 10, 14, 30, 45, 0, ZoneOffset.ofHoursMinutes(2, 30));
//         args.add(Arguments.of(odInput, odInput, null, "OffsetDateTime instance"));
//         // 7. Instant in UTC
//         Instant instantUtc = Instant.parse("2023-01-15T08:20:00Z");
//         OffsetDateTime odFromInstantUtc = OffsetDateTime.ofInstant(instantUtc, ZoneOffset.UTC);
//         args.add(Arguments.of(instantUtc, odFromInstantUtc, null, "Instant UTC"));
//         // 8. Instant in New York (default zone changed)
//         TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
//         Instant instantNy = Instant.parse("2023-01-15T12:00:00Z");
//         ZoneOffset nyOffset2 = newYork.getRules().getOffset(instantNy);
//         OffsetDateTime odFromInstantNy = OffsetDateTime.ofInstant(instantNy, nyOffset2);
//         args.add(Arguments.of(instantNy, odFromInstantNy, null, "Instant New York"));
//         // 9. LocalDateTime (treated as UTC)
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//         LocalDateTime ldt = LocalDateTime.of(2023, 7, 20, 16, 45, 30);
//         OffsetDateTime odFromLdt = OffsetDateTime.ofInstant(ldt.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
//         args.add(Arguments.of(ldt, odFromLdt, null, "LocalDateTime"));
//         // 10. LocalDate (treated as start of day UTC)
//         LocalDate ld = LocalDate.of(2023, 12, 31);
//         OffsetDateTime odFromLd = OffsetDateTime.ofInstant(ld.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
//         args.add(Arguments.of(ld, odFromLd, null, "LocalDate"));
//         // 11. ISO string without explicit offset (zone only)
//         String isoNoOffset = "2023-03-15T10:15:30[Europe/Paris]";
//         ZonedDateTime zdtNoOffset = ZonedDateTime.parse(isoNoOffset);
//         args.add(Arguments.of(isoNoOffset, zdtNoOffset.toOffsetDateTime(), null, "ISO string without offset"));
//         // 12. Date‑only string
//         String dateOnly = "2023-04-01";
//         LocalDate ldDateOnly = LocalDate.parse(dateOnly);
//         OffsetDateTime odDateOnly = OffsetDateTime.ofInstant(ldDateOnly.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
//         args.add(Arguments.of(dateOnly, odDateOnly, null, "Date‑only string"));
//         // 13. java.sql.Timestamp
//         Timestamp ts = Timestamp.from(Instant.parse("2023-06-01T09:30:00Z"));
//         OffsetDateTime odFromTs = OffsetDateTime.ofInstant(ts.toInstant(), ZoneOffset.UTC);
//         args.add(Arguments.of(ts, odFromTs, null, "Timestamp"));
//         // 14. YearMonth (first day of month at start of day UTC)
//         YearMonth ym = YearMonth.of(2023, 9);
//         LocalDate ymFirst = ym.atDay(1);
//         OffsetDateTime odFromYm = OffsetDateTime.ofInstant(ymFirst.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
//         args.add(Arguments.of(ym, odFromYm, null, "YearMonth"));
//         // 15. Unsupported type – expect DateTimeParseException from underlying conversion
//         Object unsupported = new Object();
//         args.add(Arguments.of(unsupported, null, DateTimeParseException.class, "Unsupported type"));
//         return args.stream();
//     }

//     private static void yield(Arguments args) {
//         argumentsArray.add(args);
//     }

    @Test
    void toOffsetDateTime_givenZonedDateTime_returnsEquivalentOffsetDateTime() {
        // GIVEN
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 123_456_789, ZoneId.of("Europe/Paris"));
        // WHEN – use the conversion method that knows how to handle ZonedDateTime directly
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(zoned, converter);
        // THEN
        assertNotNull(result, "Result should not be null for a non‑null ZonedDateTime");
        assertEquals(zoned.toOffsetDateTime(), result, "The OffsetDateTime should be exactly the one derived from the supplied ZonedDateTime");
    }

    @Test
    void toOffsetDateTime_givenNull_returnsNull() {
        // GIVEN
        Object nullInput = null;
        // WHEN – conversion of a null value should simply return null
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(nullInput, converter);
        // THEN
        assertNull(result, "Result must be null when the input object is null");
    }
}