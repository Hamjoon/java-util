package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toUUID_Test {

    /**
     * The Converter is not used by {@code StringConversions.toUUID}, but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validUuidProvider() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        return Stream.of(// normal lower‑case representation
        Arguments.of("123e4567-e89b-12d3-a456-426614174000", uuid), // upper‑case representation – UUID parsing is case‑insensitive
        Arguments.of("123E4567-E89B-12D3-A456-426614174000", uuid));
    }

    private static Stream<Arguments> invalidUuidProvider() {
        return Stream.of(// completely malformed
        Arguments.of("not-a-uuid"), // empty string
        Arguments.of(""), // leading whitespace
        Arguments.of(" 123e4567-e89b-12d3-a456-426614174000"), // trailing whitespace
        Arguments.of("123e4567-e89b-12d3-a456-426614174000 "), // control characters surrounding a valid UUID
        Arguments.of("\t123e4567-e89b-12d3-a456-426614174000\n"));
    }

    @Test
    void toUUID_ValidString_ReturnsExpectedUUID() {
        // given
        String uuidString = "123e4567-e89b-12d3-a456-426614174000";
        // when
        UUID result = StringConversions.toUUID(uuidString, mockConverter);
        // then
        assertEquals(UUID.fromString(uuidString), result);
    }

    @Test
    void toUUID_InvalidString_ThrowsIllegalArgumentException() {
        // given
        String invalid = "not-a-uuid";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(invalid, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to convert"));
        // The cause should be the exception thrown by UUID.fromString
        assertNotNull(ex.getCause());
    }

    @Test
    void toUUID_NullInput_ThrowsIllegalArgumentException() {
        // given
        Object nullObj = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(nullObj, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to convert"));
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] valid UUID string ''{0}''")
    @MethodSource("validUuidProvider")
    void toUUID_ValidStrings_ReturnsExpectedUUID(String input, UUID expected) {
        // when
        UUID result = StringConversions.toUUID(input, mockConverter);
        // then
        assertEquals(expected, result, "The UUID returned should match the expected value.");
    }

    @ParameterizedTest(name = "[{index}] invalid UUID string ''{0}''")
    @MethodSource("invalidUuidProvider")
    void toUUID_InvalidStrings_ThrowsIllegalArgumentException(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(input, mockConverter), "An invalid UUID string should cause IllegalArgumentException.");
        // Verify that the message contains the offending input.
        assertTrue(ex.getMessage().contains("Unable to convert '" + input + "' to UUID"), "Exception message should reference the original input.");
        // The cause should be the exception thrown by UUID.fromString (usually IllegalArgumentException).
        assertNotNull(ex.getCause(), "The original cause must be preserved.");
    }

    @Test
    void toUUID_NullInput_ThrowsIllegalArgumentExceptionWithCause() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toUUID(null, mockConverter), "Passing null should result in IllegalArgumentException.");
        assertTrue(ex.getMessage().contains("Unable to convert 'null' to UUID"), "Exception message should mention the literal 'null' input.");
        assertNotNull(ex.getCause(), "Cause must be present.");
        assertTrue(ex.getCause() instanceof NullPointerException, "The underlying cause should be NullPointerException.");
    }

    @Test
    void toUUID_NonStringInput_ThrowsClassCastException() {
        // The method casts the argument to String before entering the try‑block.
        // Supplying an Integer should therefore throw ClassCastException immediately.
        assertThrows(ClassCastException.class, () -> StringConversions.toUUID(12345, mockConverter), "A non‑String argument must cause ClassCastException.");
    }
}
