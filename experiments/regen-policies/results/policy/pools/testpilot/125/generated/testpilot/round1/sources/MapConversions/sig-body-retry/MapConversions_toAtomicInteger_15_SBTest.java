package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toAtomicInteger(Object, Converter)}.
 */
public class MapConversions_toAtomicInteger_15_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create a mock Converter that returns a known AtomicInteger
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger expected = new AtomicInteger(123);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicInteger.class)))
               .thenReturn(expected);

        // Act: invoke the method under test with a Map (the method expects a Map)
        Map<String, Object> dummyInput = new HashMap<>();
        dummyInput.put("anyKey", "anyValue");   // content is irrelevant for the mock
        AtomicInteger actual = MapConversions.toAtomicInteger(dummyInput, mockConverter);

        // Assert: the returned instance is exactly the one supplied by the mock
        assertSame("The AtomicInteger returned should be the one provided by the mock Converter",
                   expected, actual);

        // Verify that the mock was called with the correct arguments
        Mockito.verify(mockConverter).convert(dummyInput, AtomicInteger.class);
    }
}
