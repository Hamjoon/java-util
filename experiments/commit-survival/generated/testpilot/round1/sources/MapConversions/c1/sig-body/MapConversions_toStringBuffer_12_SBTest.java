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
        // Arrange – create a map with a predictable iteration order
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Mock a Converter that simply returns the object's toString()
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test
        StringBuffer result = MapConversions.toStringBuffer(map, converter);

        // Assert – the StringBuffer should contain the standard map string representation
        assertNotNull("Resulting StringBuffer must not be null", result);
        assertThat(result.toString(), is("{a=1, b=2}"));

        // Verify that the converter was used for each key and each value
        Mockito.verify(converter).convert("a", String.class);
        Mockito.verify(converter).convert(1, String.class);
        Mockito.verify(converter).convert("b", String.class);
        Mockito.verify(converter).convert(2, String.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
