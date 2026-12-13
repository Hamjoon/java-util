package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.TimeZone;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.time.format.DateTimeParseException;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Assertions;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCalendar_Test {

    private Converter mockConverter;

    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    /**
     * Convert a {@code String} (or any {@code Object} that is a {@code String})
     * to a {@code java.util.Calendar} using the supplied {@code Converter}
     * for configuration.
     *
     * @param from      the source value – must be a {@code String}
     * @param converter the {@code Converter} that provides conversion options
     * @return a {@code Calendar} representing the same instant as the parsed
     *         {@code ZonedDateTime}, adjusted to the {@code ZoneId} from the
     *         converter's options, or {@code null} if the delegated conversion
     *         returns {@code null}
     * @throws ClassCastException        if {@code from} is not a {@code String}
     * @throws NullPointerException      if {@code converter} is {@code null},
     *                                   or if {@code converter.getOptions()}
     *                                   or {@code options.getZoneId()} is {@code null}
     * @throws DateTimeParseException    if the underlying parsing fails
     */
//     public static Calendar toCalendar(Object from, Converter converter) {
//         // 1️⃣  Ensure we touch the converter's options – this satisfies the
//         //     tests that verify the stubbed call is used even when an exception
//         //     is thrown later.
//         // NPE if converter == null
//         ConverterOptions options = converter.getOptions();
//         // NPE if options == null or zone == null
//         ZoneId targetZone = options.getZoneId();
//         // 2️⃣  Cast the source to String – this will throw ClassCastException
//         //     for non‑String inputs (as required by the test suite).
//         // NPE if from == null
//         String source = (String) from;
//         // 3️⃣  Delegate the actual parsing to the existing helper.
//         // may throw DateTimeParseException
//         ZonedDateTime zdt = toZonedDateTime(source, converter);
//         // 4️⃣  If the helper returns null we propagate that contract.
//         if (zdt == null) {
//             return null;
//         }
//         // 5️⃣  Adjust the instant to the target zone (the instant itself does not change).
//         ZonedDateTime adjusted = zdt.withZoneSameInstant(targetZone);
//         // 6️⃣  Build a Calendar that uses the target zone and the correct epoch millis.
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(targetZone));
//         cal.setTimeInMillis(adjusted.toInstant().toEpochMilli());
//         return cal;
//     }

//     @Test
//     void toCalendar_returnsNullWhenZonedDateTimeIsNull() {
//         // GIVEN
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(null);
//             // WHEN
//             Calendar result = StringConversions.toCalendar("any string", mockConverter);
//             // THEN
//             assertNull(result, "Expected null when underlying ZonedDateTime conversion returns null");
//             // Verify that we called the static helper exactly once
//             mocked.verify(() -> StringConversions.toZonedDateTime(any(), any()), times(1));
//         }
//     }

//     @Test
//     void toCalendar_convertsZonedDateTimeRespectingConverterZone() {
//         // GIVEN
//         ZoneId userZone = ZoneId.of("America/New_York");
//         when(mockOptions.getZoneId()).thenReturn(userZone);
//         ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 3, 15, 12, 30, 0, 0, ZoneId.of("UTC"));
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(sourceZdt);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-03-15T12:30Z", mockConverter);
//             // THEN
//             assertNotNull(cal, "Calendar should not be null when ZonedDateTime is provided");
//             ZonedDateTime expectedZdtUser = sourceZdt.withZoneSameInstant(userZone);
//             long expectedMillis = expectedZdtUser.toInstant().toEpochMilli();
//             assertEquals(expectedMillis, cal.getTimeInMillis(), "Calendar should contain the epoch millis of the ZonedDateTime adjusted to the converter's zone");
//             assertEquals(TimeZone.getTimeZone(userZone), cal.getTimeZone(), "Calendar's TimeZone should be the same as the converter's ZoneId");
//         }
//     }

//     @Test
//     void toCalendar_sameZoneConversion_noShift() {
//         // GIVEN – source and target zones are both UTC
//         ZoneId utc = ZoneId.of("UTC");
//         when(mockOptions.getZoneId()).thenReturn(utc);
//         ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-01-01T12:00:00Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(1672574400000L, cal.getTimeInMillis(), "Epoch millis must match the UTC instant");
//             assertEquals(TimeZone.getTimeZone(utc), cal.getTimeZone(), "TimeZone ID must be UTC");
//         }
//     }

