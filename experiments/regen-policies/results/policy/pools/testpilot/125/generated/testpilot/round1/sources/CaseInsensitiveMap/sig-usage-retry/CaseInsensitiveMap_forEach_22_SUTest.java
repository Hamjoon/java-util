package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.function.BiConsumer;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link CaseInsensitiveMap#forEach(java.util.function.BiConsumer)}.
 */
public class CaseInsensitiveMap_forEach_22_SUTest {

    @Test
    public void testForEach() {
        // ------------------------------------------------------------
        // Arrange – create a map with case‑insensitive keys and mutate it
        // ------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);          // first entry
        map.put("two", 2);          // second entry
        map.put("ONE", 10);         // should replace the "One" entry (case‑insensitive)

        // Verify the map reflects the replacement
        assertEquals("Map should contain exactly two distinct keys (case‑insensitive)", 2, map.size());
        assertEquals(Integer.valueOf(10), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("TWO"));

        // ------------------------------------------------------------
        // Act – invoke forEach with a Mockito mock BiConsumer
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiConsumer<? super String, ? super Integer> action = Mockito.mock(BiConsumer.class);
        map.forEach(action);

        // ------------------------------------------------------------
        // Assert – capture the arguments passed to the BiConsumer
        // ------------------------------------------------------------
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> valueCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(action, Mockito.times(2)).accept(keyCaptor.capture(), valueCaptor.capture());

        // The captured keys/values may appear in any order; collect them into sets for verification
        Set<String> capturedKeys = new HashSet<>(keyCaptor.getAllValues());
        Set<Integer> capturedValues = new HashSet<>(valueCaptor.getAllValues());

        // The map should have supplied the original key spelling ("One") for the replaced entry
        assertThat(capturedKeys, Matchers.containsInAnyOrder("One", "two"));
        assertThat(capturedValues, Matchers.containsInAnyOrder(10, 2));

        // ------------------------------------------------------------
        // Additional check – forEach must reject a null action
        // ------------------------------------------------------------
        try {
            map.forEach(null);
            fail("forEach(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
