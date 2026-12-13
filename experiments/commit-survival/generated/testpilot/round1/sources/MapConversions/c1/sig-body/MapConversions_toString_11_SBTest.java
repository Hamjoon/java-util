package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class MapConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a predictable map and a mock Converter
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("a", 1);
        map.put("b", 2);

        Converter converter = Mockito.mock(Converter.class);
        // The mock will convert any object to a String prefixed with "C"
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> "C" + invocation.getArgument(0).toString());

        // Act – invoke the method under test
        String result = MapConversions.toString(map, converter);

        // Assert – the result must contain the converted key/value pairs in map order
        assertNotNull(result);
        assertThat(result, startsWith("{"));
        assertThat(result, endsWith("}"));
        // CompactLinkedMap preserves insertion order, so we expect "Ca=C1, Cb=C2"
        assertThat(result, containsString("Ca=C1"));
        assertThat(result, containsString("Cb=C2"));
        // Ensure the two pairs are separated by a comma (the default map string format)
        assertThat(result, containsString(", "));
    }
}
