import java.util.AbstractSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompactSet_getNewSet_2_Test {

//     private CompactSetWithIntCtor<String> setWithIntCtor;

//     private CompactSetWithoutIntCtor<String> setWithoutIntCtor;

//     private CompactSetWithPublicIntCtor<String> withPublicCtor;

//     private CompactSetWithNoIntCtor<String> withNoCtor;

//     private CompactSetWithExplodingCtor<String> withExplodingCtor;

//     private CompactSetWithPrivateCtor<String> withPrivateCtor;

//     private CompactSetReturningNull<String> returningNull;

    class ExplodingSetLocal<E> extends HashSet<E> {

        ExplodingSetLocal(int ignored) {
            throw new RuntimeException("boom");
        }

        /**
         * Default ctor forwards to the int‑arg ctor, causing the exception.
         */
        ExplodingSetLocal() {
            this(0);
        }
    }

//     class CompactSetExplodingLocal<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new ExplodingSetLocal<>();
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * A Set implementation whose default constructor forwards to an int‑arg ctor that throws.
     */
//     class ExplodingSetLocal<E> extends HashSet<E> {

        ExplodingSetLocal(int ignored) {
            throw new RuntimeException("boom");
        }

        /**
         * Default ctor forwards to the int‑arg ctor, causing the exception.
         */
        ExplodingSetLocal() {
            this(0);
        }
    }

    /**
     * Local subclass of {@link CompactSet} that returns the exploding set above.
     */
//     class CompactSetExplodingLocal<E> extends CompactSet<E> {

        @Override
        protected Set<E> getNewSet() {
            return new ExplodingSetLocal<>();
        }

        public Set<E> callGetNewSet(int size) {
            return super.getNewSet(size);
        }
    }

    /**
     * Subclass that uses {@link MySet} which has an int‑ctor.
     */
//     private static class CompactSetWithIntCtor<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new MySet<>();
//         }

        /**
         * Expose the protected method for testing.
         */
//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * Subclass that uses {@link SimpleSet} which lacks an int‑ctor.
     */
//     private static class CompactSetWithoutIntCtor<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new SimpleSet<>();
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * A Set implementation that records the size argument passed to its int‑ctor.
     */
    private static class MySet<E> extends HashSet<E> {

        private final int initSize;

        MySet() {
            super();
            // sentinel for default ctor
            this.initSize = -1;
        }

        MySet(int size) {
            super(size);
            this.initSize = size;
        }

        int getInitSize() {
            return initSize;
        }
    }

    /**
     * Minimal Set implementation without an int constructor (fallback case).
     */
    private static class SimpleSet<E> extends AbstractSet<E> {

        private final Set<E> delegate = new HashSet<>();

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }
    }

    /**
     * Set whose int‑argument constructor throws a RuntimeException.
     */
    private static class ExplodingSet<E> extends HashSet<E> {

        ExplodingSet(int ignored) {
            throw new RuntimeException("boom");
        }

        /**
         * Default constructor forwards to the int‑arg constructor.
         */
        ExplodingSet() {
            this(0);
        }
    }

    /**
     * CompactSet that returns an {@link ExplodingSet} from {@code getNewSet()}.
     */
