package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toThrowable(Object, Converter, Class)}.
 */
public class MapConversions_toThrowable_45_STest {

    @Test
    public void testToThrowable() {
        // Arrange: create a map that represents a Throwable
        RuntimeException inner = new RuntimeException("inner cause");
        Map<String, Object> map = new HashMap<>();
        map.put("message", "top level message");
        map.put("cause", inner);

        // Mock a Converter that simply returns the supplied value (identity conversion)
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convertIfNecessary(Mockito.any(),
                                                 Mockito.<Class<?>>any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: convert the map to an IllegalArgumentException
        Throwable result = MapConversions.toThrowable(map, converter, IllegalArgumentException.class);

        // Assert: the resulting exception has the expected message and cause
        assertNotNull("Resulting exception should not be null", result);
        assertThat(result, instanceOf(IllegalArgumentException.class));
        IllegalArgumentException iae = (IllegalArgumentException) result;
        assertEquals("top level message", iae.getMessage());
        assertSame(inner, iae.getCause());

        // Additionally verify that the converter was asked to convert the "cause" entry
        Mockito.verify(converter).convertIfNecessary(inner, Throwable.class);
    }
}
