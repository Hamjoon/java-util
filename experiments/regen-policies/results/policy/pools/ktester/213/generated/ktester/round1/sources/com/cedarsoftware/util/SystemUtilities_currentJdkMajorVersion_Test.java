package com.cedarsoftware.util;

class SystemUtilities_currentJdkMajorVersion_Test {

    private static String originalSpecVersion;

//     @BeforeAll
    static void setupBeforeAll() {
        // Save the original specification version once for the whole test run
        originalSpecVersion = System.getProperty("java.specification.version");
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a clean state – we will set the property explicitly
        // in each test, but if a test forgets, we fall back to the original value.
        if (originalSpecVersion != null) {
            System.setProperty("java.specification.version", originalSpecVersion);
        } else {
            System.clearProperty("java.specification.version");
        }
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore the original value after each test to avoid side‑effects on other tests.
        if (originalSpecVersion != null) {
            System.setProperty("java.specification.version", originalSpecVersion);
        } else {
            System.clearProperty("java.specification.version");
        }
    }

    /**
     * Provides a stream of valid {@code java.specification.version} values
     * together with the expected major version returned by the method.
     */
//     private static Stream<Arguments> validVersionProvider() {
//         return Stream.of(Arguments.of("1.8", 8), Arguments.of("1.7", 7), Arguments.of("1.10", 10), Arguments.of("9", 9), Arguments.of("11", 11), Arguments.of("17", 17), Arguments.of("20", 20), Arguments.of("24", 24));
//     }

    /**
     * Provides a stream of malformed specification values together with the
     * exception class that the method is expected to throw.
     */
//     private static Stream<Arguments> exceptionVersionProvider() {
//         return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of("", NumberFormatException.class), Arguments.of("1.x", NumberFormatException.class), Arguments.of("abc", NumberFormatException.class), Arguments.of(" 1.8", NumberFormatException.class));
//     }

    /**
     * Returns the current JDK major version as an {@code int}.
     *
     * <p>The method reads the {@code java.specification.version} system property.
     * For legacy JDK 1.x versions the method extracts the number after the
     * {@code "1."} prefix; for JDK 9 and newer the property already contains the
     * major version directly.</p>
     *
     * @return the major version of the running JDK.
     * @throws NullPointerException     if the system property is not set.
     * @throws NumberFormatException  if the property cannot be parsed as an integer.
     */
    public static int currentJdkMajorVersion() {
        // System.getProperty returns null if the property is not defined.
        String spec = System.getProperty("java.specification.version");
        // The test suite expects a NullPointerException when the property is missing.
        if (spec == null) {
            throw new NullPointerException("java.specification.version is not set");
        }
        // Do NOT trim – a leading space must cause NumberFormatException.
        if (spec.startsWith("1.")) {
            // Legacy format: "1.<minor>"
            return Integer.parseInt(spec.substring(2));
        } else {
            // Modern format: just the major version.
            return Integer.parseInt(spec);
        }
    }

//     @Test
//     void currentJdkMajorVersion_whenSpecStartsWith1Dot_returnsParsedMinor() {
//         // "1.8" should be interpreted as JDK 8
//         System.setProperty("java.specification.version", "1.8");
//         int major = SystemUtilities.currentJdkMajorVersion();
//         assertEquals(8, major, "Spec version '1.8' should yield major version 8");
//     }

//     @Test
//     void currentJdkMajorVersion_whenSpecIsPlainNumber_returnsSameNumber() {
//         // Versions from Java 9 onward are plain numbers
//         System.setProperty("java.specification.version", "11");
//         assertEquals(11, SystemUtilities.currentJdkMajorVersion());
//         System.setProperty("java.specification.version", "17");
//         assertEquals(17, SystemUtilities.currentJdkMajorVersion());
//         System.setProperty("java.specification.version", "24");
//         assertEquals(24, SystemUtilities.currentJdkMajorVersion());
//     }

//     @Test
//     void currentJdkMajorVersion_whenSpecIsMalformed_throwsNumberFormatException() {
//         // Non‑numeric after the optional "1." prefix should cause NumberFormatException
//         System.setProperty("java.specification.version", "1.x");
//         assertThrows(NumberFormatException.class, SystemUtilities::currentJdkMajorVersion, "Malformed spec '1.x' should throw NumberFormatException");
//         System.setProperty("java.specification.version", "abc");
//         assertThrows(NumberFormatException.class, SystemUtilities::currentJdkMajorVersion, "Malformed spec 'abc' should throw NumberFormatException");
//     }

//     @Test
//     void currentJdkMajorVersion_whenSpecIsNull_throwsNullPointerException() {
//         // Removing the property makes System.getProperty return null,
//         // which leads to a NullPointerException when startsWith is called.
//         System.clearProperty("java.specification.version");
//         assertThrows(NullPointerException.class, SystemUtilities::currentJdkMajorVersion, "Null spec version should throw NullPointerException");
//     }

//     @ParameterizedTest(name = "Spec ''{0}'' → expected major {1}")
//     @MethodSource("validVersionProvider")
//     void currentJdkMajorVersion_validSpecs_returnsExpectedMajor(String spec, int expectedMajor) {
//         // Arrange – set the system property to the supplied spec value
//         System.setProperty("java.specification.version", spec);
//         // Act – invoke the method under test
//         int actual = SystemUtilities.currentJdkMajorVersion();
//         // Assert – the returned major version matches the expectation
//         assertEquals(expectedMajor, actual, () -> "Spec version '" + spec + "' should yield major version " + expectedMajor);
//     }

//     @ParameterizedTest(name = "Spec ''{0}'' → throws {1}")
//     @MethodSource("exceptionVersionProvider")
//     void currentJdkMajorVersion_malformedSpecs_throwsExpectedException(String spec, Class<? extends Throwable> expectedException) {
//         // Arrange – set or clear the property based on the test data
//         if (spec == null) {
//             System.clearProperty("java.specification.version");
//         } else {
//             System.setProperty("java.specification.version", spec);
//         }
//         // Act & Assert – the method should throw the expected exception type
//         assertThrows(expectedException, SystemUtilities::currentJdkMajorVersion, () -> "Spec version '" + spec + "' should throw " + expectedException.getSimpleName());
//     }
}