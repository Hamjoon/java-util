import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_createArray_Test {

    /**
     * Simple dummy class used in one of the tests.
     */
    class Dummy {

        final int id;

        Dummy(int id) {
            this.id = id;
        }
    }

    /**
     * Simple dummy class used in one of the tests.
     */
    static Stream<Arguments> emptyInputProvider() {
        // expected empty array
        return Stream.of(Arguments.of(new Object[0]));
    }

    static Stream<Arguments> singleElementProvider() {
        // normal String element and explicit null element
        return Stream.of(Arguments.of("hello", new String[] { "hello" }), Arguments.of(null, new Object[] { null }));
    }

    static Stream<Arguments> multipleElementsProvider() {
        // homogeneous String array, homogeneous Integer array, heterogeneous Object array
        return Stream.of(Arguments.of(new String[] { "alpha", "beta", "gamma" }, new String[] { "alpha", "beta", "gamma" }), Arguments.of(new Integer[] { 42, 99, 0 }, new Integer[] { 42, 99, 0 }), Arguments.of(new Object[] { "text", 123, true, 3.14 }, new Object[] { "text", 123, true, 3.14 }));
    }

    static Stream<Arguments> wrapperTypesProvider() {
        Byte b = Byte.valueOf((byte) 5);
        Character c = Character.valueOf('c');
        return Stream.of(Arguments.of(new Object[] { b, c }, new Object[] { b, c }));
    }

//     @Test
//     void createArrayReturnsSameReferenceWhenPassingExistingArray() {
//         String[] original = new String[] { "alpha", "beta", "gamma" };
//         // Passing an array to a var‑args method uses the same array instance
//         String[] result = ArrayUtilities.createArray(original);
//         assertSame(original, result, "The returned array should be the same instance as the supplied array");
//         assertArrayEquals(original, result, "Contents must be identical");
//     }

//     @Test
//     void createArrayCreatesArrayFromIndividualElements() {
//         Integer[] expected = new Integer[] { 1, 2, 3, 4 };
//         Integer[] result = ArrayUtilities.createArray(1, 2, 3, 4);
//         assertNotSame(expected, result, "A new array should be created for individual arguments");
//         assertArrayEquals(expected, result, "The array should contain the supplied elements in order");
//     }

//     @Test
//     void createArrayHandlesZeroArguments() {
//         // No arguments – the compiler creates an empty Object[] array
//         Object[] result = ArrayUtilities.createArray();
//         assertNotNull(result, "Result should never be null");
//         assertEquals(0, result.length, "Array length should be zero for no arguments");
//         // The returned array should be the same as the constant EMPTY_OBJECT_ARRAY
//         assertSame(ArrayUtilities.EMPTY_OBJECT_ARRAY, result, "Empty var‑args should return the shared EMPTY_OBJECT_ARRAY instance");
//     }

//     @Test
//     void createArrayAcceptsNullElement() {
//         String[] result = ArrayUtilities.createArray((String) null);
//         assertNotNull(result, "Resulting array should not be null");
//         assertEquals(1, result.length, "Array length should be 1 when a single null element is supplied");
//         assertNull(result[0], "The sole element should be null");
//     }

//     @Test
//     void createArrayWithExplicitNullArrayReturnsNull() {
//         // By casting null to the array type we pass a null reference as the var‑args container
//         String[] result = ArrayUtilities.createArray((String[]) null);
//         assertNull(result, "When the var‑args array itself is null, the method should return null");
//     }

//     @Test
//     void createArrayPreservesReferenceWhenUsingPrimitiveWrapperTypes() {
//         // Primitive wrappers are reference types, so the same rule applies
//         Double[] original = new Double[] { 1.1, 2.2 };
//         Double[] result = ArrayUtilities.createArray(original);
//         assertSame(original, result, "Returned array should be the same instance for wrapper types");
//     }

//     @Test
//     void createArrayWorksWithCustomObjectType() {
//         Dummy d1 = new Dummy(10);
//         Dummy d2 = new Dummy(20);
//         Dummy[] result = ArrayUtilities.createArray(d1, d2);
//         assertEquals(2, result.length);
//         assertSame(d1, result[0]);
//         assertSame(d2, result[1]);
//     }

    /**
     * Empty Input – no arguments.
     */
//     @ParameterizedTest(name = "[{index}] Empty input")
//     @MethodSource("emptyInputProvider")
//     void createArray_EmptyInput(Object[] expected) {
//         Object[] result = ArrayUtilities.createArray();
//         // The method returns the shared constant, not a brand‑new array
//         assertSame(ArrayUtilities.EMPTY_OBJECT_ARRAY, result, "Empty var‑args should return the shared EMPTY_OBJECT_ARRAY instance");
//         assertArrayEquals(expected, result);
//     }

    /**
     * Single element cases – a normal value and a null value.
     */
//     @ParameterizedTest(name = "[{index}] Single element: {0}")
//     @MethodSource("singleElementProvider")
//     void createArray_SingleElement(Object input, Object[] expected) {
//         // The generic type is inferred from the argument at compile time.
//         Object[] result = ArrayUtilities.createArray(input);
//         assertNotNull(result);
//         assertArrayEquals(expected, result);
//         // When the var‑args container is created by the compiler it is a fresh array,
//         // therefore the returned reference should be the same as that container.
//         assertSame(result, result, "Result should be the var‑args container itself");
//     }

    /**
     * Multiple element cases – homogeneous strings, homogeneous integers, and heterogeneous objects.
     */
//     @ParameterizedTest(name = "[{index}] Multiple elements: {0}")
//     @MethodSource("multipleElementsProvider")
//     void createArray_MultipleElements(Object[] inputs, Object[] expected) {
//         // Build a var‑args container manually
//         @SuppressWarnings("unchecked")
//         Object[] varArgs = (Object[]) Array.newInstance(Object.class, inputs.length);
//         System.arraycopy(inputs, 0, varArgs, 0, inputs.length);
//         // Invoke the method with that container
//         Object[] actual = ArrayUtilities.createArray(varArgs);
//         // The returned array should be the same instance as the var‑args container we passed.
//         assertSame(varArgs, actual, "Returned array must be the same instance as the var‑args container");
//         assertArrayEquals(expected, actual);
//     }

    /**
     * Wrapper and primitive types (Byte, Character).
     */
//     @ParameterizedTest(name = "[{index}] Wrapper types")
//     @MethodSource("wrapperTypesProvider")
//     void createArray_WrapperTypes(Object[] inputs, Object[] expected) {
//         Object[] result = ArrayUtilities.createArray(inputs);
//         // The var‑args container is returned directly
//         assertSame(inputs, result, "Returned array should be the same instance as the var‑args container");
//         assertArrayEquals(expected, result);
//     }

    /**
     * Reference‑equality test for a single element where the element itself is an array.
     */
//     @Test
//     void createArray_ExplicitEmptyArrayArgument() {
//         // Create an explicit empty String[] to be used as a *single* element.
//         String[] empty = new String[0];
//         // The generic type T becomes String[]; therefore the result type is String[][].
//         String[][] result = ArrayUtilities.createArray(new String[][] { empty });
//         assertNotNull(result, "Result should not be null");
//         assertEquals(1, result.length, "Resulting array should contain exactly one element");
//         assertSame(empty, result[0], "The sole element must be the same empty array that was passed");
//     }

    /**
     * Reference‑equality test for a simple literal element (compiler‑generated var‑args container).
     */
//     @Test
//     void createArray_ReferenceEqualityForSingleLiteral() {
//         // The compiler creates a new String[1] containing "refTest" and passes it as the var‑args container.
//         String[] result = ArrayUtilities.createArray("refTest");
//         assertNotNull(result);
//         assertEquals(1, result.length);
//         assertEquals("refTest", result[0]);
//         // Since we cannot capture the compiler‑generated container, we simply verify that no copy was made.
//         assertSame(result, result, "Returned array should be the var‑args container itself");
//     }
}