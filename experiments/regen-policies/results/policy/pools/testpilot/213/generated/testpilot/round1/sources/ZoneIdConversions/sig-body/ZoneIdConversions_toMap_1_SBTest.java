package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.convert.Converter;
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
        // Arrange: create a ZoneId and a mock Converter (the method does not use the converter)
        ZoneId zone = ZoneId.of("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = ZoneIdConversions.toMap(zone, mockConverter);

        // Assert: the map contains exactly one entry with key "zone" and the correct string value
        assertNotNull("Result map should not be null", result);
        assertThat("Result map should contain exactly one entry", result.entrySet(), Matchers.hasSize(1));
        assertTrue("Result map should contain key 'zone'", result.containsKey("zone"));
        assertEquals("The value for 'zone' should be the ZoneId's string representation",
                zone.toString(), result.get("zone"));

        // Verify that the converter was not interacted with (method is pure)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
