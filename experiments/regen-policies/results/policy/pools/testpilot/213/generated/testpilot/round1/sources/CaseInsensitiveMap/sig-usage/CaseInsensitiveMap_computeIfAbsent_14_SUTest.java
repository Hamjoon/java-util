package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.Function;

public class CaseInsensitiveMap_computeIfAbsent_14_SUTest {

    @Test
    public void testComputeIfAbsent() {
        // Create the map under test
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // Mock a Function to be used as the mappingFunction
        @SuppressWarnings("unchecked")
        Function<String, Integer> mappingFunction = Mockito.mock(Function.class);
        // Default behavior: return 10 for any key
        Mockito.when(mappingFunction.apply(Mockito.anyString())).thenReturn(10);

        // 1️⃣ First call – key is absent, function should be invoked
        Integer first = map.computeIfAbsent("TestKey", mappingFunction);
        assertEquals(Integer.valueOf(10), first);
        Mockito.verify(mappingFunction, Mockito.times(1)).apply("TestKey");

        // The value must be retrievable case‑insensitively
        assertEquals(Integer.valueOf(10), map.get("testkey"));
        assertEquals(Integer.valueOf(10), map.get("TESTKEY"));
        assertEquals(1, map.size());

        // 2️⃣ Second call with a different case – key is already present, function must NOT be invoked again
        Integer second = map.computeIfAbsent("tEsTkEy", mappingFunction);
        assertEquals(Integer.valueOf(10), second);
        // No additional invocations beyond the first one
        Mockito.verify(mappingFunction, Mockito.times(1)).apply(Mockito.anyString());
        assertEquals(1, map.size());

        // 3️⃣ New key – function should be invoked again and return a different value
        Mockito.when(mappingFunction.apply("AnotherKey")).thenReturn(20);
        Integer third = map.computeIfAbsent("AnotherKey", mappingFunction);
        assertEquals(Integer.valueOf(20), third);
        Mockito.verify(mappingFunction, Mockito.times(1)).apply("AnotherKey");
        assertEquals(2, map.size());

        // Verify case‑insensitive retrieval for the second entry as well
        assertEquals(Integer.valueOf(20), map.get("anotherkey"));
        assertEquals(Integer.valueOf(20), map.get("ANOTHERKEY"));
    }
}
