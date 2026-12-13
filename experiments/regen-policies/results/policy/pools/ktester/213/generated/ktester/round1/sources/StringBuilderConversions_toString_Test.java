package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringBuilderConversions_toString_Test {

    @Mock
    private Converter // unused by the method but needed for the signature
    mockConverter;

    /**
     * Simple user‑defined class with overridden toString().
     */
    static final class Custom {

        @Override
        public String toString() {
            return "custom";
        }
    }

    /**
     * toString() deliberately returns {@code null}.
     */
    static final class NullToString {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * toString() throws an {@link IllegalStateException}.
     */
    static final class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("bad toString");
        }
    }

    /**
     * toString() throws a generic {@link RuntimeException}.
     */
    static final class RuntimeExceptionToString {

        @Override
        public String toString() {
            throw new RuntimeException("runtime exception");
        }
    }

    /**
     * toString() throws a {@link NullPointerException}.
     */
    static final class NullPointerToString {

        @Override
        public String toString() {
            throw new NullPointerException("null pointer in toString");
        }
    }

    /**
     * toString() throws an {@link AssertionError} (subclass of {@link Error}).
     */
    static final class AssertionErrorToString {

        @Override
        public String toString() {
            throw new AssertionError("assertion error in toString");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialised automatically by the extension.
        // Ensure no unexpected interactions have occurred before each test.
        clearInvocations(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never interacts with the Converter.
        verifyNoInteractions(mockConverter);
    }

    static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// Integer -> "42"
        Arguments.of(Integer.valueOf(42), null, "42"), // String -> same string, converter ignored
        Arguments.of("Hello World", null, "Hello World"));
    }

    static Stream<Arguments> customObjectProvider() {
        return Stream.of(Arguments.of(new Custom(), null, "custom"));
    }

//     static Stream<Arguments> enumProvider() {
//         return Stream.of(Arguments.of(Color.RED, null, "RED"));
//     }

    static Stream<Arguments> stringBuilderProvider() {
        return Stream.of(Arguments.of(new StringBuilder("builder"), null, "builder"));
    }

    static Stream<Arguments> uncheckedExceptionProvider() {
        return Stream.of(Arguments.of(new RuntimeExceptionToString(), RuntimeException.class), Arguments.of(new NullPointerToString(), NullPointerException.class));
    }

    /**
     * Returns a fresh mock Converter instance for method‑source usage.
     */
    private static Converter mockConverterInstance() {
        // Mockito's static mock method works fine in a static context.
        return mock(Converter.class);
    }

    @Test
    void returnsObjectToString() {
        // GIVEN
        Object custom = new Object() {

            @Override
            public String toString() {
                return "customString";
            }
        };
        // WHEN
        String result = StringBuilderConversions.toString(custom, mockConverter);
        // THEN
        assertEquals("customString", result);
    }

    @Test
    void ignoresConverterParameter() {
        // GIVEN
        String source = "plainString";
        // WHEN
        String result = StringBuilderConversions.toString(source, mockConverter);
        // THEN
        assertEquals("plainString", result);
        // The @AfterEach verification will confirm that mockConverter was not used
    }

    @Test
    void throwsNullPointerExceptionWhenFromIsNull() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringBuilderConversions.toString(nullObject, mockConverter));
    }

    // ---------- Normal behavior ----------
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("normalBehaviorProvider")
    void normalBehavior(Object from, Converter converter, String expected) {
        String result = StringBuilderConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    // ---------- Null handling ----------
    @Test
    void nullHandling() {
        assertThrows(NullPointerException.class, () -> StringBuilderConversions.toString(null, null));
    }

    // ---------- Custom object conversion ----------
    @ParameterizedTest(name = "[{index}] Custom object")
    @MethodSource("customObjectProvider")
    void customObjectConversion(Object from, Converter converter, String expected) {
        String result = StringBuilderConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    // ---------- Enum handling ----------
    @ParameterizedTest(name = "[{index}] Enum {0}")
    @MethodSource("enumProvider")
    void enumHandling(Enum<?> from, Converter converter, String expected) {
        String result = StringBuilderConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    // ---------- StringBuilder instance ----------
    @ParameterizedTest(name = "[{index}] StringBuilder")
    @MethodSource("stringBuilderProvider")
    void stringBuilderInstance(Object from, Converter converter, String expected) {
        String result = StringBuilderConversions.toString(from, converter);
        assertEquals(expected, result);
    }

    // ---------- toString returns null ----------
    @Test
    void toStringReturnsNull() {
        Object from = new NullToString();
        String result = StringBuilderConversions.toString(from, null);
        assertNull(result);
    }

    // ---------- Exception propagation from toString ----------
    @Test
    void exceptionPropagationFromToString() {
        Object from = new BadToString();
        assertThrows(IllegalStateException.class, () -> StringBuilderConversions.toString(from, null));
    }

    // ---------- Unchecked exception propagation ----------
    @ParameterizedTest(name = "[{index}] Unchecked exception {0}")
    @MethodSource("uncheckedExceptionProvider")
    void uncheckedExceptionPropagation(Object from, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> StringBuilderConversions.toString(from, null));
    }

    // ---------- Error propagation ----------
    @Test
    void errorPropagation() {
        Object from = new AssertionErrorToString();
        assertThrows(AssertionError.class, () -> StringBuilderConversions.toString(from, null));
    }
}