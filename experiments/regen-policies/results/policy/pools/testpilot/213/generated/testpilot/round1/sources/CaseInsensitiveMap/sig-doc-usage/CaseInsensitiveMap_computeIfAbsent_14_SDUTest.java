package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.Function;

public class CaseInsensitiveMap_computeIfAbsent_14_SDUTest {

    @Test
    public void testComputeIfAbsent() {
        // Create the map under test
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // Mock a mapping function so we can verify invocation details
        @SuppressWarnings("unchecked")
        Function<String, Integer> mappingFunction = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(mappingFunction.apply("Key")).thenReturn(10);

        // First call – key is absent, function should be invoked and result stored
        Integer firstResult = map.computeIfAbsent("Key", mappingFunction);
        assertEquals(Integer.valueOf(10), firstResult);
        Mockito.verify(mappingFunction, Mockito.times(1)).apply("Key");

        // The map must be case‑insensitive: all case variants resolve to the stored value
        assertEquals(Integer.valueOf(10), map.get("key"));
        assertEquals(Integer.valueOf(10), map.get("KEY"));
        assertTrue(map.containsKey("Key"));
        assertTrue(map.containsKey("kEy"));

        // Second call – same logical key but different case, function must NOT be invoked again
        Integer secondResult = map.computeIfAbsent("kEy", mappingFunction);
        assertEquals(Integer.valueOf(10), secondResult);
        // Verify that no additional invocations occurred
        Mockito.verify(mappingFunction, Mockito.times(1)).apply(Mockito.anyString());

        // The map should still contain only one entry
        assertEquals(1, map.size());
    }
}
