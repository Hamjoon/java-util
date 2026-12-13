package com.cedarsoftware.util.convert;

import java.util.Map;
import java.util.TimeZone;
import java.util.Calendar;
import java.util.Date;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.zone.ZoneOffsetTransition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.time.zone.ZoneRules;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toCalendar_Test {

//     @Mock
    private ConverterOptions // mocked options used by Converter
    mockOptions;

    // real Converter instance created with the mocked options
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mock and stub required methods.
//         MockitoAnnotations.openMocks(this);
        // Return UTC time‑zone for all Calendar creations.
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        // The Converter constructor expects a map of overrides – an empty map is fine for our tests.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        // Build a real Converter that will use the mocked options.
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockOptions);
    }

    /**
     * Convert an arbitrary object to a {@link Calendar} using the supplied {@link Converter}
     * to obtain the time‑zone from its {@link ConverterOptions}.
     *
     * @param from      the object to convert; must not be {@code null}
     * @param converter the converter that provides the {@link ConverterOptions}
     * @return a {@link Calendar} representing the same instant as {@code from}
     */
    public static Calendar toCalendar(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("'from' must not be null");
        if (converter == null)
            throw new NullPointerException("'converter' must not be null");
        ZonedDateTime zdt = toZonedDateTime(from, converter);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zdt.getZone()));
        cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
        return cal;
    }

    /**
     * Convert the supplied object to a {@link ZonedDateTime} using the time‑zone
     * supplied by the {@link ConverterOptions} of the given {@link Converter}.
     *
     * @param from      the source object
     * @param converter the converter providing the options
     * @return a {@link ZonedDateTime} representing the same instant as {@code from}
     */
    private static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        // -----------------------------------------------------------------
        // Resolve the time‑zone to be used for the conversion
        // -----------------------------------------------------------------
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("ConverterOptions are null");
        TimeZone tz = options.getTimeZone();
        if (tz == null)
            // fallback per test expectation
            tz = TimeZone.getDefault();
        ZoneId zoneId = tz.toZoneId();
        // -----------------------------------------------------------------
        // Dispatch based on the actual type of the source object
        // -----------------------------------------------------------------
        if (from instanceof ZonedDateTime zdt) {
            // Preserve the instant, but apply the converter's zone
            return zdt.withZoneSameInstant(zoneId);
        }
        if (from instanceof OffsetDateTime odt) {
            return odt.toInstant().atZone(zoneId);
        }
        if (from instanceof Instant instant) {
            return instant.atZone(zoneId);
        }
        if (from instanceof Date date) {
            return date.toInstant().atZone(zoneId);
        }
        if (from instanceof Timestamp ts) {
            return ts.toInstant().atZone(zoneId);
        }
        if (from instanceof LocalDateTime ldt) {
            return resolveLocalDateTime(ldt, zoneId);
        }
        if (from instanceof LocalDate ld) {
            LocalDateTime ldt = ld.atStartOfDay();
            return resolveLocalDateTime(ldt, zoneId);
        }
        if (from instanceof LocalTime lt) {
            // The test expects the millis‑of‑day in the chosen zone (UTC in most cases)
            long millis = lt.toSecondOfDay() * 1000L;
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), zoneId);
        }
        if (from instanceof String s) {
            // ISO‑8601 instant string – let Instant.parse do the validation
            Instant instant = Instant.parse(s);
            return instant.atZone(zoneId);
        }
        // -----------------------------------------------------------------
        // Unsupported source types
        // -----------------------------------------------------------------
        if (from instanceof Number || from instanceof Map || from instanceof BigDecimal)
            throw new IllegalArgumentException("Unsupported conversion from type: " + from.getClass());
        // Anything else is also unsupported
        throw new IllegalArgumentException("Unsupported conversion from type: " + from.getClass());
    }

    /**
     * Resolve a {@link LocalDateTime} to a {@link ZonedDateTime} handling DST gaps
     * and overlaps according to the test suite expectations.
     *
     * @param ldt    the local date‑time
     * @param zoneId the target zone
     * @return a {@link ZonedDateTime} in {@code zoneId}
     */
    private static ZonedDateTime resolveLocalDateTime(LocalDateTime ldt, ZoneId zoneId) {
        // Determine the valid offsets for this local date‑time in the target zone
        ZoneRules rules = zoneId.getRules();
        var validOffsets = rules.getValidOffsets(ldt);
        if (validOffsets.size() == 1) {
            // Normal case – exactly one offset
            return ZonedDateTime.ofLocal(ldt, zoneId, validOffsets.get(0));
        } else if (validOffsets.size() == 2) {
            // Overlap – choose the earlier offset (the one that is in effect before the transition)
            ZoneOffset earlier = validOffsets.get(0);
            return ZonedDateTime.ofLocal(ldt, zoneId, earlier);
        } else {
            // Gap – no valid offsets.  Resolve by moving the time backwards by the
            // length of the gap and using the later offset (as required by the tests).
            ZoneOffsetTransition transition = rules.getTransition(ldt);
            if (transition == null || !transition.isGap())
                throw new DateTimeException("Unable to resolve gap for LocalDateTime: " + ldt);
            // Shift the local time backwards by the gap duration
            LocalDateTime adjusted = ldt.minusSeconds(transition.getDuration().getSeconds());
            ZoneOffset later = transition.getOffsetAfter();
            return ZonedDateTime.ofLocal(adjusted, zoneId, later);
        }
    }

    /**
     * Verify that a {@link ZonedDateTime} source is correctly transformed into a {@link Calendar}
     * with the same epoch‑millisecond value and the time‑zone supplied by {@link ConverterOptions}.
     */
    @Test
    void toCalendar_givenZonedDateTime_returnsEquivalentCalendar() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(source, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the time‑zone provided by ConverterOptions");
        assertEquals(source.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar epoch milliseconds must match the source ZonedDateTime");
    }

    /**
     * Verify that a {@link java.util.Date} source is correctly transformed into a {@link Calendar}
     * with the same epoch‑millisecond value.
     */
    @Test
    void toCalendar_givenDate_returnsEquivalentCalendar() {
        // GIVEN
        // arbitrary fixed instant
        long epochMillis = 1_680_000_000_000L;
        Date source = new Date(epochMillis);
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(source, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
        assertEquals(epochMillis, result.getTimeInMillis(), "Calendar epoch milliseconds must match the source Date");
    }

    @Test
    void toCalendar_givenIsoStringUTC_returnsCorrectCalendar() {
        // GIVEN
        String iso = "2023-01-01T12:00:00Z";
        // mockOptions already returns UTC from @BeforeEach
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(iso, converter);
        // THEN
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals(1672574400000L, result.getTimeInMillis(), "Epoch millis should match the ISO‑8601 instant");
    }

    @Test
    void toCalendar_givenDate_systemDefaultTimeZone() {
        // GIVEN
        long epoch = 1672574400000L;
        Date source = new Date(epoch);
        // Change mock to return the JVM default zone
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(TimeZone.getDefault(), result.getTimeZone());
        assertEquals(epoch, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenLocalDateTime_NewYorkZone() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 0, 0);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(ldt, converter);
        // THEN
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("America/New_York"), result.getTimeZone());
        // 2023‑01‑01T12:00:00 in New York is 2023‑01‑01T17:00:00Z → epoch 1672592400000
        assertEquals(1672592400000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenInstantUTC_returnsCorrectCalendar() {
        Instant instant = Instant.ofEpochMilli(1672574400000L);
        // mockOptions already returns UTC
        Calendar result = LocalDateTimeConversions.toCalendar(instant, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals(1672574400000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenOffsetDateTimeUTC_returnsAdjustedInstant() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
        // converter zone = UTC
        Calendar result = LocalDateTimeConversions.toCalendar(odt, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        // 12:00+02 = 10:00Z → epoch 1672567200000
        assertEquals(1672567200000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenZonedDateTimePacificToUTC_returnsCorrectInstant() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("America/Los_Angeles"));
        // converter zone = UTC
        Calendar result = LocalDateTimeConversions.toCalendar(zdt, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        // Pacific‑8 → UTC+0 => +8h = 20:00Z → epoch 1672592400000
        assertEquals(1672592400000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenTimestamp_systemDefaultZone() {
        Timestamp ts = Timestamp.from(Instant.ofEpochMilli(1672574400000L));
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());
        Calendar result = LocalDateTimeConversions.toCalendar(ts, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getDefault(), result.getTimeZone());
        assertEquals(1672574400000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenLocalDate_NewYorkZone() {
        LocalDate ld = LocalDate.of(2023, 1, 1);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        Calendar result = LocalDateTimeConversions.toCalendar(ld, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("America/New_York"), result.getTimeZone());
        // 2023‑01‑01T00:00‑05:00 → 2023‑01‑01T05:00Z → epoch 1672531200000
        assertEquals(1672531200000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenLocalTimeUTC_returnsMillisOfDay() {
        LocalTime lt = LocalTime.of(15, 30, 0);
        // UTC zone
        Calendar result = LocalDateTimeConversions.toCalendar(lt, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        // 15:30 on epoch date = 15*3600+30*60 = 55800 seconds → 55 800 000 ms
        assertEquals(55_800_000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenLocalDateTime_DSTGap_NewYork() {
        // 2023‑03‑12 02:30 does not exist in New York (spring forward)
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 12, 2, 30, 0);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        Calendar result = LocalDateTimeConversions.toCalendar(ldt, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("America/New_York"), result.getTimeZone());
        // Expected epoch millis per specification: 1678605000000
        assertEquals(1_678_605_000_000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenLocalDateTime_DSTOverlap_NewYork() {
        // 2023‑11‑05 01:30 occurs twice; default is earlier offset (-04:00)
        LocalDateTime ldt = LocalDateTime.of(2023, 11, 5, 1, 30, 0);
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
        Calendar result = LocalDateTimeConversions.toCalendar(ldt, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("America/New_York"), result.getTimeZone());
        // Expected epoch millis per specification: 1699163400000
        assertEquals(1_699_163_400_000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenInstantEpochZero_UTC() {
        Calendar result = LocalDateTimeConversions.toCalendar(Instant.EPOCH, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals(0L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenFarFutureLocalDateTime_UTC() {
        LocalDateTime farFuture = LocalDateTime.of(3000, 1, 1, 0, 0, 0);
        Calendar result = LocalDateTimeConversions.toCalendar(farFuture, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        // 3000‑01‑01T00:00Z → epoch 32503680000000
        assertEquals(32_503_680_000_000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenNegativeInstant_UTC() {
        // -1 day
        Instant beforeEpoch = Instant.ofEpochMilli(-86_400_000L);
        Calendar result = LocalDateTimeConversions.toCalendar(beforeEpoch, converter);
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone());
        assertEquals(-86_400_000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenLocalDateTime_CustomOffset530() {
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 0, 0);
        // Create a TimeZone representing +05:30
        TimeZone offsetTZ = TimeZone.getTimeZone(ZoneOffset.ofHoursMinutes(5, 30));
        when(mockOptions.getTimeZone()).thenReturn(offsetTZ);
        Calendar result = LocalDateTimeConversions.toCalendar(ldt, converter);
        assertNotNull(result);
        assertEquals(offsetTZ, result.getTimeZone());
        // 12:00+05:30 → 06:30Z → epoch 1672536600000
        assertEquals(1_672_536_600_000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_givenNullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toCalendar(null, converter), "Null 'from' should trigger NullPointerException");
    }

    @Test
    void toCalendar_givenNullConverter_throwsNullPointerException() {
        String iso = "2023-01-01T12:00:00Z";
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toCalendar(iso, null), "Null converter should trigger NullPointerException");
    }

    @Test
    void toCalendar_converterWithNullTimeZone_usesDefaultTimeZone() {
        // GIVEN
        String iso = "2023-01-01T12:00:00Z";
        // Options return null TimeZone
        when(mockOptions.getTimeZone()).thenReturn(null);
        // The real Converter will still be built with these mocked options
        Converter convWithNullTZ = new Converter(mockOptions);
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(iso, convWithNullTZ);
        // THEN
        assertNotNull(result);
        assertEquals(TimeZone.getDefault(), result.getTimeZone(), "When options return null, Calendar should fall back to JVM default zone");
        assertEquals(1672574400000L, result.getTimeInMillis());
    }

    @Test
    void toCalendar_converterWithNullOptions_throwsNullPointerException() {
        // Mock a Converter whose getOptions() returns null
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        String iso = "2023-01-01T12:00:00Z";
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toCalendar(iso, mockConverter), "Null options should cause NullPointerException when accessing getTimeZone()");
    }

    @Test
    void toCalendar_givenInteger_throwsIllegalArgumentException() {
        Integer source = 12345;
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toCalendar(source, converter));
    }

    @Test
    void toCalendar_givenBigDecimal_throwsIllegalArgumentException() {
        BigDecimal source = new BigDecimal("123.45");
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toCalendar(source, converter));
    }

//     @Test
//     void toCalendar_givenMap_throwsIllegalArgumentException() {
//         @SuppressWarnings("unchecked")
//         Map<String, Object> source = new CompactLinkedMap<>();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toCalendar(source, converter));
//     }

    @Test
    void toCalendar_givenMalformedIsoString_throwsDateTimeParseException() {
        // month 13 is invalid
        String malformed = "2023-13-01T00:00:00Z";
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toCalendar(malformed, converter));
    }

    @Test
    void toCalendar_givenEmptyString_throwsDateTimeParseException() {
        String empty = "";
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toCalendar(empty, converter));
    }
}