//     private static class CompactSetExploding<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new ExplodingSet<>();
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * Set with a public int‑argument constructor (happy‑path).
     */
    private static class PublicIntCtorSet<E> extends HashSet<E> {

        public PublicIntCtorSet() {
            super();
        }

        public PublicIntCtorSet(int size) {
            super(size);
        }
    }

    /**
     * Set without an int‑argument constructor (fallback case).
     */
    private static class NoIntCtorSet<E> extends TreeSet<E> {
    }

    /**
     * Set whose int‑argument constructor throws a RuntimeException (fallback).
     */
    private static class ExplodingIntCtorSet<E> extends HashSet<E> {

        public ExplodingIntCtorSet() {
            super();
        }

        public ExplodingIntCtorSet(int ignored) {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Set with a *private* int‑argument constructor (fallback due to IllegalAccessException).
     */
    private static class PrivateIntCtorSet<E> extends HashSet<E> {

        public PrivateIntCtorSet() {
            super();
        }

        @SuppressWarnings("unused")
        private PrivateIntCtorSet(int ignored) {
            super();
        }
    }

    /**
     * Uses {@link PublicIntCtorSet} – should succeed via reflection.
     */
//     private static class CompactSetWithPublicIntCtor<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new PublicIntCtorSet<>();
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * Uses {@link NoIntCtorSet} – no int ctor, expect fallback.
     */
//     private static class CompactSetWithNoIntCtor<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new NoIntCtorSet<>();
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * Uses {@link ExplodingIntCtorSet} – ctor throws, expect fallback.
     */
//     private static class CompactSetWithExplodingCtor<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new ExplodingIntCtorSet<>();
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * Uses {@link PrivateIntCtorSet} – private ctor, expect fallback.
     */
//     private static class CompactSetWithPrivateCtor<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return new PrivateIntCtorSet<>();
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

    /**
     * Returns {@code null} from {@code getNewSet()}.
     */
//     private static class CompactSetReturningNull<E> extends CompactSet<E> {

//         @Override
//         protected Set<E> getNewSet() {
//             return null;
//         }

//         public Set<E> callGetNewSet(int size) {
//             return super.getNewSet(size);
//         }
    }

//     class ExplodingSetLocal<E> extends HashSet<E> {

        ExplodingSetLocal(int ignored) {
            throw new RuntimeException("boom");
        }

        /**
         * Default ctor forwards to the int‑arg ctor, causing the exception.
         */
        ExplodingSetLocal() {
            this(0);
        }
    }

//     class CompactSetExplodingLocal<E> extends CompactSet<E> {

        @Override
        protected Set<E> getNewSet() {
            return new ExplodingSetLocal<>();
        }

        public Set<E> callGetNewSet(int size) {
            return super.getNewSet(size);
        }
    }

    /**
     * Default ctor forwards to the int‑arg ctor, causing the exception.
     */
    @BeforeEach
    void setupBeforeEach() {
        setWithIntCtor = new CompactSetWithIntCtor<>();
        setWithoutIntCtor = new CompactSetWithoutIntCtor<>();
        withPublicCtor = new CompactSetWithPublicIntCtor<>();
        withNoCtor = new CompactSetWithNoIntCtor<>();
        withExplodingCtor = new CompactSetWithExplodingCtor<>();
        withPrivateCtor = new CompactSetWithPrivateCtor<>();
        returningNull = new CompactSetReturningNull<>();
    }

    @AfterEach
    void teardownAfterEach() {
        setWithIntCtor = null;
        setWithoutIntCtor = null;
        withPublicCtor = null;
        withNoCtor = null;
        withExplodingCtor = null;
        withPrivateCtor = null;
        returningNull = null;
    }

    @Test
    void testGetNewSet_usesIntConstructorWhenAvailable() {
        int requestedSize = 42;
        Set<String> result = setWithIntCtor.callGetNewSet(requestedSize);
        assertTrue(result instanceof MySet, "Result should be an instance of MySet");
        MySet<String> mySet = (MySet<String>) result;
        assertEquals(requestedSize, mySet.getInitSize(), "MySet should have been constructed with the requested size");
    }

    @Test
    void testGetNewSet_fallsBackWhenIntConstructorMissing() {
        int requestedSize = 17;
        Set<String> result = setWithoutIntCtor.callGetNewSet(requestedSize);
        assertTrue(result instanceof SimpleSet, "Result should be the fallback SimpleSet instance");
        assertEquals(0, result.size(), "Fallback set should be empty");
    }

