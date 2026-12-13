package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toMap_Test {

    /**
     * Shared Converter instance used by the tests.
     */
    private static Converter converter;

    /**
     * Shared Converter instance used by the tests that need a non‑null default converter.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use Mockito to create simple mock Converter instances.
        // The conversion performed by toMap does not rely on any
        // custom Converter configuration, but a non‑null Converter is required by the
        // method signature.
        converter = mock(Converter.class);
        sharedConverter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references.
        converter = null;
        sharedConverter = null;
    }

    /**
     * Provides a stream of valid {@code ZoneId} / {@code ZoneOffset} inputs together
     * with the expected string that should appear under the {@code "zone"} key.
     *
     * The {@code Converter} argument is varied between {@code null} and a mock that
     * simply returns its source argument – the method under test does not use it.
     */
    private static Stream<Arguments> validZoneIdProvider() {
        // Mock converter that returns the source object unchanged.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        return Stream.of(// 1. Standard UTC ZoneId with a non‑null (mock) converter.
        arguments(ZoneId.of("UTC"), mockConverter, "UTC"), // 2. ZoneOffset (subclass of ZoneId) with a null converter.
        arguments(ZoneOffset.ofHours(2), null, "+02:00"), // 3. Region‑based ZoneId with a null converter.
        arguments(ZoneId.of("America/Los_Angeles"), null, "America/Los_Angeles"), // 4. Negative ZoneOffset with a null converter.
        arguments(ZoneOffset.ofHoursMinutes(-5, -30), null, "-05:30"), // 5. GMT‑style ZoneId with a non‑null (mock) converter.
        arguments(ZoneId.of("GMT+03:00"), mockConverter, "GMT+03:00"));
    }

    @Test
    void toMap_returnsMapWithZoneString() {
        // GIVEN
        ZoneId zoneId = ZoneId.of("America/New_York");
        // WHEN
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, sharedConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey("zone"), "Map must contain the key 'zone'");
        assertEquals(zoneId.toString(), result.get("zone"), "The value for key 'zone' must be the ZoneId's string representation");
    }

    @Test
    void toMap_nullZoneId_throwsNullPointerException() {
        // GIVEN
        ZoneId nullZone = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toMap(nullZone, sharedConverter), "Passing a null ZoneId should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected zone=\"{2}\"")
    @MethodSource("validZoneIdProvider")
    void toMap_validZoneIdConversions(Object from, Converter converter, String expectedZone) {
        // WHEN
        Map<String, Object> result = ZoneIdConversions.toMap(from, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey("zone"), "Map must contain the key 'zone'");
        assertEquals(expectedZone, result.get("zone"), () -> "Expected the zone string to be \"" + expectedZone + "\" but was \"" + result.get("zone") + "\"");
    }
}
