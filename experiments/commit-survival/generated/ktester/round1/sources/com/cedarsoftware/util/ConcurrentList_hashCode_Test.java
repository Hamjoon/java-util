import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_hashCode_Test {

    /**
     * Subclass that forces {@code readOperation} to fail.
     */
//     private static class BadConcurrentList<E> extends ConcurrentList<E> {

        BadConcurrentList(List<E> list) {
            super(list);
        }

//         @Override
//         protected <T> T readOperation(Supplier<T> operation) {
//             throw new IllegalStateException("readOperation failure");
//         }
    }

    /**
     * Supplies arguments for {@link #hashCodeCorrectness(List, int, String)}.
     */
    private static Stream<Arguments> correctnessProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), new ArrayList<>().hashCode(), "empty list"), Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3).hashCode(), "list with integers 1,2,3"), Arguments.of(Arrays.asList(null, "a", null), Arrays.asList(null, "a", null).hashCode(), "list containing nulls and a string"), Arguments.of(Arrays.asList("same", "same"), Arrays.asList("same", "same").hashCode(), "list with duplicate values"));
    }

    /**
     * Verify that {@code ConcurrentList.hashCode()} returns the same value as the
     * wrapped list's {@code hashCode()} implementation.
     */
//     @Test
//     void hashCodeMatchesUnderlyingList() {
//         List<Integer> backing = new ArrayList<>();
//         backing.add(10);
//         backing.add(20);
//         backing.add(30);
//         ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
//         int expected = backing.hashCode();
//         int actual = concurrent.hashCode();
//         assertEquals(expected, actual, "ConcurrentList.hashCode() must delegate to the wrapped list's hashCode()");
//     }

    /**
     * Verify that the hashCode method of the wrapped list is actually invoked.
     * A Mockito mock is used so we can verify the interaction.
     */
//     @Test
//     void hashCodeDelegatesToWrappedList(@Mock List<Integer> mockList) {
//         // Arrange – stub the mock's hashCode()
//         when(mockList.hashCode()).thenReturn(123456);
//         // Act
//         ConcurrentList<Integer> concurrent = new ConcurrentList<>(mockList);
//         int result = concurrent.hashCode();
//         // Assert
//         assertEquals(123456, result, "Returned hashCode should be the one supplied by the mock");
//         verify(mockList, times(1)).hashCode();
//     }

    /**
     * Verify that after mutating the list, the hashCode reflects the new state.
     */
//     @Test
//     void hashCodeReflectsChanges() {
//         List<Integer> backing = new ArrayList<>();
//         backing.add(1);
//         backing.add(2);
//         ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
//         int hashBefore = concurrent.hashCode();
//         // mutate through the ConcurrentList API
//         concurrent.add(3);
//         concurrent.remove(Integer.valueOf(1));
//         // backing has been mutated as well
//         int expected = backing.hashCode();
//         int actual = concurrent.hashCode();
//         assertNotEquals(hashBefore, actual, "hashCode should change after the list content changes");
//         assertEquals(expected, actual, "hashCode after mutation must match the backing list's hashCode");
//     }

    /**
     * Parameterized test covering a variety of element configurations.
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("correctnessProvider")
//     void hashCodeCorrectness(List<?> elements, int expectedHash, String description) {
//         // Build a backing list with the supplied elements
//         List<Object> backing = new ArrayList<>(elements);
//         ConcurrentList<Object> concurrent = new ConcurrentList<>(backing);
//         int actual = concurrent.hashCode();
//         assertEquals(expectedHash, actual, "Hash code mismatch for case: " + description);
//     }

//     @Test
//     void hashCodeAfterAddAndRemoveOperations() {
//         // initial ["x","y"]
//         List<String> backing = new ArrayList<>(Arrays.asList("x", "y"));
//         ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
//         // perform operations: add "z", then remove index 0 (removes "x")
//         concurrent.add("z");
//         concurrent.remove(0);
//         // expected final state ["y","z"]
//         int expected = Arrays.asList("y", "z").hashCode();
//         int actual = concurrent.hashCode();
//         assertEquals(expected, actual, "Hash code after add+remove must reflect the current list state");
//     }

//     @Test
//     void hashCodeAfterClear() {
//         List<String> backing = new ArrayList<>(Arrays.asList("a", "b", "c"));
//         ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
//         // clear the list via ConcurrentList API
//         concurrent.clear();
//         // empty list hash
//         int expected = new ArrayList<>().hashCode();
//         int actual = concurrent.hashCode();
//         assertEquals(expected, actual, "Hash code after clear() must equal that of an empty list");
//     }

    /**
     * Underlying list's {@code hashCode()} throws an {@link IllegalStateException};
     * the exception must propagate unchanged.
     */
//     @Test
//     void hashCodePropagatesExceptionFromUnderlyingList(@Mock List<Integer> mockList) {
//         when(mockList.hashCode()).thenThrow(new IllegalStateException("boom"));
//         ConcurrentList<Integer> concurrent = new ConcurrentList<>(mockList);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, concurrent::hashCode, "Exception from underlying list should be propagated");
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * Simulate a corrupted internal state where the private {@code list} field is null.
     * Access via reflection and verify that a {@link NullPointerException} is thrown.
     */
//     @Test
//     void hashCodeThrowsWhenInternalListIsNull() throws Exception {
//         List<String> backing = new ArrayList<>(Arrays.asList("x"));
//         ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
//         // Use reflection to set the private field to null
//         Field field = ConcurrentList.class.getDeclaredField("list");
//         field.setAccessible(true);
//         field.set(concurrent, null);
//         assertThrows(NullPointerException.class, concurrent::hashCode, "Calling hashCode when internal list is null should throw NPE");
//     }

    /**
     * Subclass that overrides {@code readOperation} to throw an {@link IllegalStateException}.
     * The {@code hashCode()} method must let this exception propagate.
     */
//     @Test
//     void hashCodePropagatesExceptionFromReadOperation() {
//         List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
//         BadConcurrentList<Integer> badList = new BadConcurrentList<>(backing);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, badList::hashCode, "Exception from readOperation should be propagated");
//         assertEquals("readOperation failure", ex.getMessage());
//     }
}