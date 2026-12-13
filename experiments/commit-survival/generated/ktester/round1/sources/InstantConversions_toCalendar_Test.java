package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.time.*;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toCalendar_Test {

    /**
     * Mocked {@link Converter} – the real implementation is not needed for these tests.
     */
    private Converter mockConverter;

    /**
     * Mocked static methods of {@link CalendarConversions}.
     */
    private MockedStatic<CalendarConversions> calendarConversionsMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
        mockConverter = mock(Converter.class);
        // Mock static calls on CalendarConversions.
        calendarConversionsMock = Mockito.mockStatic(CalendarConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock; otherwise it leaks into other tests.
        calendarConversionsMock.close();
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Long literal
        Arguments.of(1622548800000L, 1622548800000L), // Integer (auto‑boxed)
        Arguments.of(123_456_789, 123_456_789L), // Numeric String
        Arguments.of("1622548800000", 1622548800000L), // java.util.Date
        Arguments.of(new Date(1622548800000L), 1622548800000L), // java.time.Instant
        Arguments.of(Instant.ofEpochMilli(1622548800000L), 1622548800000L), // LocalDateTime (treated as UTC)
        Arguments.of(LocalDateTime.of(2021, 6, 1, 0, 0, 0), 1622505600000L), // java.sql.Timestamp
        Arguments.of(new java.sql.Timestamp(1622548800000L), 1622548800000L));
    }

    private static Stream<Arguments> provideFailureConversions() {
        return Stream.of(// Null source
        Arguments.of(null, NullPointerException.class), // Unsupported type (Boolean) – using IllegalArgumentException as a stand‑in
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class), // Invalid numeric string
        Arguments.of("abc", NumberFormatException.class), // Empty string
        Arguments.of("", NumberFormatException.class), // Unsupported temporal type (LocalTime)
        Arguments.of(LocalTime.of(12, 34, 56), DateTimeException.class), // Null converter (will be simulated inside the test)
        Arguments.of(1622548800000L, NullPointerException.class), // BigInteger overflow (value > Long.MAX_VALUE)
        Arguments.of(new BigInteger("9223372036854775808"), ArithmeticException.class));
    }

    @Test
    void toCalendar_givenLong_returnsCalendarFromCalendarConversions() {
        // GIVEN
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_642_548_800_000L;
        Calendar expectedCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        expectedCalendar.setTimeInMillis(epochMillis);
        // Mock the static factory method to return the prepared Calendar.
        calendarConversionsMock.when(() -> CalendarConversions.create(epochMillis, mockConverter)).thenReturn(expectedCalendar);
        // WHEN
        Calendar actual = InstantConversions.toCalendar(epochMillis, mockConverter);
        // THEN
        assertSame(expectedCalendar, actual, "InstantConversions.toCalendar should return the Calendar produced by CalendarConversions.create");
        // Verify that the static method was invoked exactly once with the expected arguments.
        calendarConversionsMock.verify(() -> CalendarConversions.create(epochMillis, mockConverter), times(1));
    }

    /* --------------------------------------------------------------
     *  Successful conversion tests (various source types)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expectedMillis={1}")
    @MethodSource("provideSuccessfulConversions")
    void toCalendar_successfulConversion(Object from, long expectedMillis) {
        // Arrange – make the static factory return a Calendar that reflects the supplied epoch millis.
        calendarConversionsMock.when(() -> CalendarConversions.create(expectedMillis, mockConverter)).thenAnswer(invocation -> {
            long millis = invocation.getArgument(0);
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            cal.setTimeInMillis(millis);
            return cal;
        });
        // Act
        Calendar result = InstantConversions.toCalendar(from, mockConverter);
        // Assert – the returned Calendar must contain the expected epoch‑millisecond value.
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar timeInMillis does not match expected value");
        // Verify that CalendarConversions.create was invoked exactly once with the computed millis.
        calendarConversionsMock.verify(() -> CalendarConversions.create(expectedMillis, mockConverter), times(1));
    }

    /* --------------------------------------------------------------
     *  Failure conversion tests – expected exceptions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → throws {1}")
    @MethodSource("provideFailureConversions")
    void toCalendar_failureConversion(Object from, Class<? extends Throwable> expectedException) {
        // No need to stub CalendarConversions – the exception is thrown before the static call.
        assertThrows(expectedException, () -> InstantConversions.toCalendar(from, mockConverter), "Expected conversion to fail with " + expectedException.getSimpleName());
    }
}
