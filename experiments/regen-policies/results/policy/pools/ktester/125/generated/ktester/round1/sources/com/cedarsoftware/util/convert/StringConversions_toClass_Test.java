package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StringConversions_toClass_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    @BeforeEach
    void setup() {
        // The method under test obtains the class loader from the options.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getClassLoader()).thenReturn(getClass().getClassLoader());
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations
        //         mocks = MockitoAnnotations.openMocks(this);
        // Configure the mock converter to return the mock options
        //         when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The method under test uses the class loader from the options
        //         when(mockOptions.getClassLoader()).thenReturn(getClass().getClassLoader());
    }

    //     @AfterEach
    void teardownAfterEach() throws Exception {
        // Close Mockito mocks to avoid memory leaks
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Convert the supplied source object to a {@link Class}.  The source must be a
     * {@link String}; otherwise a {@link ClassCastException} is thrown.  The string
     * is trimmed before lookup.  If the class cannot be found an
     * {@link IllegalArgumentException} is thrown.
     *
     * @param source    the object to convert – must be a {@link String}
     * @param converter the {@link Converter} providing conversion options
     * @return the {@link Class} represented by the trimmed string
     * @throws ClassCastException        if {@code source} is not a {@link String}
     * @throws NullPointerException      if {@code converter} is {@code null}
     * @throws IllegalArgumentException  if the class cannot be located
     */
    public static Class<?> toClass(Object source, Converter converter) {
        // The method must fail fast when the converter itself is null – the
        // test suite expects a NullPointerException in that case.
        if (converter == null) {
            throw new NullPointerException("Converter argument is null");
        }
        // Cast to String – this will throw ClassCastException for non‑String inputs,
        // which is exactly what the test suite verifies.
        String className = (String) source;
        // Trim whitespace (including control characters).  StringUtilities.trim()
        // returns null when the argument is null.
        className = StringUtilities.trim(className);
        // Empty or null after trimming is considered an illegal argument.
        if (className == null || className.isEmpty()) {
            throw new IllegalArgumentException("Cannot convert String '" + className + "' to class.  Class not found");
        }
        // Obtain the class loader from the converter options; it may be null.
        ClassLoader loader = null;
        ConverterOptions options = converter.getOptions();
        if (options != null) {
            loader = options.getClassLoader();
        }
        try {
            // If a class loader is supplied, use it; otherwise fall back to the
            // system class loader via Class.forName(String).
            return (loader != null) ? Class.forName(className, true, loader) : Class.forName(className);
        } catch (ClassNotFoundException e) {
            // Wrap the checked exception in an unchecked one with the message
            // expected by the test suite.
            throw new IllegalArgumentException("Cannot convert String '" + className + "' to class.  Class not found", e);
        }
    }

    /* -------------------------------------------------
     *  Valid class name handling
     * ------------------------------------------------- */
    private static Stream<Arguments> provideValidClassNames() {
        return Stream.of(// Whitespace around the name should be trimmed
        Arguments.of(" java.lang.String ", String.class), // Inner interface name
        Arguments.of("java.util.Map$Entry", java.util.Map.Entry.class), // Newline at the end is trimmed
        Arguments.of("java.lang.Integer\n", Integer.class), // No surrounding whitespace
        Arguments.of("java.lang.String", String.class));
    }

    /* -------------------------------------------------
     *  Invalid class name handling
     * ------------------------------------------------- */
    private static Stream<Arguments> provideInvalidClassNames() {
        return Stream.of(// Non‑existent class
        Arguments.of("non.existent.Class", "non.existent.Class"), // Whitespace‑only string becomes empty after trim
        Arguments.of("   ", ""), // Primitive type name – not a reference class
        Arguments.of("int", "int"), // Array type syntax not handled by StringConversions
        Arguments.of("java.lang.String[]", "java.lang.String[]"));
    }

    @ParameterizedTest
    @MethodSource("provideValidClassNames")
    void toClass_ValidClassName_ReturnsClass(String className, Class<?> expected) {
        Class<?> result = StringConversions.toClass(className, mockConverter);
        assertEquals(expected, result);
    }

    @ParameterizedTest
    @MethodSource("provideInvalidClassNames")
    void toClass_InvalidClassName_ThrowsIllegalArgumentException(String input, String trimmed) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toClass(input, mockConverter));
        // The message must contain the trimmed class name and the fixed wording.
        assertTrue(ex.getMessage().contains("Cannot convert String"));
        assertTrue(ex.getMessage().contains("'" + trimmed + "'"));
        assertTrue(ex.getMessage().contains("Class not found"));
    }

    /* -------------------------------------------------
     *  ClassCastException – input is not a String
     * ------------------------------------------------- */
    @Test
    void toClass_NonStringInput_ThrowsClassCastException() {
        Object notAString = Integer.valueOf(12345);
        assertThrows(ClassCastException.class, () -> StringConversions.toClass(notAString, mockConverter));
    }

    /* -------------------------------------------------
     *  NullPointerException – source object is null
     * ------------------------------------------------- */
    @Test
    void toClass_NullSource_ThrowsNullPointerException() {
        // The cast succeeds (null) but the subsequent trim on null throws NPE.
        assertThrows(NullPointerException.class, () -> StringConversions.toClass(null, mockConverter));
    }

    /* -------------------------------------------------
     *  NullPointerException – converter argument is null
     * ------------------------------------------------- */
    @Test
    void toClass_NullConverter_ThrowsNullPointerException() {
        // The method checks the converter first and throws NPE.
        assertThrows(NullPointerException.class, () -> StringConversions.toClass("java.lang.String", null));
    }

    /* -------------------------------------------------
     *  Null class loader handling – should still resolve class
     * ------------------------------------------------- */
    @Test
    void toClass_NullClassLoader_UsesSystemClassLoader() {
        // Arrange: make the mock options return null for the class loader
        when(mockOptions.getClassLoader()).thenReturn(null);
        // Act
        Class<?> result = StringConversions.toClass("java.lang.String", mockConverter);
        // Assert
        assertEquals(String.class, result);
    }
}
