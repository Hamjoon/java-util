package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class UUIDConversions_toMap_Test {

    /**
     * Shared Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter does not influence the behaviour of UUIDConversions.toMap,
        // but we provide a real instance to satisfy the method signature.
        // Use the constructor that accepts ConverterOptions; the default options are sufficient.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

    private static Stream<Arguments> validUuidProvider() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        // The specification uses a null converter; passing null is safe because the method never dereferences it.
        return Stream.of(Arguments.of(uuid, null));
    }

    private static Stream<Arguments> nullUuidProvider() {
        // Both parameters are null as per the JSON test case.
        return Stream.of(Arguments.of(null, null));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// String that is not a UUID
        Arguments.of("some-random-string", null), // Integer value
        Arguments.of(12345, null));
    }

    @Test
    void toMap_returnsMapContainingUuidString() {
        // GIVEN
        UUID uuid = UUID.randomUUID();
        // WHEN
        Map<String, Object> result = UUIDConversions.toMap(uuid, converter);
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(uuid.toString(), result.get(MapConversions.UUID), "Map entry should contain the UUID string under the correct key");
    }

    @Test
    void toMap_throwsClassCastException_whenSourceIsNotUuid() {
        // GIVEN
        String notUuid = "not-a-uuid";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> UUIDConversions.toMap(notUuid, converter), "Passing a non‑UUID object should result in ClassCastException");
    }

    @Test
    void toMap_throwsNullPointerException_whenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> UUIDConversions.toMap(nullSource, converter), "Passing null as the source should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Group: Invalid type for UUID conversion
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] invalid type ''{0}''")
    @MethodSource("invalidTypeProvider")
    void toMap_throwsClassCastException_whenSourceIsInvalid(Object from, Converter inputConverter) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> UUIDConversions.toMap(from, inputConverter), "Passing a non‑UUID object should result in ClassCastException");
    }
}