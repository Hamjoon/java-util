package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiConsumer;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_forEach_22_SDUTest {

    @Test
    public void testForEach() {
        // Arrange: create a map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);
        // Overwrite the entry for "One" using a different case – the stored key should retain the original case ("One")
        map.put("ONE", 10);

        // Act: invoke forEach with a mocked BiConsumer
        @SuppressWarnings("unchecked")
        BiConsumer<? super String, ? super Integer> consumer = mock(BiConsumer.class);
        map.forEach(consumer);

        // Assert: capture the arguments passed to the consumer
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> valueCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(consumer, times(3)).accept(keyCaptor.capture(), valueCaptor.capture());

        // Build expected key/value sets
        Set<String> expectedKeys = new HashSet<>();
        expectedKeys.add("One");   // the original key case is retained after overwrite
        expectedKeys.add("TWO");
        expectedKeys.add("three");

        Set<Integer> expectedValues = new HashSet<>();
        expectedValues.add(10);
        expectedValues.add(2);
        expectedValues.add(3);

        // Verify that the consumer received exactly the original keys (preserving case) and correct values
        assertEquals(expectedKeys, new HashSet<>(keyCaptor.getAllValues()));
        assertEquals(expectedValues, new HashSet<>(valueCaptor.getAllValues()));

        // Additionally, ensure that each key maps to its correct value
        for (int i = 0; i < keyCaptor.getAllValues().size(); i++) {
            String capturedKey = keyCaptor.getAllValues().get(i);
            Integer capturedValue = valueCaptor.getAllValues().get(i);
            Integer mapValue = map.get(capturedKey);
            assertEquals("Value mismatch for key: " + capturedKey, mapValue, capturedValue);
        }
    }
}
