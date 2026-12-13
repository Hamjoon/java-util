import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toDate_Test {

    // Not used by the method but required by the signature
    @Mock
//     private Converter converter;

    /**
     * Custom Calendar that throws an exception from {@code getTime()}.
     */
    static class CustomCalendarThrows extends GregorianCalendar {

//         @Override
//         public Date getTime() {
//             throw new IllegalStateException("forced exception from getTime()");
//         }
    }

    /**
     * Provides a stream of valid {@link Calendar} instances together with the
     * expected {@link Date} that should be returned by {@code toDate}.
     */
    private static Stream<Arguments> validCalendarProvider() {
        // 2023‑01‑01T12:34:56.000Z
        Calendar gregorian2023 = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        gregorian2023.setTimeInMillis(Instant.parse("2023-01-01T12:34:56Z").toEpochMilli());
        // 1970‑01‑01T00:00:00.000Z (epoch start)
        Calendar epochCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        epochCalendar.setTimeInMillis(0L);
        // 2000‑02‑29T23:59:59.999Z (leap‑year edge case)
        Calendar leapYear = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        leapYear.setTimeInMillis(Instant.parse("2000-02-29T23:59:59.999Z").toEpochMilli());
        return Stream.of(Arguments.of(gregorian2023, new Date(gregorian2023.getTimeInMillis()), "GregorianCalendar set to 2023‑01‑01T12:34:56Z"), Arguments.of(epochCalendar, new Date(0L), "Default Calendar (epoch start)"), Arguments.of(leapYear, new Date(leapYear.getTimeInMillis()), "GregorianCalendar set to 2000‑02‑29T23:59:59.999Z"));
    }

    /**
     * Supplies inputs that are expected to cause a specific runtime exception.
     */
    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// null 'from' (converter can be null as well – method does not use it)
        Arguments.of(null, NullPointerException.class, "null 'from' should trigger NullPointerException when getTime() is invoked"), // String instead of Calendar
        Arguments.of("2023-01-01", ClassCastException.class, "String input should fail at the cast to Calendar"), // Integer instead of Calendar
        Arguments.of(123, ClassCastException.class, "Integer input should fail at the cast to Calendar"));
    }

//     @Test
//     void toDate_givenCalendar_returnsCorrespondingDate() {
//         // GIVEN
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // deterministic epoch millis
//         calendar.setTimeInMillis(123456789L);
//         // WHEN
//         Date result = CalendarConversions.toDate(calendar, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(calendar.getTime(), result, "The Date returned must match Calendar#getTime()");
//     }

//     @Test
//     void toDate_givenNonCalendar_throwsClassCastException() {
//         // GIVEN
//         Object notACalendar = new Object();
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> CalendarConversions.toDate(notACalendar, converter), "Passing a non‑Calendar object should result in a ClassCastException");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validCalendarProvider")
//     void toDate_givenValidCalendar_returnsMatchingDate(Calendar calendar, Date expected, String description) {
//         // WHEN
//         Date result = CalendarConversions.toDate(calendar, converter);
//         // THEN
//         assertNotNull(result, "Result should never be null for a valid Calendar");
//         assertEquals(expected, result, () -> "Expected Date " + expected + " but got " + result + " for case: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionScenarioProvider")
//     void toDate_givenInvalidInput_throwsExpectedException(Object from, Class<? extends Throwable> expectedException, String description) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> CalendarConversions.toDate(from, null), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }
}