package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Function;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class CaseInsensitiveMap_computeIfAbsent_14_STest {

    @Test
    public void testComputeIfAbsent() {
        // Prepare a map with one entry (case‑insensitive key)
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Mock a mapping function – it should *not* be invoked for an existing key
        @SuppressWarnings("unchecked")
        Function<? super String, ? extends Integer> mapping = Mockito.mock(Function.class);
        Mockito.when(mapping.apply(Mockito.anyString())).thenReturn(2);

        // Existing key, different case: value must be the original one, mapping not called
        Integer existingResult = map.computeIfAbsent("key", mapping);
        assertEquals(Integer.valueOf(1), existingResult);
        Mockito.verify(mapping, Mockito.never()).apply(Mockito.anyString());

        // Reset mock for the next scenario (absent key)
        Mockito.reset(mapping);
        Mockito.when(mapping.apply("newKey")).thenReturn(3);

        // Absent key: mapping function should be invoked and its result stored
        Integer newResult = map.computeIfAbsent("newKey", mapping);
        assertEquals(Integer.valueOf(3), newResult);
        Mockito.verify(mapping, Mockito.times(1)).apply("newKey");

        // The map must now contain the new entry, case‑insensitively
        assertTrue(map.containsKey("NEWKEY"));
        assertEquals(Integer.valueOf(3), map.get("newkey"));

        // Null mapping function must throw NPE, as per Map contract
        try {
            map.computeIfAbsent("another", null);
            fail("Expected NullPointerException when mappingFunction is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
