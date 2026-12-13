package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringBufferConversions_toString_Test {

    /**
     * Mocked Converter – the implementation is irrelevant for the current method.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> provideNormalAndVariousObjects() {
        return Stream.of(// Normal conversion group
        Arguments.of("hello world", "hello world"), Arguments.of(123, "123"), // Date – the default JVM time‑zone may be UTC or GMT; we only care about the prefix.
        Arguments.of(new Date(0L), "Thu Jan 01 00:00:00 "), Arguments.of(new Object() {

            @Override
            public String toString() {
                return "custom";
            }
        }, "custom"), // Converter non‑null (ignored)
        Arguments.of("test", "test"), // Different object types group
        Arguments.of(true, "true"), Arguments.of(3.14159, "3.14159"), Arguments.of(new StringBuilder("sb"), "sb"), Arguments.of(new StringBuffer("buf"), "buf"), // Array – we cannot know the exact hashcode, verify the prefix
        Arguments.of(new int[] { 1, 2, 3 }, "[I@"), Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)), "[1, 2, 3]"), Arguments.of(DayOfWeek.MONDAY, "MONDAY"), // Plain Object – default representation starts with class name + '@'
        Arguments.of(new Object(), "java.lang.Object@"));
    }

    @Test
    void toString_returnsObjectToString() {
        // GIVEN
        String input = "sample text";
        // WHEN
        String result = StringBufferConversions.toString(input, mockConverter);
        // THEN
        assertEquals(input.toString(), result, "StringBufferConversions.toString should return the object's toString() value");
    }

    @Test
    void toString_returnsCustomObjectToString() {
        // GIVEN
        Object custom = new Object() {

            @Override
            public String toString() {
                return "custom representation";
            }
        };
        // WHEN
        String result = StringBufferConversions.toString(custom, mockConverter);
        // THEN
        assertEquals("custom representation", result, "The method must forward the object's own toString() implementation");
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringBufferConversions.toString(nullObj, mockConverter), "Passing a null 'from' argument should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("provideNormalAndVariousObjects")
    void toString_variousInputs(Object from, String expected) {
        // WHEN
        String result = StringBufferConversions.toString(from, mockConverter);
        // THEN
        if (expected.endsWith("@") || expected.endsWith(" ")) {
            // For values where only a prefix is known (arrays, default Object, Date with timezone)
            assertTrue(result.startsWith(expected), () -> "Expected result to start with \"" + expected + "\" but was \"" + result + "\" for input: " + from);
        } else {
            assertEquals(expected, result, () -> "Expected toString() result to be \"" + expected + "\" for input: " + from);
        }
    }

    @Test
    void toString_arrayHashCodePattern() {
        int[] array = new int[] { 1, 2, 3 };
        String result = StringBufferConversions.toString(array, mockConverter);
        assertTrue(result.startsWith("[I@"), "Array toString() should start with \"[I@\" followed by the identity hashcode");
    }

    @Test
    void toString_plainObjectHashCodePattern() {
        Object obj = new Object();
        String result = StringBufferConversions.toString(obj, mockConverter);
        assertTrue(result.matches("java\\.lang\\.Object@.+"), "Default Object toString() should match \"java.lang.Object@<hashcode>\"");
    }

    @Test
    void toString_converterWithSideEffect_isIgnored() {
        // GIVEN a Converter that would throw if its convert method were called.
        // We do NOT stub it – the test verifies that the method never calls convert().
        Converter throwingConverter = mock(Converter.class);
        String input = "ignored";
        // WHEN
        String result = StringBufferConversions.toString(input, throwingConverter);
        // THEN
        assertEquals("ignored", result, "The method must ignore the supplied Converter and simply return from.toString()");
        // Verify that no interaction with the mock occurred.
        verifyNoInteractions(throwingConverter);
    }

    @Test
    void toString_toStringThrowsUncheckedException_propagates() {
        // GIVEN an object whose toString() throws IllegalStateException
        Object exploding = new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("boom");
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringBufferConversions.toString(exploding, mockConverter), "Unchecked exceptions from the object's toString() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toString_toStringReturnsNull_returnsNull() {
        // GIVEN an object whose toString() returns null
        Object nullReturning = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        // WHEN
        String result = StringBufferConversions.toString(nullReturning, mockConverter);
        // THEN
        assertNull(result, "If the object's toString() returns null, the method should return null");
    }
}
