import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertypesExcluding_Test {

    /**
     * Simple inner class used in potential tests. It implements two marker interfaces
     * that are commonly excluded by {@code findLowestCommonSupertypesExcluding}.
     */
//     class B implements Serializable, Cloneable {
    }

    /**
     * Returns all equally “lowest” common supertypes (classes or interfaces)
     * shared by {@code classA} and {@code classB}, excluding any types
     * specified in {@code skipList}.
     *
     * @param classA   the first class, may be {@code null}
     * @param classB   the second class, may be {@code null}
     * @param skipList a non‑null set of types to be excluded from the result
     * @return a set containing the most specific common supertypes after the
     *         exclusions; never {@code null}
     * @throws NullPointerException if {@code skipList} is {@code null}
     */
    public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> classA, Class<?> classB, Set<Class<?>> skipList) {
        if (skipList == null) {
            throw new NullPointerException("skipList cannot be null");
        }
        // If either argument is null there can be no common supertype.
        if (classA == null || classB == null) {
            return Collections.emptySet();
        }
        // -------------------------------------------------------------------
        // 1. Gather all supertypes of each class (including the class itself)
        // -------------------------------------------------------------------
        Set<Class<?>> aSupers = getAllSupertypes(classA);
        Set<Class<?>> bSupers = getAllSupertypes(classB);
        // -------------------------------------------------------------------
        // 2. Intersect the two sets – these are the *common* supertypes.
        // -------------------------------------------------------------------
        Set<Class<?>> common = new HashSet<>(aSupers);
        common.retainAll(bSupers);
        if (common.isEmpty()) {
            return Collections.emptySet();
        }
        // -------------------------------------------------------------------
        // 3. Remove any types that the caller wants to skip.
        // -------------------------------------------------------------------
        common.removeAll(skipList);
        if (common.isEmpty()) {
            return Collections.emptySet();
        }
        // -------------------------------------------------------------------
        // 4. From the remaining types keep only the “lowest” ones.
        //    A type T is *not* lowest if there exists another type S in the
        //    set such that T.isAssignableFrom(S) (i.e. T is a super‑type of S).
        // -------------------------------------------------------------------
        Set<Class<?>> lowest = new HashSet<>(common);
        for (Class<?> c1 : common) {
            for (Class<?> c2 : common) {
                if (c1 != c2 && c1.isAssignableFrom(c2)) {
                    // c1 is a super‑type of c2 – it cannot be lowest.
                    lowest.remove(c1);
                    break;
                }
            }
        }
        return lowest;
    }

    /**
     * Convenience overload that returns the lowest common supertypes without
     * any exclusions.
     *
     * @param classA first class, may be {@code null}
     * @param classB second class, may be {@code null}
     * @return the set of lowest common supertypes, never {@code null}
     */
    public static Set<Class<?>> findLowestCommonSupertypes(Class<?> classA, Class<?> classB) {
        return findLowestCommonSupertypesExcluding(classA, classB, Collections.emptySet());
    }

    /**
     * Returns a set containing the supplied class, all of its super‑classes
     * and all interfaces that it (or any of its super‑classes) implements.
     *
     * @param clazz the class to examine; may be {@code null}
     * @return a set of all supertypes; never {@code null}
     */
    public static Set<Class<?>> getAllSupertypes(Class<?> clazz) {
        Set<Class<?>> result = new HashSet<>();
        if (clazz == null) {
            return result;
        }
        // Breadth‑first traversal of the type hierarchy
        java.util.ArrayDeque<Class<?>> queue = new java.util.ArrayDeque<>();
        queue.add(clazz);
        while (!queue.isEmpty()) {
            Class<?> current = queue.poll();
            if (result.add(current)) {
                Class<?> superClass = current.getSuperclass();
                if (superClass != null) {
                    queue.add(superClass);
                }
                for (Class<?> iface : current.getInterfaces()) {
                    queue.add(iface);
                }
            }
        }
        return result;
    }
}