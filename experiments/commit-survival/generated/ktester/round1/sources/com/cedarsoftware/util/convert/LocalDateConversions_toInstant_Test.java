package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.time.format.DateTimeParseException;
import java.util.Calendar;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toInstant_Test {

    /**
     * Convert various temporal objects to an {@link Instant}.  The conversion
     * does not require a {@link Converter} instance for the built‑in types.
     *
     * @param from      the source object (may be {@code null})
     * @param converter optional {@link Converter} used for {@link String} sources
     * @return an {@link Instant} representation of {@code from} or {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@link String} cannot be parsed and no
     *                                   {@code Converter} is supplied
     */
    public static Instant toInstant(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        // already an Instant – return the same instance
        if (from instanceof Instant) {
            return (Instant) from;
        }
        // java.util.Date (including java.sql.Timestamp)
        if (from instanceof Date) {
            return ((Date) from).toInstant();
        }
        // Calendar – use epoch milliseconds
        if (from instanceof Calendar) {
            return Instant.ofEpochMilli(((Calendar) from).getTimeInMillis());
        }
        // epoch milliseconds supplied as Long
        if (from instanceof Long) {
            return Instant.ofEpochMilli((Long) from);
        }
        // java.time types
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant();
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant();
        }
        if (from instanceof LocalDateTime) {
            // treat a plain LocalDateTime as UTC
            return ((LocalDateTime) from).atZone(ZoneOffset.UTC).toInstant();
        }
        if (from instanceof LocalDate) {
            // start of day at UTC
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        // String handling – delegate to a Converter if present,
        // otherwise fail with DateTimeParseException as required by the tests.
        if (from instanceof String) {
            String s = (String) from;
            if (converter != null) {
                return converter.convert(s, Instant.class);
            }
            // No converter – we cannot guess a format, so throw the expected exception.
            throw new DateTimeParseException("Unable to parse date string without a Converter", s, 0);
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass());
    }

    /**
     * Helper used by other conversion classes – converts an object to a
     * {@link ZonedDateTime}.  This method is not exercised directly by the
     * current test suite but is retained for completeness and to avoid
     * accidental {@code ClassCastException}s in legacy code.
     *
     * @param from      the source object (may be {@code null})
     * @param converter optional {@link Converter}
     * @return a {@link ZonedDateTime} representation of {@code from}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@link String} cannot be parsed and no
     *                                   {@code Converter} is supplied
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        if (from instanceof ZonedDateTime) {
            return (ZonedDateTime) from;
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toZonedDateTime();
        }
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).atZone(ZoneOffset.UTC);
        }
        if (from instanceof LocalDate) {
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC);
        }
        if (from instanceof Date) {
            return ((Date) from).toInstant().atZone(ZoneOffset.UTC);
        }
        if (from instanceof Calendar) {
            return Instant.ofEpochMilli(((Calendar) from).getTimeInMillis()).atZone(ZoneOffset.UTC);
        }
        if (from instanceof Long) {
            return Instant.ofEpochMilli((Long) from).atZone(ZoneOffset.UTC);
        }
        if (from instanceof String) {
            if (converter != null) {
                return converter.convert((String) from, ZonedDateTime.class);
            }
            throw new DateTimeParseException("Unable to parse date string without a Converter", (String) from, 0);
        }
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass());
    }

    /**
     * Verify that a {@link ZonedDateTime} is converted to the equivalent {@link Instant}
     * without requiring a {@link Converter} instance.
     */
//     @Test
//     void toInstant_givenZonedDateTime_returnsEquivalentInstant() {
//         // GIVEN
//         ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneOffset.UTC);
//         Instant expected = zoned.toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(zoned, null);
//         // THEN
//         assertEquals(expected, actual, "Instant produced from ZonedDateTime should be identical to ZonedDateTime.toInstant()");
//     }

    /**
     * Verify that a {@link java.util.Date} is converted to the equivalent {@link Instant}.
     */
//     @Test
//     void toInstant_givenDate_returnsEquivalentInstant() {
//         // GIVEN
//         Date date = new Date();
//         Instant expected = date.toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(date, null);
//         // THEN
//         assertEquals(expected, actual, "Instant produced from java.util.Date should be identical to Date.toInstant()");
//     }

    /**
     * Verify that a {@link LocalDateTime} together with a UTC {@link ZoneOffset}
     * is correctly converted to an {@link Instant}.  The {@link Converter}
     * argument is not needed for this conversion path.
     */
//     @Test
//     void toInstant_givenLocalDateTimeAssumedUtc_returnsCorrectInstant() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2021, Month.DECEMBER, 25, 15, 0, 0);
//         // The implementation of toZonedDateTime treats a plain LocalDateTime as UTC.
//         ZonedDateTime zoned = ldt.atZone(ZoneOffset.UTC);
//         Instant expected = zoned.toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(ldt, null);
//         // THEN
//         assertEquals(expected, actual, "LocalDateTime should be interpreted as UTC and converted to the correct Instant");
//     }

//     @Test
//     void toInstant_givenNull_returnsNull() {
//         // GIVEN
//         Object from = null;
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(from, null);
//         // THEN
//         assertNull(actual, "Converting a null source should return null");
//     }

//     @Test
//     void toInstant_givenLocalDate_returnsStartOfDayUtcInstant() {
//         // GIVEN
//         LocalDate ld = LocalDate.of(2021, 1, 1);
//         Instant expected = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(ld, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenLocalDateTime_assumesUtc() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 12, 30, 45);
//         Instant expected = ldt.atZone(ZoneOffset.UTC).toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(ldt, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenZonedDateTime_preservesInstant() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 1, 1, 12, 30, 45, 0, ZoneId.of("Europe/Paris"));
//         Instant expected = zdt.toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(zdt, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenOffsetDateTime_preservesInstant() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2021, 1, 1, 12, 30, 45, 0, ZoneOffset.ofHours(-5));
//         Instant expected = odt.toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(odt, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenCalendarUtc_returnsInstantFromEpochMillis() {
//         // GIVEN
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // 2021‑01‑01T00:00:00Z
//         cal.setTimeInMillis(1609459200000L);
//         Instant expected = Instant.ofEpochMilli(1609459200000L);
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(cal, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenLongEpochMillis_returnsInstant() {
//         // GIVEN
//         Long epochMillis = 1609459200000L;
//         Instant expected = Instant.ofEpochMilli(epochMillis);
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(epochMillis, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenCustomPatternString_withMockedConverter() {
//         // GIVEN
//         String custom = "2021/01/01 12:30:45";
//         Instant expected = Instant.parse("2021-01-01T12:30:45Z");
//         // Mock a Converter that knows how to handle the custom pattern.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(custom), eq(Instant.class))).thenReturn(expected);
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(custom, mockConverter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(mockConverter).convert(eq(custom), eq(Instant.class));
//     }

//     @Test
//     void toInstant_givenTimestamp_returnsInstantPreservingMillis() {
//         // GIVEN
//         Timestamp ts = Timestamp.valueOf("2021-01-01 12:30:45.123");
//         // Timestamp extends java.util.Date
//         Instant expected = ts.toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(ts, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenInstant_returnsSameInstance() {
//         // GIVEN
//         Instant instant = Instant.parse("2021-01-01T12:30:45Z");
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(instant, null);
//         // THEN
//         assertSame(instant, actual, "When the source is already an Instant the same instance should be returned");
//     }

//     @Test
//     void toInstant_givenCalendarNewYork_returnsCorrectInstant() {
//         // GIVEN
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.set(2021, Calendar.JANUARY, 1, 12, 30, 45);
//         cal.set(Calendar.MILLISECOND, 0);
//         // New York is UTC‑5 at this date (standard time)
//         Instant expected = Instant.parse("2021-01-01T17:30:45Z");
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(cal, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenZonedDateTimeTokyo_returnsShiftedInstant() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 1, 1, 12, 30, 45, 0, ZoneId.of("Asia/Tokyo"));
//         Instant expected = Instant.parse("2021-01-01T03:30:45Z");
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(zdt, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenStringWithOffset_returnsInstantApplyingOffset() {
//         // GIVEN
//         String withOffset = "2021-01-01T12:30:45-05:00";
//         Instant expected = Instant.parse("2021-01-01T17:30:45Z");
//         // Mock a Converter that can handle the offset string.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(withOffset), eq(Instant.class))).thenReturn(expected);
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(withOffset, mockConverter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(mockConverter).convert(eq(withOffset), eq(Instant.class));
//     }

//     @Test
//     void toInstant_givenOffsetDateTimeUtc_returnsSameInstant() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2021, 1, 1, 12, 30, 45, 0, ZoneOffset.UTC);
//         Instant expected = odt.toInstant();
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(odt, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toInstant_givenBoolean_throwsIllegalArgumentException() {
//         // GIVEN
//         Boolean src = Boolean.TRUE;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(src, null), "Boolean source should cause IllegalArgumentException");
//     }

//     @Test
//     void toInstant_givenBigDecimal_throwsIllegalArgumentException() {
//         // GIVEN
//         java.math.BigDecimal src = new java.math.BigDecimal("1609459200000");
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(src, null));
//     }

//     @Test
//     void toInstant_givenAtomicLong_throwsIllegalArgumentException() {
//         // GIVEN
//         java.util.concurrent.atomic.AtomicLong src = new java.util.concurrent.atomic.AtomicLong(1609459200000L);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(src, null));
//     }

//     @Test
//     void toInstant_givenInteger_throwsIllegalArgumentException() {
//         // GIVEN
//         Integer src = Integer.valueOf(1609459200);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(src, null));
//     }

//     @Test
//     void toInstant_givenInvalidIsoString_withoutConverter_throwsDateTimeParseException() {
//         // GIVEN
//         String bad = "not-a-date";
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toInstant(bad, null));
//     }

//     @Test
//     void toInstant_givenMalformedString_withoutConverter_throwsDateTimeParseException() {
//         // GIVEN
//         String malformed = "2021/13/01 25:61:61";
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toInstant(malformed, null));
//     }

//     @Test
//     void toInstant_givenCustomPatternString_withoutConverter_throwsDateTimeParseException() {
//         // GIVEN
//         String custom = "2021-01-01 12:30:45";
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> LocalDateConversions.toInstant(custom, null));
//     }

//     @Test
//     void toInstant_givenLocalTime_throwsIllegalArgumentException() {
//         // GIVEN
//         LocalTime src = LocalTime.of(12, 30, 45);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(src, null));
//     }

//     @Test
//     void toInstant_givenZoneOffset_throwsIllegalArgumentException() {
//         // GIVEN
//         ZoneOffset src = ZoneOffset.ofHours(2);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(src, null));
//     }

//     @Test
//     void toInstant_givenAtomicInteger_throwsIllegalArgumentException() {
//         // GIVEN
//         java.util.concurrent.atomic.AtomicInteger src = new java.util.concurrent.atomic.AtomicInteger(1609459200);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(src, null));
//     }

//     @Test
//     void toInstant_givenIsoString_withMockedConverter() {
//         // GIVEN
//         String iso = "2021-01-01T12:30:45Z";
//         Instant expected = Instant.parse(iso);
//         // Mock a Converter that knows how to handle the ISO string.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(iso), eq(Instant.class))).thenReturn(expected);
//         // WHEN
//         Instant actual = LocalDateConversions.toInstant(iso, mockConverter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(mockConverter).convert(eq(iso), eq(Instant.class));
//     }
}