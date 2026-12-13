import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.sql.Timestamp;
import java.time.DateTimeException;
// import java.time.DateTimeParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLocalDate_Test {

    // mock used for all tests
    @Mock
//     private Converter converter;

    // a simple custom temporal class used in one test
    class CustomTemporal {
    }

//     @Test
//     void toLocalDate_givenLocalDate_returnsSameDate() {
//         // GIVEN
//         LocalDate input = LocalDate.of(2023, 5, 17);
//         ZonedDateTime zdt = input.atStartOfDay(ZoneId.systemDefault());
//         when(converter.convert(eq(input), eq(ZonedDateTime.class))).thenReturn(zdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(input, converter);
//         // THEN
//         assertEquals(input, result);
//         verify(converter).convert(eq(input), eq(ZonedDateTime.class));
//     }

//     @Test
//     void toLocalDate_givenLocalDateTime_returnsDatePart() {
//         // GIVEN
//         LocalDateTime input = LocalDateTime.of(2023, 5, 17, 13, 45, 30);
//         ZonedDateTime zdt = input.atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(input), eq(ZonedDateTime.class))).thenReturn(zdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(input, converter);
//         // THEN
//         assertEquals(input.toLocalDate(), result);
//         verify(converter).convert(eq(input), eq(ZonedDateTime.class));
//     }

//     @Test
//     void toLocalDate_givenInstant_returnsDateInSystemZone() {
//         // GIVEN
//         Instant input = Instant.parse("2023-05-17T13:45:30Z");
//         ZonedDateTime zdt = input.atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(input), eq(ZonedDateTime.class))).thenReturn(zdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(input, converter);
//         // THEN
//         assertEquals(zdt.toLocalDate(), result);
//         verify(converter).convert(eq(input), eq(ZonedDateTime.class));
//     }

//     @Test
//     void toLocalDate_givenDate_returnsDateInSystemZone() {
//         // GIVEN
//         Date input = Date.from(Instant.parse("2023-05-17T13:45:30Z"));
//         ZonedDateTime zdt = input.toInstant().atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(input), eq(ZonedDateTime.class))).thenReturn(zdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(input, converter);
//         // THEN
//         assertEquals(zdt.toLocalDate(), result);
//         verify(converter).convert(eq(input), eq(ZonedDateTime.class));
//     }

//     @Test
//     void toLocalDate_givenStringIsoDate_returnsParsedDate() {
//         // GIVEN
//         String input = "2023-05-17";
//         LocalDate parsed = LocalDate.parse(input);
//         ZonedDateTime zdt = parsed.atStartOfDay(ZoneId.systemDefault());
//         when(converter.convert(eq(input), eq(ZonedDateTime.class))).thenReturn(zdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(input, converter);
//         // THEN
//         assertEquals(parsed, result);
//         verify(converter).convert(eq(input), eq(ZonedDateTime.class));
//     }

