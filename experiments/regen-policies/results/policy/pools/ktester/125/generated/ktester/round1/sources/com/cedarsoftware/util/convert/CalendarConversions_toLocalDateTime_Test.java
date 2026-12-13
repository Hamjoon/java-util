import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toLocalDateTime_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
//     private static Converter converter;

    /**
     * Shared {@link Converter} instance used by the majority of test methods.
     */
//     private static Converter realConverter;

    /**
     * A mock {@link Converter} that can be programmed to throw on unsupported inputs.
     */
    @Mock
//     private Converter dummyConverter;

    /**
     * Dummy class used in one of the tests.
     */
    class Dummy {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
        // For the tests that need a “real” converter (i.e., not the mock), reuse the same instance.
        realConverter = converter;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the dummy converter to behave like the real one for supported types
        // and to throw the appropriate exceptions for the unsupported cases used in the
        // parameterised exception test.
        lenient().when(dummyConverter.convert(any(), eq(ZonedDateTime.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            // Supported types – delegate to the real converter.
            if (src instanceof Date || src instanceof Calendar || src instanceof LocalDateTime || src instanceof ZonedDateTime || src instanceof OffsetDateTime || src instanceof Timestamp) {
                return CalendarConversions_toLocalDateTime_Test.realConverter.convert(src, ZonedDateTime.class);
            }
            // Unsupported types – mimic the behaviour of the real Converter by
            // throwing a ConversionException (which is a RuntimeException).
            if (src instanceof Boolean) {
                throw new IllegalArgumentException("Cannot convert Boolean to ZonedDateTime");
            }
            if (src instanceof LocalDate) {
                throw new DateTimeException("LocalDate lacks time component");
            }
            if (src instanceof LocalTime) {
                throw new DateTimeException("LocalTime lacks date component");
            }
            if (src instanceof String) {
                throw new IllegalArgumentException("String not parsable as date‑time");
            }
            // Fallback – also illegal.
            throw new IllegalArgumentException("Unsupported type: " + src.getClass());
        });
    }

    /**
     * Provides Calendar instances with different time‑zones together with the
     * expected {@link LocalDateTime} result (zone information is stripped).
     */
    private static Stream<Arguments> calendarProvider() {
        // Calendar set to UTC – fields represent 2023‑03‑15T10:20:30
        Calendar utcCal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        utcCal.set(2023, Calendar.MARCH, 15, 10, 20, 30);
        utcCal.set(Calendar.MILLISECOND, 0);
        // Calendar set to America/Los_Angeles (UTC‑08) – same wall‑clock fields.
        Calendar laCal = new GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles"));
        laCal.set(2023, Calendar.MARCH, 15, 2, 20, 30);
        laCal.set(Calendar.MILLISECOND, 0);
        return Stream.of(Arguments.of(utcCal, LocalDateTime.of(2023, 3, 15, 10, 20, 30)), Arguments.of(laCal, LocalDateTime.of(2023, 3, 15, 2, 20, 30)));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "null source should cause NPE"), Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean source should be rejected"), Arguments.of(LocalDate.of(2023, 3, 15), DateTimeException.class, "LocalDate lacks time component"), Arguments.of(LocalTime.of(10, 20, 30), DateTimeException.class, "LocalTime lacks date component"), Arguments.of("not-a-date-time", IllegalArgumentException.class, "Invalid string should be rejected"));
    }

    /**
     * Verifies that a {@link java.util.Date} is correctly converted to {@link LocalDateTime}.
     */
//     @Test
//     void toLocalDateTime_fromDate() {
//         // given
//         // 2022‑01‑01T00:00:00Z
//         long epochMilli = 1640995200000L;
//         Date date = new Date(epochMilli);
//         LocalDateTime expected = converter.convert(date, LocalDateTime.class);
//         // when
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(date, converter);
//         // then
//         assertEquals(expected, actual, "Conversion from java.util.Date should match Converter's conversion");
//     }

    /**
     * Verifies that a {@link java.sql.Timestamp} is correctly converted.
     */
