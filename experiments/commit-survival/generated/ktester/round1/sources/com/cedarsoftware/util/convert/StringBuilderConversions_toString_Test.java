package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;
// added for creating a mock Converter
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class StringBuilderConversions_toString_Test {

    @Mock
    private Converter // not used by the method but required for signature
    mockConverter;

    /**
     * a dummy, never‑used converter instance required for tests that need a non‑null value
     */
//     private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* -----------------------------------------------------------------
     *  Helper classes used in a few tests
     * ----------------------------------------------------------------- */
    class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "Person:" + name;
        }
    }

    private static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(// regular String, null converter
        Arguments.of("simple string", null, "simple string", null, "Pass a regular String object; method should return the same string regardless of a null Converter."), // Integer
        Arguments.of(Integer.valueOf(42), null, "42", null, "Pass an Integer object; toString() should return its numeric representation."), // Date (epoch)
        Arguments.of(new Date(0L), null, "Thu Jan 01 00:00:00 UTC 1970", null, "Pass a Date object; verify that its default toString() representation is returned."), // Anonymous class overriding toString()
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return "custom";
            }
        }, null, "custom", null, "Pass an anonymous class that overrides toString(); method should return the overridden value."), // Non‑null Converter (dummy implementation) – should be ignored
        Arguments.of("test", DUMMY_CONVERTER, "test", null, "Pass a non‑null Converter instance; since the method ignores the converter, the result should still be the object's toString()."), // Null source – should throw NPE
        Arguments.of(null, null, null, NullPointerException.class, "Pass a null 'from' argument; invoking toString() on null should throw NullPointerException."));
    }

    private static Stream<Arguments> additionalTypesProvider() {
        // dummy converter that will never be used (method should never call it)
        Converter dummy = DUMMY_CONVERTER;
        return Stream.of(// Boolean true
        Arguments.of(Boolean.TRUE, null, "true", false, null, "Pass a Boolean object; Boolean.toString() should return \"true\"."), // Double
        Arguments.of(Double.valueOf(3.1415), null, "3.1415", false, null, "Pass a Double object; verify that its string representation is returned."), // BigDecimal
        Arguments.of(new BigDecimal("12345.6789"), null, "12345.6789", false, null, "Pass a BigDecimal; its toString() should produce the exact decimal representation."), // Primitive int array – default Object.toString() format starts with "[I@"
        Arguments.of(new int[] { 1, 2, 3 }, null, "[I@", true, null, "Pass a primitive int array; default Object.toString() yields class name and identity hash (e.g., \"[I@1a2b3c\")."), // List
        Arguments.of(Arrays.asList("a", "b", "c"), null, "[a, b, c]", false, null, "Pass a List; List.toString() should return the elements in bracketed, comma‑separated form."), // StringBuilder
        Arguments.of(new StringBuilder("builder"), null, "builder", false, null, "Pass a StringBuilder; its toString() returns the built string."), // Plain Object (no overridden toString) – starts with "java.lang.Object@"
        Arguments.of(new Object(), null, "java.lang.Object@", true, null, "Pass a plain Object without overriding toString(); expect the default implementation format \"java.lang.Object@<hashcode>\"."), // Object whose toString() returns null
        Arguments.of(new Object() {

            @Override
            public String toString() {
                return null;
            }
        }, null, null, false, null, "Pass an object whose toString() deliberately returns null; the method should propagate the null result."), // Non‑null Converter that would throw if used – should be ignored
        Arguments.of("empty", dummy, "empty", false, null, "Pass a non‑null Converter that throws if used; because the method ignores the converter, the result should still be the object's toString() without exception."));
    }

    private static Stream<Arguments> exceptionBehaviourProvider() {
        return Stream.of(// RuntimeException from toString()
        Arguments.of(new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        }, null, RuntimeException.class, "Pass an object whose toString() method throws a RuntimeException; the method should propagate that exception."), // IllegalStateException from toString() with non‑null converter
        Arguments.of(new Object() {

            @Override
            public String toString() {
                throw new IllegalStateException("illegal state");
            }
        }, DUMMY_CONVERTER, IllegalStateException.class, "Pass an object whose toString() throws an IllegalStateException while providing a non‑null Converter; the exception should still be propagated unchanged."));
    }

    @Test
    void toString_returnsObjectToString_forStringInstance() {
        // GIVEN
        String input = "hello world";
        // WHEN
        String result = StringBuilderConversions.toString(input, mockConverter);
        // THEN
        assertEquals("hello world", result);
    }

    @Test
    void toString_returnsObjectToString_forCustomObject() {
        // GIVEN
        Person person = new Person("Alice");
        // WHEN
        String result = StringBuilderConversions.toString(person, mockConverter);
        // THEN
        assertEquals("Person:Alice", result);
    }

    @Test
    void toString_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringBuilderConversions.toString(nullObject, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Group 1 – basic behaviour (regular objects, null source)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{4}")
    @MethodSource("basicBehaviourProvider")
    void basicBehaviour(Object from, Converter converter, String expectedResult, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Expecting an exception (e.g. NullPointerException when source is null)
            assertThrows(expectedException, () -> StringBuilderConversions.toString(from, converter), description);
        } else {
            // Normal case – the method should return the object's toString()
            String result = StringBuilderConversions.toString(from, converter);
            assertEquals(expectedResult, result, description);
        }
    }

    /* --------------------------------------------------------------
     *  Group 2 – additional types and edge cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{5}")
    @MethodSource("additionalTypesProvider")
    void additionalTypes(Object from, Converter converter, String expected, boolean prefixCheck, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> StringBuilderConversions.toString(from, converter), description);
            return;
        }
        String result = StringBuilderConversions.toString(from, converter);
        if (expected == null) {
            // The object's toString() deliberately returns null
            assertNull(result, description);
        } else if (prefixCheck) {
            // Expected result is a prefix (e.g. "[I@" for primitive array)
            assertTrue(result.startsWith(expected), description + " – expected result to start with \"" + expected + "\" but was \"" + result + "\"");
        } else {
            assertEquals(expected, result, description);
        }
    }

    /* --------------------------------------------------------------
     *  Group 3 – toString() throws exception
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionBehaviourProvider")
    void exceptionBehaviour(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> StringBuilderConversions.toString(from, converter), description);
    }
}