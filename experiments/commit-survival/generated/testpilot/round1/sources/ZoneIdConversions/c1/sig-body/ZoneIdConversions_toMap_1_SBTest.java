package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZoneIdConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a ZoneId and a mock Converter (the method does not use the converter)
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, mockConverter);

        // Assert: result is a non‑null map containing the expected entry
        assertNotNull("Resulting map should not be null", result);
        assertThat("Result should be a CompactLinkedMap", result, instanceOf(CompactLinkedMap.class));
        assertThat("Map should contain exactly one entry", result.entrySet(), hasSize(1));
        assertThat("Map should contain key 'zone'", result, hasKey("zone"));
        assertEquals("The value for 'zone' should be the ZoneId's string representation",
                zoneId.toString(), result.get("zone"));

        // Verify that the converter was not used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
