import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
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
class LRUCache_getCapacity_Test {

//     class BadThreadedStrategy extends ThreadedLRUCacheStrategy<Integer, String> {

//         @Override
//         public int getCapacity() {
//             throw new RuntimeException("runtime failure");
//         }
    }

    /**
     * A concrete {@link ThreadedLRUCacheStrategy} that deliberately throws an
     * exception from {@code getCapacity()} – used to verify exception propagation.
     */
//     class BadThreadedStrategy extends ThreadedLRUCacheStrategy<Integer, String> {

        @Override
        public int getCapacity() {
            throw new RuntimeException("runtime failure");
        }
    }

//     class BadThreadedStrategy extends ThreadedLRUCacheStrategy<Integer, String> {

        @Override
        public int getCapacity() {
            throw new RuntimeException("runtime failure");
        }
    }

    /**
     * A concrete {@link ThreadedLRUCacheStrategy} that deliberately throws an exception
     * from {@code getCapacity()} – used to verify exception propagation.
     */
//     static Collection<LRUCache.StrategyType> strategies() {
//         return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

    /**
     * Uses reflection to replace the private {@code strategy} field of an {@link LRUCache}
     * instance with the supplied {@code Map} implementation (typically a mock).
     *
     * @param cache
     * 		the cache whose strategy should be replaced
     * @param strategy
     * 		the mock or concrete strategy to inject
     * @throws Exception
     * 		if reflection fails
     */
