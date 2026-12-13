package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZoneId_Test {

    @Mock
    Converter // not used by the method but required by the signature
    mockConverter;

    private static Stream<String> validZoneIdProvider() {
        return Stream.of("America/New_York", "UTC");
    }

    private static Stream<Arguments> fallbackNonGmtProvider() {
        return Stream.of(// "EST" is not a valid IANA ID for ZoneId.of, but TimeZone knows it
        arguments("EST", TimeZone.getTimeZone("EST").toZoneId().getId()), // Offsets like "+02:00" are also handled by TimeZone
        arguments("+02:00", TimeZone.getTimeZone("+02:00").toZoneId().getId()));
    }

    private static Stream<Arguments> nonStringInputProvider() {
        return Stream.of(// Integer
        arguments(12345), // StringBuilder
        arguments(new StringBuilder("UTC")));
    }

    @Test
    void toZoneId_returnsNullWhenStringIsEmpty() {
        // given
        String empty = "";
        // when
        ZoneId result = StringConversions.toZoneId(empty, mockConverter);
        // then
        assertNull(result, "Empty string should result in null");
    }

    @Test
    void toZoneId_parsesValidZoneId() {
        // given a known good zone id
        String zoneIdString = "America/New_York";
        // when
        ZoneId result = StringConversions.toZoneId(zoneIdString, mockConverter);
        // then
        assertNotNull(result, "Result must not be null for a valid ZoneId");
        assertEquals(ZoneId.of(zoneIdString), result, "Result should equal ZoneId.of(\"" + zoneIdString + "\")");
    }

    @Test
    void toZoneId_parsesShortIdUsingTimeZoneFallback() {
        // given – a three‑letter ID that ZoneId.of cannot parse but TimeZone can
        String shortId = "PST";
        // when
        ZoneId result = StringConversions.toZoneId(shortId, mockConverter);
        // then
        assertNotNull(result);
        // The fallback uses TimeZone.toZoneId(), which preserves the original ID
        assertEquals("PST", result.getId());
    }

    @Test
    void toZoneId_throwsWhenUnknownIdLeadsToGMT() {
        // given – an ID that is not recognised; TimeZone.getTimeZone will return GMT
        String unknown = "This/DoesNotExist";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneId(unknown, mockConverter));
        assertTrue(ex.getMessage().contains("Unknown time-zone ID"));
        assertNotNull(ex.getCause());
    }

    @Test
    void toZoneId_returnsNullWhenInputIsNull() {
        // given
        Object nullObj = null;
        // when
        ZoneId result = StringConversions.toZoneId(nullObj, mockConverter);
        // then
        assertNull(result, "Null input should be treated as empty and return null");
    }

    @ParameterizedTest(name = "[{index}] fallback ZoneId for \"{0}\"")
    @MethodSource("fallbackNonGmtProvider")
    void toZoneId_fallbackToTimeZoneWhenZoneIdOfFails(String input, String expectedId) {
        // when
        ZoneId result = StringConversions.toZoneId(input, mockConverter);
        // then
        assertNotNull(result, "Fallback must produce a non‑null ZoneId");
        assertEquals(expectedId, result.getId(), "Fallback ZoneId ID should match the TimeZone ID");
    }

    @Test
    void toZoneId_throwsWhenTimeZoneFallbackIsGMT() {
        // given – an unknown identifier; TimeZone.getTimeZone returns a GMT zone
        String unknown = "This/DoesNotExist";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneId(unknown, mockConverter), "Method must throw IllegalArgumentException when fallback yields GMT");
        assertTrue(ex.getMessage().contains("Unknown time-zone ID"), "Exception message should contain the expected text");
        assertNotNull(ex.getCause(), "Original cause should be preserved");
    }

    @ParameterizedTest(name = "[{index}] non‑String input {0}")
    @MethodSource("nonStringInputProvider")
    void toZoneId_throwsClassCastExceptionForNonString(Object nonString) {
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toZoneId(nonString, mockConverter), "A non‑String argument must cause ClassCastException");
    }
}
