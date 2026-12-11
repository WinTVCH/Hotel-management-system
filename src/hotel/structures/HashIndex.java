package hotel.structures;

import java.util.ArrayList;
import java.util.List;

public class HashIndex<K, V> {
    private Entry<K, V>[] buckets;
    private int size;

    private static class Entry<K, V> {
        private final K key;
        private V value;
        private Entry<K, V> next;

        private Entry(K key,V value,Entry<K, V> next){
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    @SuppressWarnings("unchecked")
    public HashIndex(){
        this.buckets = (Entry<K, V>[]) new Entry[16];
    }

    private int indexFor(Object key,int length){
        return Math.floorMod(key.hashCode(), length);
    }

    public void put(K key, V value){
        final int index = indexFor(key, this.buckets.length);
        for (Entry<K, V> entry = this.buckets[index]; entry != null; entry = entry.next){
            if (entry.key.equals(key)){
                entry.value = value;
                return;
            }
        }
        this.buckets[index] = new Entry<>(key, value,this.buckets[index]);
        this.size++;
        if (this.size > this.buckets.length * 3 / 4){
            resize();
        }
    }

    public V get(K key){
        if (key == null){
            return null;
        }
        final int index = indexFor(key, this.buckets.length);
        for (Entry<K, V> entry = this.buckets[index]; entry != null; entry = entry.next){
            if (entry.key.equals(key)){
                return entry.value;
            }
        }
        return null;
    }

    public boolean containsKey(K key){
        return get(key) != null;
    }

    public V remove(K key){
        final int index = indexFor(key, this.buckets.length);
        Entry<K, V> previous = null;
        for (Entry<K, V> entry = this.buckets[index]; entry != null; entry = entry.next){
            if (entry.key.equals(key)){
                if (previous == null){
                    this.buckets[index] = entry.next;
                } else {
                    previous.next = entry.next;
                }
                this.size--;
                return entry.value;
            }
            previous = entry;
        }
        return null;
    }

    public int size(){
        return this.size;
    }

    public List<V> values(){
        final List<V> result = new ArrayList<>();
        for (Entry<K,V> bucket : this.buckets){
            for (Entry<K, V> entry = bucket; entry != null; entry = entry.next){
                result.add(entry.value);
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private void resize(){
        final Entry<K,V>[] old = this.buckets;
        this.buckets = (Entry<K, V>[]) new Entry[old.length * 2];
        for (Entry<K, V> bucket : old){
            for (Entry<K, V> entry = bucket; entry != null; entry = entry.next){
                final int index = indexFor(entry.key,this.buckets.length);
                this.buckets[index] = new Entry<>(entry.key, entry.value, this.buckets[index]);
            }
        }
    }

}
