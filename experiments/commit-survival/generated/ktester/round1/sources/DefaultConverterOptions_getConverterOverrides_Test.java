package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.AbstractMap;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class DefaultConverterOptions_getConverterOverrides_Test {

    /**
     * Instance under test.
     */
    private DefaultConverterOptions options;

    /**
     * A sample entry used in the “override” map.
     */
    private static final Map.Entry<Class<?>, Class<?>> SAMPLE_ENTRY = new AbstractMap.SimpleEntry<>(String.class, Integer.class);

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        options = new DefaultConverterOptions();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage between tests.
        options = null;
    }

    /* --------------------------------------------------------------
     * Helper method to set the private field via reflection
     * -------------------------------------------------------------- */
    private void injectInternalMap(Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> map) throws Exception {
        Field field = DefaultConverterOptions.class.getDeclaredField("converterOverrides");
        field.setAccessible(true);
        field.set(options, map);
    }

    @Test
    @DisplayName("getConverterOverrides() returns the internal map instance")
    void returnsInternalMapReference() {
        // GIVEN – a freshly created DefaultConverterOptions (already done in @BeforeEach)
        // WHEN
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> returnedMap = options.getConverterOverrides();
        // THEN
        assertNotNull(returnedMap, "The returned map must not be null");
        assertTrue(returnedMap.isEmpty(), "A newly constructed options object should contain an empty map");
        // Verify that the returned map is the same instance used internally.
        // Adding an entry via the returned map must be visible when we call the method again.
        Convert<?> dummyConvert = mock(Convert.class);
        returnedMap.put(SAMPLE_ENTRY, dummyConvert);
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> secondCall = options.getConverterOverrides();
        assertSame(returnedMap, secondCall, "Subsequent calls must return the same map instance");
        assertEquals(1, secondCall.size(), "The map should contain the entry we added");
        assertTrue(secondCall.containsKey(SAMPLE_ENTRY), "The map should contain the sample entry");
        assertSame(dummyConvert, secondCall.get(SAMPLE_ENTRY), "The stored value must be the same mock we inserted");
    }

    @Test
    @DisplayName("Multiple modifications through the returned map affect the internal state")
    void modificationsAreReflected() {
        // GIVEN
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> map = options.getConverterOverrides();
        Convert<?> firstMock = mock(Convert.class);
        Convert<?> secondMock = mock(Convert.class);
        // WHEN
        map.put(new AbstractMap.SimpleEntry<>(Integer.class, String.class), firstMock);
        map.put(new AbstractMap.SimpleEntry<>(Long.class, Double.class), secondMock);
        // THEN
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> again = options.getConverterOverrides();
        assertEquals(2, again.size(), "Two entries should be present after the puts");
        assertTrue(again.containsValue(firstMock), "First mock should be present in the map");
        assertTrue(again.containsValue(secondMock), "Second mock should be present in the map");
    }

    @Test
    @DisplayName("Empty converterOverrides map – size is 0")
    void emptyMapHasSizeZero() throws Exception {
        // GIVEN – replace the internal map with a freshly created empty ConcurrentHashMap
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> emptyMap = new ConcurrentHashMap<>();
        injectInternalMap(emptyMap);
        // WHEN
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> result = options.getConverterOverrides();
        // THEN
        assertNotNull(result, "Returned map must not be null");
        assertEquals(0, result.size(), "An empty converterOverrides map should have size 0");
    }

    @Test
    @DisplayName("Empty converterOverrides map – returned reference equals internal map")
    void emptyMapReferenceEquality() throws Exception {
        // GIVEN – inject a new empty map instance
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> injectedMap = new ConcurrentHashMap<>();
        injectInternalMap(injectedMap);
        // WHEN
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> returned = options.getConverterOverrides();
        // THEN
        assertSame(injectedMap, returned, "The map returned by getConverterOverrides() must be the exact same instance as the internal map");
    }

    @Test
    @DisplayName("Non‑empty converterOverrides map – contains supplied entry")
    void nonEmptyMapContainsSuppliedEntry() throws Exception {
        // GIVEN – create a map with a single entry and inject it
        Convert<?> dummyConvert = mock(Convert.class);
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> prepopulated = new ConcurrentHashMap<>();
        prepopulated.put(SAMPLE_ENTRY, dummyConvert);
        injectInternalMap(prepopulated);
        // WHEN
        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> result = options.getConverterOverrides();
        // THEN
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(SAMPLE_ENTRY), "Map must contain the supplied key");
        assertSame(dummyConvert, result.get(SAMPLE_ENTRY), "Map must return the exact Convert instance that was supplied at construction");
    }
}
