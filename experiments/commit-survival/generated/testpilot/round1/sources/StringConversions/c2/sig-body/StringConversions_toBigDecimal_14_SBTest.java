package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class StringConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the method does not actually use it)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – null input should be treated as empty and return ZERO
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal(null, converter));

        // Act & Assert – empty string should return ZERO
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", converter));

        // Act & Assert – a normal decimal string
        BigDecimal dec1 = new BigDecimal("123.456");
        assertEquals(dec1, StringConversions.toBigDecimal("123.456", converter));

        // Act & Assert – a negative number
        assertEquals(new BigDecimal("-10.5"), StringConversions.toBigDecimal("-10.5", converter));

        // Act & Assert – scientific notation is accepted by BigDecimal
        assertEquals(new BigDecimal("1E3"), StringConversions.toBigDecimal("1E3", converter));

        // Act & Assert – an unparsable string must throw IllegalArgumentException
        try {
            StringConversions.toBigDecimal("notANumber", converter);
            fail("Expected IllegalArgumentException for unparsable input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Value 'notANumber' not parseable as a BigDecimal value."));
        }
    }
}
