package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.function.BiFunction;

public class CaseInsensitiveMap_replaceAll_23_SBDTest {

    @Test
    public void testReplaceAll() {
        // Arrange: create a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("keytwo", "value2");
        map.put("KEYTHREE", "value3");

        // Create a mock BiFunction that records the arguments it receives
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> mockFn = (BiFunction<String, String, String>) Mockito.mock(BiFunction.class);
        Mockito.when(mockFn.apply(Mockito.anyString(), Mockito.anyString()))
               .thenAnswer(invocation -> {
                   String key = invocation.getArgument(0);
                   String val = invocation.getArgument(1);
                   // new value is the old value concatenated with the original key
                   return val + "_" + key;
               });

        // Act: replace all values using the mock function
        map.replaceAll(mockFn);

        // Assert: the function received the original (case‑preserving) keys
        Mockito.verify(mockFn).apply("KeyOne", "value1");
        Mockito.verify(mockFn).apply("keytwo", "value2");
        Mockito.verify(mockFn).apply("KEYTHREE", "value3");
        // No other interactions
        Mockito.verifyNoMoreInteractions(mockFn);

        // Assert: map values have been replaced correctly
        assertEquals("value1_KeyOne", map.get("KeyOne"));
        assertEquals("value2_keytwo", map.get("keytwo"));
        assertEquals("value3_KEYTHREE", map.get("KEYTHREE"));

        // Assert: case‑insensitivity is preserved after replaceAll
        assertEquals("value1_KeyOne", map.get("keyone"));
        assertEquals("value2_keytwo", map.get("KEYTWO"));
        assertEquals("value3_KEYTHREE", map.get("keythree"));

        // Assert: size unchanged
        assertEquals(3, map.size());
    }
}
