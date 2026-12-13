package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZoneId_Test {

    /**
     * The Converter is not used by {@code toZoneId}, but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides a stream of arguments for {@link #toZoneId_various(Object, ZoneId, Class)}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>The {@code from} value passed to {@code toZoneId}.</li>
     *   <li>The expected {@link ZoneId} (or {@code null} when an exception is expected).</li>
     *   <li>The expected exception type (or {@code null} when a {@link ZoneId} is expected).</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideToZoneIdCases() {
        return Stream.of(// Valid IANA identifier – direct ZoneId.of
        org.junit.jupiter.params.provider.Arguments.of("America/New_York", ZoneId.of("America/New_York"), null), // Valid ISO‑8601 offset ID – direct ZoneId.of
        org.junit.jupiter.params.provider.Arguments.of("+02:00", ZoneId.of("+02:00"), null), // Legacy abbreviation – falls back to TimeZone, not GMT
        org.junit.jupiter.params.provider.Arguments.of("EST", TimeZone.getTimeZone("EST").toZoneId(), null), // Another legacy abbreviation – PST
        org.junit.jupiter.params.provider.Arguments.of("PST", TimeZone.getTimeZone("PST").toZoneId(), null), // UTC – recognised directly by ZoneId.of
        org.junit.jupiter.params.provider.Arguments.of("UTC", ZoneId.of("UTC"), null), // Legacy GMT offset string – not a valid IANA ID, fallback to TimeZone (non‑GMT)
        org.junit.jupiter.params.provider.Arguments.of("GMT+2", TimeZone.getTimeZone("GMT+2").toZoneId(), null), // Legacy GMT offset string that resolves to GMT – should throw
        org.junit.jupiter.params.provider.Arguments.of("GMT+0", null, IllegalArgumentException.class), // Legacy GMT offset string that resolves to GMT – should throw
        org.junit.jupiter.params.provider.Arguments.of("GMT-00:00", null, IllegalArgumentException.class), // Case‑sensitive mismatch – fallback yields GMT → exception
        org.junit.jupiter.params.provider.Arguments.of("gmt+2", null, IllegalArgumentException.class), // Numeric string – no matching zone, fallback yields GMT → exception
        org.junit.jupiter.params.provider.Arguments.of("12345", null, IllegalArgumentException.class), // Unknown IANA identifier that maps to a known TimeZone (e.g., "EST")
        org.junit.jupiter.params.provider.Arguments.of("EST", TimeZone.getTimeZone("EST").toZoneId(), null), // Completely unknown identifier – fallback yields GMT → exception
        org.junit.jupiter.params.provider.Arguments.of("Definitely/NotAZone", null, IllegalArgumentException.class), // String with leading/trailing whitespace – ZoneId.of fails, fallback yields GMT → exception
        org.junit.jupiter.params.provider.Arguments.of("   America/New_York   ", null, IllegalArgumentException.class), // String consisting only of spaces – not considered empty, fallback yields GMT → exception
        org.junit.jupiter.params.provider.Arguments.of("   ", null, IllegalArgumentException.class), // Non‑String input – should cause ClassCastException at the cast site
        org.junit.jupiter.params.provider.Arguments.of(// Integer, not a String
        12345, null, ClassCastException.class));
    }

    @Test
    void toZoneId_nullInput_returnsNull() {
        // given
        Object source = null;
        // when
        ZoneId result = StringConversions.toZoneId(source, mockConverter);
        // then
        assertNull(result, "Null source should produce a null ZoneId");
    }

    @Test
    void toZoneId_emptyString_returnsNull() {
        // given
        Object source = "";
        // when
        ZoneId result = StringConversions.toZoneId(source, mockConverter);
        // then
        assertNull(result, "Empty string should produce a null ZoneId");
    }

    @Test
    void toZoneId_validZoneIdString_returnsZoneId() {
        // given
        String zone = "America/New_York";
        Object source = zone;
        // when
        ZoneId result = StringConversions.toZoneId(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null for a valid zone ID");
        assertEquals(ZoneId.of(zone), result, "Returned ZoneId must match the input string");
    }

    @Test
    void toZoneId_timeZoneRecognisedButNotGMT_returnsConvertedZoneId() {
        // given
        // "UTC" is a known TimeZone ID that is *not* "GMT"
        String tzId = "UTC";
        Object source = tzId;
        // when
        ZoneId result = StringConversions.toZoneId(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null for a recognised TimeZone");
        // TimeZone.getTimeZone("UTC") yields a TimeZone whose ID is "UTC"
        assertEquals(TimeZone.getTimeZone(tzId).toZoneId(), result, "Result should be the ZoneId derived from the TimeZone");
    }

    @Test
    void toZoneId_unknownString_throwsIllegalArgumentException() {
        // given
        // This ID is not recognised by ZoneId.of and also maps to GMT via TimeZone.getTimeZone
        String unknown = "Definitely/NotAZone";
        Object source = unknown;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneId(source, mockConverter), "An unknown zone ID should cause IllegalArgumentException");
        // The message should contain the original string for easier debugging
        assertTrue(ex.getMessage().contains(unknown), "Exception message should contain the problematic zone string");
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' → {2 != null ? {2.getSimpleName()} : {1}}")
    @MethodSource("provideToZoneIdCases")
    void toZoneId_various(Object from, ZoneId expectedZoneId, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception (IllegalArgumentException or ClassCastException)
            Throwable thrown = assertThrows(expectedException, () -> StringConversions.toZoneId(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
            // For IllegalArgumentException we also verify that the message contains the original string when possible
            if (expectedException == IllegalArgumentException.class && from instanceof String) {
                assertTrue(thrown.getMessage().contains((String) from), "Exception message should contain the problematic zone string");
            }
        } else {
            // Expect a non‑null ZoneId result
            ZoneId result = StringConversions.toZoneId(from, mockConverter);
            assertNotNull(result, "Resulting ZoneId should not be null for input: " + from);
            assertEquals(expectedZoneId, result, () -> "Returned ZoneId does not match expected for input: " + from);
        }
    }
}
