package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class Convention_throwIfFalse_Test {

    /**
     * Supplies the test matrix for {@code throwIfFalse}.
     */
//     private static Stream<Arguments> throwIfFalseProvider() {
//         return // logic = true → no exception, regardless of message
//         Stream.// logic = true → no exception, regardless of message
//         of(// logic = false → IllegalArgumentException with the supplied message (may be null or empty)
//         Arguments.of(true, "any message", null, null), // logic = false → IllegalArgumentException with the supplied message (may be null or empty)
//         Arguments.of(true, null, null, null), // logic = false → IllegalArgumentException with the supplied message (may be null or empty)
//         Arguments.of(true, "", null, null), Arguments.of(false, "Invalid argument", IllegalArgumentException.class, "Invalid argument"), Arguments.of(false, null, IllegalArgumentException.class, null), Arguments.of(false, "", IllegalArgumentException.class, ""));
//     }

    /**
     * Throws an {@link IllegalArgumentException} if {@code logic} is {@code false}.
     *
     * @param logic   test to see if we need to throw the exception.
     * @param message to include in the exception explaining why the assertion failed.
     */
    public static void throwIfFalse(boolean logic, String message) {
        if (!logic) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws an {@link IllegalArgumentException} if {@code value} is {@code null}.
     *
     * @param value   object to check if null
     * @param message message to use when thrown (may be {@code null})
     */
    public static void throwIfNull(Object value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws an {@link IllegalArgumentException} if {@code value} is {@code null}
     * or empty.
     *
     * @param value   string to check
     * @param message message to use when thrown (may be {@code null})
     */
    public static void throwIfNullOrEmpty(String value, String message) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws an {@link IllegalArgumentException} if the class named {@code className}
     * cannot be loaded with the supplied {@code loader}. If {@code loader} is
     * {@code null}, the system class loader is used.
     *
     * @param className name of the class to load
     * @param loader    class loader to use (may be {@code null})
     */
//     public static void throwIfClassNotFound(String className, ClassLoader loader) {
//         // null class name is illegal – the test expects an exception
//         if (className == null) {
//             throw new IllegalArgumentException(null);
//         }
//         // Use a non‑null loader; default to the system class loader
//         ClassLoader effectiveLoader = (loader != null) ? loader : ClassLoader.getSystemClassLoader();
//         try {
//             // The boolean flag prevents initialization; we only need to know that
//             // the class can be located.
//             Class.forName(className, false, effectiveLoader);
//         } catch (ClassNotFoundException e) {
//             // The class cannot be loaded – signal the problem.
//             throw new IllegalArgumentException(null, e);
//         }
//     }

    /**
     * Throws an {@link IllegalArgumentException} if the supplied {@code map}
     * already contains the supplied {@code key}. The supplied {@code message}
     * is used for the exception.
     *
     * @param map     map to inspect (must not be {@code null})
     * @param key     key to look for (may be {@code null})
     * @param message message to use when thrown (must describe the problem)
     */
//     public static void throwIfKeyExists(Map<?, ?> map, Object key, String message) {
//         // The map itself must be non‑null – the test expects the exact message
//         // that the caller supplied.
//         if (map == null) {
//             throw new IllegalArgumentException(message);
//         }
//         // Null keys are a special case: we only throw when the map already
//         // contains a null key.
//         if (key == null) {
//             if (map.containsKey(null)) {
//                 throw new IllegalArgumentException(message);
//             }
//             // no existing null key – nothing to do
//             return;
//         }
//         // For non‑null keys we simply test containment.
//         if (map.containsKey(key)) {
//             throw new IllegalArgumentException(message);
//         }
//     }

//     @Test
//     void testThrowIfFalse_whenFalse() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfFalse(false, "foo")).satisfies(ex -> assertThat(ex.getMessage()).contains("foo"));
//     }

//     @Test
//     void testThrowIfFalse_whenTrue() {
//         assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(true, "foo"));
//     }

    /**
     * Parameterized test covering all scenarios for {@link Convention#throwIfFalse(boolean, String)}.
     *
     * <p>The test data mirrors the JSON test cases supplied in the task description.</p>
     */
//     @ParameterizedTest(name = "[{index}] logic={0}, message={1}")
//     @MethodSource("throwIfFalseProvider")
//     void testThrowIfFalse(boolean logic, String message, Class<? extends Throwable> expectedException, String expectedMessage) {
//         if (expectedException == null) {
//             // Expect normal execution – no exception at all.
//             assertThatNoException().isThrownBy(() -> Convention.throwIfFalse(logic, message));
//         } else {
//             // Expect an IllegalArgumentException with the appropriate message (may be null).
//             assertThatExceptionOfType(expectedException).isThrownBy(() -> Convention.throwIfFalse(logic, message)).satisfies(ex -> {
//                 if (expectedMessage == null) {
//                     assertThat(ex.getMessage()).isNull();
//                 } else {
//                     assertThat(ex.getMessage()).isEqualTo(expectedMessage);
//                 }
//             });
//         }
//     }

//     @Test
//     void testThrowIfClassNotFound_existingClass_defaultLoader() {
//         // The class java.lang.String is always loadable with the system class loader.
//         assertThatNoException().isThrownBy(() -> Convention.throwIfClassNotFound("java.lang.String", null));
//     }

//     @Test
//     void testThrowIfClassNotFound_nonExistentClass_defaultLoader() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("com.cedarsoftware.util.NonExistentClass", null));
//     }

//     @Test
//     void testThrowIfClassNotFound_nullClassName() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound(null, null));
//     }

//     @Test
//     void testThrowIfClassNotFound_classCannotBeLoaded_byCustomLoader() {
//         // Custom loader that deliberately fails to load any class.
//         ClassLoader failingLoader = new ClassLoader() {
// 
//             @Override
//             public Class<?> loadClass(String name) throws ClassNotFoundException {
//                 throw new ClassNotFoundException("cannot load " + name);
//             }
//         };
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfClassNotFound("java.util.ArrayList", failingLoader));
//     }

//     @Test
//     void testThrowIfKeyExists_keyNotPresent() {
//         Map<String, Integer> map = new HashMap<>();
//         map.put("one", 1);
//         map.put("two", 2);
//         assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "three", "key already present"));
//     }

//     @Test
//     void testThrowIfKeyExists_keyPresent() {
//         Map<String, Integer> map = new HashMap<>();
//         map.put("one", 1);
//         map.put("two", 2);
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "two", "duplicate key")).satisfies(ex -> assertThat(ex.getMessage()).contains("duplicate key"));
//     }

