package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#newMap(java.util.Map)}.
 */
public class CompactMap_newMap_24_SBTest {

    /**
     * Verifies that {@code CompactMap.newMap(Map)} creates an instance of the template class,
     * copies the source map entries (if supplied) and returns a correctly‑typed {@link CompactMap}.
     */
    @Test
    public void testNewMap() {
        // ----- arrange -------------------------------------------------------
        // source map that we expect to be copied into the new CompactMap
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        // options map – the only option we need is the source map itself
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.SOURCE_MAP, source);

        // a dummy concrete subclass of CompactMap that can be instantiated
        class DummyCompactMap extends CompactMap<String, Integer> {
            // no‑arg constructor required by the reflection call in CompactMap.newMap
            public DummyCompactMap() { }
        }

        // Mock the static call to TemplateGenerator.getOrCreateTemplateClass(...)
        try (MockedStatic<TemplateGenerator> mocked = Mockito.mockStatic(TemplateGenerator.class)) {
            mocked.when(() -> TemplateGenerator.getOrCreateTemplateClass(options))
                  .thenReturn(DummyCompactMap.class);

            // ----- act ---------------------------------------------------------
            CompactMap<String, Integer> result = CompactMap.newMap(options);

            // ----- assert ------------------------------------------------------
            // The returned map must be an instance of our dummy class
            assertTrue("Result should be instance of DummyCompactMap", result instanceof DummyCompactMap);

            // It must contain all entries from the source map
            assertEquals("Result map size should match source map size", source.size(), result.size());
            assertThat("Result map should contain the same entries as source",
                       result.entrySet(),
                       org.hamcrest.Matchers.containsInAnyOrder(source.entrySet().toArray()));
        }
    }
}
