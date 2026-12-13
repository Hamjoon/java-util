package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
import java.util.Arrays;

/**
 * Tests for {@link ClassUtilities#findLowestCommonSupertypesExcluding(Class, Class, Set)}.
 */
public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SUTest {

    // ----- Test hierarchy ----------------------------------------------------
    interface X {}
    interface Y {}
    interface Z extends X {}
    interface W extends Y {}

    static class Base implements X, Y {}
    static class Sub extends Base implements Z {}
    static class Other implements X {}

    // ----- Tests ------------------------------------------------------------
    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. No exclusions – the lowest common supertypes between Sub and Other are X and Object
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(
                Sub.class, Other.class, Collections.emptySet());
        Set<Class<?>> expected1 = new HashSet<>(Arrays.asList(X.class, Object.class));
        assertEquals(expected1, result);

        // 2. Exclude X – the next lowest common supertype is Object
        Set<Class<?>> excl = new HashSet<>();
        excl.add(X.class);
        result = ClassUtilities.findLowestCommonSupertypesExcluding(
                Sub.class, Other.class, excl);
        assertEquals(Collections.singleton(Object.class), result);

        // 3. Exclude both X and Object – no common supertypes remain
        excl.add(Object.class);
        result = ClassUtilities.findLowestCommonSupertypesExcluding(
                Sub.class, Other.class, excl);
        assertTrue(result.isEmpty());

        // 4. Same class (Base) with no exclusions – the class itself is the lowest common supertype
        result = ClassUtilities.findLowestCommonSupertypesExcluding(
                Base.class, Base.class, Collections.emptySet());
        assertEquals(Collections.singleton(Base.class), result);

        // 5. Same class (Base) but exclude the class itself – the lowest common supertypes become its direct interfaces X and Y
        excl.clear();
        excl.add(Base.class);
        result = ClassUtilities.findLowestCommonSupertypesExcluding(
                Base.class, Base.class, excl);
        Set<Class<?>> expected = new HashSet<>(Arrays.asList(X.class, Y.class));
        assertEquals(expected, result);
    }
}
