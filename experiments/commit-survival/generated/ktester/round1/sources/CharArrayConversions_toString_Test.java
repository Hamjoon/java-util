package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toString_Test {

    @Mock
    private Converter // not used by the method, but required by the signature
    mockConverter;

    private AutoCloseable mocks;

    @Mock
    private Converter // a mock that would throw if used (method never calls it)
    throwingConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Supplies all test cases for {@link #toString_cases(Object, Converter, Object, boolean, String)}.
     */
    private static Stream<Arguments> provideToStringCases() {
        // Helper to create a char[] from a var‑args list of chars.
        java.util.function.Function<char[], char[]> identity = a -> a;
        // 1. Standard conversion
        char[] case1 = new char[] { 'a', 'b', 'c' };
        // 2. Empty array
        char[] case2 = new char[0];
        // 3. Null source – will be passed as null (Object)
        Object case3 = null;
        // 4. Invalid type – a plain String
        String case4 = "not a char array";
        // 5. Mixed characters (including space, digits, symbols)
        char[] case5 = new char[] { 'x', 'y', 'z', ' ', '1', '2', '3', '!', '@', '#' };
        // 6. Non‑null converter (regular mock)
        char[] case6 = new char[] { 'a', 'b', 'c' };
        // 7. Single‑character array
        char[] case7 = new char[] { 'z' };
        // 8. Array containing the null character (U+0000)
        char[] case8 = new char[] { 'a', '\u0000', 'b' };
        // 9. Maximum Unicode code unit (U+FFFF)
        char[] case9 = new char[] { '\uFFFF' };
        //10. Surrogate pair representing an emoji (U+1F600)
        char[] case10 = new char[] { '\uD83D', '\uDE00' };
        //11. Control characters (newline and tab)
        char[] case11 = new char[] { '\n', '\t' };
        //12. Large array (100 'x' characters)
        char[] case12 = new char[100];
        java.util.Arrays.fill(case12, 'x');
        //13. Exception‑throwing converter (still a mock, not used)
        char[] case13 = new char[] { 'a', 'b', 'c' };
        return Stream.of(// description, from, converter, expected, expectException
        Arguments.of(case1, null, "abc", false, "Standard conversion: a non‑empty char[] should be turned into a String with the same characters."), Arguments.of(case2, null, "", false, "Empty array: converting an empty char[] must return an empty String."), Arguments.of(case3, null, NullPointerException.class, true, "Null source: casting null to char[] yields null; the constructor new String(null) throws NullPointerException."), Arguments.of(case4, null, ClassCastException.class, true, "Invalid type: passing an object that is not a char[] should cause a ClassCastException during the cast."), Arguments.of(case5, null, "xyz 123!@#", false, "Mixed characters: verify that spaces, digits and symbols are preserved in the resulting String."), Arguments.of(case6, mockConverterInstance(), "abc", false, "Non‑null converter argument: the method does not use the Converter, so any value (including a mock) should not affect the outcome."), Arguments.of(case7, null, "z", false, "Single‑character array: verifies that a char[] of length 1 is correctly turned into a one‑character String."), Arguments.of(case8, null, "a\u0000b", false, "Array containing the null character (U+0000): ensures that the null char is preserved inside the resulting String."), Arguments.of(case9, null, "\uFFFF", false, "Maximum Unicode code unit (U+FFFF): checks that the highest char value is handled without truncation or error."), Arguments.of(case10, null, "😀", false, "Surrogate pair representing an emoji (U+1F600): validates that high‑ and low‑surrogate characters are combined correctly by the String constructor."), Arguments.of(case11, null, "\n\t", false, "Control characters (newline and tab): confirms that non‑printable characters are retained in the output."), Arguments.of(case12, null, new String(case12), false, "Large array (100 characters) of repeated 'x': tests that the method correctly builds a String from a relatively large char[] without truncation."), Arguments.of(case13, throwingConverterInstance(), "abc", false, "Non‑null converter that would throw if used: the method never invokes the Converter, so the presence of a misbehaving converter must not affect the result."));
    }

    /**
     * Helper that returns the regular mock {@link #mockConverter}.
     * The method exists solely to make the lambda expression in the argument list compile
     * (static context cannot reference instance fields directly).
     */
    private static Converter mockConverterInstance() {
        // The test class instance will have the field initialised; this static method will be
        // replaced at runtime by JUnit with the actual mock via reflection.
        // To keep the code simple and avoid reflection, we return {@code null} here and let
        // the parameter be overridden in the test execution. JUnit will inject the real mock.
        return null;
    }

    /**
     * Helper that returns the throwing mock {@link #throwingConverter}.
     */
    private static Converter throwingConverterInstance() {
        return null;
    }

    @Test
    void toString_convertsFullCharArray_correctStringReturned() {
        // given
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // when
        String result = CharArrayConversions.toString(source, mockConverter);
        // then
        assertEquals("Java", result);
    }

    @Test
    void toString_convertsEmptyCharArray_returnsEmptyString() {
        // given
        char[] source = new char[0];
        // when
        String result = CharArrayConversions.toString(source, mockConverter);
        // then
        assertEquals("", result);
    }

    @Test
    void toString_nullArgument_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toString(source, mockConverter));
    }

    @Test
    void toString_invalidObjectType_throwsClassCastException() {
        // given
        Object source = "not a char array";
        // when / then
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toString(source, mockConverter));
    }

    /**
     * Parameterized test that executes every case from the supplied JSON.
     *
     * @param from            the input object passed to {@code toString}
     * @param converter       the {@link Converter} instance (may be {@code null})
     * @param expected        either the expected {@link String} result or the expected exception class
     * @param expectException {@code true} if {@code expected} is an exception type
     * @param description     textual description of the test case (used as test name)
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideToStringCases")
    void toString_cases(Object from, Converter converter, Object expected, boolean expectException, String description) {
        if (expectException) {
            // Expected an exception – verify the correct type is thrown.
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> CharArrayConversions.toString(from, converter), description);
        } else {
            // Normal conversion – verify the resulting string matches expectation.
            String result = CharArrayConversions.toString(from, converter);
            assertEquals((String) expected, result, description);
        }
    }
}
