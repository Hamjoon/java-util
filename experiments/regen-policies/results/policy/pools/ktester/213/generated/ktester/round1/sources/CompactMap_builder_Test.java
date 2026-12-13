package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static com.cedarsoftware.util.CompactMap.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_builder_Test {

    @Test
    void builderReturnsNonNullBuilderInstance() {
        // Provide a type witness so the generic builder is inferred correctly
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        assertNotNull(builder, "builder() should not return null");
        assertInstanceOf(CompactMap.Builder.class, builder, "builder() should return an instance of CompactMap.Builder");
    }

    @Test
    void builderWithCustomConfigurationBuildsMapWithExpectedConfig() {
        // Arrange – configure the builder (type witness required for chaining)
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder().caseSensitive(false).sortedOrder().compactSize(80).mapType(LinkedHashMap.class).singleValueKey("uuid");
        // Act – build the map
        CompactMap<String, Object> map = builder.build();
        // Assert – map is a CompactMap and its configuration reflects the builder settings
        assertNotNull(map, "Built map should not be null");
        assertInstanceOf(CompactMap.class, map, "Built object should be a CompactMap");
        Map<String, Object> config = map.getConfig();
        assertEquals(Boolean.FALSE, config.get(CASE_SENSITIVE), "CASE_SENSITIVE should be false");
        assertEquals(80, config.get(COMPACT_SIZE), "COMPACT_SIZE should be 80");
        assertEquals(LinkedHashMap.class, config.get(MAP_TYPE), "MAP_TYPE should be LinkedHashMap");
        assertEquals("uuid", config.get(SINGLE_KEY), "SINGLE_KEY should be 'uuid'");
        assertEquals(SORTED, config.get(ORDERING), "ORDERING should be SORTED");
    }

    @Test
    void builderWithDefaultSettingsProducesMapWithDefaultConfig() {
        // Arrange – use a fresh builder with no customisation (type witness needed)
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        // Act
        CompactMap<String, Object> map = builder.build();
        // Assert – defaults as documented in the API
        assertNotNull(map);
        Map<String, Object> config = map.getConfig();
        assertEquals(Boolean.TRUE, config.get(CASE_SENSITIVE), "Default CASE_SENSITIVE should be true");
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, config.get(COMPACT_SIZE), "Default COMPACT_SIZE should match DEFAULT_COMPACT_SIZE");
        assertEquals(CompactMap.DEFAULT_MAP_TYPE, config.get(MAP_TYPE), "Default MAP_TYPE should be HashMap");
        assertEquals(CompactMap.DEFAULT_SINGLE_KEY, config.get(SINGLE_KEY), "Default SINGLE_KEY should be 'id'");
        assertEquals(UNORDERED, config.get(ORDERING), "Default ORDERING should be UNORDERED");
    }

    @Test
    void builderWithSourceMapInitialisesEntries() {
        // Arrange – a source map with a few entries
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        // Type witness required for generic inference
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().sourceMap(source);
        // Act
        CompactMap<String, Integer> map = builder.build();
        // Assert – all entries from the source map are present
        assertEquals(3, map.size(), "Map size should match source map size");
        assertEquals(1, map.get("one"));
        assertEquals(2, map.get("two"));
        assertEquals(3, map.get("three"));
    }

    @Test
    void successiveCallsReturnDistinctBuilderInstances() {
        CompactMap.Builder<String, Object> b1 = CompactMap.<String, Object>builder();
        CompactMap.Builder<String, Object> b2 = CompactMap.<String, Object>builder();
        assertNotSame(b1, b2, "Each call to builder() should return a new Builder instance");
    }

    @Test
    void builderGenericsArePreserved() {
        // The compiler guarantees generic safety; we simply verify that the returned
        // builder can be assigned to a variable with matching type parameters.
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder();
        assertNotNull(builder);
    }

    @Test
    void builderCreatesEmptyMapWithDefaultConfiguration() {
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        CompactMap<String, Object> map = builder.build();
        assertNotNull(map, "Map built from builder should not be null");
        assertTrue(map.isEmpty(), "Map built with default builder should be empty");
    }

    @Test
    void builderThrowsIllegalStateExceptionWhenReusedAfterBuild() {
        CompactMap.Builder<String, Object> builder = CompactMap.<String, Object>builder();
        CompactMap<String, Object> first = builder.build();
        assertNotNull(first, "First build should succeed");
        // The API documentation does not explicitly state a single‑use contract,
        // but many builder implementations become invalid after build().
        // We assert that a second call either throws IllegalStateException
        // or returns a distinct map (the latter would cause the test to fail).
        assertThrows(IllegalStateException.class, builder::build, "Calling build() a second time should throw IllegalStateException");
    }

    @Test
    void builderWithMapTypeTreeMapResultsInTreeMapBackingStore() throws Exception {
        // Use a tiny compactSize so the map quickly switches to the backing map.
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().compactSize(2).mapType(TreeMap.class);
        CompactMap<String, Integer> map = builder.build();
        // Populate beyond compactSize to force creation of the backing map.
        map.put("b", 2);
        map.put("a", 1);
        // now size = 3 > compactSize
        map.put("c", 3);
        // Access the private field 'val' which holds the backing storage.
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object val = valField.get(map);
        // When the backing map is in use, 'val' will be an instance of Map.
        assertTrue(val instanceof Map, "Internal storage should be a Map after exceeding compactSize");
        Map<?, ?> internalMap = (Map<?, ?>) val;
        assertInstanceOf(TreeMap.class, internalMap, "Backing map should be a TreeMap as configured");
    }

    @Test
    void builderWithSortedOrderingReflectsInMapOrderingProperty() throws Exception {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().sortedOrder();
        CompactMap<String, Integer> map = builder.build();
        // getOrdering() is protected – invoke via reflection.
        Method orderingMethod = CompactMap.class.getDeclaredMethod("getOrdering");
        orderingMethod.setAccessible(true);
        String ordering = (String) orderingMethod.invoke(map);
        assertEquals(SORTED, ordering, "Map ordering should be SORTED when configured via builder");
    }

    @Test
    void builderCaseInsensitiveFlagIsReflectedInMap() throws Exception {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().caseSensitive(false);
        CompactMap<String, Integer> map = builder.build();
        // isCaseInsensitive() is protected – invoke via reflection.
        Method caseInsensitiveMethod = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        caseInsensitiveMethod.setAccessible(true);
        boolean caseInsensitive = (boolean) caseInsensitiveMethod.invoke(map);
        assertTrue(caseInsensitive, "Map should be case‑insensitive when builder.caseSensitive(false) is used");
    }

    @Test
    void builderCustomCompactSizeIsStoredInConfiguration() {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().compactSize(200);
        CompactMap<String, Integer> map = builder.build();
        Map<String, Object> config = map.getConfig();
        assertEquals(200, config.get(COMPACT_SIZE), "COMPACT_SIZE config entry should reflect builder setting");
    }

    @Test
    void builderCustomSingleKeyIsReturnedByGetSingleValueKey() throws Exception {
        CompactMap.Builder<String, Integer> builder = CompactMap.<String, Integer>builder().singleValueKey("uid");
        CompactMap<String, Integer> map = builder.build();
        // getSingleValueKey() is protected – invoke via reflection.
        Method singleKeyMethod = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        singleKeyMethod.setAccessible(true);
        Object key = singleKeyMethod.invoke(map);
        assertEquals("uid", key, "Single value key should be 'uid' as configured via builder");
    }
}
