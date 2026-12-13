package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NumberConversions_toCharacter_26_SBDTest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter (the NumberConversions implementation can handle plain Numbers without using it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – valid conversions
        assertEquals('A', NumberConversions.toCharacter(Integer.valueOf(65), mockConverter));
        assertEquals('\u0000', NumberConversions.toCharacter(Long.valueOf(0L), mockConverter));
        assertEquals('\uFFFF', NumberConversions.toCharacter(Integer.valueOf(Character.MAX_VALUE), mockConverter));

        // Act & Assert – out‑of‑range conversion should throw IllegalArgumentException
        try {
            NumberConversions.toCharacter(Integer.valueOf(70000), mockConverter);
            fail("Expected IllegalArgumentException for value outside char range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("out of range"));
        }
    }
}
