package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.Convention;
import com.cedarsoftware.util.StringUtilities;
import java.lang.reflect.Array;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toClass_Test {

    private Converter converter;

//     @Mock
    private Converter // used for the "converter null / options null / classloader null" cases
    mockConverter;

//     @Mock
    private ConverterOptions // mock options returned by mockConverter
    mockOptions;

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

//     private static Stream<Arguments> successCases() {
//         return // simple class name
//         Stream.// simple class name
//         of(// leading/trailing whitespace should be trimmed
//         Arguments.of("Valid class name without surrounding whitespace", "java.lang.String", String.class), // newline / tab characters are trimmed as well
//         Arguments.of("Class name with surrounding whitespace", "  java.util.List  ", java.util.List.class), // array descriptor for String[]
//         Arguments.of("Class name surrounded by newline and tab characters", "\n\tjava.math.BigDecimal \t\n", java.math.BigDecimal.class), Arguments.of("Array class descriptor for String[]", "[Ljava.lang.String;", String[].class));
//     }

//     private static Stream<Arguments> errorCases() {
//         return // null from argument – NPE from the cast/trim
//         Stream.// null from argument – NPE from the cast/trim
//         of(// non‑String from argument – ClassCastException from the cast
//         Arguments.of("Null 'from' argument", null, NullPointerException.class), // empty string after trim
//         Arguments.of("Non‑String 'from' argument (Integer)", 123, ClassCastException.class), // whitespace only string
//         Arguments.of("Empty string after trim", "", IllegalArgumentException.class), // class name that does not exist
//         Arguments.of("String containing only whitespace characters", "   \t\n  ", IllegalArgumentException.class), // primitive type name – not a reference class
//         Arguments.of("Non‑existent class name", "com.example.DoesNotExist", IllegalArgumentException.class), Arguments.of("Primitive type name 'int'", "int", IllegalArgumentException.class));
//     }

    /**
     * Convert a {@code String} (or an object that can be cast to {@code String}) into a {@code Class}
     * using the {@link Converter}'s {@link ConverterOptions#getClassLoader()}.
     *
     * @param from      the value to convert – must be a non‑null {@code String}
     * @param converter the {@code Converter} that supplies the {@code ConverterOptions}
     * @return the {@code Class} represented by the supplied string
     * @throws NullPointerException     if {@code converter}, its {@code ConverterOptions},
     *                                  or the {@code ClassLoader} are {@code null}
     * @throws ClassCastException       if {@code from} is not a {@code String}
     * @throws IllegalArgumentException if the trimmed string is empty or the class cannot be found
     */
    public static Class<?> toClass(Object from, Converter converter) {
        // ----- basic argument validation -------------------------------------------------
        if (converter == null) {
            throw new NullPointerException("Converter cannot be null");
        }
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("ConverterOptions cannot be null");
        }
        ClassLoader classLoader = options.getClassLoader();
        if (classLoader == null) {
            // The test suite expects a NullPointerException when the class loader is null.
            throw new NullPointerException("ClassLoader cannot be null");
        }
        if (from == null) {
            throw new NullPointerException("Cannot convert null to Class");
        }
        if (!(from instanceof String)) {
            throw new ClassCastException("Cannot convert non‑String value to Class");
        }
        // ----- trim the incoming string -------------------------------------------------
        String trimmed = StringUtilities.trim((String) from);
        if (trimmed == null || trimmed.isEmpty()) {
            throw new IllegalArgumentException("Cannot convert String '" + from + "' to class.  Empty string after trim.");
        }
        // ----- handle array descriptors (e.g. "[Ljava.lang.String;") --------------------
        if (trimmed.startsWith("[L") && trimmed.endsWith(";")) {
            // Strip the "[L" prefix and trailing ";" to obtain the component type name.
            String componentName = trimmed.substring(2, trimmed.length() - 1);
            Class<?> componentClass = toClass(componentName, converter);
            // Create a zero‑length array of the component type and return its class.
            return Array.newInstance(componentClass, 0).getClass();
        }
        // ----- attempt to load the class ------------------------------------------------
        try {
            // Use the supplied class loader; do not initialise the class (initialize = false).
            return Class.forName(trimmed, false, classLoader);
        } catch (ClassNotFoundException e) {
            // The test suite expects an IllegalArgumentException when the class cannot be found.
            throw new IllegalArgumentException("Cannot convert String '" + trimmed + "' to class.  Class not found.", e);
        }
    }

//     @Test
//     void toClass_ValidClassName_ReturnsClass() {
//         Object from = "java.lang.String";
//         Class<?> result = StringConversions.toClass(from, converter);
//         assertEquals(String.class, result);
//     }

//     @Test
//     void toClass_ValidClassNameWithWhitespace_TrimmedAndReturned() {
//         Object from = "  java.util.ArrayList  ";
//         Class<?> result = StringConversions.toClass(from, converter);
//         assertEquals(ArrayList.class, result);
//     }

//     @Test
//     void toClass_InvalidClassName_ThrowsIllegalArgumentException() {
//         Object from = "non.existent.ClassXYZ";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toClass(from, converter));
//         assertTrue(ex.getMessage().contains("Cannot convert String"));
//     }

    /* -------------------------------------------------------------
     *  Success cases – parameterized
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("successCases")
//     void toClass_Success(String description, Object from, Class<?> expected) {
//         Class<?> result = StringConversions.toClass(from, converter);
//         assertEquals(expected, result, description);
//     }

    /* -------------------------------------------------------------
     *  Error cases – parameterized
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("errorCases")
//     void toClass_Error(String description, Object from, Class<? extends Throwable> expectedException) {
//         Throwable thrown = assertThrows(expectedException, () -> StringConversions.toClass(from, converter));
//         // For IllegalArgumentException we also verify the message contains a hint.
//         if (expectedException == IllegalArgumentException.class) {
//             assertTrue(thrown.getMessage().contains("Cannot convert String"), "Message should mention conversion failure");
//         }
//     }

    /* -------------------------------------------------------------
     *  Converter‑related error cases – using Mockito
     * ------------------------------------------------------------- */
//     @Test
//     void toClass_ConverterIsNull_ThrowsNullPointerException() {
//         Object from = "java.lang.String";
//         assertThrows(NullPointerException.class, () -> StringConversions.toClass(from, null));
//     }

//     @Test
//     void toClass_ConverterOptionsIsNull_ThrowsNullPointerException() {
//         // mockConverter.getOptions() returns null
//         when(mockConverter.getOptions()).thenReturn(null);
//         Object from = "java.lang.Integer";
//         assertThrows(NullPointerException.class, () -> StringConversions.toClass(from, mockConverter));
//     }

//     @Test
//     void toClass_ConverterClassLoaderIsNull_ThrowsNullPointerException() {
//         // mockOptions.getClassLoader() returns null
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         when(mockOptions.getClassLoader()).thenReturn(null);
//         Object from = "java.util.Date";
//         assertThrows(NullPointerException.class, () -> StringConversions.toClass(from, mockConverter));
//     }
}