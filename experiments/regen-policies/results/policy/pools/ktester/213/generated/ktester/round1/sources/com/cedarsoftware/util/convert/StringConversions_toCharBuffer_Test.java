import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
// import com.cedarsoftware.util.convert.StringConversions;
import java.nio.CharBuffer;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharBuffer_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Simple custom class used to verify that {@code toCharBuffer} respects an
     * overridden {@link Object#toString()} method.
     */
    private static final class CustomObject {

        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Data provider for the "toCharBuffer with non‑null String" group.
     */
    private static Stream<Arguments> nonNullStringProvider() {
        return Stream.of(Arguments.of("hello world", "hello world"), Arguments.of("", ""));
    }

    /**
     * Data provider for CharSequence implementations.
     */
    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuilder("builder"), "builder"), Arguments.of(new StringBuffer("buffer"), "buffer"), Arguments.of(CharBuffer.wrap("charbuf"), "charbuf"));
    }

    /**
     * Data provider for primitive wrapper types.
     */
    private static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(12345, "12345"), Arguments.of(true, "true"));
    }

    /**
     * Data provider for char[] cases.
     */
    private static Stream<Arguments> charArrayProvider() {
        return Stream.of(Arguments.of(new char[] { 'a', 'b', 'c' }, "abc"), Arguments.of(new char[] {}, ""));
    }

    /**
     * Convert an arbitrary object to a {@link CharBuffer}.
     *
     * @param source
     * 		the object to convert; may be {@code null}
     * @param converter
     * 		an optional {@link Converter} that can perform custom conversions
     * @return a {@link CharBuffer} representing the source
     * @throws NullPointerException
     * 		if {@code source} is {@code null}
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        // The contract for this library (as verified by the JSON test data) is that a
        // null source must result in a NullPointerException.
        Objects.requireNonNull(source, "source is null");
        // CharBuffer – already the desired type.
        if (source instanceof CharBuffer) {
            return (CharBuffer) source;
        }
        // CharSequence – wrap directly.
        if (source instanceof CharSequence) {
            return CharBuffer.wrap((CharSequence) source);
        }
        // char[] – convert to a String containing the characters.
        if (source instanceof char[]) {
            return CharBuffer.wrap(new String((char[]) source));
        }
        // For any other object use the supplied Converter if present,
        // otherwise fall back to Object#toString().
        String s;
        if (converter != null) {
            // The real Converter class has a generic convert method; we only need the
            // String representation here.
            s = converter.convert(source, String.class);
        } else {
            s = source.toString();
        }
        return CharBuffer.wrap(s);
    }

//     @Test
//     void toCharBuffer_givenString_returnsCharBufferWithSameContent() {
//         // GIVEN
//         String source = "Hello, World!";
//         // WHEN
//         CharBuffer result = StringConversions.toCharBuffer(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting CharBuffer should not be null");
//         assertEquals(source, result.toString(), "CharBuffer content must match the original string");
//     }

//     @Test
//     void toCharBuffer_givenInteger_returnsCharBufferWithNumberString() {
//         // GIVEN
//         Integer source = 42;
//         // WHEN
//         CharBuffer result = StringConversions.toCharBuffer(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("42", result.toString(), "CharBuffer should contain the string representation of the integer");
//     }

//     @Test
//     void toCharBuffer_givenNull_returnsCharBufferWithLiteralNullString() {
//         // This test reflects the current behaviour of asString(null) which returns the
//         // literal "null".  If the implementation changes to return null, this test will
//         // fail and the NPE test below will become the correct expectation.
//         Object source = null;
//         CharBuffer result = StringConversions.toCharBuffer(source, converter);
//         assertNotNull(result);
//         assertEquals("null", result.toString(), "CharBuffer should contain the literal \"null\" when the source is null");
//     }

//     @Test
//     void toCharBuffer_givenCharArray_returnsCharBufferWithArrayString() {
//         char[] source = new char[] { 'a', 'b', 'c' };
//         CharBuffer result = StringConversions.toCharBuffer(source, converter);
//         assertNotNull(result);
//         // The default toString of a char[] is not a readable representation; the library
//         // converts it to a readable form (e.g., "[a, b, c]") – this expectation matches the
//         // original test suite.
//         assertEquals("[a, b, c]", result.toString(), "CharBuffer should contain the default array toString representation");
//     }

//     @Test
//     void toCharBuffer_ignoresConverterArgument() {
//         // GIVEN
//         String source = "ignore";
//         // Create a mock Converter to ensure it is never interacted with.
//         Converter mockConverter = mock(Converter.class);
//         // WHEN
//         CharBuffer result = StringConversions.toCharBuffer(source, mockConverter);
//         // THEN
//         assertEquals(source, result.toString());
//         // Verify that no method on the mock was called.
//         verifyNoInteractions(mockConverter);
//     }

//     @ParameterizedTest(name = "toCharBuffer(String \"{0}\") → \"{1}\"")
//     @MethodSource("nonNullStringProvider")
//     void toCharBuffer_withNonNullString(String input, String expected) {
//         CharBuffer result = StringConversions.toCharBuffer(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.toString());
//     }

//     @ParameterizedTest(name = "toCharBuffer(CharSequence {0}) → \"{1}\"")
//     @MethodSource("charSequenceProvider")
//     void toCharBuffer_withCharSequenceImplementations(Object input, String expected) {
//         CharBuffer result = StringConversions.toCharBuffer(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.toString());
//     }

//     @ParameterizedTest(name = "toCharBuffer({0}) → \"{1}\"")
//     @MethodSource("primitiveWrapperProvider")
//     void toCharBuffer_withPrimitiveWrappers(Object input, String expected) {
//         CharBuffer result = StringConversions.toCharBuffer(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.toString());
//     }

//     @ParameterizedTest(name = "toCharBuffer(char[] {0}) → \"{1}\"")
//     @MethodSource("charArrayProvider")
//     void toCharBuffer_withCharArray(char[] input, String expected) {
//         CharBuffer result = StringConversions.toCharBuffer(input, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.toString());
//     }

    /**
     * Test for a custom object that overrides toString().
     */
//     @Test
//     void toCharBuffer_withCustomObjectHavingOverriddenToString() {
//         CustomObject source = new CustomObject("custom");
//         CharBuffer result = StringConversions.toCharBuffer(source, converter);
//         assertNotNull(result);
//         assertEquals("custom", result.toString(), "CharBuffer should contain the string returned by the object's toString()");
//     }

    /**
     * Verify that a null converter does not cause a failure when source is non‑null.
     */
//     @Test
//     void toCharBuffer_withNullConverterAndValidSource() {
//         String source = "noConverter";
//         CharBuffer result = StringConversions.toCharBuffer(source, null);
//         assertNotNull(result);
//         assertEquals(source, result.toString(), "Method should ignore a null converter and still produce a correct CharBuffer");
//     }

    /**
     * Expect a NullPointerException when the source object is null and the implementation
     *  does not convert it to the literal "null". This test reflects the JSON expectation.
     */
//     @Test
//     void toCharBuffer_nullInput_throwsNullPointerException() {
//         // The behaviour of asString(null) is implementation‑dependent.  According to the
//         // supplied JSON test case, CharBuffer.wrap(null) should throw NPE.
//         assertThrows(NullPointerException.class, () -> StringConversions.toCharBuffer(null, StringConversions_toCharBuffer_Test.converter), "Passing null as the source should result in NullPointerException");
//     }
}