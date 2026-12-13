import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all tests – created once for the whole test run.
     */
//     private static Converter converter;

    class MyDateWrapper {

        private final LocalDateTime dateTime;

        MyDateWrapper(LocalDateTime dateTime) {
            this.dateTime = dateTime;
        }

        LocalDateTime getDateTime() {
            return dateTime;
        }
    }

    /**
     * Simple wrapper class used by a few tests.
     */
//     class MyDateWrapper {

        private final LocalDateTime dateTime;

        MyDateWrapper(LocalDateTime dateTime) {
            this.dateTime = dateTime;
        }

        LocalDateTime getDateTime() {
            return dateTime;
        }
    }

//     class MyDateWrapper {

        private final LocalDateTime dateTime;

        MyDateWrapper(LocalDateTime dateTime) {
            this.dateTime = dateTime;
        }

        LocalDateTime getDateTime() {
            return dateTime;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance; the default options are sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing special to clean up.
        converter = null;
    }

//     @Test
//     void shouldReturnSameLocalDateTimeWhenSourceIsLocalDateTime() {
//         LocalDateTime source = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
//         LocalDateTime result = NumberConversions.toLocalDateTime(source, converter);
//         assertEquals(source, result, "LocalDateTime should be returned unchanged");
//     }

//     @Test
//     void shouldConvertInstantToLocalDateTimeUsingSystemDefaultZone() {
//         Instant instant = Instant.parse("2023-05-10T12:30:45Z");
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(instant, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertDateToLocalDateTimeUsingSystemDefaultZone() {
//         Instant instant = Instant.parse("2023-05-10T12:30:45Z");
//         Date date = Date.from(instant);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(date, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertTimestampToLocalDateTimeUsingSystemDefaultZone() {
//         Instant instant = Instant.parse("2023-05-10T12:30:45Z");
//         Timestamp ts = Timestamp.from(instant);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(ts, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertZonedDateTimeToLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
//         ZonedDateTime zdt = ZonedDateTime.of(ldt, ZoneId.of("UTC"));
//         LocalDateTime result = NumberConversions.toLocalDateTime(zdt, converter);
//         assertEquals(ldt, result);
//     }

//     @Test
//     void shouldConvertOffsetDateTimeToLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
//         OffsetDateTime odt = OffsetDateTime.of(ldt, ZoneOffset.UTC);
//         LocalDateTime result = NumberConversions.toLocalDateTime(odt, converter);
//         assertEquals(ldt, result);
//     }

//     @Test
//     void shouldConvertEpochMillisLongToLocalDateTimeUsingSystemDefaultZone() {
//         // 2023-05-10T12:00:00Z
//         long epochMillis = 1684000000000L;
//         Instant instant = Instant.ofEpochMilli(epochMillis);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(epochMillis, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         assertNull(NumberConversions.toLocalDateTime(null, converter));
//     }

//     @Test
//     void shouldConvertCalendarToLocalDateTimeRespectingTimeZone() {
//         // Calendar in UTC representing 2021‑01‑01T00:00:00Z
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1609459200000L);
//         LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(1609459200000L), ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(cal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertIsoStringUsingCustomConverter() {
//         String iso = "2024-02-29T12:34:56";
//         // Custom converter that parses a String into a LocalDateTime
//         Converter stringConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public <T> T convert(Object src, Class<T> tgt) {
//                 return (T) LocalDateTime.parse((String) src);
//             }
//         };
//         LocalDateTime expected = LocalDateTime.of(2024, 2, 29, 12, 34, 56);
//         LocalDateTime result = NumberConversions.toLocalDateTime(iso, stringConverter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertCustomObjectUsingProvidedConverter() {
//         // Simple wrapper class used only for this test
//         class MyDateWrapper {
// 
//             private final LocalDateTime dateTime;
// 
//             MyDateWrapper(LocalDateTime dateTime) {
//                 this.dateTime = dateTime;
//             }
// 
//             LocalDateTime getDateTime() {
//                 return dateTime;
//             }
//         }
//         MyDateWrapper wrapper = new MyDateWrapper(LocalDateTime.of(2025, 5, 5, 5, 5, 5));
//         Converter wrapperConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public <T> T convert(Object src, Class<T> tgt) {
//                 return (T) ((MyDateWrapper) src).getDateTime();
//             }
//         };
//         LocalDateTime result = NumberConversions.toLocalDateTime(wrapper, wrapperConverter);
//         assertEquals(LocalDateTime.of(2025, 5, 5, 5, 5, 5), result);
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForUnsupportedTypeWithoutConverter() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(unsupported, null));
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenSourceIsNullAndConverterIsNull() {
//         // According to the spec this may be NPE or IAE; we assert NPE as documented in the JSON.
//         assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(null, null));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionWhenStringRequiresConverterButNoneProvided() {
//         String iso = "2023-01-01T00:00:00Z";
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(iso, null));
//     }

//     @Test
//     void shouldPropagateDateTimeParseExceptionFromConverter() {
//         String malformed = "2023-13-40T25:61:61";
//         Converter badStringConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public <T> T convert(Object src, Class<T> tgt) {
//                 // will throw DateTimeParseException
//                 return (T) LocalDateTime.parse((String) src);
//             }
//         };
//         assertThrows(DateTimeParseException.class, () -> NumberConversions.toLocalDateTime(malformed, badStringConverter));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForUnsupportedNumericTypeDouble() {
//         Double value = Double.valueOf(12345.67);
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(value, null));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForLocalDateWithoutConverter() {
//         LocalDate date = LocalDate.of(2022, 5, 20);
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(date, null));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionForYearWithoutConverter() {
//         Year year = Year.of(2025);
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(year, null));
//     }

//     @Test
//     void shouldPropagateUncheckedExceptionFromConverter() {
//         String iso = "2023-01-01T00:00:00";
//         Converter explodingConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public <T> T convert(Object src, Class<T> tgt) {
//                 throw new IllegalStateException("conversion failed");
//             }
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> NumberConversions.toLocalDateTime(iso, explodingConverter));
//         assertEquals("conversion failed", ex.getMessage());
//     }
}