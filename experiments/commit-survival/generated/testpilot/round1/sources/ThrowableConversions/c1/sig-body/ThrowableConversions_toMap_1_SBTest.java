package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ThrowableConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;

public class ThrowableConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Exception with a cause
        IllegalArgumentException cause = new IllegalArgumentException("cause message");
        RuntimeException ex = new RuntimeException("main message", cause);

        Map result = ThrowableConversions.toMap(ex, null);

        assertEquals(RuntimeException.class.getName(), result.get(ThrowableConversions.CLASS));
        assertEquals("main message", result.get(ThrowableConversions.MESSAGE));
        assertEquals(IllegalArgumentException.class.getName(), result.get(ThrowableConversions.CAUSE));
        assertEquals("cause message", result.get(ThrowableConversions.CAUSE_MESSAGE));
        assertEquals(4, result.size());

        // Exception without a cause
        NullPointerException ex2 = new NullPointerException("no cause");
        Map result2 = ThrowableConversions.toMap(ex2, null);

        assertEquals(NullPointerException.class.getName(), result2.get(ThrowableConversions.CLASS));
        assertEquals("no cause", result2.get(ThrowableConversions.MESSAGE));
        assertFalse(result2.containsKey(ThrowableConversions.CAUSE));
        assertFalse(result2.containsKey(ThrowableConversions.CAUSE_MESSAGE));
        assertEquals(2, result2.size());
    }
}
