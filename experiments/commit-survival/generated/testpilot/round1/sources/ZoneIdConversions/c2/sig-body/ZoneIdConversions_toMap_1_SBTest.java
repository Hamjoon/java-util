package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.Map;

/**
 * Tests for {@link ZoneIdConversions#toMap(Object, Converter)}.
 */
public class ZoneIdConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: a known ZoneId and a dummy Converter (not used by the method)
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        Map<String, Object> result = ZoneIdConversions.toMap(zoneId, dummyConverter);

        // Assert: result is a non‑null CompactLinkedMap containing the expected entry
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertThat("Map should contain exactly one entry", result.entrySet(), Matchers.hasSize(1));
        assertTrue("Map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("Map value for 'zone' should match ZoneId string representation",
                zoneId.toString(), result.get("zone"));
    }
}
