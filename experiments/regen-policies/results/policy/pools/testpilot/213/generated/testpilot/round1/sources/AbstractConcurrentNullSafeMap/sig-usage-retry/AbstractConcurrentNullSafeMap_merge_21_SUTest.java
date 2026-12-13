package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_merge_21_SUTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that supplies an underlying {@link ConcurrentHashMap}.
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testMerge() {
        // Create a concrete instance of the abstract class
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap();

        // -----------------------------------------------------------------
        // 1. Merge when key is absent – value should be stored and returned
        // -----------------------------------------------------------------
        Integer resultAbsent = map.merge("key1", 5, Integer::sum);
        assertThat("Result of merge on absent key should be the supplied value", resultAbsent, is(5));
        assertThat("Map should now contain the new entry", map.get("key1"), is(5));

        // -----------------------------------------------------------------
        // 2. Merge when key is present – remapping function should be applied
        // -----------------------------------------------------------------
        // Use a Mockito mock to verify the remapping function is invoked
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockRemapper = mock(BiFunction.class);
        when(mockRemapper.apply(5, 3)).thenReturn(8);

        Integer resultPresent = map.merge("key1", 3, mockRemapper);
        assertThat("Result of merge on present key should be the value returned by the remapper", resultPresent, is(8));
        assertThat("Map entry should be updated with the remapped value", map.get("key1"), is(8));
        verify(mockRemapper, times(1)).apply(5, 3);
        verifyNoMoreInteractions(mockRemapper);

        // -----------------------------------------------------------------
        // 3. Merge with a null key – operation should be a no‑op and return null
        // -----------------------------------------------------------------
        int sizeBeforeNullKey = map.size();
        Integer resultNullKey = map.merge(null, 10, Integer::sum);
        assertNull("Merging with a null key must return null", resultNullKey);
        assertThat("Map size must be unchanged after null‑key merge", map.size(), is(sizeBeforeNullKey));
        assertNull("Map must not contain a null key", map.get(null));

        // -----------------------------------------------------------------
        // 4. Merge with a null value – operation should be a no‑op and return null
        // -----------------------------------------------------------------
        int sizeBeforeNullValue = map.size();
        Integer resultNullValue = map.merge("newKey", null, Integer::sum);
        assertNull("Merging with a null value must return null", resultNullValue);
        assertThat("Map size must be unchanged after null‑value merge", map.size(), is(sizeBeforeNullValue));
        assertNull("Map must not contain the key when the supplied value is null", map.get("newKey"));
    }
}