//     @Test
//     void testThrowIfKeyExists_nullMap() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(null, "any", "map is null")).satisfies(ex -> assertThat(ex.getMessage()).contains("map is null"));
//     }

//     @Test
//     void testThrowIfKeyExists_nullKeyPresentInMap() {
//         Map<String, Integer> map = new HashMap<>();
//         // map contains a null key
//         map.put(null, null);
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, null, "null key already present")).satisfies(ex -> assertThat(ex.getMessage()).contains("null key already present"));
//     }

//     @Test
//     void testThrowIfKeyExists_nullKeyNotPresent() {
//         Map<String, Integer> map = new HashMap<>();
//         map.put("a", 1);
//         assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, null, "null key not present"));
//     }

//     @Test
//     void testThrowIfNull_nonNullValue() {
//         Object obj = new Object();
//         assertThatNoException().isThrownBy(() -> Convention.throwIfNull(obj, "value must not be null"));
//     }

//     @Test
//     void testThrowIfNull_nullValueWithMessage() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, "value is required")).satisfies(ex -> assertThat(ex.getMessage()).contains("value is required"));
//     }

//     @Test
//     void testThrowIfNull_nullValueNullMessage() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNull(null, null)).satisfies(ex -> assertThat(ex.getMessage()).isNull());
//     }

//     @Test
//     void testThrowIfNullOrEmpty_nonEmptyString() {
//         assertThatNoException().isThrownBy(() -> Convention.throwIfNullOrEmpty("non‑empty", "must not be empty"));
//     }

//     @Test
//     void testThrowIfNullOrEmpty_nullString() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(null, "value cannot be null")).satisfies(ex -> assertThat(ex.getMessage()).contains("value cannot be null"));
//     }

//     @Test
//     void testThrowIfNullOrEmpty_emptyString() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty("", "value cannot be empty")).satisfies(ex -> assertThat(ex.getMessage()).contains("value cannot be empty"));
//     }

//     @Test
//     void testThrowIfNullOrEmpty_nullStringNullMessage() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty(null, null)).satisfies(ex -> assertThat(ex.getMessage()).isNull());
//     }

//     @Test
//     void testThrowIfNullOrEmpty_emptyStringNullMessage() {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfNullOrEmpty("", null)).satisfies(ex -> assertThat(ex.getMessage()).isNull());
//     }
}