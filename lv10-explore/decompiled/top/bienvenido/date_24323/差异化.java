/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.util.AbstractCollection;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

public final class \u5dee\u5f02\u5316
extends ArrayList {
    public \u5dee\u5f02\u5316() {
    }

    public \u5dee\u5f02\u5316(int n) {
        super(n);
    }

    public \u5dee\u5f02\u5316(String string) {
        \u5dee\u5f02\u5316 \u5dee\u5f02\u53162 = this;
        super(1);
        super.add(string);
    }

    @Override
    public final boolean contains(Object object) {
        return this.\u8d4b\u80fd(object) >= 0;
    }

    @Override
    public final boolean add(Object object) {
        int n = this.\u8d4b\u80fd(object);
        if (n < 0) {
            this.add(~n, object);
            return true;
        }
        return false;
    }

    @Override
    public final int lastIndexOf(Object object) {
        return this.\u8d4b\u80fd(object);
    }

    @Override
    public final int indexOf(Object object) {
        return this.\u8d4b\u80fd(object);
    }

    @Override
    public final boolean addAll(Collection collection) {
        boolean bl = false;
        Iterator iterator = collection.iterator();
        while (iterator.hasNext()) {
            if (!this.add(iterator.next()) && !bl) {
                bl = false;
                continue;
            }
            bl = true;
        }
        return bl;
    }

    @Override
    public final boolean addAll(int n, Collection collection) {
        return this.addAll(collection);
    }

    @Override
    public final boolean remove(Object object) {
        int n = this.\u8d4b\u80fd(object);
        if (n >= 0) {
            this.remove(n);
            return true;
        }
        return false;
    }

    public final int \u8d4b\u80fd(Object object) {
        int n = 0;
        int n2 = ((AbstractCollection)this).size() - 1;
        int n3 = object.hashCode();
        while (n <= n2) {
            int n4 = n + n2 >>> 1;
            int n5 = ((AbstractList)this).get(n4).hashCode();
            if (n5 < n3) {
                n = n4 + 1;
                continue;
            }
            if (n5 > n3) {
                n2 = n4 - 1;
                continue;
            }
            return n4;
        }
        return ~n;
    }
}

