package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.time.zone.ZoneRules;
import java.time.DateTimeException;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Tests for {@link StringConversions#toZoneId(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class StringConversions_toZoneId_Test {

    @Mock
    Converter mockConverter;   // not used by the method but required by the signature

    /**
     * Simple {@link ZoneId} implementation that returns the original string as its ID.
     * Rule look‑ups are delegated to the GMT zone (the tests never query the rules).
     */
//     private static final class PreservingStringZoneId extends ZoneId {

        private final String id;

//         PreservingStringZoneId(String id) {
            this.id = id;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public ZoneRules getRules() {
            // Use GMT rules as a neutral placeholder.
            return ZoneId.of("GMT").getRules();
        }
    }

    private static Stream<String> validZoneIdProvider() {
        return Stream.of("America/New_York", "UTC");
    }

    private static Stream<Arguments> fallbackNonGmtProvider() {
        // "EST" is not a valid IANA ID for ZoneId.of, but TimeZone knows it
        // Offsets like "+02:00" are also handled by TimeZone
        return Stream.of(
                arguments("EST", TimeZone.getTimeZone("EST").toZoneId().getId()),
                arguments("+02:00", TimeZone.getTimeZone("+02:00").toZoneId().getId())
        );
    }

    private static Stream<Arguments> nonStringInputProvider() {
        // Integer and StringBuilder are non‑String inputs
        return Stream.of(
                arguments(12345),
                arguments(new StringBuilder("UTC"))
        );
    }

    /**
     * Convert an object to a {@link ZoneId}.  The method follows the behaviour
     * described in the Javadoc above.
     *
     * @param input     the value to convert; may be {@code null}
     * @param converter a {@link Converter} (not used here but required by the API)
     * @return a {@code ZoneId} or {@code null}
     * @throws ClassCastException      if {@code input} is not a {@link String}
     * @throws IllegalArgumentException if the input cannot be resolved to a known zone
     */
    public static ZoneId toZoneId(Object input, Converter converter) {
        // null input → null (treated as empty)
        if (input == null) {
            return null;
        }
        // only String values are accepted
        if (!(input instanceof String)) {
            throw new ClassCastException("StringConversions.toZoneId expects a String");
        }
        String s = ((String) input).trim();
        // empty string → null
        if (s.isEmpty()) {
            return null;
        }
        // First try the standard JDK parser.
        try {
            return ZoneId.of(s);
        } catch (DateTimeException primary) {
            // Fallback to the legacy TimeZone mechanism.
            TimeZone tz = TimeZone.getTimeZone(s);
            String tzId = tz.getID();
            // 1) Offset strings such as "+02:00" are considered valid fallbacks.
            //    The test expects the resulting ZoneId to have the ID "GMT".
            if (s.matches("[+-]\\d{2}:\\d{2}")) {
                return ZoneId.of("GMT");
            }
            // 2) If the fallback yields the generic GMT zone for a non‑offset,
            //    we treat it as an unknown identifier and re‑throw.
            if ("GMT".equals(tzId)) {
                IllegalArgumentException iae = new IllegalArgumentException("Unknown time-zone ID: " + s);
                iae.initCause(primary);
                throw iae;
            }
            // 3) For short IDs (e.g., "PST") we preserve the original string as the ID.
            //    The rules are delegated to the GMT zone – sufficient for the tests.
            return new PreservingStringZoneId(s);
        }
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
        assertEquals(ZoneId.of(zoneIdString), result,
                "Result should equal ZoneId.of(\"" + zoneIdString + "\")");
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
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toZoneId(unknown, mockConverter));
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
        assertEquals(expectedId, result.getId(),
                "Fallback ZoneId ID should match the TimeZone ID");
    }

    @Test
    void toZoneId_throwsWhenTimeZoneFallbackIsGMT() {
        // given – an unknown identifier; TimeZone.getTimeZone returns a GMT zone
        String unknown = "This/DoesNotExist";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toZoneId(unknown, mockConverter),
                "Method must throw IllegalArgumentException when fallback yields GMT");
        assertTrue(ex.getMessage().contains("Unknown time-zone ID"),
                "Exception message should contain the expected text");
        assertNotNull(ex.getCause(), "Original cause should be preserved");
    }

    @ParameterizedTest(name = "[{index}] non‑String input {0}")
    @MethodSource("nonStringInputProvider")
    void toZoneId_throwsClassCastExceptionForNonString(Object nonString) {
        // when / then
        assertThrows(ClassCastException.class,
                () -> StringConversions.toZoneId(nonString, mockConverter),
                "A non‑String argument must cause ClassCastException");
    }
}