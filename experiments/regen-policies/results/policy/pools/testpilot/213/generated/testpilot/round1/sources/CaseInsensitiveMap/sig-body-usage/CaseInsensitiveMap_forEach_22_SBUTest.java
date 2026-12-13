package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiConsumer;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_forEach_22_SBUTest {

    @Test
    public void testForEach() {
        // Create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 10);   // first insertion – original key is "Alpha"
        map.put("beta", 20);
        map.put("GAMMA", 30);

        // Replace the value for an existing key using a different case
        map.put("ALPHA", 100); // should update the entry whose original key is "Alpha"

        // Mock a BiConsumer to capture the forEach calls
        @SuppressWarnings("unchecked")
        BiConsumer<String, Integer> consumer = mock(BiConsumer.class);

        // Execute the method under test
        map.forEach(consumer);

        // Verify that the consumer was invoked exactly three times with the original keys
        verify(consumer).accept("Alpha", 100); // value updated, original key preserved
        verify(consumer).accept("beta", 20);
        verify(consumer).accept("GAMMA", 30);
        verifyNoMoreInteractions(consumer);
    }
}
