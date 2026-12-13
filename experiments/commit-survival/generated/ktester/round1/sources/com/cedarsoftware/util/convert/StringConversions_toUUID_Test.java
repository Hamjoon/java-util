package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toUUID_Test {

    @Mock
    private Converter // Converter is not used by toUUID, but required by signature
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation
        // Ensure the mock has no unexpected stubbing
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mockConverter was not interacted with,
        // confirming that toUUID does not depend on the Converter instance.
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> successfulUuidProvider() {
        return Stream.of(// well‑formed lower‑case UUID
        Arguments.of("123e4567-e89b-12d3-a456-426655440000", UUID.fromString("123e4567-e89b-12d3-a456-426655440000")), // case‑insensitive (upper‑case) UUID – UUID.fromString accepts it
        Arguments.of("123E4567-E89B-12D3-A456-426655440000", UUID.fromString("123E4567-E89B-12D3-A456-426655440000")));
    }

    private static Stream<Arguments> illegalUuidProvider() {
        return Stream.of(// malformed formats
        Arguments.of("not-a-uuid"), // missing hyphens
        Arguments.of("123e4567e89b12d3a456426655440000"), // non‑hex chars
        Arguments.of("123e4567-e89b-12d3-a456-42665544ZZZZ"), // empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // braces
        Arguments.of("{123e4567-e89b-12d3-a456-426655440000}"), // surrounding spaces
        Arguments.of(" 123e4567-e89b-12d3-a456-426655440000 "), // leading newline
        Arguments.of("\n123e4567-e89b-12d3-a456-426655440000"), // trailing chars
        Arguments.of("123e4567-e89b-12d3-a456-426655440000XYZ"), // embedded tab
        Arguments.of("123e4567-e89b-12d3-\t-a456-426655440000"));
    }

    @Test
    void toUUID_ValidString_ReturnsCorrectUUID() {
        // given
        String uuidString = "123e4567-e89b-12d3-a456-426614174000";
        // when
        UUID result = StringConversions.toUUID(uuidString, mockConverter);
        // then
        assertNotNull(result, "Resulting UUID should not be null");
        assertEquals(UUID.fromString(uuidString), result, "The UUID should match the parsed value");
    }

    @Test
    void toUUID_InvalidString_ThrowsIllegalArgumentException() {
        // given
        String badUuid = "not-a-valid-uuid";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(badUuid, mockConverter), "Invalid UUID string should cause IllegalArgumentException");
        assertTrue(ex.getCause() instanceof IllegalArgumentException || ex.getCause() instanceof java.lang.IllegalArgumentException, "Cause should be the exception thrown by UUID.fromString");
        assertTrue(ex.getMessage().contains(badUuid), "Exception message should contain the offending string");
    }

    @Test
    void toUUID_NullInput_ThrowsIllegalArgumentException() {
        // given
        Object nullInput = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(nullInput, mockConverter), "Null input should cause IllegalArgumentException");
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException when UUID.fromString receives null");
    }

    /* -------------------------------------------------------------
     *  Successful conversions – the method should return the exact UUID.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] valid UUID string \"{0}\"")
    @MethodSource("successfulUuidProvider")
    void toUUID_ValidString_ReturnsExpectedUUID(String input, UUID expected) {
        // when
        UUID result = StringConversions.toUUID(input, mockConverter);
        // then
        assertNotNull(result, "Resulting UUID should not be null");
        assertEquals(expected, result, "Parsed UUID should match the expected value");
    }

    /* -------------------------------------------------------------
     *  Non‑String input – the explicit cast triggers ClassCastException
     *  before any UUID parsing occurs.
     * ------------------------------------------------------------- */
    @Test
    void toUUID_NonStringInput_ThrowsClassCastException() {
        Integer nonString = 12345;
        assertThrows(ClassCastException.class, () -> StringConversions.toUUID(nonString, mockConverter), "Passing a non‑String should cause ClassCastException");
    }
}