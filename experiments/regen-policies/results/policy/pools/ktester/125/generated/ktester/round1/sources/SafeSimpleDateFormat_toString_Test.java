package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_toString_Test {

    /**
     * The format string used for constructing the SafeSimpleDateFormat instance.
     */
    private static final String TEST_FORMAT = "yyyy/MM/dd";

    /**
     * Instance under test – created before each test method.
     */
    private SafeSimpleDateFormat safeSimpleDateFormat;

    @BeforeEach
    void setupBeforeEach() {
        // Construct a fresh instance for every test to guarantee isolation.
        safeSimpleDateFormat = new SafeSimpleDateFormat(TEST_FORMAT);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        safeSimpleDateFormat = null;
    }

    @Test
    @DisplayName("toString() should return the format string supplied at construction")
    void toStringReturnsSuppliedFormat() {
        // Given – the instance is already created in @BeforeEach
        // When
        String result = safeSimpleDateFormat.toString();
        // Then
        assertEquals(TEST_FORMAT, result, "SafeSimpleDateFormat.toString() must return the exact format string used in the constructor");
    }

    @Test
    @DisplayName("toString() should be consistent across multiple invocations")
    void toStringIsIdempotent() {
        // Given
        String firstCall = safeSimpleDateFormat.toString();
        // When
        String secondCall = safeSimpleDateFormat.toString();
        // Then
        assertEquals(firstCall, secondCall, "Calling toString() repeatedly should yield the same result");
    }

    @Test
    @DisplayName("toString() returns empty string when constructed with an empty format")
    void toStringWithEmptyFormat() {
        // Given – a SafeSimpleDateFormat built with an empty format string
        SafeSimpleDateFormat emptyFormatInstance = new SafeSimpleDateFormat("");
        // When
        String result = emptyFormatInstance.toString();
        // Then
        assertEquals("", result, "When the format supplied to the constructor is empty, toString() must return an empty string");
    }

    @Test
    @DisplayName("toString() throws NullPointerException when internal _format field is null")
    void toStringThrowsWhenInternalFormatIsNull() throws Exception {
        // Given – the private final field `_format` is forced to null via reflection
        Field formatField = SafeSimpleDateFormat.class.getDeclaredField("_format");
        formatField.setAccessible(true);
        // Remove the `final` modifier if the JVM enforces it (works on most JVMs for testing)
        formatField.set(safeSimpleDateFormat, null);
        // When / Then – invoking toString() should raise NPE
        assertThrows(NullPointerException.class, safeSimpleDateFormat::toString, "If the internal _format field is null, toString() should propagate a NullPointerException");
    }
}
