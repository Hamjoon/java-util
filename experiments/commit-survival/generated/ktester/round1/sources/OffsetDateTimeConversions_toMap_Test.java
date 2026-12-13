package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toMap_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate it via an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Provides valid test cases. Each entry supplies a description, the source object,
     * and a map of the expected string values for DATE, TIME and OFFSET.
     */
    private static Stream<Arguments> validInputProvider() {
        return Stream.of(// OffsetDateTime instance
        Arguments.of("OffsetDateTime instance", OffsetDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneOffset.ofHoursMinutes(2, 0)), Map.of(MapConversions.DATE, "2023-05-10", MapConversions.TIME, "14:30:15", MapConversions.OFFSET, "+02:00")), // ZonedDateTime instance (Europe/Paris is UTC+2 on 2023‑05‑10)
        Arguments.of("ZonedDateTime instance (Europe/Paris)", ZonedDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneId.of("Europe/Paris")), Map.of(MapConversions.DATE, "2023-05-10", MapConversions.TIME, "14:30:15", MapConversions.OFFSET, "+02:00")), // java.util.Date (represents an instant in UTC)
        Arguments.of("java.util.Date (UTC instant)", Date.from(Instant.parse("2023-05-10T14:30:15Z")), Map.of(MapConversions.DATE, "2023-05-10", MapConversions.TIME, "14:30:15", MapConversions.OFFSET, "Z")), // java.sql.Timestamp (stores a UTC instant)
        Arguments.of("java.sql.Timestamp (UTC instant)", Timestamp.valueOf("2023-05-10 14:30:15"), Map.of(MapConversions.DATE, "2023-05-10", MapConversions.TIME, "14:30:15", MapConversions.OFFSET, "Z")), // java.time.Instant (UTC)
        Arguments.of("Instant (UTC)", Instant.parse("2023-05-10T14:30:15Z"), Map.of(MapConversions.DATE, "2023-05-10", MapConversions.TIME, "14:30:15", MapConversions.OFFSET, "Z")));
    }

    /**
     * Provides invalid test cases. Each entry supplies a description, the source object,
     * the converter (may be null), and the expected exception class.
     */
    private static Stream<Arguments> invalidInputProvider() {
        // Helper converter for the test cases – we reuse the same concrete Converter instance.
        Converter dummyConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(// Null source object
        Arguments.of("Null source object", null, dummyConverter, NullPointerException.class), // Unsupported type – String
        Arguments.of("Unsupported type – String", "2023-05-10T14:30:15+02:00", dummyConverter, IllegalArgumentException.class), // Null converter
        Arguments.of("Null converter", OffsetDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneOffset.UTC), null, NullPointerException.class), // Unsupported type – Integer
        Arguments.of("Unsupported type – Integer", Integer.valueOf(42), dummyConverter, IllegalArgumentException.class), // LocalDateTime without zone/offset
        Arguments.of("LocalDateTime without zone/offset", LocalDateTime.of(2023, 5, 10, 14, 30, 15), dummyConverter, IllegalArgumentException.class), // OffsetTime without date
        Arguments.of("OffsetTime without date", OffsetTime.of(14, 30, 15, 0, ZoneOffset.ofHours(2)), dummyConverter, IllegalArgumentException.class));
    }

    @Test
    void toMap_givenOffsetDateTime_returnsExpectedMap() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.of(// year
        2023, // month
        1, // day
        15, // hour
        12, // minute
        34, // second
        56, // nano
        789_000_000, ZoneOffset.ofHours(2));
        // WHEN
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        ZonedDateTime zdt = odt.toZonedDateTime();
        assertEquals(zdt.toLocalDate().toString(), result.get(MapConversions.DATE), "DATE entry should match the local date string");
        assertEquals(zdt.toLocalTime().toString(), result.get(MapConversions.TIME), "TIME entry should match the local time string");
        assertEquals(zdt.getOffset().toString(), result.get(MapConversions.OFFSET), "OFFSET entry should match the offset string");
    }

    /**
     * Verify that {@code toMap} returns a map with the expected DATE, TIME and OFFSET
     * entries for each supported source type.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validInputProvider")
    void toMap_validInputs_returnsExpectedMap(String description, Object from, Map<String, String> expected) {
        // WHEN
        Map<String, Object> result = OffsetDateTimeConversions.toMap(from, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        assertEquals(expected.get(MapConversions.DATE), result.get(MapConversions.DATE), "DATE entry should match expected value");
        assertEquals(expected.get(MapConversions.TIME), result.get(MapConversions.TIME), "TIME entry should match expected value");
        assertEquals(expected.get(MapConversions.OFFSET), result.get(MapConversions.OFFSET), "OFFSET entry should match expected value");
    }

    /**
     * Verify that {@code toMap} throws the expected exception for each invalid input scenario.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void toMap_invalidInputs_throwsExpectedException(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toMap(from, conv), description);
    }
}
