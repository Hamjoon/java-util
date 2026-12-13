package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

@ExtendWith(MockitoExtension.class)
class StringConversions_toTimestamp_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter can be instantiated with its default constructor.
        // If a specific configuration is required, it can be supplied here.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter reference.
        converter = null;
    }

    @Test
    void toTimestamp_NullInput_ReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Timestamp result = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNull(result, "Converting a null source should yield a null Timestamp.");
    }

    @Test
    void toTimestamp_ValidInstant_ReturnsCorrespondingTimestamp() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Object source = instant;
        // WHEN
        Timestamp timestamp = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(timestamp, "Timestamp should not be null for a valid Instant source.");
        assertEquals(instant, timestamp.toInstant(), "The resulting Timestamp must represent the same instant as the source.");
    }

    @Test
    void toTimestamp_BeforeYearOne_ThrowsIllegalArgumentException() {
        // GIVEN
        // Epoch second for 0001-01-01T00:00:00Z is -62135596800.
        // Use one second earlier to trigger the exception.
        Instant beforeYearOne = Instant.ofEpochSecond(-62135596801L);
        Object source = beforeYearOne;
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toTimestamp(source, converter), "Converting an instant before year 0001 should throw IllegalArgumentException.");
        assertTrue(ex.getMessage().contains("has year before 0001"), "Exception message should mention the year‑before‑0001 condition.");
    }

    @Test
    void toTimestamp_ExactYearOne_ReturnsTimestamp() {
        // GIVEN: exactly 0001‑01‑01T00:00:00Z (the earliest allowed instant)
        Instant instant = Instant.ofEpochSecond(-62135596800L);
        Object source = instant;
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(instant, ts.toInstant(), "Timestamp for the earliest supported instant should be returned correctly.");
    }

    @Test
    void toTimestamp_FarFutureInstant_ReturnsTimestamp() {
        // GIVEN: 9999‑12‑31T23:59:59Z – still within java.sql.Timestamp range
        Instant instant = Instant.ofEpochSecond(253402300799L);
        Object source = instant;
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(instant, ts.toInstant(), "Far‑future instant within range should be converted without error.");
    }

    @Test
    void toTimestamp_TimestampInput_ReturnsSameTimestamp() {
        // GIVEN
        Timestamp original = Timestamp.valueOf("2023-01-02 03:04:05.123456789");
        Object source = original;
        // WHEN
        Timestamp result = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(original, result, "A Timestamp input should be returned unchanged.");
    }

    @Test
    void toTimestamp_DateInput_ReturnsCorrespondingTimestamp() {
        // GIVEN: java.util.Date with millisecond precision
        Instant instant = Instant.parse("2023-08-15T12:34:56.789Z");
        Date date = Date.from(instant);
        Object source = date;
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(instant, ts.toInstant(), "Date should be converted to a Timestamp representing the same instant.");
    }

    @Test
    void toTimestamp_LongInput_ReturnsCorrespondingTimestamp() {
        // GIVEN: epoch‑millis as a Long
        // corresponds to 2023‑08‑15T12:34:56.789Z
        long epochMillis = 1_692_100_496_789L;
        Object source = epochMillis;
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(Instant.ofEpochMilli(epochMillis), ts.toInstant(), "Long epoch‑millis should be converted to the correct Timestamp.");
    }

    @Test
    void toTimestamp_StringIsoInput_ReturnsCorrespondingTimestamp() {
        // GIVEN: ISO‑8601 UTC string
        String iso = "2023-08-15T12:34:56.789Z";
        Object source = iso;
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(Instant.parse(iso), ts.toInstant(), "ISO‑8601 string should be parsed to the correct Timestamp.");
    }

    @Test
    void toTimestamp_CalendarInput_ReturnsCorrespondingTimestamp() {
        // GIVEN: Calendar set to the same instant in UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        Instant instant = Instant.parse("2023-08-15T12:34:56.789Z");
        cal.setTime(Date.from(instant));
        Object source = cal;
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts);
        assertEquals(instant, ts.toInstant(), "Calendar should be converted to a Timestamp representing the same instant.");
    }

    @Test
    void toTimestamp_UnconvertibleObject_ReturnsNull() {
        // GIVEN: an arbitrary object that has no conversion path to Instant
        Object source = new Object();
        // WHEN
        Timestamp ts = StringConversions.toTimestamp(source, converter);
        // THEN
        assertNull(ts, "Unconvertible source should result in a null Timestamp.");
    }

    @Test
    void toTimestamp_MalformedDateString_ThrowsDateTimeParseException() {
        // GIVEN: an impossible date (Feb 30)
        String badDate = "2023-02-30T12:00:00Z";
        Object source = badDate;
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toTimestamp(source, converter), "Malformed ISO‑8601 date string should cause DateTimeParseException.");
    }

    @Test
    void toTimestamp_NonDateString_ThrowsDateTimeParseException() {
        // GIVEN: a random non‑date string
        String nonsense = "not-a-timestamp";
        Object source = nonsense;
        // WHEN / THEN
        assertThrows(DateTimeParseException.class, () -> StringConversions.toTimestamp(source, converter), "Non‑date string should cause DateTimeParseException.");
    }

    @Test
    void toTimestamp_InstantBeyondRange_ThrowsIllegalArgumentException() {
        // GIVEN: an instant with epoch seconds far beyond the supported range
        Instant tooFar = Instant.ofEpochSecond(Long.MAX_VALUE);
        Object source = tooFar;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toTimestamp(source, converter), "Instant with epoch seconds beyond Timestamp range should throw IllegalArgumentException.");
    }

    @Test
    void toTimestamp_InstantBeforeRange_ThrowsIllegalArgumentException() {
        // GIVEN: an instant with epoch seconds far before the supported range
        Instant tooEarly = Instant.ofEpochSecond(Long.MIN_VALUE);
        Object source = tooEarly;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toTimestamp(source, converter), "Instant with epoch seconds before Timestamp range should throw IllegalArgumentException.");
    }
}