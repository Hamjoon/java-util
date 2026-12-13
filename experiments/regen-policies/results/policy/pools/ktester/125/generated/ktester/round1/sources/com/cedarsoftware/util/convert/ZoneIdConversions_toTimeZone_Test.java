package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toTimeZone_Test {

    /**
     * The mock Converter is not used by the method under test, but it is required
     *  by the method signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(// UTC
        Arguments.of(ZoneId.of("UTC"), "UTC"), // IANA region
        Arguments.of(ZoneId.of("America/New_York"), "America/New_York"), // ZoneOffset -5 (should become GMT-05:00)
        Arguments.of(ZoneOffset.ofHours(-5), "GMT-05:00"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("Europe/Paris"), Arguments.of(new Object()));
    }

    @Test
    void toTimeZone_givenValidZoneId_returnsCorrespondingTimeZone() {
        // given
        ZoneId zoneId = ZoneId.of("America/New_York");
        // when
        TimeZone result = ZoneIdConversions.toTimeZone(zoneId, mockConverter);
        // then
        assertNotNull(result, "Resulting TimeZone should not be null");
        assertEquals(TimeZone.getTimeZone(zoneId), result, "TimeZone should be the one obtained from TimeZone.getTimeZone(ZoneId)");
        assertEquals("America/New_York", result.getID(), "TimeZone ID should match the original ZoneId ID");
    }

    @Test
    void toTimeZone_givenUtcZoneId_returnsUtcTimeZone() {
        // given
        ZoneId utc = ZoneId.of("UTC");
        // when
        TimeZone result = ZoneIdConversions.toTimeZone(utc, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(TimeZone.getTimeZone(utc), result);
        assertEquals("UTC", result.getID());
    }

    @Test
    void toTimeZone_givenNullFrom_throwsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toTimeZone(nullFrom, mockConverter), "Passing a null source should result in NPE because the method casts to ZoneId");
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected ID={1}")
    @MethodSource("validZoneIdProvider")
    void toTimeZone_givenValidZoneIdOrOffset_returnsCorrespondingTimeZone(ZoneId input, String expectedId) {
        // when
        TimeZone result = ZoneIdConversions.toTimeZone(input, mockConverter);
        // then
        assertNotNull(result, "Resulting TimeZone should not be null");
        assertEquals(expectedId, result.getID(), "TimeZone ID should match the expected representation");
        // Also verify that the TimeZone returned by the utility method equals the one from the JDK directly
        assertEquals(TimeZone.getTimeZone(input), result, "Utility method should delegate to TimeZone.getTimeZone(ZoneId)");
    }

    @ParameterizedTest(name = "[{index}] from={0} (type {0.getClass()})")
    @MethodSource("invalidTypeProvider")
    void toTimeZone_givenInvalidSourceType_throwsClassCastException(Object invalidInput) {
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toTimeZone(invalidInput, mockConverter), "Providing a non‑ZoneId source should trigger a ClassCastException");
    }

    @Test
    void toTimeZone_givenNullConverter_stillConvertsSuccessfully() {
        // given
        ZoneId zoneId = ZoneId.of("Europe/London");
        // when
        TimeZone result = ZoneIdConversions.toTimeZone(zoneId, null);
        // then
        assertNotNull(result);
        assertEquals("Europe/London", result.getID(), "Conversion should succeed even when the Converter argument is null");
    }

    @Test
    void toTimeZone_customZoneIdWithNullId_throwsNullPointerException() {
        // given: a mocked ZoneId whose getId() returns null
        ZoneId custom = Mockito.mock(ZoneId.class);
        // Use lenient stubbing to avoid UnnecessaryStubbingException
        lenient().when(custom.getId()).thenReturn(null);
        // getRules is not used by the conversion logic, but we stub it leniently to be safe
        lenient().when(custom.getRules()).thenReturn(ZoneId.of("UTC").getRules());
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toTimeZone(custom, null), "A ZoneId returning null from getId() should cause NPE in TimeZone.getTimeZone");
    }

    @Test
    void toTimeZone_customZoneIdThatThrowsOnGetId_propagatesException() {
        // given: a mocked ZoneId whose getId() throws an IllegalStateException
        ZoneId exploding = Mockito.mock(ZoneId.class);
        // Lenient stubbing because the test is interested only in the exception from getId()
        lenient().when(exploding.getId()).thenThrow(new IllegalStateException("bad ID"));
        lenient().when(exploding.getRules()).thenReturn(ZoneId.of("UTC").getRules());
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ZoneIdConversions.toTimeZone(exploding, null), "Exception from getId() should propagate out of toTimeZone");
        assertEquals("bad ID", ex.getMessage());
    }
}
