package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toThrowable(Object, Converter, Class)}.
 */
public class MapConversions_toThrowable_40_STest {

    @Test
    public void testToThrowable() {
        // Arrange – create a map that represents a Throwable
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("message", "test message");
        IllegalArgumentException cause = new IllegalArgumentException("bad argument");
        map.put("cause", cause);

        // Mock a Converter that simply returns the supplied object unchanged
        @SuppressWarnings("unchecked")
        Converter<Object> converter = (Converter<Object>) Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – convert the map to a RuntimeException
        Throwable result = MapConversions.toThrowable(map, converter, RuntimeException.class);

        // Assert – the result should be a RuntimeException with the expected message and cause
        assertNotNull("Resulting Throwable must not be null", result);
        assertTrue("Result should be an instance of RuntimeException", result instanceof RuntimeException);
        assertEquals("Message should be taken from the map", "test message", result.getMessage());
        assertSame("Cause should be the original IllegalArgumentException", cause, result.getCause());

        // Additionally verify that the converter was asked to convert the cause to a Throwable
        Mockito.verify(converter).convert(cause, Throwable.class);
    }
}
