package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_toString_3_SBTest {

    @Test
    public void testToString() {
        // 1. Empty set should produce "{}"
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals("{}", empty.toString());

        // 2. Non‑empty set – order is not guaranteed, so accept both possibilities
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        String s = set.toString();
        assertTrue("{a, b}".equals(s) || "{b, a}".equals(s));

        // 3. Set that contains itself – should be rendered as "(this Set)"
        ConcurrentSet<Object> self = new ConcurrentSet<>();
        self.add(self);
        assertEquals("{(this Set)}", self.toString());

        // 4. Set that contains itself and another element – order may vary
        ConcurrentSet<Object> mixed = new ConcurrentSet<>();
        mixed.add("x");
        mixed.add(mixed);
        String mixedStr = mixed.toString();
        assertTrue("{x, (this Set)}".equals(mixedStr) || "{(this Set), x}".equals(mixedStr));
    }
}
