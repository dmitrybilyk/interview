package com.conduct.interview._1_bases.equals_and_hashcode;

import java.util.*;

// Shows what happens in HashSet when the equals/hashCode contract is broken
public class EqualsHashCodeDemo {

    static class OnlyEquals {
        final int id;
        OnlyEquals(int id) { this.id = id; }
        @Override public boolean equals(Object o) { return o instanceof OnlyEquals other && id == other.id; }
        // hashCode is not overridden -> equal objects (almost always) have different hashes
    }

    static class MutableKey {
        int id;
        MutableKey(int id) { this.id = id; }
        @Override public boolean equals(Object o) { return o instanceof MutableKey other && id == other.id; }
        @Override public int hashCode() { return Objects.hash(id); }
    }

    record Good(int id) {} // equals and hashCode are generated

    public static void main(String[] args) {
        System.out.println(new OnlyEquals(1).equals(new OnlyEquals(1))); // true

        Set<OnlyEquals> broken = new HashSet<>(List.of(new OnlyEquals(1)));
        System.out.println(broken.contains(new OnlyEquals(1))); // false

        Set<Good> good = new HashSet<>(List.of(new Good(1)));
        System.out.println(good.contains(new Good(1))); // true

        MutableKey key = new MutableKey(1);
        Set<MutableKey> set = new HashSet<>(List.of(key));
        key.id = 2; // the hash changed, but the element stays in the old bucket
        System.out.println(set.contains(key)); // false
        System.out.println(set.size());        // 1
    }
}
