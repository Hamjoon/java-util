package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.ZoneOffset;
import java.util.stream.Stream;

class ZoneIdConversions_toMap_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use default options – no special configuration required for this conversion.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(// Standard UTC ZoneId
        Arguments.of(ZoneId.of("UTC"), "UTC"), // Regional ZoneId
        Arguments.of(ZoneId.of("America/New_York"), "America/New_York"), // ZoneOffset implements ZoneId
        Arguments.of(ZoneOffset.ofHours(2), "+02:00"), // GMT‑style offset ZoneId
        Arguments.of(ZoneId.of("GMT+05:30"), "GMT+05:30"), // System default – value depends on the environment, so we compute it dynamically
        Arguments.of(ZoneId.systemDefault(), ZoneId.systemDefault().toString()));
    }

    private static Stream<Arguments> invalidFromProvider() {
        return Stream.of(// Null source – the cast to ZoneId triggers NPE
        Arguments.of(null, NullPointerException.class), // Not a ZoneId – explicit cast triggers ClassCastException
        Arguments.of("not a zone", ClassCastException.class));
    }

    @Test
    @DisplayName("toMap returns a map containing the zone ID string")
    void testToMapReturnsCorrectMap() {
        // given
        ZoneId zoneId = ZoneId.of("America/New_York");
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, converter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey("zone"), "Map must contain the key \"zone\"");
        assertEquals(zoneId.toString(), result.get("zone"), "The value for key \"zone\" must be the ZoneId's string representation");
    }

    @Test
    @DisplayName("toMap throws NullPointerException when source is null")
    void testToMapWithNullSourceThrowsNPE() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toMap(nullSource, converter), "Calling toMap with a null source should throw NullPointerException");
    }

    @Test
    @DisplayName("toMap throws ClassCastException when source is not a ZoneId")
    void testToMapWithInvalidSourceThrowsClassCastException() {
        // given
        Object notAZoneId = "not-a-zone-id";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toMap(notAZoneId, converter), "Calling toMap with a non‑ZoneId source should throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "Valid ZoneId inputs" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected zone=\"{1}\"")
    @MethodSource("validZoneIdProvider")
    @DisplayName("toMap returns correct map for valid ZoneId/ZoneOffset inputs")
    void testToMapValidInputs(Object from, String expectedZone) {
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(from, null);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey("zone"), "Map must contain the key \"zone\"");
        assertEquals(expectedZone, result.get("zone"), "The value for key \"zone\" must match the expected identifier");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "Null and invalid 'from' values" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("invalidFromProvider")
    @DisplayName("toMap throws expected exception for null or non‑ZoneId inputs")
    void testToMapInvalidInputs(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> ZoneIdConversions.toMap(from, null), "Calling toMap with an invalid source should throw " + expectedException.getSimpleName());
    }

    @Test
    @DisplayName("toMap works with a non‑null Converter argument (method ignores it)")
    void testToMapWithNonNullConverter() {
        // given
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        // Create a Converter with default (empty) options via an anonymous subclass.
        Converter customConverter = new Converter(new ConverterOptions() {
        });
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, customConverter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(zoneId.toString(), result.get("zone"), "The method should ignore the Converter argument and return the correct zone string");
    }
}
