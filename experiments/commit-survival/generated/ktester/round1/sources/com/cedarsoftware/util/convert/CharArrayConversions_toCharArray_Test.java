package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toCharArray_Test {

    /**
     * Mocked Converter – not used by the method under test but required as a parameter.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A simple, non‑null {@link Converter} instance that does nothing.
     * The real {@link Converter} class is {@code final} and requires a
     * {@link ConverterOptions} argument, so we create a real instance here.
     */
//     private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /**
     * Simple stub implementation of {@link Converter}.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour required for the tests.
    }

    /**
     * Creates a {@link Converter} mock that throws on *any* method call.
     * The {@code toCharArray} implementation never touches the converter,
     * so the test verifies that no exception is raised even when the converter
     * would explode if invoked.
     */
    private static Converter explodingConverter() {
        return mock(Converter.class, invocation -> {
            throw new RuntimeException("ExplodingConverter should not be invoked");
        });
    }

    static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// null converter
        Arguments.of(new char[] { 'a', 'b', 'c' }, null), // non‑null converter
        Arguments.of(new char[] { 'x' }, DUMMY_CONVERTER));
    }

    static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(// String
        Arguments.of("not a char array"), // int[]
        Arguments.of(new int[] { 1, 2, 3 }), // Character wrapper
        Arguments.of(Character.valueOf('c')));
    }

    @Test
    void toCharArray_returnsCopyOfInputArray() {
        // GIVEN
        char[] original = new char[] { 'a', 'b', 'c' };
        // WHEN
        char[] result = CharArrayConversions.toCharArray(original, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertArrayEquals(original, result, "Content of the returned array must match the original");
        assertNotSame(original, result, "Returned array must be a new copy, not the original reference");
        // Mutate the result and ensure original is unchanged (proves deep copy)
        result[0] = 'z';
        assertEquals('a', original[0], "Original array must remain unchanged after modifying the result");
    }

    @Test
    void toCharArray_throwsClassCastException_whenInputIsNotCharArray() {
        // GIVEN
        Object notACharArray = "not a char array";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toCharArray(notACharArray, mockConverter), "Method should throw ClassCastException when the input cannot be cast to char[]");
    }

    @Test
    void toCharArray_throwsNullPointerException_whenInputIsNull() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toCharArray(nullInput, mockConverter), "Method should throw NullPointerException when a null value is supplied");
    }

    @Test
    void toCharArray_emptyArrayReturnsNewInstance() {
        char[] empty = new char[0];
        char[] result = CharArrayConversions.toCharArray(empty, mockConverter);
        assertNotNull(result, "Result must not be null");
        assertArrayEquals(empty, result, "Empty array should be copied correctly");
        assertNotSame(empty, result, "Returned empty array must be a distinct instance");
    }

    @ParameterizedTest(name = "[{index}] source={0}")
    @MethodSource("invalidSourceProvider")
    void toCharArray_throwsClassCastException_forInvalidSource(Object source) {
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toCharArray(source, mockConverter), "Method should throw ClassCastException for non‑char[] inputs");
    }

    @Test
    void toCharArray_largeArrayCopyIntegrity() {
        // Build a 10 000‑element char array with varying values.
        char[] large = IntStream.range(0, 10_000).mapToObj(i -> (char) (i % 65536)).collect(StringBuilder::new, StringBuilder::append, StringBuilder::append).toString().toCharArray();
        char[] result = CharArrayConversions.toCharArray(large, DUMMY_CONVERTER);
        assertNotNull(result, "Result must not be null");
        assertEquals(large.length, result.length, "Result length must match source length");
        assertArrayEquals(large, result, "All elements must be identical");
        assertNotSame(large, result, "Result must be a distinct instance");
    }

    @Test
    void toCharArray_copyIndependence_modifyingResultDoesNotAffectSource() {
        char[] source = new char[] { 'a', 'b', 'c' };
        char[] copy = CharArrayConversions.toCharArray(source, mockConverter);
        // mutate the copy
        copy[0] = 'z';
        assertEquals('a', source[0], "Original array must remain unchanged after modifying the copy");
    }

    @Test
    void toCharArray_ignoresConverterEvenIfItExplodes() {
        Converter exploding = explodingConverter();
        char[] source = new char[] { 'z' };
        // The method must succeed; the converter should never be invoked.
        char[] result = CharArrayConversions.toCharArray(source, exploding);
        assertArrayEquals(source, result, "Returned array must match the source");
        assertNotSame(source, result, "Returned array must be a new instance");
    }
}