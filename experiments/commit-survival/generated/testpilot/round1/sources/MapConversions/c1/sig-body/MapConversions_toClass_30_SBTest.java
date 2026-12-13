package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 */
public class MapConversions_toClass_30_SBTest {

    @Test
    public void testToClass() {
        // Arrange: create a mock Converter and a sample map
        Converter mockConverter = Mockito.mock(Converter.class);
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("dummyKey", "dummyValue");

        // Stub the converter to return String.class when asked to convert the map to a Class
        Mockito.when(mockConverter.convertValue(Mockito.eq(map), Mockito.eq(Class.class)))
               .thenReturn(String.class);

        // Act: invoke the method under test
        Class<?> result = MapConversions.toClass(map, mockConverter);

        // Assert: the result should be the class supplied by the mock converter
        assertEquals(String.class, result);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convertValue(Mockito.eq(map), Mockito.eq(Class.class));
    }
}
