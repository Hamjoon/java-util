package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class Converter_convert2AtomicBoolean_Test {

    /**
     * Original {@code Converter.instance} – restored after each test to avoid polluting other tests.
     */
    private static Converter originalInstance;

    /**
     * Mock that will replace the internal {@code Converter.instance}.
     */
    @Mock
    private Converter mockInstance;

    /**
     * Replace the private static final field with the mock before each test.
     */
    @BeforeEach
    void replaceInstance() throws Exception {
        // Keep a reference to the original instance (only once)
        if (originalInstance == null) {
            Field f = Converter.class.getDeclaredField("instance");
            f.setAccessible(true);
//             originalInstance = (com.cedarsoftware.util.convert.Converter) f.get(null);
        }
        // Break the final modifier so we can set a new value
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(instanceField, instanceField.getModifiers() & ~Modifier.FINAL);
        // Swap in the mock
        instanceField.set(null, mockInstance);
    }

    /**
     * Restore the original instance after each test to keep the class in a clean state.
     */
    @AfterEach
    void restoreInstance() throws Exception {
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        // Restore the original (which may be null if the class was never initialized)
        instanceField.set(null, originalInstance);
    }

    /**
     * Data provider for inputs that should be converted to the expected boolean value.
     */
    private static Stream<Arguments> successfulConversions() {
        return Stream.of(// Boolean literals
        Arguments.of(Boolean.TRUE, true, "Boolean TRUE"), Arguments.of(Boolean.FALSE, false, "Boolean FALSE"), // Integer values (1 → true, 0 → false)
        Arguments.of(1, true, "Integer 1"), Arguments.of(0, false, "Integer 0"), // String representations (case‑insensitive)
        Arguments.of("true", true, "String \"true\""), Arguments.of("false", false, "String \"false\""), Arguments.of("TrUe", true, "Mixed‑case string \"TrUe\""));
    }

    /**
     * Data provider for inputs that are expected to cause IllegalArgumentException.
     */
    private static Stream<Arguments> unsupportedConversions() {
        return Stream.of(// Collections / Maps
        Arguments.of(java.util.List.of(1, 2, 3), "List<Integer>"), Arguments.of(java.util.Map.of("key", "value"), "Map<String,String>"), // Plain Object
        Arguments.of(new Object(), "new Object()"), // Strings that cannot be interpreted as boolean
        Arguments.of("yes", "\"yes\""), Arguments.of("123", "\"123\""), // Numeric values that are not part of the supported boolean mapping
        Arguments.of(42, "Integer 42"), Arguments.of(3.14, "Double 3.14"));
    }

    @Test
    void convertNull_returnsAtomicBooleanFalse() {
        // No mocking needed – the method returns a new AtomicBoolean(false) directly.
        AtomicBoolean result = Converter.convert2AtomicBoolean(null);
        assertNotNull(result, "Result should never be null");
        assertFalse(result.get(), "AtomicBoolean created from null should be false");
    }

    @Test
    void convertBooleanTrue_returnsAtomicBooleanTrue() {
        AtomicBoolean result = Converter.convert2AtomicBoolean(Boolean.TRUE);
        assertTrue(result.get(), "AtomicBoolean should be true when source is Boolean.TRUE");
    }

    @Test
    void convertBooleanFalse_returnsAtomicBooleanFalse() {
        AtomicBoolean result = Converter.convert2AtomicBoolean(Boolean.FALSE);
        assertFalse(result.get(), "AtomicBoolean should be false when source is Boolean.FALSE");
    }

    @Test
    void convertIntegerOne_returnsAtomicBooleanTrue() {
        AtomicBoolean result = Converter.convert2AtomicBoolean(1);
        assertTrue(result.get(), "AtomicBoolean should be true when source is integer 1");
    }

    @Test
    void convertIntegerZero_returnsAtomicBooleanFalse() {
        AtomicBoolean result = Converter.convert2AtomicBoolean(0);
        assertFalse(result.get(), "AtomicBoolean should be false when source is integer 0");
    }

    @Test
    void convertStringTrue_returnsAtomicBooleanTrue() {
        AtomicBoolean result = Converter.convert2AtomicBoolean("true");
        assertTrue(result.get(), "AtomicBoolean should be true when source is string \"true\"");
    }

    @Test
    void convertStringFalse_returnsAtomicBooleanFalse() {
        AtomicBoolean result = Converter.convert2AtomicBoolean("false");
        assertFalse(result.get(), "AtomicBoolean should be false when source is string \"false\"");
    }

    @Test
    void convertStringMixedCase_returnsAtomicBooleanTrue() {
        AtomicBoolean result = Converter.convert2AtomicBoolean("TrUe");
        assertTrue(result.get(), "AtomicBoolean conversion should be case‑insensitive for \"TrUe\"");
    }

    @Test
    void convertUnsupportedObject_returnsAtomicBooleanFalse() {
        // An arbitrary object that does not have a direct conversion should fall back to false
        AtomicBoolean result = Converter.convert2AtomicBoolean(new Object());
        assertFalse(result.get(), "AtomicBoolean should be false for an unsupported source object");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversions")
    void convertSupportedInput_returnsExpectedAtomicBoolean(Object input, boolean expected, String description) {
        // Arrange – mock the internal convert call to return the desired AtomicBoolean
        when(mockInstance.convert(input, AtomicBoolean.class)).thenReturn(new AtomicBoolean(expected));
        // Act
        AtomicBoolean result = Converter.convert2AtomicBoolean(input);
        // Assert
        assertNotNull(result, "Result must never be null");
        assertEquals(expected, result.get(), () -> "AtomicBoolean value should be " + expected + " for input: " + description);
        // Verify that the mock was actually invoked
        verify(mockInstance, times(1)).convert(input, AtomicBoolean.class);
    }

    @ParameterizedTest(name = "[{index}] Unsupported input: {1}")
    @MethodSource("unsupportedConversions")
    void convertUnsupportedInput_throwsIllegalArgumentException(Object input, String description) {
        // Arrange – make the mock throw the expected exception for the given input
        when(mockInstance.convert(input, AtomicBoolean.class)).thenThrow(new IllegalArgumentException("Conversion not supported"));
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Converter.convert2AtomicBoolean(input), () -> "Expected IllegalArgumentException for input: " + description);
        assertTrue(ex.getMessage().contains("not supported"), "Exception message should indicate unsupported conversion");
        // Verify interaction with the mock
        verify(mockInstance, times(1)).convert(input, AtomicBoolean.class);
    }
}