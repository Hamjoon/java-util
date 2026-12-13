package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringBufferConversions_toString_Test {

    /**
     * A mock Converter – the implementation is irrelevant for the method under test.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Minimal stub implementation of {@link Converter}.
     * The real {@code Converter} class may contain many methods, but they are
     * irrelevant for the {@code StringBufferConversions.toString} method.
     * Extending the class (instead of implementing it) satisfies the compiler.
     */
//     private static final class DummyConverter extends Converter {
        // No behaviour needed – the method under test never calls any Converter methods.
    }

    /**
     * Simple POJO that returns a supplied value from its {@code toString()} method.
     */
    private static final class CustomToString {

        private final String value;

        CustomToString(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Supplies the arguments for the parameterized test.
     */
    private static Stream<Arguments> provideToStringCases() {
        // Case 1: plain String, converter is null
        String case1From = "hello";
        String case1Expected = "hello";
        // Case 2: Integer, converter is null
        Integer case2From = Integer.valueOf(123);
        String case2Expected = "123";
        // Case 3: custom object with overridden toString, using a mock Converter instance.
        CustomToString case3From = new CustomToString("custom");
        // any non‑null Converter
        Converter case3Converter = mock(Converter.class);
        String case3Expected = "custom";
        return Stream.of(Arguments.of(case1From, null, case1Expected), Arguments.of(case2From, null, case2Expected), Arguments.of(case3From, case3Converter, case3Expected));
    }

    @Test
    void toString_returnsObjectToStringResult_forStandardObject() {
        // GIVEN
        String from = "sample text";
        // WHEN
        String result = StringBufferConversions.toString(from, mockConverter);
        // THEN
        assertEquals("sample text", result);
        // verify that the converter is never interacted with
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsObjectToStringResult_forCustomObject() {
        // GIVEN
        Object from = new Object() {

            @Override
            public String toString() {
                return "custom representation";
            }
        };
        // WHEN
        String result = StringBufferConversions.toString(from, mockConverter);
        // THEN
        assertEquals("custom representation", result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringBufferConversions.toString(from, mockConverter));
        verifyNoInteractions(mockConverter);
    }

    /**
     * Covers the three scenarios described in the JSON test data:
     *   1. String input – should return the same string.
     *   2. Integer input – should return its string representation.
     *   3. User‑defined object with overridden toString – converter argument is ignored.
     */
    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("provideToStringCases")
    void toString_behavesAccordingToSpecification(Object from, Converter converter, String expected) {
        // WHEN
        String result = StringBufferConversions.toString(from, converter);
        // THEN
        assertEquals(expected, result);
        // The method never uses the converter, so there must be no interaction.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }
}