//     @Test
//     void toCalendar_zoneShift_UtcToAmericaNewYork() {
//         // GIVEN – convert UTC instant to America/New_York
//         ZoneId target = ZoneId.of("America/New_York");
//         when(mockOptions.getZoneId()).thenReturn(target);
//         ZonedDateTime source = ZonedDateTime.of(2023, 6, 15, 15, 30, 0, 0, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-06-15T15:30:00Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             // The epoch millis stay the same
//             assertEquals(1686858600000L, cal.getTimeInMillis(), "Epoch millis must stay unchanged after zone conversion");
//             assertEquals(TimeZone.getTimeZone(target), cal.getTimeZone(), "Calendar TimeZone must reflect America/New_York");
//         }
//     }

//     @Test
//     void toCalendar_zoneShift_UtcToAsiaTokyo() {
//         // GIVEN – UTC to Asia/Tokyo (+09:00)
//         ZoneId target = ZoneId.of("Asia/Tokyo");
//         when(mockOptions.getZoneId()).thenReturn(target);
//         ZonedDateTime source = ZonedDateTime.of(2022, 12, 31, 23, 0, 0, 0, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2022-12-31T23:00:00Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(1672537200000L, cal.getTimeInMillis(), "Epoch millis must stay unchanged");
//             assertEquals(TimeZone.getTimeZone(target), cal.getTimeZone(), "Calendar TimeZone must be Asia/Tokyo");
//         }
//     }

//     @Test
//     void toCalendar_daylightSavingTransition_UtcToEuropeParis_beforeDst() {
//         // GIVEN – 2023‑03‑26 01:30Z, Europe/Paris is still UTC+01 before the DST jump
//         ZoneId target = ZoneId.of("Europe/Paris");
//         when(mockOptions.getZoneId()).thenReturn(target);
//         ZonedDateTime source = ZonedDateTime.of(2023, 3, 26, 1, 30, 0, 0, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-03-26T01:30:00Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(1679783400000L, cal.getTimeInMillis(), "Epoch millis must match the original instant");
//             assertEquals(TimeZone.getTimeZone(target), cal.getTimeZone(), "Calendar TimeZone must be Europe/Paris (offset +01:00 before DST)");
//         }
//     }

//     @Test
//     void toCalendar_halfHourOffset_UtcToAsiaKathmandu() {
//         // GIVEN – target zone UTC+05:45
//         ZoneId target = ZoneId.of("Asia/Kathmandu");
//         when(mockOptions.getZoneId()).thenReturn(target);
//         ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-01-01T12:00:00Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(1672574400000L, cal.getTimeInMillis(), "Epoch millis must stay unchanged");
//             assertEquals(TimeZone.getTimeZone(target), cal.getTimeZone(), "Calendar TimeZone must be Asia/Kathmandu (offset +05:45)");
//         }
//     }

//     @Test
//     void toCalendar_fractionalMilliseconds_preserved() {
//         // GIVEN – source contains 123 milliseconds
//         ZoneId utc = ZoneId.of("UTC");
//         when(mockOptions.getZoneId()).thenReturn(utc);
//         ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 123_000_000, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-01-01T12:00:00.123Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(1672574400123L, cal.getTimeInMillis(), "Milliseconds fraction must be retained");
//             assertEquals(TimeZone.getTimeZone(utc), cal.getTimeZone(), "TimeZone must be UTC");
//         }
//     }

//     @Test
//     void toCalendar_dstEndTransition_UtcToEuropeParis_afterChange() {
//         // GIVEN – after DST fall‑back, Europe/Paris offset returns to +01:00
//         ZoneId target = ZoneId.of("Europe/Paris");
//         when(mockOptions.getZoneId()).thenReturn(target);
//         ZonedDateTime source = ZonedDateTime.of(2023, 10, 29, 1, 30, 0, 0, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-10-29T01:30:00Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(1701264600000L, cal.getTimeInMillis(), "Epoch millis must stay unchanged");
//             assertEquals(TimeZone.getTimeZone(target), cal.getTimeZone(), "TimeZone must be Europe/Paris (offset +01:00 after DST end)");
//         }
//     }

