package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiConsumer;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_forEach_22_SUTest {

    @Test
    public void testForEach() {
        // Arrange – create a map with case‑insensitive keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("beta", 2);
        // This entry should replace the previous "Alpha" entry because the key is case‑insensitive
        map.put("ALPHA", 3);

        // Verify the map's logical state before invoking forEach
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(3), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("BETA"));

        // Act – use a Mockito mock BiConsumer to capture the forEach calls
        @SuppressWarnings("unchecked")
        BiConsumer<String, Integer> consumer = mock(BiConsumer.class);
        map.forEach(consumer);

        // Assert – the consumer must have been invoked exactly once per distinct key
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> valueCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(consumer, times(2)).accept(keyCaptor.capture(), valueCaptor.capture());

        // The captured keys/values must correspond to the map's entries
        assertEquals(map.size(), keyCaptor.getAllValues().size());
        assertEquals(map.size(), valueCaptor.getAllValues().size());

        for (int i = 0; i < keyCaptor.getAllValues().size(); i++) {
            String capturedKey = keyCaptor.getAllValues().get(i);
            Integer capturedValue = valueCaptor.getAllValues().get(i);
            // The map should return the same value for the captured key (case‑insensitive)
            assertEquals("Value mismatch for key: " + capturedKey,
                         map.get(capturedKey), capturedValue);
        }
    }
}
