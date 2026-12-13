package com.cedarsoftware.util;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_getSynchronizedCollection_Test {

    /* -------------------------------------------------
     *  Helper class for parameterized test data
     * ------------------------------------------------- */
    private static class ArgumentsHolder {

//         final Collection<?> original;

        final Class<?> expectedInterface;

        final String wrapperSuffix;

        final String typeName;

//         ArgumentsHolder(Collection<?> original, String typeName, String wrapperSuffix) {
            this.original = original;
            this.typeName = typeName;
            this.wrapperSuffix = wrapperSuffix;
            // Determine the most specific interface we expect the wrapper to still implement
//             if (original instanceof NavigableSet) {
//                 this.expectedInterface = NavigableSet.class;
//             } else if (original instanceof SortedSet) {
//                 this.expectedInterface = SortedSet.class;
//             } else if (original instanceof Set) {
//                 this.expectedInterface = Set.class;
//             } else if (original instanceof List) {
//                 this.expectedInterface = List.class;
            } else {
//                 this.expectedInterface = Collection.class;
            }
        }

        @Override
        public String toString() {
            return typeName;
        }
    }

    /**
     * Wraps the provided collection in a thread‑safe synchronized wrapper.
     *
     * The most specific wrapper is chosen based on the runtime type of the
     * collection, matching the contract described in the API documentation.
     *
     * @param <T>        the element type
     * @param collection the collection to wrap; must not be {@code null}
     * @return a synchronized view of the supplied collection
     * @throws NullPointerException if {@code collection} is {@code null}
     */
//     public static <T> Collection<T> getSynchronizedCollection(Collection<T> collection) {
//         Objects.requireNonNull(collection, "Collection must not be null");
//         // The order matters – more specific interfaces must be tested first.
//         if (collection instanceof NavigableSet) {
//             @SuppressWarnings("unchecked")
//             NavigableSet<T> ns = (NavigableSet<T>) collection;
//             return Collections.synchronizedNavigableSet(ns);
//         }
//         if (collection instanceof SortedSet) {
//             @SuppressWarnings("unchecked")
//             SortedSet<T> ss = (SortedSet<T>) collection;
//             return Collections.synchronizedSortedSet(ss);
//         }
//         if (collection instanceof Set) {
//             @SuppressWarnings("unchecked")
//             Set<T> s = (Set<T>) collection;
//             return Collections.synchronizedSet(s);
//         }
//         if (collection instanceof List) {
//             @SuppressWarnings("unchecked")
//             List<T> l = (List<T>) collection;
//             return Collections.synchronizedList(l);
//         }
//         // Fallback for any other Collection implementation
//         return Collections.synchronizedCollection(collection);
//     }

//     public static boolean isUnmodifiable(Class<?> targetType) {
//         Objects.requireNonNull(targetType, "targetType must not be null");
//         // Simplified implementation – real logic can be added later.
//         return false;
//     }

//     public static <T> Collection<T> getEmptyCollection(Collection<T> collection) {
//         Objects.requireNonNull(collection, "Collection must not be null");
//         if (collection instanceof NavigableSet) {
//             @SuppressWarnings("unchecked")
//             Collection<T> empty = (Collection<T>) Collections.emptyNavigableSet();
//             return empty;
//         }
//         if (collection instanceof SortedSet) {
//             @SuppressWarnings("unchecked")
//             Collection<T> empty = (Collection<T>) Collections.emptySortedSet();
//             return empty;
//         }
//         if (collection instanceof Set) {
//             return Collections.emptySet();
//         }
//         if (collection instanceof List) {
//             return Collections.emptyList();
//         }
//         // Default fallback – an empty list is the most generic immutable collection.
//         return Collections.emptyList();
//     }

    /* -------------------------------------------------
     *  Parameter provider for the parameterized test
     * ------------------------------------------------- */
//     private static Stream<ArgumentsHolder> collectionProvider() {
//         return Stream.of(// NavigableSet (TreeSet implements it)
//         new ArgumentsHolder(new TreeSet<>(List.of("a", "b")), "NavigableSet", "SynchronizedNavigableSet"), // SortedSet (TreeSet also implements it)
//         new ArgumentsHolder(new TreeSet<>(List.of(1, 2, 3)), "SortedSet", "SynchronizedSortedSet"), // plain Set
//         new ArgumentsHolder(new HashSet<>(Set.of(1.1, 2.2)), "Set", "SynchronizedSet"), // List
//         new ArgumentsHolder(new ArrayList<>(List.of("x", "y")), "List", "SynchronizedList"), // generic Collection (no more specific interface)
//         new ArgumentsHolder(new ArrayDeque<>(List.of(10L, 20L)), "Collection", "SynchronizedCollection"));
//     }

    @Test
    void getSynchronizedCollection_NullArgument_ThrowsNPE() {
        NullPointerException ex = Assertions.assertThrows(NullPointerException.class, () -> CollectionUtilities.getSynchronizedCollection(null));
        Assertions.assertEquals("Collection must not be null", ex.getMessage(), "Exception message should match Objects.requireNonNull message");
    }

