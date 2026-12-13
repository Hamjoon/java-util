package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.TreeMap;
import java.util.SortedMap;
import java.util.Map;

/**
 * Tests the protected CompactMap#useCopyIterator() method.
 */
public class CompactMap_useCopyIterator_26_SBTest {

    /**
     * Subclass of CompactMap that allows us to inject the map returned by getNewMap()
     * and expose the protected useCopyIterator() method for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        private Map<Object, Object> mapToReturn;

        void setMapToReturn(Map<Object, Object> map) {
            this.mapToReturn = map;
        }

        @Override
        protected Map<Object, Object> getNewMap() {
            return mapToReturn;
        }

        /** Exposes the protected method for the test. */
        boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() {
        TestCompactMap testMap = new TestCompactMap();

        // 1. Plain HashMap – not a SortedMap → false
        testMap.setMapToReturn(new HashMap<>());
        assertFalse("HashMap should not trigger copy iterator", testMap.callUseCopyIterator());

        // 2. TreeMap – implements SortedMap → true
        testMap.setMapToReturn(new TreeMap<>());
        assertTrue("TreeMap (SortedMap) should trigger copy iterator", testMap.callUseCopyIterator());

        // 3. CaseInsensitiveMap wrapping a TreeMap – should be true
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<Object, Object> ciSortedMock = Mockito.mock(CaseInsensitiveMap.class);
        Mockito.when(ciSortedMock.getWrappedMap()).thenReturn(new TreeMap<>());
        testMap.setMapToReturn(ciSortedMock);
        assertTrue("CaseInsensitiveMap wrapping SortedMap should trigger copy iterator", testMap.callUseCopyIterator());

        // 4. CaseInsensitiveMap wrapping a HashMap – should be false
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<Object, Object> ciUnsortedMock = Mockito.mock(CaseInsensitiveMap.class);
        Mockito.when(ciUnsortedMock.getWrappedMap()).thenReturn(new HashMap<>());
        testMap.setMapToReturn(ciUnsortedMock);
        assertFalse("CaseInsensitiveMap wrapping non‑SortedMap should not trigger copy iterator", testMap.callUseCopyIterator());
    }
}
