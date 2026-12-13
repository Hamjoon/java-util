package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toMap_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    private static Stream<Arguments> validUuidProvider() {
        UUID fixed = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID random = UUID.randomUUID();
        return Stream.of(Arguments.of(fixed, null), Arguments.of(random, null));
    }

    @Test
    void toMap_returnsMapWithUuidString() {
        // GIVEN
        UUID uuid = UUID.randomUUID();
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(uuid, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.UUID), "Map should contain the UUID key");
        assertEquals(uuid.toString(), result.get(MapConversions.UUID), "Stored value should be the UUID string");
    }

    @Test
    void toMap_nullInput_throwsNullPointerException() {
        // GIVEN
        UUID nullUuid = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> UUIDConversions.toMap(nullUuid, mockConverter), "Passing null as the source should result in NullPointerException");
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN
        String notAUuid = "not-a-uuid";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> UUIDConversions.toMap(notAUuid, mockConverter), "Passing a non‑UUID object should result in ClassCastException");
    }

    /**
     * Valid UUID conversion – both a fixed UUID and a random UUID.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("validUuidProvider")
    void toMap_validUuidConversion(UUID from, Converter converter) {
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(from, converter);
        // THEN
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.UUID), "Result map must contain the UUID key");
        assertEquals(from.toString(), result.get(MapConversions.UUID), "Stored value must match UUID.toString()");
    }

    /**
     * Converter parameter ignored – we supply a Converter that throws if its
     * {@code convert} method is invoked. The method under test must never call it.
     */
    @Test
    void toMap_converterParameterIgnored() {
        // GIVEN: a UUID and a deliberately mis‑behaving Converter
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174001");
        Converter explodingConverter = Mockito.mock(Converter.class);
        // Mark the stub as lenient so Mockito does not treat it as unnecessary
        Mockito.lenient().doAnswer(invocation -> {
            throw new RuntimeException("Converter should not be called");
        }).when(explodingConverter).convert(Mockito.any(), Mockito.any());
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(uuid, explodingConverter);
        // THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(uuid.toString(), result.get(MapConversions.UUID));
    }

    /**
     * The map returned by {@code toMap} must be mutable – after conversion we
     * should be able to add a new entry and retrieve it.
     */
    @Test
    void toMap_mapIsMutableAfterConversion() {
        // GIVEN
        UUID uuid = UUID.randomUUID();
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(uuid, mockConverter);
        // mutate the map
        result.put("extra", "value");
        // THEN
        assertEquals("value", result.get("extra"), "The map should allow adding new entries after conversion");
        // also verify original UUID entry is still present
        assertEquals(uuid.toString(), result.get(MapConversions.UUID));
    }

    /**
     * UUID consisting of all zero bits must be converted to the canonical
     * zero‑UUID string.
     */
    @Test
    void toMap_zeroUuidConversion() {
        // GIVEN
        UUID zeroUuid = new UUID(0L, 0L);
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(zeroUuid, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("00000000-0000-0000-0000-000000000000", result.get(MapConversions.UUID));
    }
}