//     @Test
//     void testGetNewSet_fallbackWhenConstructorThrowsException() {
//         /* Local ExplodingSet that only has an int‑arg constructor. */
//         class ExplodingSetLocal<E> extends HashSet<E> {
// 
//             ExplodingSetLocal(int ignored) {
//                 throw new RuntimeException("boom");
//             }
// 
//             /**
//              * Default ctor forwards to the int‑arg ctor, causing the exception.
//              */
//             ExplodingSetLocal() {
//                 this(0);
//             }
//         }
//         class CompactSetExplodingLocal<E> extends CompactSet<E> {
// 
//             @Override
//             protected Set<E> getNewSet() {
//                 return new ExplodingSetLocal<>();
//             }
// 
//             public Set<E> callGetNewSet(int size) {
//                 return super.getNewSet(size);
//             }
//         }
//         CompactSetExplodingLocal<String> explodingSet = new CompactSetExplodingLocal<>();
//         Set<String> result = explodingSet.callGetNewSet(5);
//         assertTrue(result instanceof ExplodingSetLocal, "Fallback should be the ExplodingSet instance");
//         assertEquals(0, result.size(), "The set should be empty because we never added anything");
//     }

    @Test
    @DisplayName("Happy path – underlying Set has a public int constructor")
    void testPublicIntConstructorCreatesNewInstance() {
        int requestedSize = 16;
        Set<String> result = withPublicCtor.callGetNewSet(requestedSize);
        assertTrue(result instanceof PublicIntCtorSet, "Result should be an instance of PublicIntCtorSet (public int ctor)");
        assertNotSame(withPublicCtor.getNewSet(), result, "Result should be a different object than the original set");
    }

    @Test
    @DisplayName("Fallback – underlying Set lacks an int constructor (TreeSet)")
    void testFallbackWhenNoIntConstructor() {
        int requestedSize = 10;
        Set<String> result = withNoCtor.callGetNewSet(requestedSize);
        Set<String> original = withNoCtor.getNewSet();
        assertSame(original, result, "When no int‑ctor exists, the method should return the original Set instance");
    }

    @Test
    @DisplayName("Fallback – size = 0 with Set lacking int constructor")
    void testFallbackWhenNoIntConstructorZeroSize() {
        int requestedSize = 0;
        Set<String> result = withNoCtor.callGetNewSet(requestedSize);
        Set<String> original = withNoCtor.getNewSet();
        assertSame(original, result, "Zero size should still result in fallback to the original Set");
    }

//     @Test
//     @DisplayName("Negative size triggers fallback (HashSet throws IllegalArgumentException)")
//     void testNegativeSizeFallback() {
//         int requestedSize = -5;
//         CompactSet<String> set = new CompactSetWithPublicIntCtor<>();
//         Set<String> result = ((CompactSetWithPublicIntCtor<String>) set).callGetNewSet(requestedSize);
//         Set<String> original = set.getNewSet();
//         assertSame(original, result, "Negative size should cause fallback to the original Set instance");
//     }

    @Test
    @DisplayName("Constructor throws RuntimeException – fallback to original Set")
    void testConstructorThrowsExceptionFallback() {
        int requestedSize = 8;
        Set<String> result = withExplodingCtor.callGetNewSet(requestedSize);
        Set<String> original = withExplodingCtor.getNewSet();
        assertSame(original, result, "When the int‑ctor throws, the method should fall back to the original Set");
    }

    @Test
    @DisplayName("Private int constructor – IllegalAccessException leads to fallback")
    void testPrivateIntConstructorFallback() {
        int requestedSize = 12;
        Set<String> result = withPrivateCtor.callGetNewSet(requestedSize);
        Set<String> original = withPrivateCtor.getNewSet();
        assertSame(original, result, "Private int‑ctor should cause IllegalAccessException and fallback to original Set");
    }

    @Test
    @DisplayName("Underlying getNewSet() returns null – method should return null")
    void testGetNewSetReturnsNull() {
        int requestedSize = 4;
        Set<String> result = returningNull.callGetNewSet(requestedSize);
        assertNull(result, "When getNewSet() returns null, the method should return null");
    }
}