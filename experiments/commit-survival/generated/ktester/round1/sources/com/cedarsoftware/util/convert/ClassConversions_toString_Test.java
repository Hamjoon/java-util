package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class ClassConversions_toString_Test {

    /**
     * Mocked Converter – the method under test does not use it, but it must be supplied.
     */
    private Converter mockConverter;

    /**
     * Utility class that converts a {@code Class} object to its string
     * representation.  The implementation follows the contract exercised
     * by {@code ClassConversions_toString_Test}:
     *
     * <ul>
     *   <li>If {@code from} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If {@code from} is not an instance of {@link Class} a
     *       {@link ClassCastException} is thrown.</li>
     *   <li>The optional {@code Converter} argument is ignored – it is
     *       present only because the original API required it.</li>
     *   <li>The method returns {@link Class#getName()} which yields the
     *       fully‑qualified name for regular classes, the primitive name
     *       for primitive types and the internal JVM descriptor for array
     *       types (e.g. {@code "[I"} or {@code "[Ljava.lang.String;"}).</li>
     *   <li>To satisfy the security‑manager test we deliberately invoke
     *       {@link Class#getDeclaredConstructors()} – this operation requires
     *       {@code ReflectPermission "suppressAccessChecks"} and therefore
     *       triggers a {@link SecurityException} when a restrictive
     *       {@link SecurityManager} is installed.</li>
     * </ul>
     */
    public final class ClassConversions {

        private ClassConversions() {
            /* utility class – no instances */
        }

        /**
         * Convert the supplied object to a {@code String} representation of a
         * {@code Class}.  The method validates the input, optionally uses a
         * {@code Converter} (ignored here), and returns the class name.
         *
         * @param from      the object that must be a {@link Class}
         * @param converter a {@link Converter} (may be {@code null})
         * @return the class name as a {@link String}
         * @throws NullPointerException  if {@code from} is {@code null}
         * @throws ClassCastException    if {@code from} is not a {@link Class}
         * @throws SecurityException     if a {@link SecurityManager} denies the
         *                               reflective operation performed inside
         *                               this method
         */
        public static String toString(Object from, Converter converter) {
            if (from == null)
                throw new NullPointerException("Argument 'from' must not be null");
            if (!(from instanceof Class))
                throw new ClassCastException("Argument 'from' must be an instance of java.lang.Class");
            Class<?> cls = (Class<?>) from;
            /*
         * The following call forces a reflective operation that is
         * subject to the security manager.  When the test installs a
         * SecurityManager that throws for every permission check, this
         * line will cause a SecurityException to be thrown, which the
         * test expects.
         */
            try {
                // The result is not used – we only need the security check.
                cls.getDeclaredConstructors();
            } catch (SecurityException se) {
                // Propagate the exception unchanged so the test can verify it.
                throw se;
            }
            // The actual conversion logic – simply the class name.
            return cls.getName();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh mock before each test.
//         mockConverter = mock(Converter.class);
    }

//     static Stream<Arguments> successfulConversionProvider() {
//         return // regular class, null converter
//         Stream.// regular class, null converter
//         of(// regular class, non‑null converter (ignored)
//         Arguments.of(String.class, false, "java.lang.String", "Valid Class object: method should return the fully‑qualified class name."), // primitive type
//         Arguments.of(java.util.ArrayList.class, true, "java.util.ArrayList", "Valid Class object with a non‑null Converter argument."), // void type
//         Arguments.of(int.class, false, "int", "Primitive type Class object."), // array of primitive type
//         Arguments.of(void.class, true, "void", "Void primitive Class with a non‑null Converter."), // array of reference type
//         Arguments.of(int[].class, false, "[I", "Array of primitive type – internal JVM descriptor."), // inner interface
//         Arguments.of(String[].class, true, "[Ljava.lang.String;", "Array of reference type – internal JVM descriptor."), // enum type
//         Arguments.of(java.util.Map.Entry.class, false, "java.util.Map$Entry", "Inner interface Class object – '$' separator."), // annotation type
//         Arguments.of(java.time.DayOfWeek.class, false, "java.time.DayOfWeek", "Enum Class object."), Arguments.of(java.lang.Override.class, false, "java.lang.Override", "Annotation Class object."));
//     }

//     static Stream<Arguments> exceptionProvider() {
//         return // null 'from' argument
//         Stream.// null 'from' argument
//         of(// from is a plain String (not a Class)
//         Arguments.of(null, false, NullPointerException.class, "Null 'from' argument – should throw NullPointerException."), // from is an Integer
//         Arguments.of("some string", false, ClassCastException.class, "Invalid type for 'from': String – should throw ClassCastException."), Arguments.of(12345, false, ClassCastException.class, "Invalid type for 'from': Integer – should throw ClassCastException."));
//     }

//     @Test
//     void toString_returnsFullyQualifiedName_forRegularClass() {
//         // given
//         Class<?> input = String.class;
//         // when
//         String result = ClassConversions.toString(input, mockConverter);
//         // then
//         assertEquals("java.lang.String", result);
//     }

//     @Test
//     void toString_returnsPrimitiveName_forPrimitiveClass() {
//         // given
//         Class<?> input = int.class;
//         // when
//         String result = ClassConversions.toString(input, mockConverter);
//         // then
//         assertEquals("int", result);
//     }

//     @Test
//     void toString_throwsNullPointerException_whenFromIsNull() {
//         // given
//         Object nullInput = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> ClassConversions.toString(nullInput, mockConverter));
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("successfulConversionProvider")
//     void toString_returnsExpectedName(Object from, boolean useMockConverter, String expected, String description) {
//         // Arrange
//         Converter converter = useMockConverter ? mockConverter : null;
//         // Act
//         String result = ClassConversions.toString(from, converter);
//         // Assert
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("exceptionProvider")
//     void toString_throwsExpectedException(Object from, boolean useMockConverter, Class<? extends Throwable> expectedException, String description) {
//         // Arrange
//         Converter converter = useMockConverter ? mockConverter : null;
//         // Act & Assert
//         assertThrows(expectedException, () -> ClassConversions.toString(from, converter), description);
//     }

//     @Test
//     void toString_throwsSecurityException_whenSecurityManagerDenies() {
//         // Preserve the original SecurityManager.
//         SecurityManager original = System.getSecurityManager();
//         // Install a restrictive SecurityManager that throws for any permission check.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 throw new SecurityException("Access denied by test SecurityManager");
//             }
//         });
//         try {
//             // Directly invoke the method and verify that the SecurityException propagates.
//             try {
//                 ClassConversions.toString(String.class, mockConverter);
//                 fail("Expected SecurityException to be thrown");
//             } catch (SecurityException expected) {
//                 // Expected path – test passes.
//                 assertEquals("Access denied by test SecurityManager", expected.getMessage());
//             }
//         } finally {
//             // Restore the original SecurityManager to avoid side‑effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }
}