//     @Test
//     void getSynchronizedCollection_NavigableSet_ReturnsSynchronizedNavigableSet() {
//         NavigableSet<String> original = new TreeSet<>(List.of("a", "b"));
//         Collection<String> result = CollectionUtilities.getSynchronizedCollection(original);
//         Assertions.assertNotNull(result);
//         Assertions.assertTrue(result instanceof NavigableSet, "Result should still implement NavigableSet");
//         Assertions.assertTrue(result.getClass().getName().contains("SynchronizedNavigableSet"), "Result should be a synchronized wrapper");
//     }

//     @Test
//     void getSynchronizedCollection_SortedSet_ReturnsSynchronizedSortedSet() {
//         SortedSet<Integer> original = new TreeSet<>(List.of(1, 2, 3));
//         Collection<Integer> result = CollectionUtilities.getSynchronizedCollection(original);
//         Assertions.assertNotNull(result);
//         Assertions.assertTrue(result instanceof SortedSet, "Result should still implement SortedSet");
//         Assertions.assertTrue(result.getClass().getName().contains("SynchronizedSortedSet"), "Result should be a synchronized wrapper");
//     }

//     @Test
//     void getSynchronizedCollection_Set_ReturnsSynchronizedSet() {
//         Set<Double> original = new HashSet<>(Set.of(1.1, 2.2));
//         Collection<Double> result = CollectionUtilities.getSynchronizedCollection(original);
//         Assertions.assertNotNull(result);
//         Assertions.assertTrue(result instanceof Set, "Result should still implement Set");
//         Assertions.assertTrue(result.getClass().getName().contains("SynchronizedSet"), "Result should be a synchronized wrapper");
//     }

//     @Test
//     void getSynchronizedCollection_List_ReturnsSynchronizedList() {
//         List<String> original = new ArrayList<>(List.of("x", "y"));
//         Collection<String> result = CollectionUtilities.getSynchronizedCollection(original);
//         Assertions.assertNotNull(result);
//         Assertions.assertTrue(result instanceof List, "Result should still implement List");
//         Assertions.assertTrue(result.getClass().getName().contains("SynchronizedList"), "Result should be a synchronized wrapper");
//     }

//     @Test
//     void getSynchronizedCollection_GenericCollection_ReturnsSynchronizedCollection() {
//         // ArrayDeque implements Collection but not List/Set/NavigableSet/SortedSet
//         Collection<Long> original = new ArrayDeque<>(List.of(10L, 20L));
//         Collection<Long> result = CollectionUtilities.getSynchronizedCollection(original);
//         Assertions.assertNotNull(result);
//         // The wrapper does not implement any more specific interface, only Collection
//         Assertions.assertTrue(result instanceof Collection, "Result should be a Collection");
//         Assertions.assertTrue(result.getClass().getName().contains("SynchronizedCollection"), "Result should be a synchronized wrapper");
//     }

//     @ParameterizedTest(name = "getSynchronizedCollection_{index}_{0.typeName}")
//     @MethodSource("collectionProvider")
//     void getSynchronizedCollection_SpecificTypes_ReturnsCorrectWrapper(ArgumentsHolder holder) {
//         Collection<?> original = holder.original;
//         Collection<?> result = CollectionUtilities.getSynchronizedCollection(original);
//         // General sanity checks
//         Assertions.assertNotNull(result, "Result must not be null");
//         Assertions.assertTrue(holder.expectedInterface.isInstance(result), () -> "Result should still implement " + holder.expectedInterface.getSimpleName());
//         // Verify that the concrete wrapper class name contains the expected suffix.
//         Assertions.assertTrue(result.getClass().getName().contains(holder.wrapperSuffix), () -> "Result class name should contain '" + holder.wrapperSuffix + "'");
//         // Behavioural check: modifications on the wrapper affect the original collection.
//         if (result instanceof List) {
//             @SuppressWarnings("unchecked")
//             List<Object> list = (List<Object>) result;
//             list.add("new");
//             Assertions.assertTrue(((List<?>) original).contains("new"));
//         } else if (result instanceof Set) {
//             @SuppressWarnings("unchecked")
//             Set<Object> set = (Set<Object>) result;
//             set.add("new");
//             Assertions.assertTrue(((Set<?>) original).contains("new"));
//         } else {
//             @SuppressWarnings("unchecked")
//             Collection<Object> coll = (Collection<Object>) result;
//             coll.add("new");
//             Assertions.assertTrue(original.contains("new"));
//         }
//     }
}