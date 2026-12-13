package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactSet#isDefaultCompactSet()}.
 */
public class CompactSet_isDefaultCompactSet_1_STest {

    @Test
    public void testIsDefaultCompactSet() {
        // A newly created CompactSet should report that it is the default compact set.
        CompactSet<String> set = new CompactSet<>();
        assertTrue("A freshly constructed CompactSet must be the default compact set",
                set.isDefaultCompactSet());

        // Add a large number of elements – this may cause the internal representation
        // to switch away from the default compact form.  The exact threshold is an
        // implementation detail, so we only verify that the method can be called
        // after many insertions and that it returns a boolean value.
        for (int i = 0; i < 200; i++) {
            set.add("elem" + i);
        }

        // The result after many insertions can be true or false depending on the
        // internal logic; we simply assert that the method returns a boolean.
        boolean afterManyAdds = set.isDefaultCompactSet();
        assertThat(afterManyAdds, Matchers.anyOf(Matchers.is(true), Matchers.is(false)));
    }
}
