package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toTimeZone_Test {

    @Mock
    private Converter // Converter is not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> validIdProvider() {
        return Stream.of(// standard short IDs
        arguments("GMT", "GMT"), arguments("UTC", "UTC"), arguments("PST", "PST"), // IANA IDs
        arguments("America/New_York", "America/New_York"), arguments("Europe/Paris", "Europe/Paris"), // GMT offset style
        arguments("GMT+02:00", "GMT+02:00"), arguments("GMT-05", "GMT-05"));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(arguments("  UTC  ", "UTC"), arguments("\tAmerica/Los_Angeles\n", "America/Los_Angeles"), arguments("  GMT+01:00\t", "GMT+01:00"));
    }

    private static Stream<Arguments> unknownIdProvider() {
        return Stream.of(arguments("UNKNOWN_ZONE"), arguments("invalid-id-123"), arguments("NoSuchZone"));
    }

    private static Stream<Arguments> nonStringProvider() {
        return Stream.of(// Integer
        arguments(12345), // Boolean
        arguments(true), // Double
        arguments(45.67), // Arbitrary Object
        arguments(new Object()));
    }

    @Test
    void toTimeZone_nullInput_returnsNull() {
        // given
        Object from = null;
        // when
        TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
        // then
        assertNull(tz, "Null input should result in null TimeZone");
    }

    @Test
    void toTimeZone_emptyString_returnsNull() {
        // given
        Object from = "";
        // when
        TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
        // then
        assertNull(tz, "Empty string should be trimmed to null and return null TimeZone");
    }

    @Test
    void toTimeZone_whitespaceString_returnsNull() {
        // given
        Object from = "   \t\n  ";
        // when
        TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
        // then
        assertNull(tz, "Whitespace‑only string should be trimmed to null and return null TimeZone");
    }

    @Test
    void toTimeZone_validId_returnsCorrespondingTimeZone() {
        // given
        Object from = "GMT";
        // when
        TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
        // then
        assertNotNull(tz, "Valid time‑zone ID should not return null");
        assertEquals(TimeZone.getTimeZone("GMT"), tz, "Returned TimeZone should match the requested ID");
    }

    @Test
    void toTimeZone_stringWithSurroundingWhitespace_isTrimmedBeforeLookup() {
        // given
        Object from = "  PST  ";
        // when
        TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
        // then
        assertNotNull(tz, "Trimmed valid ID should produce a TimeZone");
        assertEquals(TimeZone.getTimeZone("PST"), tz, "Whitespace should be trimmed before TimeZone lookup");
    }

    @Test
    void toTimeZone_unknownId_returnsGMT() {
        // given
        Object from = "NoSuchZone";
        // when
        TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
        // then
        // TimeZone.getTimeZone returns "GMT" for unknown IDs
        assertNotNull(tz, "Even an unknown ID yields a non‑null TimeZone");
        assertEquals(TimeZone.getTimeZone("GMT"), tz, "Unknown IDs default to GMT");
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' => TimeZone ID=''{1}''")
    @MethodSource("validIdProvider")
    void toTimeZone_validIds_returnsCorrespondingTimeZone(String from, String expectedId) {
        // when
        TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
        // then
        assertNotNull(tz, "Valid time‑zone ID should not return null");
        assertEquals(expectedId, tz.getID(), () -> "Expected TimeZone ID '" + expectedId + "' but got '" + tz.getID() + "'");
    }

    @ParameterizedTest(name = "[{index}] raw=''{0}'' => trimmed ID=''{1}''")
    @MethodSource("whitespaceProvider")
    void toTimeZone_whitespaceTrimmed_beforeLookup(String raw, String expectedId) {
        // when
        TimeZone tz = StringConversions.toTimeZone(raw, mockConverter);
        // then
        assertNotNull(tz, "Trimmed valid ID should produce a TimeZone");
        assertEquals(expectedId, tz.getID(), () -> "Expected TimeZone ID '" + expectedId + "' after trimming but got '" + tz.getID() + "'");
    }

    @ParameterizedTest(name = "[{index}] unknown=''{0}'' => GMT")
    @MethodSource("unknownIdProvider")
    void toTimeZone_unknownId_defaultsToGMT(String unknown) {
        // when
        TimeZone tz = StringConversions.toTimeZone(unknown, mockConverter);
        // then
        assertNotNull(tz, "Even an unknown ID yields a non‑null TimeZone");
        assertEquals("GMT", tz.getID(), () -> "Unknown IDs should default to GMT but got '" + tz.getID() + "'");
    }

    @ParameterizedTest(name = "[{index}] nonString={0}")
    @MethodSource("nonStringProvider")
    void toTimeZone_nonStringInput_throwsClassCastException(Object nonString) {
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toTimeZone(nonString, mockConverter), "Non‑String input should cause a ClassCastException");
    }
}
