package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.util.function.BiConsumer;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveMap#forEach(java.util.function.BiConsumer)}.
 */
public class CaseInsensitiveMap_forEach_22_STest {

    @Test
    public void testForEach() {
        // -----------------------------------------------------------------
        // 1. Verify that a null action does NOT throw an exception.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        // The implementation should simply ignore a null consumer.
        map.forEach(null);

        // -----------------------------------------------------------------
        // 2. Populate the map with keys that differ only by case.
        //    The last put should replace the previous entry because the map
        //    is case‑insensitive for look‑ups.
        // -----------------------------------------------------------------
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);
        map.put("ONE", 10); // replaces the entry for "One"

        // -----------------------------------------------------------------
        // 3. Use a Mockito mock BiConsumer to capture the arguments passed
        //    to forEach and verify the interaction.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiConsumer<String, Integer> consumer = Mockito.mock(BiConsumer.class);

        map.forEach(consumer);

        // Verify that accept was called exactly three times (one per entry).
        Mockito.verify(consumer, Mockito.times(3))
               .accept(Mockito.anyString(), Mockito.anyInt());

        // Capture the actual key/value pairs supplied to the consumer.
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> valueCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(consumer, Mockito.times(3))
               .accept(keyCaptor.capture(), valueCaptor.capture());

        List<String> capturedKeys = keyCaptor.getAllValues();
        List<Integer> capturedValues = valueCaptor.getAllValues();

        // The map should have retained the original key spelling of the first
        // insertion for each logical key, while the values reflect the last
        // put for that logical key.
        assertThat(capturedKeys, Matchers.containsInAnyOrder("One", "two", "THREE"));
        assertThat(capturedValues, Matchers.containsInAnyOrder(10, 2, 3));
    }
}
