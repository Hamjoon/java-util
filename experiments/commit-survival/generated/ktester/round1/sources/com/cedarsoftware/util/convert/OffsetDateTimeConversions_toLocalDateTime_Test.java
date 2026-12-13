package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLocalDateTime_Test {

    @Mock
    Converter // mock of the Converter dependency
    mockConverter;

    // mock for static methods of the target class
    MockedStatic<OffsetDateTimeConversions> staticMock;

    /**
     * Simple concrete implementation of {@link Converter} used in the tests.
     * It extends the {@code Converter} class (which is a concrete/abstract class in this library)
     * and provides a trivial {@code convert} implementation that always returns {@code null},
     * because the conversion logic under test does not depend on the converter's behaviour.
     */
//     static class DefaultConverter extends Converter {

//         @Override
//         public Object convert(Object source, Class<?> targetClass) {
//             // The real implementation is not required for the current test suite.
//             // Returning null is sufficient because the conversion logic in
//             // OffsetDateTimeConversions does not rely on the converter for the
//             // scenarios exercised here.
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test so that stubbing can be
        // performed independently for each test case.
        staticMock = mockStatic(OffsetDateTimeConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests.
        if (staticMock != null) {
            staticMock.close();
        }
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(// OffsetDateTime with +02:00 offset – offset is discarded
//         Arguments.of(OffsetDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneOffset.ofHours(2)), LocalDateTime.of(2023, 5, 10, 15, 30, 0), "OffsetDateTime with +02:00 offset should lose the offset and return the same local date‑time."), // ZonedDateTime – local part is extracted
//         Arguments.of(ZonedDateTime.of(2023, 12, 1, 8, 45, 0, 0, ZoneId.of("America/New_York")), LocalDateTime.of(2023, 12, 1, 8, 45, 0), "ZonedDateTime should be converted to its local date‑time component."), // Already a LocalDateTime – should be returned unchanged
//         Arguments.of(LocalDateTime.of(2022, 1, 1, 12, 0, 0), LocalDateTime.of(2022, 1, 1, 12, 0, 0), "A LocalDateTime instance is returned unchanged."), // java.util.Date interpreted as UTC instant
//         Arguments.of(Date.from(Instant.parse("2021-03-15T10:20:30Z")), LocalDateTime.of(2021, 3, 15, 10, 20, 30), "java.util.Date is interpreted as an instant in UTC and converted to LocalDateTime."), // java.sql.Timestamp behaves like Date/Instant
//         Arguments.of(Timestamp.valueOf("2021-03-15 10:20:30"), LocalDateTime.of(2021, 3, 15, 10, 20, 30), "java.sql.Timestamp is treated like a Date/Instant and converted to LocalDateTime."), // Long epoch‑millis interpreted as UTC instant
//         Arguments.of(1609459200000L, LocalDateTime.of(2021, 1, 1, 0, 0, 0), "Long epoch‑millis are interpreted as UTC instant and converted to LocalDateTime."), // ISO‑ZONED‑DATE‑TIME string – offset discarded
//         Arguments.of("2020-06-30T14:45:00+03:00", LocalDateTime.of(2020, 6, 30, 14, 45, 0), "ISO‑ZONED‑DATE‑TIME string is parsed and the offset is discarded."), // ISO‑LOCAL‑DATE‑TIME string – parsed directly
//         Arguments.of("2020-06-30T14:45:00", LocalDateTime.of(2020, 6, 30, 14, 45, 0), "ISO‑LOCAL‑DATE‑TIME string (no offset) is parsed directly to LocalDateTime."));
//     }

//     private static Stream<Arguments> edgeCaseExceptionProvider() {
//         return Stream.of(// null source object
//         Arguments.of(null, NullPointerException.class, "Passing a null source object should result in a NullPointerException."), // non‑parsable string
//         Arguments.of("not-a-date", IllegalArgumentException.class, "A non‑parsable string should cause an IllegalArgumentException."), // impossible date (Feb 30)
//         Arguments.of("2020-02-30T10:00:00", DateTimeException.class, "An impossible date (Feb 30) should trigger a DateTimeException during parsing."), // empty string
//         Arguments.of("", IllegalArgumentException.class, "An empty string cannot be parsed and should result in an IllegalArgumentException."));
//     }

//     private static Stream<Arguments> exceptionScenarioProvider() {
//         return Stream.of(// null Converter
//         Arguments.of(OffsetDateTime.of(2023, 5, 10, 15, 0, 0, 0, ZoneOffset.ofHours(2)), null, NullPointerException.class, "A null Converter should cause a NullPointerException."), // Unsupported Boolean type
//         Arguments.of(Boolean.TRUE, new DefaultConverter(), IllegalArgumentException.class, "Passing an unsupported type (Boolean) should result an IllegalArgumentException."), // OffsetTime – no date component
//         Arguments.of(OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHours(2)), new DefaultConverter(), DateTimeException.class, "OffsetTime contains only a time and offset; without a date component it cannot be converted to a ZonedDateTime."), // java.sql.Date – date without time
//         Arguments.of(new java.sql.Date(1609459200000L), new DefaultConverter(), DateTimeException.class, "java.sql.Date represents a date without time; converting it to LocalDateTime fails with a DateTimeException."), // String containing only a date
//         Arguments.of("2020-06-30", new DefaultConverter(), IllegalArgumentException.class, "A string containing only a date (no time) cannot be parsed into a LocalDateTime."), // Double value – not a supported epoch‑millis representation
//         Arguments.of(12345.67, new DefaultConverter(), IllegalArgumentException.class, "A Double value is not a supported epoch‑millis representation; conversion should fail."));
//     }

    @Test
    void testToLocalDateTimeReturnsCorrectLocalDateTime() {
        // GIVEN
        Object dummyInput = new Object();
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneOffset.UTC);
        LocalDateTime expected = zoned.toLocalDateTime();
        // Stub the static method to return the prepared ZonedDateTime
        staticMock.when(() -> OffsetDateTimeConversions.toZonedDateTime(dummyInput, mockConverter)).thenReturn(zoned);
        // WHEN
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(dummyInput, mockConverter);
        // THEN
        assertEquals(expected, actual, "The LocalDateTime extracted from the stubbed ZonedDateTime should be returned");
    }

    @Test
    void testToLocalDateTimeWhenZonedDateTimeIsNullThrowsNPE() {
        // GIVEN
        Object dummyInput = new Object();
        // Stub the static method to return null
        staticMock.when(() -> OffsetDateTimeConversions.toZonedDateTime(dummyInput, mockConverter)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLocalDateTime(dummyInput, mockConverter), "A null ZonedDateTime should cause a NullPointerException when .toLocalDateTime() is invoked");
    }

    /* --------------------------------------------------------------
     *  Valid conversion scenarios – using the real implementation.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     void testValidConversions(Object from, LocalDateTime expected, String description) {
//         // GIVEN
//         Converter converter = new DefaultConverter();
//         // WHEN
//         LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(from, converter);
//         // THEN
//         assertEquals(expected, actual, description);
//     }

    /* --------------------------------------------------------------
     *  Edge cases and error handling – expecting exceptions.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("edgeCaseExceptionProvider")
//     void testEdgeCasesAndErrorHandling(Object from, Class<? extends Throwable> expectedException, String description) {
//         // GIVEN
//         Converter converter = new DefaultConverter();
//         // WHEN / THEN
//         assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalDateTime(from, converter), description);
//     }

    /* --------------------------------------------------------------
     *  Additional exception scenarios specific to toLocalDateTime.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionScenarioProvider")
//     void testExceptionScenarios(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> OffsetDateTimeConversions.toLocalDateTime(from, converter), description);
//     }
}