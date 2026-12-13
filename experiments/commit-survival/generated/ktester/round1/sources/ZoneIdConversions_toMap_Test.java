package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.ZoneOffset;
import java.util.stream.Stream;
import java.time.ZoneId;

@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toMap_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are automatically initialised by the extension
        // Ensure a clean mock for each test
        reset(mockConverter);
    }

    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(Arguments.of(ZoneId.of("UTC"), Map.of("zone", "UTC")), Arguments.of(ZoneId.of("America/New_York"), Map.of("zone", "America/New_York")));
    }

    @Test
    void toMap_returnsMapWithZoneString() {
        // given
        ZoneId zoneId = ZoneId.of("America/New_York");
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertTrue(result instanceof CompactLinkedMap, "Result should be a CompactLinkedMap");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(zoneId.toString(), result.get("zone"), "Map should contain the zone ID string under key 'zone'");
    }

    @Test
    void toMap_invalidSource_throwsClassCastException() {
        // given
        Object notAZoneId = "not-a-zone-id";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toMap(notAZoneId, mockConverter), "Casting a non‑ZoneId object should result in ClassCastException");
    }

    /**
     * Valid ZoneId conversion cases (including a plain ZoneId and a mock Converter).
     */
    @ParameterizedTest(name = "{index} => zoneId={0}, expected={1}")
    @MethodSource("validZoneIdProvider")
    void toMap_validZoneId_returnsExpectedMap(ZoneId zoneId, Map<String, Object> expected) {
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertTrue(result instanceof CompactLinkedMap, "Result should be a CompactLinkedMap");
        assertEquals(expected, result, "Map content should match expected");
    }

    /**
     * ZoneOffset (subclass of ZoneId) conversion.
     */
    @Test
    void toMap_zoneOffsetConversion_returnsExpectedMap() {
        // given
        // "+05:00"
        ZoneOffset offset = ZoneOffset.ofHours(5);
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(offset, mockConverter);
        // then
        assertEquals(Map.of("zone", "+05:00"), result, "ZoneOffset should be converted using its toString representation");
    }

    /**
     * ZoneId created with an explicit offset.
     */
    @Test
    void toMap_zoneIdWithExplicitOffset_returnsExpectedMap() {
        // given
        // "UTC+05:30"
        ZoneId zoneId = ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(5, 30));
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, mockConverter);
        // then
        assertEquals(Map.of("zone", "UTC+05:30"), result, "Explicit offset ZoneId should be represented exactly as its toString() value");
    }

    /**
     * Ensure that a Converter mock which would throw on any interaction does not affect the method.
     */
    @Test
    void toMap_customConverterIgnored_stillReturnsMap() {
        // given: a Converter mock that throws on any method call
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        ZoneId zoneId = ZoneId.of("Europe/Paris");
        // when
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, throwingConverter);
        // then
        assertEquals(Map.of("zone", "Europe/Paris"), result, "Method should ignore the converter and succeed");
    }

    /**
     * Two consecutive calls with the same arguments must return distinct map instances.
     */
    @Test
    void toMap_repeatedCallsProduceDistinctMaps() {
        // given
        ZoneId zoneId = ZoneId.of("Asia/Tokyo");
        // when
        Map<String, Object> first = ZoneIdConversions.toMap(zoneId, mockConverter);
        Map<String, Object> second = ZoneIdConversions.toMap(zoneId, mockConverter);
        // then
        assertNotSame(first, second, "Each call should create a new map instance");
        assertEquals(first, second, "Both maps should contain the same content");
    }

    /**
     * Passing {@code null} as the source argument should result in a {@link NullPointerException}
     * because the method casts the argument to {@link ZoneId} without a null‑check.
     */
    @Test
    void toMap_nullFromParameter_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toMap(null, mockConverter), "Casting a null 'from' argument should throw NullPointerException");
    }

    /**
     * Providing an object that is not a {@link ZoneId} (e.g., a plain String) should raise
     * {@link ClassCastException} during the cast.
     */
    @Test
    void toMap_invalidFromType_throwsClassCastException() {
        // given
        Object notAZoneId = "just a string";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneIdConversions.toMap(notAZoneId, mockConverter), "Casting a non‑ZoneId object should result in ClassCastException");
    }

    /**
     * A custom {@link ZoneId} subclass whose {@code toString()} throws an exception.
     * The method should propagate that exception when it attempts to put the value into the map.
     */
    @Test
    void toMap_zoneIdToStringThrows_propagatesException() {
        // given: a mocked ZoneId whose toString() throws
        ZoneId faultyZoneId = mock(ZoneId.class);
        when(faultyZoneId.toString()).thenThrow(new IllegalStateException("toString failure"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ZoneIdConversions.toMap(faultyZoneId, mockConverter), "Exception from ZoneId.toString() should be propagated");
        assertEquals("toString failure", ex.getMessage(), "Exception message should match the one thrown by toString()");
    }
}
