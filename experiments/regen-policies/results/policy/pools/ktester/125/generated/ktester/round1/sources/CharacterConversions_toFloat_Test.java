package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CharacterConversions_toFloat_Test {

    private static Converter converter;

    private static Converter realConverter;

    class CustomObject {

        boolean customObject = true;
    }

    class CustomObject {

        boolean customObject = true;
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter is not used by the method, but we keep it for
        // completeness and for the test cases that explicitly pass a non‑null
        // converter.
        realConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Supplies the arguments for {@link #toFloat_VariousInputs(Object, Converter, Object, String)}.
     *
     * Each {@link Arguments} consists of:
     * <ol>
     *   <li>the {@code from} object</li>
     *   <li>the {@code Converter} to pass (null, real instance, or mock)</li>
     *   <li>the expected outcome – either a {@link Float} value or an exception class</li>
     *   <li>a description used as the test name</li>
     * </ol>
     */
    private static Stream<Arguments> toFloatArguments() {
        // Helper to create a mock Converter when required
        Converter mockConverter = Mockito.mock(Converter.class);
        // Custom arbitrary object for the “customObject” case
        class CustomObject {

            boolean customObject = true;
        }
        // Build the argument list exactly as described in the JSON test cases
        return Stream.of(// 1. Simple Character 'A'
        arguments('A', realConverter, 65.0f, "Convert a Character 'A' to float; expected numeric value of char 'A' (65.0f)."), // 2. Greek capital Omega (U+03A9)
        arguments('\u03A9', realConverter, 937.0f, "Convert a Character representing Greek capital Omega (\\u03A9) to float; expected its Unicode code point (937.0f)."), // 3. Null source -> NPE
        arguments(null, realConverter, NullPointerException.class, "Pass null as the source object; casting null to char should throw NullPointerException."), // 4. String instead of Character -> ClassCastException
        arguments("B", realConverter, ClassCastException.class, "Pass a String instead of a Character; casting to char should fail with ClassCastException."), // 5. Integer source -> ClassCastException
        arguments(Integer.valueOf(5), realConverter, ClassCastException.class, "Pass an Integer; casting to char is invalid and should result in ClassCastException."), // 6. Arbitrary custom object -> ClassCastException
        arguments(new CustomObject(), realConverter, ClassCastException.class, "Pass an arbitrary object; casting to char should throw ClassCastException."), // 7. Null character '\u0000'
        arguments('\u0000', realConverter, 0.0f, "Convert the null character (code point 0) to float; expect 0.0f."), // 8. Space character
        arguments(' ', realConverter, 32.0f, "Convert a space character to float; Unicode code point 32 should yield 32.0f."), // 9. Newline character '\n' (code point 10)
        arguments('\n', realConverter, 10.0f, "Convert a newline character (line feed) to float; code point 10 should produce 10.0f."), // 10. Latin‑1 character 'é' (U+00E9)
        arguments('\u00E9', realConverter, 233.0f, "Convert a Latin‑1 character 'é' (U+00E9) to float; expect its Unicode value 233.0f."), // 11. High‑surrogate code unit U+D800
        arguments('\uD800', realConverter, 55296.0f, "Convert a high‑surrogate code unit (U+D800) to float; verify that the raw char value 55296 is returned."), // 12. Maximum char value U+FFFF
        arguments('\uFFFF', realConverter, 65535.0f, "Convert the maximum char value (U+FFFF) to float; expect 65535.0f."), // 13. Character 'Z' with a mock Converter (converter ignored)
        arguments('Z', mockConverter, 90.0f, "Pass a non‑null Converter (mock) together with a Character 'Z'; the method ignores the converter and returns the Unicode code point 90.0f."), // 14. Lowercase 'a' with a mock Converter
        arguments('a', mockConverter, 97.0f, "Pass a non‑null Converter and a lowercase Character 'a'; expect 97.0f, confirming converter is not used."), // 15. Boolean true as source -> ClassCastException
        arguments(Boolean.TRUE, realConverter, ClassCastException.class, "Pass a Boolean true as the source; casting to char should throw ClassCastException."), // 16. Double value -> ClassCastException
        arguments(Double.valueOf(3.14), realConverter, ClassCastException.class, "Pass a Double value; casting to char should throw ClassCastException."), // 17. Float value (provided as Double in JSON) -> ClassCastException
        arguments(Float.valueOf(2.71f), realConverter, ClassCastException.class, "Pass a Float value (as a Double literal in JSON); casting to char should throw ClassCastException."), // 18. Long value -> ClassCastException
        arguments(Long.valueOf(1234567890123L), realConverter, ClassCastException.class, "Pass a Long value; casting to char should throw ClassCastException."), // 19. Byte value -> ClassCastException
        arguments(Byte.valueOf((byte) 7), realConverter, ClassCastException.class, "Pass a Byte value (JSON numeric literal); casting to char should throw ClassCastException."), // 20. int array represented as a JSON string -> ClassCastException
        arguments(new int[] { 1, 2, 3 }, realConverter, ClassCastException.class, "Pass an int array (represented as a JSON string); casting to char should throw ClassCastException."), // 21. Empty List represented as a JSON string -> ClassCastException
        arguments(Collections.emptyList(), realConverter, ClassCastException.class, "Pass an empty List (represented as a JSON string); casting to char should throw ClassCastException."), // 22. Boolean true with mock Converter -> ClassCastException
        arguments(Boolean.TRUE, mockConverter, ClassCastException.class, "Pass a Boolean true with a non‑null Converter; method still throws ClassCastException because the source type is invalid."), // 23. Double with mock Converter -> ClassCastException
        arguments(Double.valueOf(3.14), mockConverter, ClassCastException.class, "Pass a Double value with a non‑null Converter; casting to char should still result in ClassCastException."));
    }

    @Test
    void toFloat_WithCharacter_returnsCorrectFloat() {
        // GIVEN
        // Unicode code point 65
        Character input = 'A';
        // WHEN
        float result = CharacterConversions.toFloat(input, converter);
        // THEN
        assertEquals(65.0f, result, 0.00001f, "Casting a Character 'A' should produce the float value of its code point (65.0f).");
    }

    @Test
    void toFloat_WithNull_throwsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toFloat(input, converter), "Casting a null reference to char should throw NullPointerException.");
    }

    @Test
    void toFloat_WithNonCharacterObject_throwsClassCastException() {
        // GIVEN
        // Not a Character; casting to char is illegal.
        Integer input = 65;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toFloat(input, converter), "Casting a non‑Character object to char should throw ClassCastException.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toFloatArguments")
    void toFloat_VariousInputs(Object from, Converter converter, Object expected, String description) {
        if (expected instanceof Class) {
            // Expected an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> CharacterConversions.toFloat(from, converter), description);
        } else {
            // Expected a numeric result
            float result = CharacterConversions.toFloat(from, converter);
            float expectedFloat = ((Number) expected).floatValue();
            assertEquals(expectedFloat, result, 0.00001f, description);
        }
    }
}
