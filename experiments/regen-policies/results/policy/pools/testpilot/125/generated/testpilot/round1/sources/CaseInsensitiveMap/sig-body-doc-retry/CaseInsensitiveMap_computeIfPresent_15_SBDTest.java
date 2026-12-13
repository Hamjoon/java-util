package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfPresent(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_computeIfPresent_15_SBDTest {

    @Test
    public void testComputeIfPresent() {
        // Arrange: create a case‑insensitive map and put a known entry
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("TeSt", "original");

        // Mock a BiFunction that will be used as the remapping function
        @SuppressWarnings("unchecked")
        BiFunction<String, String, String> remap = Mockito.mock(BiFunction.class);
        Mockito.when(remap.apply(Mockito.anyString(), Mockito.anyString())).thenReturn("updated");

        // Act: invoke computeIfPresent with a key that differs only in case
        String returned = map.computeIfPresent("test", remap);

        // Assert: the method should return the value produced by the remapping function
        assertEquals("updated", returned);

        // The map must now contain the updated value for the original key (case‑insensitive)
        assertEquals("updated", map.get("TeSt"));
        assertEquals("updated", map.get("TEST"));
        assertEquals("updated", map.get("test"));

        // Capture the arguments that were passed to the BiFunction
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(remap).apply(keyCaptor.capture(), valueCaptor.capture());

        // The key supplied to the BiFunction is the normalized (lower‑cased) key,
        // because CaseInsensitiveMap normalises keys before invoking the remapping function.
        assertEquals("test", keyCaptor.getValue());
        // The value supplied must be the original mapped value
        assertEquals("original", valueCaptor.getValue());

        // -----------------------------------------------------------------
        // Additional scenario: key not present – computeIfPresent should return null
        // and must not invoke the remapping function.
        Mockito.reset(remap);
        String absentResult = map.computeIfPresent("absent", remap);
        assertNull(absentResult);
        Mockito.verifyNoInteractions(remap);
    }
}