//     @Test
//     void toLocalDateTime_fromTimestamp() {
//         // given
//         // 2022‑01‑01T00:00:00.123Z
//         long epochMilli = 1640995200123L;
//         Timestamp ts = new Timestamp(epochMilli);
//         LocalDateTime expected = converter.convert(ts, LocalDateTime.class);
//         // when
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(ts, converter);
//         // then
//         assertEquals(expected, actual, "Conversion from java.sql.Timestamp should match Converter's conversion");
//     }

    /**
     * Verifies that a {@link java.time.LocalDateTime} instance is returned unchanged.
     */
//     @Test
//     void toLocalDateTime_fromLocalDateTime() {
//         // given
//         LocalDateTime source = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
//         LocalDateTime expected = converter.convert(source, LocalDateTime.class);
//         // when
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(source, converter);
//         // then
//         assertEquals(expected, actual, "Conversion from LocalDateTime should return the same value");
//     }

    /**
     * Verifies that a {@link java.util.Calendar} is correctly converted.
     */
//     @Test
//     void toLocalDateTime_fromCalendar() {
//         // given
//         Calendar cal = Calendar.getInstance();
//         // 2022‑01‑01T00:00:00Z
//         cal.setTimeInMillis(1640995200000L);
//         LocalDateTime expected = converter.convert(cal, LocalDateTime.class);
//         // when
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(cal, converter);
//         // then
//         assertEquals(expected, actual, "Conversion from Calendar should match Converter's conversion");
//     }

    /**
     * Verifies that a {@link java.time.ZonedDateTime} is correctly converted.
     */
//     @Test
//     void toLocalDateTime_fromZonedDateTime() {
//         // given
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
//         LocalDateTime expected = converter.convert(zdt, LocalDateTime.class);
//         // when
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(zdt, converter);
//         // then
//         assertEquals(expected, actual, "Conversion from ZonedDateTime should match Converter's conversion");
//     }

    /**
     * Verifies that a {@link java.time.OffsetDateTime} is correctly converted.
     */
//     @Test
//     void toLocalDateTime_fromOffsetDateTime() {
//         // given
//         OffsetDateTime odt = OffsetDateTime.of(2022, 2, 2, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
//         LocalDateTime expected = converter.convert(odt, LocalDateTime.class);
//         // when
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(odt, converter);
//         // then
//         assertEquals(expected, actual, "Conversion from OffsetDateTime should match Converter's conversion");
//     }

    /**
     * Verifies that passing {@code null} results in a {@link NullPointerException}
     * (the implementation calls {@code toZonedDateTime(...).toLocalDateTime()} directly).
     */
//     @Test
//     void toLocalDateTime_nullInput_throwsNPE() {
//         // given
//         Object nullObj = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> CalendarConversions.toLocalDateTime(nullObj, CalendarConversions_toLocalDateTime_Test.converter), "Null input should cause NullPointerException");
//     }

    /**
     * Verifies that an unsupported type (e.g., an arbitrary POJO) results in a
     * conversion exception thrown by the underlying {@link Converter}.
     */
//     @Test
//     void toLocalDateTime_unsupportedType_throwsException() {
//         // given
//         Dummy dummy = new Dummy();
//         // Converter throws a RuntimeException (ConversionException) for unsupported types
//         assertThrows(RuntimeException.class, () -> CalendarConversions.toLocalDateTime(dummy, CalendarConversions_toLocalDateTime_Test.converter), "Unsupported source type should cause a conversion exception");
//     }

//     @ParameterizedTest(name = "Calendar [{index}] → {1}")
//     @MethodSource("calendarProvider")
//     void toLocalDateTime_fromCalendar_withZones(java.util.Calendar calendar, java.time.LocalDateTime expected) {
//         // The method should ignore the calendar's time‑zone when extracting the
//         // local date‑time fields.
//         LocalDateTime actual = CalendarConversions.toLocalDateTime(calendar, realConverter);
//         assertEquals(expected, actual, "Conversion should retain the calendar's wall‑clock fields irrespective of its zone");
//     }

//     @ParameterizedTest(name = "Exception case [{index}]: {2}")
//     @MethodSource("exceptionProvider")
//     void toLocalDateTime_exceptions(Object source, Class<? extends Throwable> expectedException, String description) {
//         // Use the dummyConverter mock which is pre‑configured to throw the appropriate
//         // exception for the unsupported inputs.
//         assertThrows(expectedException, () -> CalendarConversions.toLocalDateTime(source, dummyConverter), description);
//     }
}