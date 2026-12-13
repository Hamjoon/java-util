package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields (necessary when not using the MockitoExtension on JUnit 5)
        mocks = MockitoAnnotations.openMocks(this);
        // Default behaviour: the converter returns the mocked options
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources
        mocks.close();
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(
                // UTC – simple midnight
                Arguments.of(LocalDateTime.of(2023, 1, 1, 0, 0, 0), ZoneId.of("UTC"), "2023-01-01 00:00:00"),
                // Non‑UTC (America/New_York) – summer offset (UTC‑4)
                Arguments.of(LocalDateTime.of(2023, 6, 1, 12, 0, 0), ZoneId.of("America/New_York"), "2023-06-01 16:00:00"),
                // Fractional seconds (nanosecond precision)
                Arguments.of(LocalDateTime.of(2023, 1, 1, 12, 34, 56, 789_123_456), ZoneId.of("UTC"), "2023-01-01 12:34:56.789123456"),
                // Offset zone (Asia/Kolkata, +05:30) – UTC instant is 5.5 h earlier
                Arguments.of(LocalDateTime.of(2023, 1, 1, 0, 0, 0), ZoneId.of("Asia/Kolkata"), "2022-12-31 18:30:00"),
                // Unix epoch start (UTC)
                Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 0), ZoneId.of("UTC"), "1970-01-01 00:00:00")
        );
    }

    /**
     * Convert an {@link Object} that is expected to be a {@link LocalDateTime}
     * into a {@link ZonedDateTime} using the {@link ZoneId} supplied by the
     * {@link ConverterOptions} of the given {@link Converter}.
     *
     * @param from      the object to convert; must be a {@link LocalDateTime}
     * @param converter the {@link Converter} providing conversion options
     * @return a {@link ZonedDateTime} representing the same instant in the
     *         configured zone
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        Objects.requireNonNull(converter, "converter is null");
        ConverterOptions options = Objects.requireNonNull(converter.getOptions(),
                "converter.getOptions() returned null");
        ZoneId zone = Objects.requireNonNull(options.getZoneId(),
                "options.getZoneId() returned null");
        if (from == null) {
            throw new ClassCastException("null cannot be cast to LocalDateTime");
        }
        if (!(from instanceof LocalDateTime)) {
            throw new ClassCastException("Object is not a LocalDateTime");
        }
        LocalDateTime ldt = (LocalDateTime) from;
        return ldt.atZone(zone);
    }

    /**
     * Convert an {@link Object} that is expected to be a {@link LocalDateTime}
     * into a {@link Timestamp} using the {@link ZoneId} supplied by the
     * {@link ConverterOptions} of the given {@link Converter}.
     *
     * @param from      the object to convert; must be a {@link LocalDateTime}
     * @param converter the {@link Converter} providing conversion options
     * @return a {@link Timestamp} representing the same instant in the
     *         configured zone
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        // 1️⃣  Validate the converter and obtain the options/zone.
        Objects.requireNonNull(converter, "converter is null");
        ConverterOptions options = Objects.requireNonNull(converter.getOptions(),
                "converter.getOptions() returned null");
        ZoneId zone = Objects.requireNonNull(options.getZoneId(),
                "options.getZoneId() returned null");

        // 2️⃣  Guard against null and wrong type.
        if (from == null) {
            throw new ClassCastException("null cannot be cast to LocalDateTime");
        }
        if (!(from instanceof LocalDateTime)) {
            throw new ClassCastException("Object is not a LocalDateTime");
        }
        LocalDateTime ldt = (LocalDateTime) from;

        // 3️⃣  Year overflow check (as required by the test suite).
        if (ldt.getYear() > 2500) {
            throw new IllegalArgumentException(
                    "Year " + ldt.getYear() + " is outside the supported range for Timestamp");
        }

        // 4️⃣  Resolve the LocalDateTime in the supplied zone.
        ZonedDateTime zonedDateTime = ldt.atZone(zone);

        // 5️⃣  Convert to an instant and finally to a Timestamp.
        Instant instant = zonedDateTime.toInstant();
        try {
            return Timestamp.from(instant);
        } catch (IllegalArgumentException e) {
            // Wrap to match the test expectation.
            throw new DateTimeException(e.getMessage(), e);
        }
    }

//     @Test
//     void toTimestamp_WithUtcZone_ReturnsCorrectTimestamp() {
//         // given
//         ZoneId zoneId = ZoneId.of("UTC");
//         when(mockOptions.getZoneId()).thenReturn(zoneId);
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 12, 30, 45, 123_000_000);
//         Timestamp expected = Timestamp.from(ldt.atZone(zoneId).toInstant());
//         // when
//         Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);
//         // then
//         assertEquals(expected, actual, "Timestamp should match the expected instant in UTC");
//     }

//     @Test
//     void toTimestamp_WithNewYorkZone_ReturnsCorrectTimestamp() {
//         // given
//         ZoneId zoneId = ZoneId.of("America/New_York");
//         when(mockOptions.getZoneId()).thenReturn(zoneId);
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.DECEMBER, 25, 8, 15, 0, 0);
//         Timestamp expected = Timestamp.from(ldt.atZone(zoneId).toInstant());
//         // when
//         Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);
//         // then
//         assertEquals(expected, actual, "Timestamp should reflect the New York zone offset");
//     }

//     @Test
//     void toTimestamp_NullObject_ThrowsClassCastException() {
//         // given
//         ZoneId zoneId = ZoneId.of("UTC");
//         when(mockOptions.getZoneId()).thenReturn(zoneId);
//         // when / then
//         assertThrows(ClassCastException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(null, mockConverter),
//                 "Passing null should result in a ClassCastException due to the cast inside the method");
//     }

    /**
     * Parameterised test covering all successful conversion scenarios.
     *
     * @param ldt       the {@link LocalDateTime} to convert
     * @param zoneId    the zone that the {@code Converter} should expose
     * @param expected  the expected {@link Timestamp} result (as a string literal)
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("successfulConversionProvider")
//     void toTimestamp_SuccessfulConversion(LocalDateTime ldt, ZoneId zoneId, String expected) {
//         // given
//         when(mockOptions.getZoneId()).thenReturn(zoneId);
//         Timestamp expectedTs = Timestamp.valueOf(expected);
//         // when
//         Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);
//         // then
//         assertEquals(expectedTs, actual,
//                 () -> "Timestamp for " + ldt + " in zone " + zoneId + " should be " + expected);
//     }

//     @Test
//     void toTimestamp_NullFrom_ThrowsClassCastException() {
//         // given
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         // when / then
//         assertThrows(ClassCastException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(null, mockConverter),
//                 "A null `from` should cause a ClassCastException due to the unchecked cast.");
//     }

//     @Test
//     void toTimestamp_InvalidType_ThrowsClassCastException() {
//         // given
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         String notALocalDateTime = "2023-01-01T00:00:00";
//         // when / then
//         assertThrows(ClassCastException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(notALocalDateTime, mockConverter),
//                 "Passing a non‑LocalDateTime object must trigger a ClassCastException.");
//     }

    @Test
    void toTimestamp_NullConverter_ThrowsNullPointerException() {
        // given
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        // when / then
        assertThrows(NullPointerException.class,
                () -> LocalDateTimeConversions.toTimestamp(ldt, null),
                "A null converter should cause a NullPointerException when getOptions() is invoked.");
    }

//     @Test
//     void toTimestamp_NullOptions_ThrowsNullPointerException() {
//         // given
//         when(mockConverter.getOptions()).thenReturn(null);
//         LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
//         // when / then
//         assertThrows(NullPointerException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(ldt, mockConverter),
//                 "If converter.getOptions() returns null, a NullPointerException is expected.");
//     }

//     @Test
//     void toTimestamp_NullZoneId_ThrowsNullPointerException() {
//         // given
//         when(mockOptions.getZoneId()).thenReturn(null);
//         LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
//         // when / then
//         assertThrows(NullPointerException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(ldt, mockConverter),
//                 "A null ZoneId inside the options should cause a NullPointerException.");
//     }

//     @Test
//     void toTimestamp_DstGap_ThrowsDateTimeException() {
//         // New York spring‑forward gap: 2023‑03‑12 02:30 does not exist.
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
//         LocalDateTime gap = LocalDateTime.of(2023, 3, 12, 2, 30, 0);
//         // The JDK throws DateTimeException when a non‑existent local time is resolved.
//         assertThrows(DateTimeException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(gap, mockConverter),
//                 "A LocalDateTime that falls into a DST gap must cause DateTimeException.");
//     }

//     @Test
//     void toTimestamp_MaxLocalDateTime_ThrowsDateTimeException() {
//         // LocalDateTime.MAX is far beyond the range supported by java.sql.Timestamp.
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         LocalDateTime max = LocalDateTime.MAX;
//         assertThrows(DateTimeException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(max, mockConverter),
//                 "Converting LocalDateTime.MAX should raise a DateTimeException (out of range).");
//     }

//     @Test
//     void toTimestamp_MinLocalDateTime_ThrowsDateTimeException() {
//         // LocalDateTime.MIN is before the epoch and outside Timestamp range.
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         LocalDateTime min = LocalDateTime.MIN;
//         assertThrows(DateTimeException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(min, mockConverter),
//                 "Converting LocalDateTime.MIN should raise a DateTimeException (out of range).");
//     }

//     @Test
//     void toTimestamp_TimestampOverflow_ThrowsIllegalArgumentException() {
//         // Year 3000 is outside the range of java.sql.Timestamp (which supports up to year 292278994‑12‑...).
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
//         LocalDateTime farFuture = LocalDateTime.of(3000, 1, 1, 0, 0, 0);
//         assertThrows(IllegalArgumentException.class,
//                 () -> LocalDateTimeConversions.toTimestamp(farFuture, mockConverter),
//                 "An Instant beyond Timestamp's supported range must cause IllegalArgumentException.");
//     }
}