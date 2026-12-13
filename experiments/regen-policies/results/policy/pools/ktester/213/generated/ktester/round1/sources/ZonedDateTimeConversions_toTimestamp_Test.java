package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter // Converter is not used by the method but required by signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito open mocks to avoid memory leaks
        if (mocks != null) {
            mocks.close();
        }
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.parse("2023-03-15T10:15:30+02:00[Europe/Paris]"), Timestamp.from(Instant.parse("2023-03-15T08:15:30Z")), "Convert a ZonedDateTime with a +02:00 offset to a Timestamp"), Arguments.of(ZonedDateTime.parse("2021-12-31T23:59:59-05:00[America/New_York]"), Timestamp.from(Instant.parse("2022-01-01T04:59:59Z")), "End‑of‑year conversion in a -05:00 zone, rolling over to next UTC day"), Arguments.of(ZonedDateTime.parse("1970-01-01T00:00:00Z[UTC]"), Timestamp.from(Instant.EPOCH), "Epoch instant should produce Timestamp(0)"));
    }

    private static Stream<Arguments> boundaryDatesProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.parse("0001-01-01T00:00:00Z[UTC]"), Timestamp.from(Instant.parse("0001-01-01T00:00:00Z")), "Very early date (year 1) conversion"), Arguments.of(ZonedDateTime.parse("9999-12-31T23:59:59.999999999Z[UTC]"), Timestamp.from(Instant.parse("9999-12-31T23:59:59.999999999Z")), "Far future date with maximum nanosecond precision"));
    }

    private static Stream<Arguments> dstTransitionProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.parse("2023-03-26T01:30:00+01:00[Europe/Paris]"), Timestamp.from(Instant.parse("2023-03-26T00:30:00Z")), "Before spring‑forward DST gap in Europe/Paris"), Arguments.of(ZonedDateTime.parse("2023-10-29T02:30:00+02:00[Europe/Paris]"), Timestamp.from(Instant.parse("2023-10-29T00:30:00Z")), "During fall‑back DST overlap in Europe/Paris"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("2023-03-15T10:15:30", ClassCastException.class, "String input should cause ClassCastException"), Arguments.of(LocalDateTime.parse("2023-03-15T10:15:30"), ClassCastException.class, "LocalDateTime (no zone) should cause ClassCastException"));
    }

    private static Stream<Arguments> instantOverflowProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.of(1_000_000_001, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), DateTimeException.class, "Year beyond Instant.MAX should throw DateTimeException"), Arguments.of(ZonedDateTime.of(-1_000_000_001, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), DateTimeException.class, "Year before Instant.MIN should throw DateTimeException"));
    }

    @Test
    void toTimestamp_givenValidZonedDateTime_returnsCorrespondingTimestamp() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(// year, month, day
        2023, // year, month, day
        5, // year, month, day
        10, // hour, minute, second
        12, // hour, minute, second
        30, // hour, minute, second
        45, // nanosecond (123 ms)
        123_000_000, // explicit zone to make the test deterministic
        ZoneId.of("UTC"));
        Timestamp expected = Timestamp.from(zdt.toInstant());
        // WHEN
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);
        // THEN
        assertEquals(expected, actual, "The Timestamp produced should match the instant of the ZonedDateTime");
    }

    @Test
    void toTimestamp_givenNullObject_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toTimestamp(nullObj, mockConverter), "Passing null should result in a NullPointerException due to the cast");
    }

    @Test
    void toTimestamp_givenWrongType_throwsClassCastException() {
        // GIVEN
        Object notAZonedDateTime = "2023-05-10T12:30:45Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toTimestamp(notAZonedDateTime, mockConverter), "Passing an object that is not a ZonedDateTime should result in a ClassCastException");
    }

    // ---------- Normal conversion – various time‑zones ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalConversionProvider")
    void toTimestamp_normalConversion(ZonedDateTime from, Timestamp expected, String description) {
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, description);
    }

    // ---------- Boundary dates ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryDatesProvider")
    void toTimestamp_boundaryDates(ZonedDateTime from, Timestamp expected, String description) {
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, description);
    }

    // ---------- Nanosecond precision preservation ----------
    @Test
    void toTimestamp_nanosecondPrecisionPreserved() {
        ZonedDateTime from = ZonedDateTime.of(2023, 5, 17, 12, 30, 45, 123_456_789, ZoneId.of("Europe/London"));
        Timestamp expected = Timestamp.from(Instant.parse("2023-05-17T11:30:45.123456789Z"));
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, "Nanosecond component should be retained after conversion");
    }

    // ---------- DST transition handling ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("dstTransitionProvider")
    void toTimestamp_dstTransitions(ZonedDateTime from, Timestamp expected, String description) {
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, description);
    }

    // ---------- Zero offset / UTC zone ----------
    @Test
    void toTimestamp_zeroOffsetUtc() {
        ZonedDateTime from = ZonedDateTime.parse("2022-08-15T14:45:00Z[UTC]");
        Timestamp expected = Timestamp.from(Instant.parse("2022-08-15T14:45:00Z"));
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, "UTC ZonedDateTime should map directly to an identical instant");
    }

    // ---------- Custom ZoneOffset without region ----------
    @Test
    void toTimestamp_customZoneOffset() {
        ZonedDateTime from = ZonedDateTime.of(2023, 11, 5, 6, 0, 0, 0, ZoneOffset.of("+05:45"));
        Timestamp expected = Timestamp.from(Instant.parse("2023-11-05T00:15:00Z"));
        Timestamp actual = ZonedDateTimeConversions.toTimestamp(from, mockConverter);
        assertEquals(expected, actual, "Plain ZoneOffset (+05:45) should be converted correctly to UTC");
    }

    // ---------- Invalid type handling ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidTypeProvider")
    void toTimestamp_invalidType(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toTimestamp(from, mockConverter), description);
    }

    // ---------- Instant overflow handling ----------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("instantOverflowProvider")
    void toTimestamp_instantOverflow(ZonedDateTime from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toTimestamp(from, mockConverter), description);
    }
}
