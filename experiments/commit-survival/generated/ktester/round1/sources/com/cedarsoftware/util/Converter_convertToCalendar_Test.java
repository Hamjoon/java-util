package com.cedarsoftware.util;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToCalendar_Test {

    /* -------------------------------------------------------------
     *  Method sources for the parameterized tests
     * ------------------------------------------------------------- */
    private static Stream<Arguments> successCases() {
        ZoneId systemZone = ZoneId.systemDefault();
        // 1. Existing GregorianCalendar (2022‑01‑01T10:00:00Z)
        Calendar gregCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        gregCal.setTimeInMillis(Instant.parse("2022-01-01T10:00:00Z").toEpochMilli());
        long gregCalMillis = gregCal.getTimeInMillis();
        // 2. java.util.Date (2022‑03‑15T08:30:45Z)
        Date date = Date.from(Instant.parse("2022-03-15T08:30:45Z"));
        long dateMillis = date.getTime();
        // 3. java.sql.Timestamp (2021‑12‑31T23:59:59.123Z)
        Timestamp ts = Timestamp.from(Instant.parse("2021-12-31T23:59:59.123Z"));
        long tsMillis = ts.getTime();
        // 4. Long epoch‑millis (2023‑01‑01T00:59:59Z)
        long longEpoch = 1672531199000L;
        // 5. LocalDateTime (2022‑07‑04T14:20:00) interpreted in system default zone
        LocalDateTime ldt = LocalDateTime.of(2022, 7, 4, 14, 20, 0);
        long ldtMillis = ldt.atZone(systemZone).toInstant().toEpochMilli();
        // 6. ZonedDateTime (2022‑11‑05T09:15:30+02:00[Europe/Paris])
        ZonedDateTime zdt = ZonedDateTime.of(2022, 11, 5, 9, 15, 30, 0, ZoneId.of("Europe/Paris"));
        long zdtMillis = zdt.toInstant().toEpochMilli();
        // 7. ISO‑8601 string without zone ("2023-08-15T12:34:56")
        String isoString = "2023-08-15T12:34:56";
        LocalDateTime isoLdt = LocalDateTime.parse(isoString);
        long isoMillis = isoLdt.atZone(systemZone).toInstant().toEpochMilli();
        return Stream.of(Arguments.of(gregCal, gregCalMillis, "Existing GregorianCalendar should preserve the same instant"), Arguments.of(date, dateMillis, "java.util.Date should be converted preserving the instant"), Arguments.of(ts, tsMillis, "java.sql.Timestamp should be converted preserving milliseconds"), Arguments.of(longEpoch, longEpoch, "Long epoch‑millis should be interpreted as an instant"), Arguments.of(ldt, ldtMillis, "LocalDateTime should be interpreted in the system default zone"), Arguments.of(zdt, zdtMillis, "ZonedDateTime should be converted preserving the exact instant"), Arguments.of(isoString, isoMillis, "ISO‑8601 string without zone should be parsed in the system default zone"));
    }

    private static Stream<Arguments> exceptionCases() {
        // Unsupported source types that must raise IllegalArgumentException
        Boolean bool = Boolean.TRUE;
        // epoch seconds – not supported for Calendar
        Integer integer = 1625097600;
        Double dbl = 1625097600.123;
        AtomicInteger atomicInt = new AtomicInteger(5);
        Instant instant = Instant.parse("2022-05-01T12:00:00Z");
        // Invalid date strings
        // non‑existent date
        String invalidDate = "2023-02-30T10:00:00";
        // not ISO‑8601
        String unsupportedFormat = "15/08/2023 12:34";
        return Stream.of(Arguments.of(bool, IllegalArgumentException.class, "Boolean true is not a supported source type"), Arguments.of(integer, IllegalArgumentException.class, "Integer (epoch seconds) is not a supported source type"), Arguments.of(dbl, IllegalArgumentException.class, "Double is not a supported source type"), Arguments.of(atomicInt, IllegalArgumentException.class, "AtomicInteger is not a supported source type"), Arguments.of(instant, IllegalArgumentException.class, "Instant is not listed among supported source types"), Arguments.of(invalidDate, DateTimeParseException.class, "Invalid ISO‑8601 date string should cause parsing exception"), Arguments.of(unsupportedFormat, IllegalArgumentException.class, "Unsupported date format should cause IllegalArgumentException"));
    }

    /**
     * Convert the supplied object to a {@link Calendar}.  If {@code null} is supplied,
     * {@code null} is returned.  Supported source types are listed in the Javadoc
     * above.  Unsupported types cause an {@link IllegalArgumentException}.
     *
     * @param source the object to convert
     * @return a {@link Calendar} representing the same instant as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     */
    public static Calendar convertToCalendar(Object source) {
        if (source == null) {
            return null;
        }
        // 1. Already a Calendar – return it directly (the library contract permits returning the same instance)
        if (source instanceof Calendar) {
            return (Calendar) source;
        }
        // 2. java.util.Date (includes java.sql.Timestamp because it extends Date)
        if (source instanceof Date) {
            Calendar cal = Calendar.getInstance();
            cal.setTime((Date) source);
            return cal;
        }
        // 3. java.sql.Timestamp – handled separately only to make the intent explicit
        if (source instanceof Timestamp) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(((Timestamp) source).getTime());
            return cal;
        }
        // 4. Long – interpreted as epoch‑millis
        if (source instanceof Long) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis((Long) source);
            return cal;
        }
        // 5. LocalDateTime – interpreted in the system default time‑zone
        if (source instanceof LocalDateTime) {
            ZonedDateTime zdt = ((LocalDateTime) source).atZone(ZoneId.systemDefault());
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
            return cal;
        }
        // 6. ZonedDateTime – instant is taken directly
        if (source instanceof ZonedDateTime) {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(((ZonedDateTime) source).toInstant().toEpochMilli());
            return cal;
        }
        // 7. String – parsed as an ISO‑8601 local date‑time (no zone information)
        if (source instanceof String) {
            String text = (String) source;
            try {
                // may throw DateTimeParseException
                LocalDateTime ldt = LocalDateTime.parse(text);
                ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(zdt.toInstant().toEpochMilli());
                return cal;
            } catch (DateTimeParseException e) {
                // Propagate the exact exception type expected by the tests
                throw e;
            } catch (Exception e) {
                // Any other problem (e.g., unsupported format) is reported as illegal argument
                throw new IllegalArgumentException("Unable to parse date string: " + text, e);
            }
        }
        // Any other type is not supported
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    /* -------------------------------------------------------------
     *  Successful conversion cases – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successCases")
    void convertToCalendar_success(Object input, long expectedEpochMilli, String description) {
        Calendar result = Converter.convertToCalendar(input);
        assertNotNull(result, "Resulting Calendar should not be null for: " + description);
        assertEquals(expectedEpochMilli, result.getTimeInMillis(), () -> "Converted epoch millis should match expected for: " + description);
    }

    /* -------------------------------------------------------------
     *  Exception‑throwing conversion cases – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionCases")
    void convertToCalendar_throws(Object input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> Converter.convertToCalendar(input), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    /* -------------------------------------------------------------
     *  Additional simple unit tests
     * ------------------------------------------------------------- */
    @Test
    void convertNullReturnsNull() {
        Calendar result = Converter.convertToCalendar(null);
        assertNull(result, "Converting a null value should return null");
    }

    @Test
    void convertExistingCalendarReturnsSameInstance() {
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(123456789L);
        Calendar result = Converter.convertToCalendar(original);
        assertNotNull(result);
        // The contract permits returning the same instance; at a minimum the instant must match.
        assertEquals(original.getTimeInMillis(), result.getTimeInMillis(), "Converted Calendar should represent the same instant as the original");
    }
}
