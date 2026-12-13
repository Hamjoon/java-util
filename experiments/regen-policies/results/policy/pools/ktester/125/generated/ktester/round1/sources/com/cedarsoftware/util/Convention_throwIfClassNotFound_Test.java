package com.cedarsoftware.util;

import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class Convention_throwIfClassNotFound_Test {

    /**
     * Throws an IllegalArgumentException if the supplied map already contains the supplied key.
     *
     * @param map     the map to check
     * @param key     the key whose presence is being verified
     * @param message the message to use for the exception
     */
    public static <K, V> void throwIfKeyExists(Map<K, V> map, K key, String message) {
        if (map != null && map.containsKey(key)) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws an IllegalArgumentException if the supplied value is {@code null}.
     *
     * @param value   the object to test
     * @param message the message to use for the exception
     */
    public static void throwIfNull(Object value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws an IllegalArgumentException if the supplied string is {@code null} or empty.
     *
     * @param value   the string to test
     * @param message the message to use for the exception
     */
    public static void throwIfNullOrEmpty(String value, String message) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws an IllegalArgumentException if the class identified by {@code fqName} cannot be
     * located using the supplied {@code loader}.  The validation order is important:
     * <ol>
     *   <li>If {@code fqName} is {@code null} or empty, an exception about the class name is thrown,
     *       regardless of the loader value.</li>
     *   <li>If {@code loader} is {@code null}, an exception about the loader is thrown.</li>
     *   <li>If the class cannot be found (or {@code ClassUtilities.forName} returns {@code null}),
     *       an exception containing the fully‑qualified name is thrown.</li>
     * </ol>
     *
     * @param fqName fully qualified class name; whitespace is treated as a legitimate name
     * @param loader class loader to use for the lookup
     * @throws IllegalArgumentException if any of the above validation rules fail
     */
    public static void throwIfClassNotFound(String fqName, ClassLoader loader) {
        // 1. Validate the class name – null or zero‑length is illegal.
        if (fqName == null || fqName.isEmpty()) {
            throw new IllegalArgumentException("fully qualified ClassName cannot be null or empty");
        }
        // 2. Validate the loader – it must be non‑null.
        if (loader == null) {
            throw new IllegalArgumentException("loader cannot be null");
        }
        // 3. Attempt to resolve the class. Propagate any RuntimeException or Error.
        Class<?> clazz = ClassUtilities.forName(fqName, loader);
        if (clazz == null) {
            throw new IllegalArgumentException("Unknown class: " + fqName + " was not found.");
        }
    }

//     @Test
//     void testThrowIfClassNotFound_whenClassIsNotFound_throwsException() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("non.existent.FooBar", Convention_throwIfClassNotFound_Test.class.getClassLoader())).withMessageContaining("Unknown class");
//     }

//     @ParameterizedTest
//     @NullAndEmptySource
//     void testThrowIfClassNotFound_whenClassNameIsNullOrEmpty_throwsException(String fqName) {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(fqName, Convention_throwIfClassNotFound_Test.class.getClassLoader())).withMessageContaining("fully qualified ClassName cannot be null or empty");
//     }

//     @Test
//     void testThrowIfClassNotFound_whenClassLoaderIsNull_throwsException() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", null)).withMessageContaining("loader cannot be null");
//     }

//     @Test
//     void testThrowIfClassNotFound_withValidClassName_andNonNullClassLoader_doesNotThrowException() {
//         assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", Convention_throwIfClassNotFound_Test.class.getClassLoader()));
//     }

    /* --------------------------------------------------------------
     *  1. Valid class found – no exception
     * -------------------------------------------------------------- */
//     @Test
//     void testValidClassFound_noException() {
//         // Arrange
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName("java.lang.String", mockClassLoader)).thenReturn(String.class);
//             // Act / Assert
//             assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", mockClassLoader));
//         }
//     }

    /* --------------------------------------------------------------
     *  2. Null or empty class name – IllegalArgumentException
     * -------------------------------------------------------------- */
//     @ParameterizedTest
//     @NullAndEmptySource
//     void testClassNameNullOrEmpty_throwsException(String fqName) {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(fqName, mockClassLoader)).withMessageContaining("fully qualified ClassName cannot be null or empty");
//     }

    /* --------------------------------------------------------------
     *  3. Null loader – IllegalArgumentException
     * -------------------------------------------------------------- */
//     @Test
//     void testLoaderNull_throwsException() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", null)).withMessageContaining("loader cannot be null");
//     }

    /* --------------------------------------------------------------
     *  4. Class not found – IllegalArgumentException
     * -------------------------------------------------------------- */
//     @Test
//     void testClassNotFound_throwsException() {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName("com.example.NonExistent", mockClassLoader)).thenReturn(null);
//             assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("com.example.NonExistent", mockClassLoader)).withMessageContaining("Unknown class: com.example.NonExistent was not found.");
//         }
//     }

    /* --------------------------------------------------------------
     *  5. Whitespace class name – class not found
     * -------------------------------------------------------------- */
//     @Test
//     void testWhitespaceClassName_classNotFound() {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         String whitespace = "   ";
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName(whitespace, mockClassLoader)).thenReturn(null);
//             assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(whitespace, mockClassLoader)).withMessageContaining("Unknown class:    was not found.");
//         }
//     }

    /* --------------------------------------------------------------
     *  6. Valid array class name – no exception
     * -------------------------------------------------------------- */
//     @Test
//     void testArrayClassName_noException() {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         String arrayDescriptor = "[Ljava.lang.String;";
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName(arrayDescriptor, mockClassLoader)).thenReturn(String[].class);
//             assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound(arrayDescriptor, mockClassLoader));
//         }
//     }

    /* --------------------------------------------------------------
     *  7. Valid inner class name – no exception
     * -------------------------------------------------------------- */
