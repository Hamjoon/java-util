package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class ClassUtilities_findLowestCommonSupertypes_21_SBDTest {

    // Simple type hierarchy for deterministic testing
    public interface A {}
    public interface B {}

    public static class Base implements A {}
    public static class Derived extends Base implements B {}
    public static class Other extends Base implements B {}

    @Test
    public void testFindLowestCommonSupertypes() {
        // Case 1: classes share a concrete superclass and an interface.
        // The method returns the *lowest* common supertypes, i.e. those that are not
        // super‑types of any other element in the result set.  Because Base implements A,
        // A is a super‑type of Base and therefore is omitted from the result.
        Set<Class<?>> common1 = ClassUtilities.findLowestCommonSupertypes(Derived.class, Other.class);
        assertThat("Derived and Other should share Base and B as the lowest common supertypes",
                common1,
                Matchers.containsInAnyOrder(Base.class, B.class));

        // Case 2: classes that only share Object should yield an empty set
        Set<Class<?>> common2 = ClassUtilities.findLowestCommonSupertypes(Thread.class, java.util.Random.class);
        assertTrue("Thread and Random share only Object, so result should be empty", common2.isEmpty());
    }
}