//     @Test
//     void toLocalDate_givenNull_returnsNull() {
//         // GIVEN
//         when(converter.convert(isNull(), eq(ZonedDateTime.class))).thenReturn(null);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(null, converter);
//         // THEN
//         assertNull(result);
//         verify(converter).convert(isNull(), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenBothNull_throwsNullPointerException() {
//         // GIVEN
//         Converter nullConverter = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDate(null, nullConverter));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenNullFrom_throwsNullPointerException() {
//         // GIVEN
//         when(converter.convert(isNull(), eq(ZonedDateTime.class))).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDate(null, converter));
//         verify(converter).convert(isNull(), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenNullConverter_throwsNullPointerException() {
//         // GIVEN
//         Instant instant = Instant.now();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDate(instant, null));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenInstant_returnsCorrespondingDate() {
//         // GIVEN
//         Instant instant = Instant.parse("2021-03-14T10:15:30Z");
//         ZonedDateTime expectedZdt = instant.atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(instant), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(instant, converter);
//         // THEN
//         assertEquals(LocalDate.of(2021, 3, 14), result);
//         verify(converter).convert(eq(instant), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenUtilDate_returnsCorrespondingDate() {
//         // GIVEN
//         Date date = Date.from(Instant.parse("2021-03-14T10:15:30Z"));
//         ZonedDateTime expectedZdt = date.toInstant().atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(date), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(date, converter);
//         // THEN
//         assertEquals(LocalDate.of(2021, 3, 14), result);
//         verify(converter).convert(eq(date), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenTimestamp_truncatesToDate() {
//         // GIVEN
//         Timestamp ts = Timestamp.from(Instant.parse("2021-03-14T10:15:30.123456789Z"));
//         ZonedDateTime expectedZdt = ts.toInstant().atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(ts), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(ts, converter);
//         // THEN
//         assertEquals(LocalDate.of(2021, 3, 14), result);
//         verify(converter).convert(eq(ts), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenSqlDate_returnsSameLocalDate() {
//         // GIVEN
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2022-07-04");
//         ZonedDateTime expectedZdt = sqlDate.toInstant().atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(sqlDate), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(sqlDate, converter);
//         // THEN
//         assertEquals(LocalDate.of(2022, 7, 4), result);
//         verify(converter).convert(eq(sqlDate), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenCalendarNonUtc_convertsCorrectly() {
//         // GIVEN
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         calendar.set(2022, Calendar.DECEMBER, 31, 23, 0, 0);
//         calendar.set(Calendar.MILLISECOND, 0);
//         ZonedDateTime expectedZdt = calendar.toInstant().atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(calendar), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(calendar, converter);
//         // THEN
//         assertEquals(expectedZdt.toLocalDate(), result);
//         verify(converter).convert(eq(calendar), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenZeroEpochMillis_returnsEpochDate() {
//         // GIVEN
//         Long epochMillis = 0L;
//         ZonedDateTime expectedZdt = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(epochMillis), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(epochMillis, converter);
//         // THEN
//         assertEquals(LocalDate.of(1970, 1, 1), result);
//         verify(converter).convert(eq(epochMillis), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenLeapDayString_returnsLeapDay() {
//         // GIVEN
//         String input = "2020-02-29T12:00:00Z";
//         ZonedDateTime expectedZdt = Instant.parse(input).atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(input), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(input, converter);
//         // THEN
//         assertEquals(LocalDate.of(2020, 2, 29), result);
//         verify(converter).convert(eq(input), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenOffsetDateTimePositiveOffset_shiftsDateBackOneDay() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.parse("2021-08-15T00:30:00+02:00");
//         ZonedDateTime expectedZdt = odt.toInstant().atZone(ZoneId.systemDefault());
//         when(converter.convert(eq(odt), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(odt, converter);
//         // THEN
//         assertEquals(LocalDate.of(2021, 8, 14), result);
//         verify(converter).convert(eq(odt), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenZonedDateTimeTokyo_returnsSameDate() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.parse("2021-12-31T23:59:59+09:00[Asia/Tokyo]");
//         ZonedDateTime expectedZdt = zdt.withZoneSameInstant(ZoneId.systemDefault());
//         when(converter.convert(eq(zdt), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(zdt, converter);
//         // THEN
//         assertEquals(zdt.toLocalDate(), result);
//         verify(converter).convert(eq(zdt), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenCustomObject_converterReturnsZonedDateTime() {
//         // GIVEN
//         CustomTemporal custom = new CustomTemporal();
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.parse("2000-01-01T00:00:00Z"), ZoneId.systemDefault());
//         when(converter.convert(eq(custom), eq(ZonedDateTime.class))).thenReturn(zdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(custom, converter);
//         // THEN
//         assertEquals(LocalDate.of(2000, 1, 1), result);
//         verify(converter).convert(eq(custom), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenFarFutureZonedDateTime_returnsSameDate() {
//         // GIVEN
//         ZonedDateTime farFuture = ZonedDateTime.of(9999, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
//         ZonedDateTime expectedZdt = farFuture.withZoneSameInstant(ZoneId.systemDefault());
//         when(converter.convert(eq(farFuture), eq(ZonedDateTime.class))).thenReturn(expectedZdt);
//         // WHEN
//         LocalDate result = InstantConversions.toLocalDate(farFuture, converter);
//         // THEN
//         assertEquals(LocalDate.of(9999, 12, 31), result);
//         verify(converter).convert(eq(farFuture), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenUnsupportedBoolean_throwsIllegalArgumentException() {
//         // GIVEN
//         Boolean unsupported = Boolean.TRUE;
//         when(converter.convert(eq(unsupported), eq(ZonedDateTime.class))).thenThrow(new IllegalArgumentException("Unsupported type"));
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toLocalDate(unsupported, converter));
//         verify(converter).convert(eq(unsupported), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenMalformedString_throwsDateTimeParseException() {
//         // GIVEN
//         String badString = "not-a-date";
//         when(converter.convert(eq(badString), eq(ZonedDateTime.class))).thenThrow(DateTimeParseException.class);
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> InstantConversions.toLocalDate(badString, converter));
//         verify(converter).convert(eq(badString), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenDouble_throwsIllegalArgumentException() {
//         // GIVEN
//         Double unsupported = 3.1415;
//         when(converter.convert(eq(unsupported), eq(ZonedDateTime.class))).thenThrow(new IllegalArgumentException("Unsupported numeric type"));
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toLocalDate(unsupported, converter));
//         verify(converter).convert(eq(unsupported), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_converterReturnsNull_throwsNullPointerException() {
//         // GIVEN
//         Instant instant = Instant.parse("2021-01-01T00:00:00Z");
//         when(converter.convert(eq(instant), eq(ZonedDateTime.class))).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDate(instant, converter));
//         verify(converter).convert(eq(instant), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_converterReturnsWrongType_throwsClassCastException() {
//         // GIVEN
//         Instant instant = Instant.parse("2021-01-01T00:00:00Z");
//         LocalDate wrongReturn = LocalDate.of(2021, 1, 1);
//         // Force a wrong type return via casting
//         when(converter.convert(eq(instant), eq(ZonedDateTime.class))).thenReturn((ZonedDateTime) (Object) wrongReturn);
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> InstantConversions.toLocalDate(instant, converter));
//         verify(converter).convert(eq(instant), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenLongMaxValue_throwsDateTimeException() {
//         // GIVEN
//         Long overflow = Long.MAX_VALUE;
//         when(converter.convert(eq(overflow), eq(ZonedDateTime.class))).thenThrow(DateTimeException.class);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> InstantConversions.toLocalDate(overflow, converter));
//         verify(converter).convert(eq(overflow), eq(ZonedDateTime.class));
//     }

    /* ---------------------------------------------------------------------- */
//     @Test
//     void toLocalDate_givenHugeInstant_throwsDateTimeException() {
//         // GIVEN
//         Instant hugeInstant = Instant.ofEpochSecond(Long.MAX_VALUE, 0);
//         when(converter.convert(eq(hugeInstant), eq(ZonedDateTime.class))).thenThrow(DateTimeException.class);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> InstantConversions.toLocalDate(hugeInstant, converter));
//         verify(converter).convert(eq(hugeInstant), eq(ZonedDateTime.class));
//     }
}