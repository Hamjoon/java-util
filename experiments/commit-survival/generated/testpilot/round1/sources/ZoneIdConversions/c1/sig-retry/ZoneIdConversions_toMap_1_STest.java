package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ZoneIdConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a known ZoneId and a permissive mock Converter
        ZoneId zone = ZoneId.of("America/New_York");
        Converter converter = Mockito.mock(Converter.class);
        // The ZoneIdConversions implementation may delegate to the converter for nested values.
        // Return the argument unchanged for any conversion request to keep the test simple.
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the static conversion method
        Map<String, Object> result = ZoneIdConversions.toMap(zone, converter);

        // Assert – the result should be a non‑null map containing the ZoneId's id string
        assertNotNull("Resulting map must not be null", result);
        // The implementation uses CompactLinkedMap, but we only require Map behaviour
        assertThat(result, instanceOf(Map.class));
        // Verify the expected entry (the library uses the key "zone" for the ID)
        assertThat(result, hasEntry("zone", zone.getId()));
        // No unexpected entries should be present
        assertThat(result.keySet(), contains("zone"));
        // The map implementation should be a CompactLinkedMap (as per library conventions)
        assertThat(result, instanceOf(CompactLinkedMap.class));
    }
}
