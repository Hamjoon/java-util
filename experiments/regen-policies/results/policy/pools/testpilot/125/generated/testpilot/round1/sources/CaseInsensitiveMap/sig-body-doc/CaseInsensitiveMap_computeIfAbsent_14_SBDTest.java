package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import java.util.function.Function;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class CaseInsensitiveMap_computeIfAbsent_14_SBDTest {

    @Test
    public void testComputeIfAbsent() {
        // Arrange: create an empty case‑insensitive map and a mock mapping function.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        @SuppressWarnings("unchecked")
        Function<String, Integer> mappingFunction = Mockito.mock(Function.class);
        Mockito.when(mappingFunction.apply("Key")).thenReturn(100);

        // Act: first call – key not present, mapping function should be invoked.
        Integer firstResult = map.computeIfAbsent("Key", mappingFunction);

        // Assert: result is the value supplied by the mock.
        assertEquals(Integer.valueOf(100), firstResult);

        // Verify that the mapping function received the *original* key, not a normalized version.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mappingFunction, Mockito.times(1)).apply(captor.capture());
        assertEquals("Key", captor.getValue());

        // The map must now contain the entry and be case‑insensitive.
        assertEquals(Integer.valueOf(100), map.get("kEy"));
        assertEquals(Integer.valueOf(100), map.get("KEY"));
        assertTrue(map.containsKey("keY"));

        // Act: second call with a different case – value already present, mapping function must NOT be called again.
        Integer secondResult = map.computeIfAbsent("kEy", mappingFunction);

        // Assert: same value is returned and no additional invocation occurred.
        assertEquals(Integer.valueOf(100), secondResult);
        Mockito.verify(mappingFunction, Mockito.times(1)).apply(Mockito.anyString());
    }
}
