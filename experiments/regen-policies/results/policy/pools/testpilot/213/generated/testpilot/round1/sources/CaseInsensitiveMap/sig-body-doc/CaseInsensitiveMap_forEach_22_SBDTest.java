package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiConsumer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_forEach_22_SBDTest {

    @Test
    public void testForEach() {
        // Arrange: create a map with case‑insensitive keys and a mock BiConsumer
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 10);      // first entry, original key "Foo"
        map.put("bAr", 20);      // second entry, original key "bAr"
        map.put("FOO", 30);      // replaces "Foo", original key should now be "FOO"

        @SuppressWarnings("unchecked")
        BiConsumer<String, Integer> action = mock(BiConsumer.class);

        // Act: invoke the forEach implementation
        map.forEach(action);

        // Assert: the BiConsumer receives the *original* keys (not the internal
        // CaseInsensitiveString) and the correct values, exactly once per entry.
        verify(action, times(1)).accept("FOO", 30);
        verify(action, times(1)).accept("bAr", 20);
        verifyNoMoreInteractions(action);
    }
}
