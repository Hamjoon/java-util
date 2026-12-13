package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toZoneOffset_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(arguments(ZoneId.of("UTC")), arguments(ZoneId.of("Europe/Paris")), arguments(ZoneId.of("America/New_York")));
    }

    static Stream<Arguments> fixedOffsetProvider() {
        return Stream.of(// ZoneOffset is a ZoneId
        arguments(ZoneOffset.ofHours(5)), // ZoneId created from a fixed offset of -03:30 (minutes must be negative because hours is negative)
        arguments(ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(-3, -30))));
    }

    static Stream<Arguments> maxMinOffsetProvider() {
        return Stream.of(// +18:00
        arguments(ZoneOffset.MAX), // -18:00
        arguments(ZoneOffset.MIN));
    }

    static Stream<Arguments> gmtStyleProvider() {
        return Stream.of(arguments(ZoneId.of("GMT+02:00")), arguments(ZoneId.of("GMT-04:00")));
    }

    static Stream<Arguments> nonNullConverterProvider() {
        return Stream.of(arguments(ZoneId.of("UTC")), arguments(ZoneId.of("Europe/Paris")));
    }

    @Test
    void toZoneOffset_returnsUtcOffsetForUtcZoneId() {
        ZoneId utcZone = ZoneId.of("UTC");
        ZoneOffset result = ZoneIdConversions.toZoneOffset(utcZone, mockConverter);
        assertEquals(ZoneOffset.UTC, result, "The offset for ZoneId 'UTC' should be ZoneOffset.UTC");
    }

    @Test
    void toZoneOffset_returnsFixedOffsetForUtcPlusTwoZoneId() {
        ZoneId plusTwo = ZoneId.of("UTC+02:00");
        ZoneOffset expected = ZoneOffset.ofHours(2);
        ZoneOffset result = ZoneIdConversions.toZoneOffset(plusTwo, mockConverter);
        assertEquals(expected, result, "The offset for ZoneId 'UTC+02:00' should be a fixed +02:00 offset");
    }

    @Test
    void toZoneOffset_throwsClassCastExceptionWhenSourceIsNotZoneId() {
        Object notAZoneId = "I am not a ZoneId";
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toZoneOffset(notAZoneId, mockConverter), "Passing a non‑ZoneId object should result in a ClassCastException");
    }

    /**
     * Tests conversion of typical {@link ZoneId}s (UTC, Europe/Paris, America/New_York)
     * to the correct {@link ZoneOffset} for the current instant.
     */
    @ParameterizedTest(name = "{index} => zoneId={0}")
    @MethodSource("validZoneIdProvider")
    void toZoneOffset_validZoneIds_returnCorrectOffset(ZoneId zoneId) {
        Instant now = Instant.now();
        ZoneOffset expected = zoneId.getRules().getOffset(now);
        ZoneOffset result = ZoneIdConversions.toZoneOffset(zoneId, mockConverter);
        assertEquals(expected, result, () -> "Offset for ZoneId '" + zoneId + "' should be " + expected);
    }

    /**
     * Fixed‑offset {@link ZoneId}s (including {@link ZoneOffset} itself) should
     * return the same offset instance.
     */
    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("fixedOffsetProvider")
    void toZoneOffset_fixedOffsetZoneIds_returnSameOffset(Object from) {
        ZoneOffset expected = ((ZoneId) from).getRules().getOffset(Instant.now());
        ZoneOffset result = ZoneIdConversions.toZoneOffset(from, mockConverter);
        assertEquals(expected, result, () -> "Fixed offset conversion should return " + expected);
    }

    @ParameterizedTest(name = "{index} => offset={0}")
    @MethodSource("maxMinOffsetProvider")
    void toZoneOffset_maxMinOffsets_returnUnchanged(ZoneOffset offset) {
        ZoneOffset result = ZoneIdConversions.toZoneOffset(offset, mockConverter);
        assertEquals(offset, result, () -> "Maximum/minimum offset should be returned unchanged");
    }

    @ParameterizedTest(name = "{index} => zoneId={0}")
    @MethodSource("gmtStyleProvider")
    void toZoneOffset_gmtStyleIds_returnCorrespondingOffset(ZoneId zoneId) {
        ZoneOffset expected = zoneId.getRules().getOffset(Instant.now());
        ZoneOffset result = ZoneIdConversions.toZoneOffset(zoneId, mockConverter);
        assertEquals(expected, result, () -> "GMT style ZoneId '" + zoneId + "' should map to offset " + expected);
    }

    @Test
    void toZoneOffset_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toZoneOffset(null, mockConverter), "Passing null as 'from' should result in NullPointerException");
    }

    @Test
    void toZoneOffset_nonZoneIdFrom_throwsClassCastException() {
        Object notAZoneId = "I am not a ZoneId";
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toZoneOffset(notAZoneId, mockConverter), "Passing a non‑ZoneId object should result in ClassCastException");
    }

    @Test
    void toZoneOffset_customZoneIdWithNullRules_throwsNullPointerException() {
        // Use a Mockito mock to simulate a ZoneId whose getRules() returns null.
        ZoneId custom = mock(ZoneId.class);
        when(custom.getRules()).thenReturn(null);
        // No need to stub getId() – it is not used by the method under test.
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toZoneOffset(custom, mockConverter), "Custom ZoneId returning null rules should cause NPE");
    }

    /**
     * Even when a non‑null {@link Converter} implementation is supplied,
     * the method must ignore it and still produce the correct offset.
     */
    @ParameterizedTest(name = "{index} => zoneId={0}")
    @MethodSource("nonNullConverterProvider")
    void toZoneOffset_nonNullConverter_isIgnored(ZoneId zoneId) {
        // Create a dummy Converter; no stubbing is required because the method under test
        // does not invoke any methods on the Converter.
        Converter dummy = mock(Converter.class);
        Instant now = Instant.now();
        ZoneOffset expected = zoneId.getRules().getOffset(now);
        ZoneOffset result = ZoneIdConversions.toZoneOffset(zoneId, dummy);
        assertEquals(expected, result, () -> "Result should be independent of the provided Converter");
    }
}
