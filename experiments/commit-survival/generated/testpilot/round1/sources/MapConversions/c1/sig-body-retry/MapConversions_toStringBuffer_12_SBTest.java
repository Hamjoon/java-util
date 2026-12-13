package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toStringBuffer_12_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a map that satisfies MapConversions.toStringBuffer requirements
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "test");   // the required key for Map → StringBuffer conversion

        // Mock a Converter that simply returns the object's toString()
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(map, converter);

        // Assert – the StringBuffer should contain the converted value
        assertNotNull("Resulting StringBuffer must not be null", result);
        assertThat(result.toString(), is("test"));

        // Verify that the converter was used for the required key and its value only
        Mockito.verify(converter).convert("value", String.class);
        Mockito.verify(converter).convert("test", String.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
