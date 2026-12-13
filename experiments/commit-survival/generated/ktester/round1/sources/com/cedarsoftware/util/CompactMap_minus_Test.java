import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactMap_minus_Test {

    /**
     * Simple user‑defined class used as one of the argument variations.
     */
    static class CustomObject {
    }

    /**
     * Provides a comprehensive set of argument values that should all trigger
     * the same {@link UnsupportedOperationException}.
     */
//     private static Stream<Arguments> provideAllInvalidArguments() {
//         return Stream.of(Arguments.of((Object) null), Arguments.of("someString"), Arguments.of(12345), Arguments.of(true), Arguments.of(3.14159), Arguments.of(new CustomObject()), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(new CompactMap<>()), Arguments.of(new HashMap<>()), Arguments.of(Collections.singletonMap("k", "v")));
//     }

//     @Test
//     void minusThrowsUnsupportedOperationException() {
//         // given: a CompactMap with a single entry
//         CompactMap<String, Integer> map = new CompactMap<>();
//         map.put("key", 42);
//         // when / then: invoking minus(...) results in UnsupportedOperationException
//         assertThrows(UnsupportedOperationException.class, () -> map.minus("key"));
//     }

//     @Test
//     void minusThrowsUnsupportedOperationExceptionWhenMapIsEmpty() {
//         // given: an empty CompactMap
//         CompactMap<String, Integer> map = new CompactMap<>();
//         // when / then: invoking minus(...) still throws the same exception
//         assertThrows(UnsupportedOperationException.class, () -> map.minus("any"));
//     }

    /**
     * Verifies that {@code minus} always throws {@link UnsupportedOperationException}
     * with the exact expected message for a variety of argument types, including
     * {@code null}.
     */
//     @ParameterizedTest(name = "{index} => removeMe={0}")
//     @MethodSource("provideAllInvalidArguments")
//     void minusThrowsUnsupportedOperationExceptionForVariousArguments(Object removeMe) {
//         // given: a non‑empty CompactMap (the state does not matter for the exception)
//         CompactMap<String, Integer> map = new CompactMap<>();
//         map.put("one", 1);
//         map.put("two", 2);
//         // when / then: the call must throw UnsupportedOperationException with the exact message
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.minus(removeMe), "Expected minus() to throw UnsupportedOperationException");
//         assertEquals("Unsupported operation [minus] or [-] between Maps.  Use removeAll() or retainAll() instead.", ex.getMessage(), "Exception message should match the specification");
//     }

    /**
     * Ensures that invoking {@code minus} never mutates the map, even though it
     * always throws an exception. The map is captured before the call and compared
     * after the exception.
     */
//     @ParameterizedTest(name = "{index} => removeMe={0}")
//     @MethodSource("provideAllInvalidArguments")
//     void minusDoesNotModifyMapStateWhenExceptionIsThrown(Object removeMe) {
//         // given: a CompactMap with several entries
//         CompactMap<String, Integer> original = new CompactMap<>();
//         original.put("alpha", 10);
//         original.put("beta", 20);
//         original.put("gamma", 30);
//         // make a defensive copy of the current state
//         Map<String, Integer> snapshot = new HashMap<>(original);
//         // when: minus is invoked (expected to throw)
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> original.minus(removeMe));
//         // then: exception message is correct
//         assertEquals("Unsupported operation [minus] or [-] between Maps.  Use removeAll() or retainAll() instead.", ex.getMessage());
//         // and: the map's content is unchanged
//         assertEquals(snapshot.size(), original.size(), "Map size must remain unchanged");
//         assertTrue(original.entrySet().containsAll(snapshot.entrySet()), "All original entries must still be present after minus throws");
//         assertTrue(snapshot.entrySet().containsAll(original.entrySet()), "No new entries should appear after minus throws");
//     }
}