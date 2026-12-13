package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_replaceAll_23_STest {

    @Test
    public void testReplaceAll() {
        // Arrange – create a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);

        // Mock a BiFunction that returns value*10 + key length
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> func = (BiFunction<String, Integer, Integer>) Mockito.mock(BiFunction.class);
        Mockito.when(func.apply(Mockito.anyString(), Mockito.anyInt()))
               .thenAnswer(invocation -> {
                   String k = invocation.getArgument(0);
                   Integer v = invocation.getArgument(1);
                   return v * 10 + k.length();
               });

        // Act – replace all values using the mocked function
        map.replaceAll(func);

        // Assert – values have been transformed correctly and key lookup remains case‑insensitive
        assertEquals(Integer.valueOf(13), map.get("ONE"));    // 1*10 + "One".length() == 13
        assertEquals(Integer.valueOf(23), map.get("Two"));    // 2*10 + "two".length() == 23
        assertEquals(Integer.valueOf(35), map.get("three")); // 3*10 + "THREE".length() == 35
        assertEquals(3, map.size());

        // Verify – the function was invoked exactly once for each entry with the original key/value
        Mockito.verify(func, Mockito.times(3)).apply(Mockito.anyString(), Mockito.anyInt());
        Mockito.verify(func).apply("One", 1);
        Mockito.verify(func).apply("two", 2);
        Mockito.verify(func).apply("THREE", 3);
    }
}
