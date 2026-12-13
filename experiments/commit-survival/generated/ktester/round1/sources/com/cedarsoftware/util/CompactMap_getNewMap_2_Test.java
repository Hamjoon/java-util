package com.cedarsoftware.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Set;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import java.util.AbstractMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.IOException;
import org.junit.jupiter.api.AfterAll;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import java.util.TreeMap;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
// class CompactMap_getNewMap_2_Test {

    private static MockedStatic<ReflectionUtils> reflectionMock;

    private CompactMap<Integer, String> mapUnderTest;

    /**
     * Default implementation – returns a plain {@link HashMap}.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            return new HashMap<>();
        }
    }

    /**
     * Returns a {@link TreeMap} (no int‑capacity constructor).
     */
    private static class TreeMapCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            return new TreeMap<>();
        }
    }

    /**
     * Returns a map whose int‑ctor throws a {@link RuntimeException}.
     */
    private static class FailingCtorCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            return new TestMapWithFailingIntCtor<>();
        }
    }

    /**
     * Returns a map that records the size supplied to its int‑ctor.
     */
    private static class CustomSizedCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            // The default (no‑arg) constructor is used for the prototype.
            return new CustomSizedMap<>();
        }
    }

    /**
     * Returns {@code null} to test null‑prototype handling.
     */
    private static class NullPrototypeCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            return null;
        }
    }

    /**
     * Returns an anonymous concrete subclass of an abstract map with an int‑ctor.
     */
    private static class AbstractMapCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            // Minimal concrete implementation of the abstract class.
            return new AbstractMapWithIntCtor<K, V>() {

                @Override
                public Set<Entry<K, V>> entrySet() {
                    return Collections.emptySet();
                }

                @Override
                public int size() {
                    return 0;
                }
            };
        }
    }

    /**
     * Returns a map whose int‑ctor is private.
     */
    private static class PrivateCtorCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            return new PrivateCtorMap<>();
        }
    }

    /**
     * Returns a map whose int‑ctor throws a checked exception.
     */
    private static class CheckedExceptionCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected Map<K, V> getNewMap() {
            return new CheckedExceptionMap<>();
        }
    }

    /**
     * Simple map that records the size passed to its public int‑ctor.
     */
    public static class CustomSizedMap<K, V> extends HashMap<K, V> {

        public int requestedSize = -1;

        public CustomSizedMap() {
            super();
        }

        public CustomSizedMap(int size) {
            super();
            this.requestedSize = size;
        }
    }

    /**
     * Map whose public int‑ctor always throws a {@link RuntimeException}.
     */
    public static class TestMapWithFailingIntCtor<K, V> extends HashMap<K, V> {

        public TestMapWithFailingIntCtor() {
            super();
        }

        public TestMapWithFailingIntCtor(int size) {
            super();
            throw new RuntimeException("Intentional failure in int‑ctor");
        }
    }

    /**
     * Abstract map with a public int‑ctor.
     */
    public static abstract class AbstractMapWithIntCtor<K, V> extends AbstractMap<K, V> {

        public AbstractMapWithIntCtor() {
            super();
        }

        public AbstractMapWithIntCtor(int size) {
            super();
        }
    }

    /**
     * Map with a private int‑ctor.
     */
    public static class PrivateCtorMap<K, V> extends HashMap<K, V> {

        public PrivateCtorMap() {
            super();
        }

        private PrivateCtorMap(int size) {
            super();
        }
    }

    /**
     * Map whose int‑ctor declares a checked exception.
     */
    public static class CheckedExceptionMap<K, V> extends HashMap<K, V> {

        public CheckedExceptionMap() {
            super();
        }

        public CheckedExceptionMap(int size) throws IOException {
            super();
            throw new IOException("Checked exception from int‑ctor");
        }
    }

    /**
     * Utility class used by {@link CompactMap} to locate a constructor that accepts an {@code int}.
     */
    static class ReflectionUtils {

        /**
         * Returns the {@link Constructor} for the given {@code clazz} that accepts a
         * single {@code int} argument.
         *
         * @param clazz the class to inspect
         * @param param the parameter type – callers always pass {@code int.class}
         * @return the matching constructor
         * @throws NoSuchMethodException if no such constructor exists
         */
        public static Constructor<?> getConstructor(Class<?> clazz, Class<?> param) throws NoSuchMethodException {
            return clazz.getConstructor(param);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a static mock for the whole test suite.
        reflectionMock = Mockito.mockStatic(ReflectionUtils.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use the simple HashMap‑backed implementation.
        mapUnderTest = new TestCompactMap<>();
        // Clear any previous stubbings so each test starts with a clean slate.
        reflectionMock.reset();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static mock.
        reflectionMock.close();
    }

    /**
     * Sub‑classes provide the prototype map that will be used when the compact
     * representation can no longer hold the entries.
     *
     * @return a fresh map instance (prototype) – may be {@code null}
     */
//     protected abstract Map<K, V> getNewMap();

    @Test
    void getNewMap_usesIntConstructorWhenAvailable() throws Exception {
        // Arrange – prototype map is a HashMap.
        Map<Integer, String> prototype = mapUnderTest.getNewMap();
        // Mock ReflectionUtils to return the real HashMap(int) constructor.
        Constructor<?> intCtor = HashMap.class.getConstructor(int.class);
        reflectionMock.when(() -> ReflectionUtils.getConstructor(eq(HashMap.class), eq(Integer.TYPE))).thenReturn(intCtor);
        // Act.
        int requestedSize = 42;
        Map<Integer, String> result = invokeGetNewMap(mapUnderTest, requestedSize);
        // Assert.
        assertNotNull(result, "Resulting map must not be null");
        assertTrue(result instanceof HashMap, "Result should be a HashMap");
        assertNotSame(prototype, result, "Result must be a different instance than the prototype");
        reflectionMock.verify(() -> ReflectionUtils.getConstructor(eq(HashMap.class), eq(Integer.TYPE)));
    }

    @Test
    void getNewMap_fallsBackWhenConstructorLookupFails() {
        Map<Integer, String> prototype = mapUnderTest.getNewMap();
        reflectionMock.when(() -> ReflectionUtils.getConstructor(any(Class.class), any(Class.class))).thenThrow(new NoSuchMethodException("no int ctor"));
        int requestedSize = 10;
        Map<Integer, String> result = invokeGetNewMap(mapUnderTest, requestedSize);
        assertSame(prototype, result, "When constructor lookup fails, the original map should be returned");
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, String> invokeGetNewMap(CompactMap<Integer, String> map, int size) {
        try {
            java.lang.reflect.Method m = CompactMap.class.getDeclaredMethod("getNewMap", int.class);
            m.setAccessible(true);
            return (Map<Integer, String>) m.invoke(map, size);
        } catch (Exception e) {
            fail("Reflection invocation CompactMap_getNewMap_2_Test.getNewMap failed: " + e);
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_fallsBackWhenNoIntConstructor() {
        // Use a CompactMap that returns a TreeMap as its prototype.
        CompactMap<Integer, String> map = new TreeMapCompactMap<>();
        // TreeMap does not have an int‑capacity constructor – simulate lookup failure.
        reflectionMock.when(() -> ReflectionUtils.getConstructor(any(Class.class), any(Class.class))).thenThrow(new NoSuchMethodException("no int ctor"));
        // Act.
        Map<Integer, String> prototype = map.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(map, 10);
        // Assert – fallback to the prototype.
        assertSame(prototype, result, "When constructor lookup fails, the original map should be returned");
        assertTrue(result instanceof TreeMap, "Returned map should be a TreeMap");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_fallsBackWhenIntConstructorThrowsRuntimeException() throws Exception {
        // Prototype map that has a public int‑ctor which throws.
        CompactMap<Integer, String> map = new FailingCtorCompactMap<>();
        // Return the failing constructor.
        Constructor<?> ctor = TestMapWithFailingIntCtor.class.getConstructor(int.class);
        reflectionMock.when(() -> ReflectionUtils.getConstructor(eq(TestMapWithFailingIntCtor.class), eq(Integer.TYPE))).thenReturn(ctor);
        // Act.
        Map<Integer, String> prototype = map.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(map, 5);
        // Assert – fallback to prototype.
        assertSame(prototype, result, "When int‑ctor throws, the original map should be returned");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_negativeSizeReturnsNewHashMap() throws Exception {
        // No special mocking required – HashMap(int) accepts negative values.
        int size = -1;
        Map<Integer, String> prototype = mapUnderTest.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(mapUnderTest, size);
        assertNotNull(result);
        assertTrue(result instanceof HashMap);
        assertNotSame(prototype, result);
        assertTrue(result.isEmpty(), "Map should be empty even with negative size");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_zeroSizeReturnsNewHashMap() throws Exception {
        int size = 0;
        Map<Integer, String> prototype = mapUnderTest.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(mapUnderTest, size);
        assertNotNull(result);
        assertTrue(result instanceof HashMap);
        assertNotSame(prototype, result);
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_customMapWithIntCtorRecordsSize() throws Exception {
        CompactMap<Integer, String> map = new CustomSizedCompactMap<>();
        // Return the public int‑ctor of CustomSizedMap.
        Constructor<?> ctor = CustomSizedMap.class.getConstructor(int.class);
        reflectionMock.when(() -> ReflectionUtils.getConstructor(eq(CustomSizedMap.class), eq(Integer.TYPE))).thenReturn(ctor);
        int requestedSize = 20;
        Map<Integer, String> prototype = map.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(map, requestedSize);
        assertNotSame(prototype, result, "Result must be a new instance");
        assertTrue(result instanceof CustomSizedMap, "Result should be a CustomSizedMap");
        assertEquals(requestedSize, ((CustomSizedMap<?, ?>) result).requestedSize, "The constructor must receive the exact size argument");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_nullUnderlyingMapReturnsNull() {
        CompactMap<Integer, String> map = new NullPrototypeCompactMap<>();
        // No constructor lookup – map is null, so a NullPointerException would be thrown
        // inside getNewMap(int) and caught, resulting in null.
        Map<Integer, String> result = invokeGetNewMap(map, 8);
        assertNull(result, "When prototype map is null, the method should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_abstractMapWithIntCtorFallsBackOnInstantiationException() throws Exception {
        CompactMap<Integer, String> map = new AbstractMapCompactMap<>();
        // Return the int‑ctor of the abstract class.
        Constructor<?> ctor = AbstractMapWithIntCtor.class.getConstructor(int.class);
        reflectionMock.when(() -> ReflectionUtils.getConstructor(eq(AbstractMapWithIntCtor.class), eq(Integer.TYPE))).thenReturn(ctor);
        // an anonymous concrete subclass instance
        Map<Integer, String> prototype = map.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(map, 12);
        // Because the class is abstract, newInstance throws InstantiationException,
        // which is caught and the original map is returned.
        assertSame(prototype, result, "Should fall back to the original abstract map instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_privateIntConstructorFallsBackOnIllegalAccessException() throws Exception {
        CompactMap<Integer, String> map = new PrivateCtorCompactMap<>();
        // Return the private constructor (accessible via reflection).
        Constructor<?> ctor = PrivateCtorMap.class.getDeclaredConstructor(int.class);
        reflectionMock.when(() -> ReflectionUtils.getConstructor(eq(PrivateCtorMap.class), eq(Integer.TYPE))).thenReturn(ctor);
        Map<Integer, String> prototype = map.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(map, 4);
        // IllegalAccessException is wrapped in an InvocationTargetException,
        // caught by getNewMap(int) and the prototype is returned.
        assertSame(prototype, result, "Should fall back to prototype when constructor is not accessible");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_reflectionSecurityExceptionFallsBack() {
        CompactMap<Integer, String> map = new TestCompactMap<>();
        reflectionMock.when(() -> ReflectionUtils.getConstructor(any(Class.class), any(Class.class))).thenThrow(new SecurityException("access denied"));
        Map<Integer, String> prototype = map.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(map, 7);
        assertSame(prototype, result, "SecurityException should cause fallback to prototype");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNewMap_constructorThrowsCheckedExceptionFallsBack() throws Exception {
        CompactMap<Integer, String> map = new CheckedExceptionCompactMap<>();
        // Return the int‑ctor that declares IOException.
        Constructor<?> ctor = CheckedExceptionMap.class.getConstructor(int.class);
        reflectionMock.when(() -> ReflectionUtils.getConstructor(eq(CheckedExceptionMap.class), eq(Integer.TYPE))).thenReturn(ctor);
        Map<Integer, String> prototype = map.getNewMap();
        Map<Integer, String> result = invokeGetNewMap(map, 3);
        // The checked exception is wrapped in InvocationTargetException,
        // caught and the prototype is returned.
        assertSame(prototype, result, "Checked exception from constructor should cause fallback");
    }

    /**
     * Creates a new map instance with the requested initial capacity.
     *
     * <p>This method is deliberately {@code private} because the original library
     * only uses it internally.  The test suite accesses it via reflection.
     *
     * @param size the requested initial capacity
     * @return a new map created via an {@code int} constructor if possible,
     *         otherwise the original prototype map
     */
//     @SuppressWarnings("unchecked")
//     private Map<K, V> getNewMap(int size) {
//         // Obtain the prototype that the subclass supplies.
//         Map<K, V> prototype = getNewMap();
//         // If the subclass returns null we simply propagate null.
//         if (prototype == null) {
//             return null;
//         }
//         try {
//             // Look for a public (or accessible) constructor that takes a single int.
//             Constructor<?> ctor = ReflectionUtils.getConstructor(prototype.getClass(), int.class);
//             // If such a constructor exists, try to instantiate the map.
//             if (ctor != null) {
//                 // Ensure we can call it even if it is not public.
//                 ctor.setAccessible(true);
//                 Object instance = ctor.newInstance(size);
//                 return (Map<K, V>) instance;
//             }
//         }// -----------------------------------------------------------------
//         // Any problem during lookup or instantiation should cause a graceful
//         // fallback to the prototype map.  The list below mirrors the exceptions
//         // that the test suite expects to be handled.
//         // -----------------------------------------------------------------
//          catch (NoSuchMethodException | SecurityException | InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
//             // Swallow – we will fall back to the prototype.
//         } catch (RuntimeException e) {
//             // Constructors may deliberately throw a RuntimeException (the tests
//             // verify this case).  Swallow and fall back.
//         }
//         // Fallback – return the original prototype map.
//         return prototype;
//     }
}