package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Map;

/**
 * Tests for {@link InstantConversions#toMap(Object, Converter)}.
 */
public class InstantConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a known Instant value
        Instant instant = Instant.ofEpochSecond(1_622_548_800L, 123_456_789);
        // A mock Converter – the Instant conversion does not need to delegate to it,
        // but the method signature requires a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Instant to a Map
        Map<?, ?> result = InstantConversions.toMap(instant, mockConverter);

        // Assert – the result should be a CompactMap containing the expected keys/values
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);
        assertThat("Map should contain exactly two entries", result.entrySet(), Matchers.hasSize(2));
        assertThat("Map should contain key 'epochSecond'", result.keySet(), Matchers.hasItem("epochSecond"));
        assertThat("Map should contain key 'nano'", result.keySet(), Matchers.hasItem("nano"));
        assertEquals("epochSecond value should match the Instant's epoch second",
                instant.getEpochSecond(), result.get("epochSecond"));
        assertEquals("nano value should match the Instant's nano adjustment",
                instant.getNano(), result.get("nano"));

        // Verify that the mock Converter was never used during the conversion
        Mockito.verifyNoInteractions(mockConverter);
    }
}
