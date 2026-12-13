import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_comparator_Test {

    /**
     * Instance under test
     */
//     private SealableNavigableSet<Integer> setWithComparator;

//     private SealableNavigableSet<Integer> setWithoutComparator;

    /**
     * Simple mutable supplier used by the SealableNavigableSet – the tests do not change the sealed state
     */
    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Comparator used for the constructor that accepts one
     */
    private static final Comparator<Integer> NATURAL_ORDER = Comparator.naturalOrder();

    class Foo {

        final int id;

        Foo(int id) {
            this.id = id;
        }
    }

//     class Foo {

        final int id;

        Foo(int id) {
            this.id = id;
        }
    }

//     class Foo {

        final int id;

        Foo(int id) {
            this.id = id;
        }
    }

    /**
     * Simple POJO used in a few tests
     */
    @BeforeEach
    void setupBeforeEach() {
        // Set up a SealableNavigableSet that was constructed with an explicit comparator
//         setWithComparator = new SealableNavigableSet<>(NATURAL_ORDER, sealedSupplier);
        setWithComparator.add(10);
        setWithComparator.add(20);
        setWithComparator.add(30);
        // Set up a SealableNavigableSet that uses the default (no comparator) constructor
//         setWithoutComparator = new SealableNavigableSet<>(sealedSupplier);
        setWithoutComparator.add(10);
        setWithoutComparator.add(20);
        setWithoutComparator.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        setWithComparator = null;
        setWithoutComparator = null;
    }

    private static Stream<Comparator<?>> comparatorProvider() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        // descending order lambda
        Comparator<Integer> lambda = (a, b) -> Integer.compare(b, a);
        return Stream.of(reverse, byLength, lambda);
    }

    /**
     * Creates a {@link SealableNavigableSet} that wraps the supplied {@link NavigableSet}
     * and (optionally) a comparator. The constructor of {@code SealableNavigableSet}
     * does not expose a direct way to inject an arbitrary underlying set, therefore
     * reflection is used to set the private {@code navSet} field.
     *
     * @param underlying
     * 		the NavigableSet to be wrapped
     * @param comparator
     * 		the comparator that the underlying set uses (may be null)
     * @param <T>
     * 		element type
     * @return a fully‑initialised SealableNavigableSet instance
     * @throws Exception
     * 		if reflection fails
     */
//     private static <T> SealableNavigableSet<T> createWithUnderlyingAndComparator(NavigableSet<T> underlying, Comparator<? super T> comparator) throws Exception {
//         // Use the constructor that only requires a Supplier – the actual comparator is
//         // stored inside the underlying NavigableSet, not the wrapper.
//         @SuppressWarnings("unchecked")
//         SealableNavigableSet<T> wrapper = new SealableNavigableSet<>(() -> false);
//         setWithField(wrapper, "navSet", underlying);
//         // No need to set a separate comparator field – the underlying set already knows it.
//         return wrapper;
//     }

    /**
     * Utility to set a private field via reflection.
     *
     * @param target
     * 		the object whose field should be modified
     * @param fieldName
     * 		name of the private field
     * @param value
     * 		new value
     * @throws Exception
     * 		if reflection fails
     */
    private static void setWithField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void comparatorReturnsProvidedComparator() {
        Comparator<? super Integer> returned = setWithComparator.comparator();
        // The underlying NavigableSet should expose the same comparator instance we gave it
        assertSame(NATURAL_ORDER, returned, "Comparator returned by SealableNavigableSet should be the one supplied at construction");
    }

    @Test
    void comparatorReturnsNullWhenNoComparatorSupplied() {
        Comparator<? super Integer> returned = setWithoutComparator.comparator();
        // When no comparator is supplied, the underlying set uses natural ordering and reports null
        assertNull(returned, "Comparator should be null when the SealableNavigableSet is created without an explicit comparator");
    }

//     @ParameterizedTest(name = "comparatorReturnsSuppliedInstance_{index}")
//     @MethodSource("comparatorProvider")
//     void comparatorReturnsSuppliedInstance(Comparator<?> comparator) throws Exception {
//         // Build a SealableNavigableSet using reflection to inject the supplied comparator
//         @SuppressWarnings("unchecked")
//         SealableNavigableSet<Object> set = createWithUnderlyingAndComparator(new TreeSet<>(((Comparator<Object>) comparator)), comparator);
//         // The wrapper should return exactly the same comparator instance
//         Comparator<?> returned = set.comparator();
//         assertSame(comparator, returned, "SealableNavigableSet.comparator() must return the exact comparator instance supplied");
//     }

