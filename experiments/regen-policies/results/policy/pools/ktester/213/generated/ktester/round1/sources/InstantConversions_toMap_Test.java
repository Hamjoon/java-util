package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.INSTANT;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toMap_Test {

    // used only to satisfy the method signature
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // No real Converter is needed; passing null is sufficient for the static method.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> validInstantProvider() {
        return Stream.of(// Normal instant
        Arguments.of(Instant.parse("2023-01-01T12:34:56Z"), "2023-01-01T12:34:56Z"), // Epoch (zero)
        Arguments.of(Instant.EPOCH, "1970-01-01T00:00:00Z"), // Maximum representable instant
        Arguments.of(Instant.MAX, "1000000000-12-31T23:59:59.999999999Z"), // Minimum representable instant
        Arguments.of(Instant.MIN, "-1000000000-01-01T00:00:00Z"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// String representation of an instant
        Arguments.of("2023-01-01T12:34:56Z"), // java.util.Date (not an Instant)
        Arguments.of(Date.from(Instant.now())));
    }

    @Test
    @DisplayName("toMap returns a map with the ISO‑8601 string representation of the Instant")
    void testToMapReturnsCorrectMap() {
        // given
        Instant now = Instant.now();
        // when
        Map<String, Object> result = InstantConversions.toMap(now, converter);
        // then
        assertNotNull(result, "Result map should not be null");
        assertEquals(1, result.size(), "Result map should contain exactly one entry");
        assertTrue(result.containsKey(INSTANT), "Result map should contain the key '" + INSTANT + "'");
        assertEquals(now.toString(), result.get(INSTANT), "The value associated with the key should be the Instant's ISO‑8601 string");
    }

    @Test
    @DisplayName("toMap throws NullPointerException when the source Instant is null")
    void testToMapWithNullInstantThrowsNPE() {
        // given
        Instant nullInstant = null;
        // when / then
        assertThrows(NullPointerException.class, () -> InstantConversions.toMap(nullInstant, converter), "Calling toMap with a null Instant should result in a NullPointerException");
    }

    @Test
    @DisplayName("toMap throws ClassCastException when the source object is not an Instant")
    void testToMapWithInvalidTypeThrowsClassCastException() {
        // given
        String notAnInstant = "2023-01-01T00:00:00Z";
        // when / then
        assertThrows(ClassCastException.class, () -> InstantConversions.toMap(notAnInstant, converter), "Calling toMap with a non‑Instant source should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Group 1 – valid Instant values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Instant {0} -> map value \"{1}\"")
    @MethodSource("validInstantProvider")
    @DisplayName("toMap correctly converts various Instants to a map")
    void testToMapWithValidInstant(Instant instant, String expectedIsoString) {
        // The method does not depend on the Converter, so we pass null.
        Map<String, Object> result = InstantConversions.toMap(instant, null);
        assertNotNull(result, "Result map should never be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(INSTANT), "Result map must contain the key '" + INSTANT + "'");
        assertEquals(expectedIsoString, result.get(INSTANT), "Map value must be the ISO‑8601 representation of the Instant");
    }

    /* -------------------------------------------------------------
     *  Group 2 – null Instant
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("toMap throws NullPointerException when the source Instant is null")
    void testToMapWithNullInstant() {
        // Passing null should cause a NPE when the method attempts to call instant.toString()
        assertThrows(NullPointerException.class, () -> InstantConversions.toMap(null, null), "Calling toMap with a null Instant must throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Group 3 – invalid source types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Invalid type {0}")
    @MethodSource("invalidTypeProvider")
    @DisplayName("toMap throws ClassCastException for non‑Instant inputs")
    void testToMapWithInvalidType(Object invalidSource) {
        assertThrows(ClassCastException.class, () -> InstantConversions.toMap(invalidSource, null), "Calling toMap with a non‑Instant source must throw ClassCastException");
    }
}