//     private static void injectStrategy(LRUCache<?, ?> cache, Map<?, ?> strategy) throws Exception {
//         Field f = LRUCache.class.getDeclaredField("strategy");
//         f.setAccessible(true);
//         f.set(cache, strategy);
//     }

    // -----------------------------------------------------------------
    private static Stream<Arguments> threadedCapacities() {
        return Stream.of(Arguments.of(10, "Typical positive capacity"), Arguments.of(0, "Edge case: empty capacity"), Arguments.of(-5, "Invalid negative capacity – should be propagated"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> lockingCapacities() {
        return Stream.of(Arguments.of(15, "Typical positive capacity"), Arguments.of(0, "Edge case: empty capacity"), Arguments.of(-3, "Invalid negative capacity – should be propagated"));
    }

    /**
     * Verify that {@code getCapacity()} returns the capacity supplied to the constructor
     * when the cache is created with an explicit {@link LRUCache.StrategyType}.
     */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void getCapacityMatchesConstructorArgument_whenUsingStrategyType(LRUCache.StrategyType strategy) {
//         int expectedCapacity = 10;
//         LRUCache<Integer, String> cache = new LRUCache<>(expectedCapacity, strategy);
//         assertEquals(expectedCapacity, cache.getCapacity(), "Cache capacity should match the value passed to the constructor");
//     }

    /**
     * Verify that {@code getCapacity()} works correctly when the cache is created using the
     * single‑argument constructor (which defaults to the locking strategy).
     */
//     @Test
//     void getCapacityMatchesConstructorArgument_whenUsingLockingDefaultConstructor() {
//         int expectedCapacity = 15;
//         LRUCache<Integer, String> cache = new LRUCache<>(expectedCapacity);
//         assertEquals(expectedCapacity, cache.getCapacity(), "Cache capacity should match the value passed to the single‑arg constructor");
//     }

    /**
     * Verify that the capacity reported by {@code getCapacity()} is the same regardless of
     * whether the underlying strategy is {@link ThreadedLRUCacheStrategy} or
     * {@link LockingLRUCacheStrategy}.
     *
     * This test creates a cache with the threaded constructor that also specifies a cleanup
     * delay, ensuring the method correctly delegates to {@code ThreadedLRUCacheStrategy}.
     */
//     @Test
//     void getCapacityMatchesConstructorArgument_whenUsingThreadedConstructorWithDelay() {
//         int expectedCapacity = 8;
//         int cleanupDelayMillis = 20;
//         LRUCache<Integer, String> cache = new LRUCache<>(expectedCapacity, cleanupDelayMillis);
//         assertEquals(expectedCapacity, cache.getCapacity(), "Cache capacity should match the value passed to the threaded constructor");
//     }

//     @ParameterizedTest(name = "Threaded strategy returns {0} – {1}")
//     @MethodSource("threadedCapacities")
//     void getCapacity_delegatesToThreadedStrategy(int expected, String description) throws Exception {
//         // Arrange – mock the threaded strategy
//         @SuppressWarnings("unchecked")
//         ThreadedLRUCacheStrategy<Integer, String> threadedMock = mock(ThreadedLRUCacheStrategy.class);
//         when(threadedMock.getCapacity()).thenReturn(expected);
//         // Create a cache (capacity argument is irrelevant – we will replace the strategy)
//         LRUCache<Integer, String> cache = new LRUCache<>(1, LRUCache.StrategyType.THREADED);
//         injectStrategy(cache, threadedMock);
//         // Act
//         int actual = cache.getCapacity();
//         // Assert
//         assertEquals(expected, actual, "LRUCache should return the capacity supplied by ThreadedLRUCacheStrategy");
//         verify(threadedMock, times(1)).getCapacity();
//     }

//     @ParameterizedTest(name = "Locking strategy returns {0} – {1}")
//     @MethodSource("lockingCapacities")
//     void getCapacity_delegatesToLockingStrategy(int expected, String description) throws Exception {
//         // Arrange – mock the locking strategy
//         @SuppressWarnings("unchecked")
//         LockingLRUCacheStrategy<Integer, String> lockingMock = mock(LockingLRUCacheStrategy.class);
//         when(lockingMock.getCapacity()).thenReturn(expected);
//         // Use the single‑arg constructor (defaults to locking) and replace the strategy
//         LRUCache<Integer, String> cache = new LRUCache<>(1);
//         injectStrategy(cache, lockingMock);
//         // Act
//         int actual = cache.getCapacity();
//         // Assert
//         assertEquals(expected, actual, "LRUCache should return the capacity supplied by LockingLRUCacheStrategy");
//         verify(lockingMock, times(1)).getCapacity();
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getCapacity_usesThreadedBranchWhenStrategyIsSubclass() throws Exception {
//         // Arrange – a mock of ThreadedLRUCacheStrategy is already a subclass (CGLIB)
//         @SuppressWarnings("unchecked")
//         ThreadedLRUCacheStrategy<Integer, String> subclassMock = mock(ThreadedLRUCacheStrategy.class);
//         when(subclassMock.getCapacity()).thenReturn(20);
//         LRUCache<Integer, String> cache = new LRUCache<>(1, LRUCache.StrategyType.THREADED);
//         injectStrategy(cache, subclassMock);
//         // Act
//         int actual = cache.getCapacity();
//         // Assert
//         assertEquals(20, actual, "A subclass of ThreadedLRUCacheStrategy should still be handled by the threaded branch");
//         verify(subclassMock, times(1)).getCapacity();
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getCapacity_throwsNPEWhenStrategyIsNull() throws Exception {
//         LRUCache<Integer, String> cache = new LRUCache<>(1);
//         injectStrategy(cache, null);
//         assertThrows(NullPointerException.class, cache::getCapacity, "Calling getCapacity() with a null internal strategy should throw NPE");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getCapacity_throwsClassCastWhenStrategyIsInvalid() throws Exception {
//         // Any Map implementation that is not a recognised strategy
//         Map<Integer, String> invalidStrategy = new HashMap<>();
//         LRUCache<Integer, String> cache = new LRUCache<>(1);
//         injectStrategy(cache, invalidStrategy);
//         assertThrows(ClassCastException.class, cache::getCapacity, "A strategy that is neither Threaded nor Locking should cause a ClassCastException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getCapacity_propagatesExceptionFromThreadedStrategy() throws Exception {
//         @SuppressWarnings("unchecked")
//         ThreadedLRUCacheStrategy<Integer, String> threadedMock = mock(ThreadedLRUCacheStrategy.class);
//         when(threadedMock.getCapacity()).thenThrow(new IllegalStateException("boom"));
//         LRUCache<Integer, String> cache = new LRUCache<>(1, LRUCache.StrategyType.THREADED);
//         injectStrategy(cache, threadedMock);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, cache::getCapacity, "Exception from ThreadedLRUCacheStrategy should be propagated");
//         assertEquals("boom", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getCapacity_propagatesExceptionFromLockingStrategy() throws Exception {
//         @SuppressWarnings("unchecked")
//         LockingLRUCacheStrategy<Integer, String> lockingMock = mock(LockingLRUCacheStrategy.class);
//         when(lockingMock.getCapacity()).thenThrow(new IllegalArgumentException("bad arg"));
//         LRUCache<Integer, String> cache = new LRUCache<>(1);
//         injectStrategy(cache, lockingMock);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, cache::getCapacity, "Exception from LockingLRUCacheStrategy should be propagated");
//         assertEquals("bad arg", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getCapacity_propagatesExceptionFromThreadedSubclass() throws Exception {
//         // Create a real subclass that overrides getCapacity to throw
//         class BadThreadedStrategy extends ThreadedLRUCacheStrategy<Integer, String> {
// 
//             @Override
//             public int getCapacity() {
//                 throw new RuntimeException("runtime failure");
//             }
//         }
//         ThreadedLRUCacheStrategy<Integer, String> badStrategy = new BadThreadedStrategy();
//         LRUCache<Integer, String> cache = new LRUCache<>(1, LRUCache.StrategyType.THREADED);
//         injectStrategy(cache, badStrategy);
//         RuntimeException ex = assertThrows(RuntimeException.class, cache::getCapacity, "RuntimeException from subclass should be propagated");
//         assertEquals("runtime failure", ex.getMessage());
//     }
}