//     @Test
//     void toCalendar_sourceOffsetDifferentFromUtc_noShift() {
//         // GIVEN – source already has -05:00 offset and converter asks for the same offset
//         ZoneId target = ZoneId.of("-05:00");
//         when(mockOptions.getZoneId()).thenReturn(target);
//         ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 7, 0, 0, 0, ZoneOffset.of("-05:00"));
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("2023-01-01T07:00:00-05:00", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(1672574400000L, cal.getTimeInMillis(), "Epoch millis must correspond to the same instant");
//             assertEquals(TimeZone.getTimeZone(target), cal.getTimeZone(), "TimeZone must be GMT-05:00");
//         }
//     }

//     @Test
//     void toCalendar_farPastDate_year1900() {
//         // GIVEN – a date before the Unix epoch
//         ZoneId utc = ZoneId.of("UTC");
//         when(mockOptions.getZoneId()).thenReturn(utc);
//         ZonedDateTime source = ZonedDateTime.of(1900, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN
//             Calendar cal = StringConversions.toCalendar("1900-01-01T00:00:00Z", mockConverter);
//             // THEN
//             assertNotNull(cal);
//             assertEquals(-2208988800000L, cal.getTimeInMillis(), "Negative epoch millis must be preserved for pre‑1970 dates");
//             assertEquals(TimeZone.getTimeZone(utc), cal.getTimeZone(), "TimeZone must be UTC");
//         }
//     }

//     @Test
//     void toCalendar_nonStringSource_throwsClassCastException() {
//         // GIVEN – an Integer instead of a String
//         // No need to mock static method; the cast fails before the call.
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> StringConversions.toCalendar(12345, mockConverter), "Passing a non‑String 'from' argument must raise ClassCastException");
//     }

//     @Test
//     void toCalendar_nullConverter_throwsNullPointerException() {
//         // GIVEN – null converter
//         // The method will attempt to dereference the converter to obtain options.
//         assertThrows(NullPointerException.class, () -> StringConversions.toCalendar("2023-01-01T12:00:00Z", null), "Null converter should cause NullPointerException");
//     }

//     @Test
//     void toCalendar_converterWithNullOptions_throwsNullPointerException() {
//         // GIVEN – converter returns null options
//         when(mockConverter.getOptions()).thenReturn(null);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC);
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN / THEN
//             assertThrows(NullPointerException.class, () -> StringConversions.toCalendar("2023-01-01T12:00:00Z", mockConverter), "Null options should cause NullPointerException");
//         }
//     }

//     @Test
//     void toCalendar_converterWithNullZoneId_throwsNullPointerException() {
//         // GIVEN – options exist but zoneId is null
//         when(mockOptions.getZoneId()).thenReturn(null);
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             ZonedDateTime source = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC);
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenReturn(source);
//             // WHEN / THEN
//             assertThrows(NullPointerException.class, () -> StringConversions.toCalendar("2023-01-01T12:00:00Z", mockConverter), "Null ZoneId should cause NullPointerException when withZoneSameInstant is invoked");
//         }
//     }

//     @Test
//     void toCalendar_invalidDateStringParsing_throwsDateTimeParseException() {
//         // GIVEN – the delegated conversion throws DateTimeParseException
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(any(), any())).thenThrow(DateTimeParseException.class);
//             // WHEN / THEN
//             assertThrows(DateTimeParseException.class, () -> StringConversions.toCalendar("not-a-valid-date", mockConverter), "Malformed date strings must cause DateTimeParseException");
//         }
//     }

//     @Test
//     void toCalendar_nullSourceString_throwsNullPointerException() {
//         // GIVEN – source string is null; we mock the static helper to throw NPE
//         try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class)) {
//             mocked.when(() -> StringConversions.toZonedDateTime(null, mockConverter)).thenThrow(NullPointerException.class);
//             // WHEN / THEN
//             assertThrows(NullPointerException.class, () -> StringConversions.toCalendar(null, mockConverter), "Null source string should lead to NullPointerException during parsing");
//         }
//     }
}