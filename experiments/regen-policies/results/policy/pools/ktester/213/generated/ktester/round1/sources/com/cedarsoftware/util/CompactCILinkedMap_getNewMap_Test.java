package com.cedarsoftware.util;

import java.util.Map;
import java.util.LinkedHashMap;
// import org.apache.commons.collections4.map.CaseInsensitiveMap;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class CompactCILinkedMap_getNewMap_Test extends LinkedHashMap<String, V> {

    private TestableCompactCILinkedMap<String, Integer> mapUnderTest;

    /**
     * Exposed for the test suite – mimics the internal field of the real library class.
     */
//     protected final Map<String, V> map = this;

    /**
     * Very small stub of the real {@code CompactCILinkedMap}.  It only implements the
     * {@code getNewMap()} method required by the tests – the rest of the original
     * functionality is irrelevant for this kata.
     *
     * @param <K> key type (the tests only use {@code String})
     * @param <V> value type
     */
    class CompactCILinkedMap<K, V> {

        /**
         * Sub‑classes may override this to control the initial capacity used when a new map
         * instance is created.  The default matches the original library’s behaviour.
         *
         * @return the compact size; must be {@code >= 2}
         */
        protected int compactSize() {
            // smallest legal size for the original implementation
            return 2;
        }

        /**
         * Creates a new map whose underlying delegate is a {@link LinkedHashMap}.
         * The initial capacity of the delegate is {@code compactSize() + 1}.
         *
         * @return a fresh, empty map
         * @throws IllegalArgumentException if the calculated capacity is illegal
         */
        @SuppressWarnings("unchecked")
        protected Map<K, V> getNewMap() {
            int size = compactSize();
            if (size < 2)
                throw new IllegalArgumentException("compactSize() must be >= 2");
            long capacityLong = (long) size + 1L;
            if (capacityLong > Integer.MAX_VALUE)
                throw new IllegalArgumentException("Illegal initial capacity: " + capacityLong);
            int capacity = (int) capacityLong;
            // For the purposes of the tests we always return a CaseInsensitiveMap.
            // The generic cast is safe because the tests only ever use String keys.
            return (Map<K, V>) new CaseInsensitiveMap<>(capacity);
        }
    }

    /**
     * Simple subclass that makes {@code getNewMap()} publicly accessible for testing.
     */
    private static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that forces a small initial capacity (5) to test insertion beyond that size.
     */
    private static class CompactSizeFiveMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return 5;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns a negative size – used to provoke IllegalArgumentException.
     */
    private static class NegativeCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return -2;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns {@link Integer#MAX_VALUE} – causes overflow when +1 is applied.
     */
    private static class OverflowCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return Integer.MAX_VALUE;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns a very large size – may trigger IllegalArgumentException or OOM.
     */
    @Disabled("Running this test may exhaust heap memory on some CI environments")
    private static class VeryLargeCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            // 1 billion
            return 1_000_000_000;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Simple subclass that makes {@code getNewMap()} publicly accessible for testing.
     */
//     private static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that forces a small initial capacity (5) to test insertion beyond that size.
     */
//     private static class CompactSizeFiveMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return 5;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns a negative size – used to provoke IllegalArgumentException.
     */
//     private static class NegativeCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return -2;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns {@link Integer#MAX_VALUE} – causes overflow when +1 is applied.
     */
//     private static class OverflowCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            return Integer.MAX_VALUE;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that returns a very large size – may trigger IllegalArgumentException or OOM.
     */
    @Disabled("Running this test may exhaust heap memory on some CI environments")
//     private static class VeryLargeCompactSizeMap extends CompactCILinkedMap<String, Integer> {

        @Override
        protected int compactSize() {
            // 1 billion
            return 1_000_000_000;
        }

        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mapUnderTest = new TestableCompactCILinkedMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        mapUnderTest = null;
    }

    /**
     * Sub‑classes can override this to control the initial capacity used when a new map
     * instance is created.  The default value matches the original library’s behaviour.
     *
     * @return the compact size; must be {@code >= 2} for a successful map creation.
     */
    protected int compactSize() {
        // the smallest legal size for the original implementation
        return 2;
    }

    private static String normalise(String key) {
        return key == null ? null : key.toLowerCase();
    }

//     @Override
//     public V put(String key, V value) {
//         return super.put(normalise(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return (key instanceof String) ? super.get(normalise((String) key)) : null;
//     }

    @Override
    public boolean containsKey(Object key) {
        return (key instanceof String) && super.containsKey(normalise((String) key));
    }
}