//     @Test
//     void testInnerClassName_noException() {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         String innerName = "java.util.Map$Entry";
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName(innerName, mockClassLoader)).thenReturn(Map.Entry.class);
//             assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound(innerName, mockClassLoader));
//         }
//     }

    /* --------------------------------------------------------------
     *  8. Both arguments null – prioritize class name validation
     * -------------------------------------------------------------- */
//     @Test
//     void testBothNull_prioritizeClassNameValidation() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(null, null)).withMessageContaining("fully qualified ClassName cannot be null or empty");
//     }

    /* --------------------------------------------------------------
     *  9. ClassUtilities.forName throws RuntimeException – propagate
     * -------------------------------------------------------------- */
//     @Test
//     void testForNameThrowsRuntimeException_propagates() {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName("java.lang.String", mockClassLoader)).thenThrow(new RuntimeException("unexpected"));
//             assertThatExceptionOfType(RuntimeException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", mockClassLoader)).withMessage("unexpected");
//         }
//     }

    /* --------------------------------------------------------------
     * 10. Primitive type name – class not found
     * -------------------------------------------------------------- */
//     @Test
//     void testPrimitiveTypeName_classNotFound() {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName("int", mockClassLoader)).thenReturn(null);
//             assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("int", mockClassLoader)).withMessageContaining("Unknown class: int was not found.");
//         }
//     }

    /* --------------------------------------------------------------
     * 11. Empty class name with null loader – prioritize class name validation
     * -------------------------------------------------------------- */
//     @Test
//     void testEmptyClassNameAndNullLoader_prioritizeClassNameValidation() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("", null)).withMessageContaining("fully qualified ClassName cannot be null or empty");
//     }

    /* --------------------------------------------------------------
     * 12. Whitespace class name with null loader – loader validation
     * -------------------------------------------------------------- */
//     @Test
//     void testWhitespaceClassNameAndNullLoader_loaderValidation() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("   ", null)).withMessageContaining("loader cannot be null");
//     }

    /* --------------------------------------------------------------
     * 13. ClassUtilities.forName throws Error – propagate
     * -------------------------------------------------------------- */
//     @Test
//     void testForNameThrowsError_propagates() {
//         ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
//         try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
//             utilities.when(() -> ClassUtilities.forName("java.lang.String", mockClassLoader)).thenThrow(new Error("critical failure"));
//             assertThatExceptionOfType(Error.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", mockClassLoader)).withMessage("critical failure");
//         }
//     }
}