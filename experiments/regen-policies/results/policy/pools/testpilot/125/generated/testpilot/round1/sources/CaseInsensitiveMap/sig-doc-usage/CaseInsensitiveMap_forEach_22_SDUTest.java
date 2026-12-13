package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiConsumer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_forEach_22_SDUTest {

    @Test
    public void testForEach() {
        // Prepare a case‑insensitive map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);
        map.put("bar", 2);
        // Updating the same logical key with a different case should replace the value
        map.put("FOO", 3);

        // Verify that forEach supplies the original key (the one from the first insertion)
        @SuppressWarnings("unchecked")
        BiConsumer<String, Integer> consumer = mock(BiConsumer.class);
        map.forEach(consumer);

        // Two distinct logical keys should result in exactly two invocations
        verify(consumer, times(1)).accept("Foo", 3);
        verify(consumer, times(1)).accept("bar", 2);
        verifyNoMoreInteractions(consumer);

        // Null action must cause a NullPointerException, as per Map.forEach contract
        try {
            map.forEach(null);
            fail("Expected NullPointerException when action is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
