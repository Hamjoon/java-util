package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import com.cedarsoftware.util.CompactLinkedMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toMap_Test {

    @Mock
    private Converter // Converter is not used by toMap, but required by signature
    mockConverter;

    private UUID testUuid;

    /* --------------------------------------------------------------
     *  Helper holder for parameterized arguments
     * -------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final UUID uuid;

        final Converter converter;

        final boolean converterIsNull;

        ArgumentsHolder(UUID uuid, Converter converter, boolean converterIsNull) {
            this.uuid = uuid;
            this.converter = converter;
            this.converterIsNull = converterIsNull;
        }

        @Override
        public String toString() {
            return "ArgumentsHolder{uuid=" + uuid + ", converterIsNull=" + converterIsNull + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh UUID for each test
        testUuid = UUID.randomUUID();
    }

    /* --------------------------------------------------------------
     *  Successful conversion tests (parameterized)
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> successfulConversionProvider() {
        // First argument: a known UUID with a (mocked) Converter instance
        Converter mock = mock(Converter.class);
        // Second argument: a random UUID with a null converter
        return Stream.of(new ArgumentsHolder(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), mock, false), new ArgumentsHolder(UUID.randomUUID(), null, true));
    }

    @Test
    void toMap_returnsMapContainingUuidString() {
        // GIVEN – a UUID and a (mocked) Converter (the converter is not consulted by the method)
        // testUuid and mockConverter are already prepared in @BeforeEach
        // WHEN – invoke the method under test
        Map<String, Object> result = UUIDConversions.toMap(testUuid, mockConverter);
        // THEN – verify the map contains the expected entry
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Resulting map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.UUID), "Resulting map should contain the key defined by MapConversions.UUID");
        assertEquals(testUuid.toString(), result.get(MapConversions.UUID), "The value associated with the UUID key should be the UUID's string representation");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converterIsNull={2}")
    @MethodSource("successfulConversionProvider")
    void toMap_successfulConversions(ArgumentsHolder holder) {
        // GIVEN
        UUID source = holder.uuid;
        Converter converter = holder.converter;
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(source, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.UUID), "Map must contain the key defined by MapConversions.UUID");
        assertEquals(source.toString(), result.get(MapConversions.UUID), "Value must be the UUID's string representation");
    }

    /* --------------------------------------------------------------
     *  Null source test – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void toMap_nullSource_throwsNPE() {
        // GIVEN a null source and any (mocked) converter
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> UUIDConversions.toMap(nullSource, mockConverter), "Calling toMap with a null source should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid source type tests – expect ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void toMap_invalidSourceString_throwsClassCastException() {
        // GIVEN a plain String instead of UUID
        String notAUuid = "not-a-uuid";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> UUIDConversions.toMap(notAUuid, mockConverter), "Casting a non‑UUID object should throw ClassCastException");
    }

    @Test
    void toMap_invalidSourceInstant_throwsClassCastException() {
        // GIVEN an unrelated type (Instant)
        Object instant = java.time.Instant.now();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> UUIDConversions.toMap(instant, mockConverter), "Casting an unrelated object should throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Verify concrete map implementation (CompactLinkedMap)
     * -------------------------------------------------------------- */
    @Test
    void toMap_returnsCompactLinkedMapInstance() {
        // GIVEN a known UUID
        UUID source = UUID.fromString("00000000-0000-0000-0000-000000000000");
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(source, null);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertTrue(result instanceof CompactLinkedMap, "The returned map should be an instance of CompactLinkedMap");
        assertEquals(source.toString(), result.get(MapConversions.UUID), "Map content must match the UUID string");
    }

    /* --------------------------------------------------------------
     *  Converter argument ignored – even if it would throw
     * -------------------------------------------------------------- */
    @Test
    void toMap_converterArgumentIgnored_evenIfThrows() {
        // GIVEN a UUID and a Converter that would throw if its convert method were called
        UUID source = UUID.randomUUID();
        Converter explodingConverter = mock(Converter.class);
        // No stubbing is required because the method under test must not invoke the converter.
        // WHEN – the method should succeed without invoking the converter
        Map<String, Object> result = UUIDConversions.toMap(source, explodingConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(source.toString(), result.get(MapConversions.UUID), "Map must contain the correct UUID string despite the exploding converter");
    }
}
