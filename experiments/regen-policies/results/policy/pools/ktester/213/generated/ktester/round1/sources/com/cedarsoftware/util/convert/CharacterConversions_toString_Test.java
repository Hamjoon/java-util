package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toString_Test {

    @Mock
    Converter // mock is sufficient – the method should never use it
    converter;

    /**
     * Simple custom class to verify that its own {@code toString()} is used.
     */
    static class Dummy {

        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    /**
     * Custom object whose {@code toString()} returns a predefined string.
     */
    static class TestObject {

        private final String value;

        TestObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Object whose {@code toString()} deliberately throws the supplied unchecked exception.
     */
    static class ExceptionThrowingObject {

        private final RuntimeException toThrow;

        ExceptionThrowingObject(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public String toString() {
            throw toThrow;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the mock was not interacted with during the test
        verifyNoInteractions(converter);
    }

    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, null, "null"), // non‑null converter – still ignored
        Arguments.of(null, mock(Converter.class), "null"));
    }

    static Stream<Arguments> primitiveWrapperProvider() {
        return Stream.of(Arguments.of(42, "42"), Arguments.of(Boolean.TRUE, "true"), Arguments.of(3.14, "3.14"), Arguments.of("A string", "A string"));
    }

    static Stream<Arguments> numericWrapperProvider() {
        return Stream.of(Arguments.of(Byte.valueOf((byte) 127), "127"), Arguments.of(Short.valueOf((short) 32000), "32000"), Arguments.of(Long.valueOf(1234567890123L), "1234567890123"), Arguments.of(Float.valueOf(2.71828f), "2.71828"), Arguments.of(Character.valueOf('Z'), "Z"));
    }

    static Stream<Arguments> bigNumberProvider() {
        return Stream.of(Arguments.of(new BigInteger("123456789012345678901234567890"), "123456789012345678901234567890"), Arguments.of(new BigDecimal("3.1415926535897932384626433832795028841971"), "3.1415926535897932384626433832795028841971"), // non‑null converter – still ignored
        Arguments.of(new BigDecimal("0.000001"), "0.000001"));
    }

    static Stream<Arguments> atomicProvider() {
        return Stream.of(Arguments.of(new AtomicInteger(42), "42"), Arguments.of(new AtomicLong(9876543210L), "9876543210"), Arguments.of(new AtomicBoolean(true), "true"));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(new ExceptionThrowingObject(new IllegalStateException("toString failed")), IllegalStateException.class), Arguments.of(new ExceptionThrowingObject(new NullPointerException("null in toString")), NullPointerException.class));
    }

    @Test
    void toString_withNull_returnsStringLiteralNull() {
        String result = CharacterConversions.toString(null, converter);
        assertEquals("null", result);
    }

    @Test
    void toString_withString_returnsSameString() {
        String input = "hello world";
        String result = CharacterConversions.toString(input, converter);
        assertEquals("hello world", result);
    }

    @Test
    void toString_withInteger_returnsIntegerAsString() {
        Integer input = 12345;
        String result = CharacterConversions.toString(input, converter);
        assertEquals("12345", result);
    }

    @Test
    void toString_withCustomObject_usesItsToString() {
        Dummy obj = new Dummy();
        String result = CharacterConversions.toString(obj, converter);
        assertEquals("DummyObject", result);
    }

    @ParameterizedTest(name = "[{index}] from={0}, converterIsNull={1}")
    @MethodSource("nullHandlingProvider")
    void toString_nullHandling(Object from, Converter suppliedConverter, String expected) {
        String result = CharacterConversions.toString(from, suppliedConverter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} ({1})")
    @MethodSource("primitiveWrapperProvider")
    void toString_primitiveWrapperTypes(Object from, String expected) {
        String result = CharacterConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    @Test
    void toString_customObject_usesItsToString() {
        TestObject obj = new TestObject("CustomObject[42]");
        String result = CharacterConversions.toString(obj, converter);
        assertEquals("CustomObject[42]", result);
    }

    @ParameterizedTest(name = "[{index}] from={0} ({1})")
    @MethodSource("numericWrapperProvider")
    void toString_numericWrapperTypes(Object from, String expected) {
        String result = CharacterConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("bigNumberProvider")
    void toString_bigNumberTypes(Object from, String expected) {
        String result = CharacterConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("atomicProvider")
    void toString_atomicTypes(Object from, String expected) {
        String result = CharacterConversions.toString(from, converter);
        assertEquals(expected, result);
    }

//     @Test
//     void toString_enumHandling() {
//         String result = CharacterConversions.toString(SampleEnum.ONE, converter);
//         assertEquals("ONE", result);
//     }

    @Test
    void toString_stringBuilderHandling() {
        StringBuilder sb = new StringBuilder("builder content");
        String result = CharacterConversions.toString(sb, converter);
        assertEquals("builder content", result);
    }

    @Test
    void toString_arrayHandling() {
        int[] array = new int[] { 1, 2, 3 };
        String result = CharacterConversions.toString(array, converter);
        // The default toString for an int[] starts with "[I@" followed by the identity hash code.
        assertTrue(result.startsWith("[I@"), "Array toString should start with \"[I@\", but was: " + result);
    }

    @ParameterizedTest(name = "[{index}] exception={1}")
    @MethodSource("exceptionProvider")
    void toString_exceptionScenarios(Object from, Class<? extends Throwable> expectedException) {
        Throwable thrown = assertThrows(expectedException, () -> CharacterConversions.toString(from, converter));
        // Verify the exception type only; message is not asserted here.
        assertEquals(expectedException, thrown.getClass());
    }
}