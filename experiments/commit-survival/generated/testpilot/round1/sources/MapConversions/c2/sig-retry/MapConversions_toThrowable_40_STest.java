package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toThrowable_40_STest {

    @Test
    public void testToThrowable() {
        // Arrange – create a nested map that represents a Throwable with a cause.
        // MapConversions expects a "class" entry that tells it which Throwable subclass to instantiate.
        Map<String, Object> causeMap = new CompactLinkedMap<>();
        causeMap.put("class", "java.lang.Exception");
        causeMap.put("message", "Root cause");

        Map<String, Object> mainMap = new CompactLinkedMap<>();
        mainMap.put("class", "java.lang.Exception");
        mainMap.put("message", "Test error");
        mainMap.put("cause", causeMap);

        // Mock a Converter that knows how to turn the cause map into a Throwable.
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Throwable expectedCause = new Exception("Root cause");
        Mockito.when(converter.convert(causeMap, Throwable.class)).thenReturn(expectedCause);

        // Act – invoke the method under test.
        Throwable result = MapConversions.toThrowable(mainMap, converter);

        // Assert – verify the resulting Throwable has the expected properties.
        assertNotNull("Resulting Throwable should not be null", result);
        assertEquals("Message should be taken from the map", "Test error", result.getMessage());
        assertSame("Cause should be the Throwable returned by the mocked Converter",
                expectedCause, result.getCause());

        // Additional sanity checks.
        assertTrue("Result should be an instance of Exception (or subclass)", result instanceof Exception);
        assertTrue("Cause should also be an Exception", result.getCause() instanceof Exception);
    }
}
