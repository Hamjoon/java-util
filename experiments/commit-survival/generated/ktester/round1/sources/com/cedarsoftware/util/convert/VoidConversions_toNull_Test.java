package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoidConversions_toNull_Test {

    /**
     * A mocked {@link Converter} – the method under test does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple stub that does nothing – used where a concrete Converter instance is required.
     */
//     static class DummyConverter extends Converter {

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             // No conversion logic needed for toNull tests.
//             return null;
//         }
    }

    /**
     * Converter whose {@code convert} method always throws – helps ensure toNull never calls it.
     */
//     static class ThrowingConverter extends Converter {

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new RuntimeException("ThrowingConverter should never be invoked by toNull");
//         }
    }

    /**
     * Converter that records how many times {@code convert} is invoked.
     * The test asserts that this count stays at zero.
     */
//     static class InteractionTrackingConverter extends Converter {

        private int invocationCount = 0;

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             invocationCount++;
//             return null;
//         }

        int getInvocationCount() {
            return invocationCount;
        }
    }

    /**
     * Simple user‑defined object used in one of the test cases.
     */
    static class CustomObject {

        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomObject{" + "value='" + value + '\'' + '}';
        }
    }

    /**
     * Supplies all test cases defined in the JSON payload.
     */
    private static Stream<Arguments> toNullTestCases() {
        // a generic dummy converter – does nothing
        Converter dummy = mock(Converter.class);
        // a converter that would throw if its convert method were called
        Converter throwing = mock(Converter.class);
        when(throwing.convert(any(), any())).thenThrow(new RuntimeException("ThrowingConverter should never be invoked by toNull"));
        // a converter used only to verify that no interaction occurs
        Converter tracking = mock(Converter.class);
        return Stream.of(// Group: VoidConversions.toNull
        Arguments.of(null, null, "Both arguments are null – method should still return null without throwing."), Arguments.of("some string", null, "Non‑null source object with a null converter – method must ignore the arguments and return null."), Arguments.of(null, dummy, "Null source object with a valid Converter implementation – result must still be null."), Arguments.of(12345, dummy, "Both arguments are non‑null (an Integer and a Converter) – method should not use them and must return null."), // Additional scenarios
        Arguments.of(Boolean.TRUE, null, "Primitive wrapper Boolean true with a null converter – method must ignore both arguments and return null."), Arguments.of(Boolean.TRUE, dummy, "Primitive wrapper Boolean true with a valid Converter – method should not invoke the converter and must still return null."), Arguments.of(Arrays.asList("a", "b", "c"), dummy, "A List instance as source with a non‑null Converter – toNull must return null without processing the list."), Arguments.of(new int[] { 1, 2, 3 }, dummy, "An array of primitives as source with a valid Converter – method should simply return null."), Arguments.of(new CustomObject("test"), throwing, "A user‑defined object together with a Converter whose any method throws an exception – toNull must not call the converter, thus no exception is thrown and null is returned."), Arguments.of(null, tracking, "Null source with a Converter that records method invocations – after the call, the converter should have zero interactions, confirming that toNull never uses the converter."));
    }

    /**
     * Detect whether the supplied object is a Mockito mock.
     * This is useful for the interaction‑verification step without pulling Mockito internals into the test logic.
     */
    private static boolean mockitoMock(Object obj) {
        return obj != null && mockitoMockClass(obj.getClass());
    }

    private static boolean mockitoMockClass(Class<?> clazz) {
        // Mockito creates classes that contain "$$MockitoMock" in their name.
        return clazz.getName().contains("$$MockitoMock");
    }

    @Test
    void toNull_returnsNull_whenFromIsNull() {
        // GIVEN
        Object from = null;
        // WHEN
        Object result = VoidConversions.toNull(from, mockConverter);
        // THEN
        assertNull(result, "toNull should return null when the source object is null");
    }

    @Test
    void toNull_returnsNull_whenFromIsNonNullObject() {
        // GIVEN
        Object from = "some string";
        // WHEN
        Object result = VoidConversions.toNull(from, mockConverter);
        // THEN
        assertNull(result, "toNull should return null regardless of the source object's value");
    }

    @Test
    void toNull_returnsNull_whenConverterIsNull() {
        // GIVEN
        Object from = new Object();
        Converter nullConverter = null;
        // WHEN
        Object result = VoidConversions.toNull(from, nullConverter);
        // THEN
        assertNull(result, "toNull should return null even when the Converter argument is null");
    }

    @Test
    void toNull_returnsNull_forVariousObjectTypes() {
        // GIVEN
        Object[] diverseObjects = { // Integer
        123, // Double
        45.6, // Boolean
        true, // Character
        'c', // Array
        new int[] { 1, 2, 3 }, // Collection
        java.util.Collections.emptyList(), // JDK 8+ date type
        java.time.LocalDate.now() };
        for (Object from : diverseObjects) {
            // WHEN
            Object result = VoidConversions.toNull(from, mockConverter);
            // THEN
            assertNull(result, () -> "toNull should return null for source type: " + (from == null ? "null" : from.getClass()));
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized tests covering the exhaustive JSON test matrix
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("toNullTestCases")
    void toNull_parameterized(Object from, Converter converter, String description) {
        // WHEN
        Object result = VoidConversions.toNull(from, converter);
        // THEN
        assertNull(result, "toNull must always return null – " + description);
        // Verify that a Mockito mock was never interacted with
        if (converter != null && mockitoMock(converter)) {
            verifyNoInteractions(converter);
        }
    }
}