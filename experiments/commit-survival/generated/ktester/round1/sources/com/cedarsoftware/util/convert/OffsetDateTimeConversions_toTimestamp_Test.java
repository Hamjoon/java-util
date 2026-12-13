package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toTimestamp_Test {

    @Mock
    private Converter // Converter is not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// 1. +02:00 offset – instant is 2 hours earlier (UTC)
        Arguments.of("OffsetDateTime with +02:00 offset", OffsetDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.ofHours(2)), Timestamp.valueOf("2023-01-01 10:34:56.0")), // 2. Epoch instant (UTC)
        Arguments.of("OffsetDateTime representing the epoch (UTC)", OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), Timestamp.valueOf("1970-01-01 00:00:00.0")), // 3. -05:00 offset – instant is 5 hours ahead (UTC)
        Arguments.of("OffsetDateTime with -05:00 offset", OffsetDateTime.of(1999, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)), Timestamp.valueOf("2000-01-01 04:00:00.0")));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("String instead of OffsetDateTime", "2023-01-01T12:34:56"), Arguments.of("Integer instead of OffsetDateTime", 12345));
    }

    @Test
    void toTimestamp_givenValidOffsetDateTime_returnsCorrespondingTimestamp() {
        // given
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        // when
        Timestamp result = OffsetDateTimeConversions.toTimestamp(odt, mockConverter);
        // then
        assertNotNull(result, "Resulting Timestamp should not be null");
        assertEquals(odt.toInstant().toEpochMilli(), result.getTime(), "Timestamp milliseconds should match the instant milliseconds");
        assertEquals(odt.toInstant().getNano(), result.getNanos(), "Timestamp nanos should match the instant nanos");
    }

    @Test
    void toTimestamp_givenNonOffsetDateTime_throwsClassCastException() {
        // given
        Object notAnOffsetDateTime = "2023-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toTimestamp(notAnOffsetDateTime, mockConverter), "Converting a non‑OffsetDateTime should throw ClassCastException");
    }

    @Test
    void toTimestamp_givenNullInput_throwsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toTimestamp(nullInput, mockConverter), "Converting null should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Valid conversion test cases (group: "toTimestamp - valid conversions")
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toTimestamp_validConversions(String description, OffsetDateTime input, Timestamp expected) {
        // when
        // converter not needed
        Timestamp result = OffsetDateTimeConversions.toTimestamp(input, null);
        // then
        assertNotNull(result, "Resulting Timestamp should not be null");
        assertEquals(expected.getTime(), result.getTime(), "Timestamp milliseconds should match expected value");
        assertEquals(expected.getNanos(), result.getNanos(), "Timestamp nanos should match expected value");
    }

    /* -------------------------------------------------------------
     *  Null input test case (group: "toTimestamp - null from")
     * ------------------------------------------------------------- */
    @Test
    void toTimestamp_nullFrom_throwsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toTimestamp(nullInput, null), "Converting a null 'from' should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Invalid type test cases (group: "toTimestamp - invalid type")
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTypeProvider")
    void toTimestamp_invalidType(String description, Object invalidInput) {
        // when / then
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toTimestamp(invalidInput, null), "Converting a non‑OffsetDateTime should throw ClassCastException");
    }
}