//     @Test
//     void comparatorIdentityWithLambda() throws Exception {
//         Comparator<Integer> lambda = (a, b) -> Integer.compare(b, a);
//         SealableNavigableSet<Integer> set = createWithUnderlyingAndComparator(new TreeSet<>(lambda), lambda);
//         Comparator<? super Integer> returned = set.comparator();
//         assertSame(lambda, returned, "Lambda comparator should be returned as the same instance");
//     }

//     @Test
//     void comparatorConsistencyAfterMutations() {
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         SealableNavigableSet<Integer> set = new SealableNavigableSet<>(reverse, sealedSupplier);
//         // Mutate the set
//         set.add(5);
//         set.add(15);
//         set.remove(5);
//         set.add(25);
//         // Comparator instance must stay unchanged
//         assertSame(reverse, set.comparator(), "Comparator instance must remain the same after add/remove operations");
//     }

//     @Test
//     void comparatorOnConcurrentSkipListSet() throws Exception {
//         // ConcurrentSkipListSet uses natural ordering and reports null comparator
//         ConcurrentSkipListSet<Integer> underlying = new ConcurrentSkipListSet<>();
//         underlying.addAll(Arrays.asList(1, 2, 3));
//         SealableNavigableSet<Integer> set = createWithUnderlyingAndComparator(underlying, null);
//         assertNull(set.comparator(), "Comparator should be null when the wrapped set is a ConcurrentSkipListSet (natural ordering)");
//     }

//     @Test
//     void comparatorWithCustomObjectType() throws Exception {
//         // Simple POJO
//         class Foo {
// 
//             final int id;
// 
//             Foo(int id) {
//                 this.id = id;
//             }
//         }
//         Comparator<Foo> byId = Comparator.comparingInt(f -> f.id);
//         NavigableSet<Foo> underlying = new TreeSet<>(byId);
//         underlying.add(new Foo(2));
//         underlying.add(new Foo(1));
//         @SuppressWarnings("unchecked")
//         SealableNavigableSet<Foo> set = createWithUnderlyingAndComparator(underlying, byId);
//         assertSame(byId, set.comparator(), "Custom comparator for Foo must be returned unchanged");
//     }

//     @Test
//     void comparatorAfterSubSetView() throws Exception {
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         SealableNavigableSet<Integer> set = new SealableNavigableSet<>(reverse, sealedSupplier);
//         set.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         // Create a view – this should not affect the stored comparator
//         NavigableSet<Integer> sub = set.subSet(2, true, 4, true);
//         assertNotNull(sub, "SubSet view should be created");
//         // The original set must still expose the original comparator instance
//         assertSame(reverse, set.comparator(), "Comparator instance must remain the same after obtaining a subSet view");
//     }

//     @Test
//     void comparatorNullUnderlyingSet() throws Exception {
//         // Create a normal instance then replace the internal navSet with null via reflection
//         SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
//         setWithField(set, "navSet", null);
//         // Expect NPE when delegating to the null field
//         assertThrows(NullPointerException.class, set::comparator, "Calling comparator() on a SealableNavigableSet with a null underlying set should throw NPE");
//     }

//     @Test
//     void comparatorPropagatedIllegalStateException() throws Exception {
//         // Mock a NavigableSet that throws IllegalStateException from comparator()
//         @SuppressWarnings("unchecked")
//         NavigableSet<Integer> mockSet = mock(NavigableSet.class);
//         when(mockSet.comparator()).thenThrow(new IllegalStateException("boom"));
//         SealableNavigableSet<Integer> set = createWithUnderlyingAndComparator(mockSet, null);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, set::comparator, "Exception from underlying set must propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void comparatorPropagatedRuntimeException() throws Exception {
//         // Mock a NavigableSet that throws a generic RuntimeException from comparator()
//         @SuppressWarnings("unchecked")
//         NavigableSet<Integer> mockSet = mock(NavigableSet.class);
//         RuntimeException runtimeEx = new RuntimeException("runtime");
//         when(mockSet.comparator()).thenThrow(runtimeEx);
//         SealableNavigableSet<Integer> set = createWithUnderlyingAndComparator(mockSet, null);
//         RuntimeException thrown = assertThrows(RuntimeException.class, set::comparator, "RuntimeException from underlying set must propagate");
//         assertSame(runtimeEx, thrown, "The same RuntimeException instance should be re‑thrown");
//     }
}