package d_maps.utils;

import c_generics.utils.GenericDynamicArray;
import c_generics.utils.GenericLinkedList;

import java.util.Objects;

public class HashMap<K, V> {
    private final static int INITIAL_SIZE = 103;
    private Object [] map = new Object[INITIAL_SIZE];

    private int count = 0;

    private static class Entry<K, V>{
        private K key;
        private V value;

        public Entry(K key, V value){
            this.key = key;
            this.value = value;
        }
    }

    @SuppressWarnings("unchecked")
    public V put(K key, V value){
        Objects.requireNonNull(key, "Key cannot be null");
        int slot = hashFunction(key);

        // Make sure a list exists to search/store in
        if(map[slot] == null) {
            GenericLinkedList<Entry<K, V>> slotList = new GenericLinkedList<>();
            map[slot] = slotList;
        }

        // Deal with if we need to replace (if key is already present in slot)
        GenericLinkedList<Entry<K, V>> slotList = (GenericLinkedList<Entry<K,V>>) map[slot];
        for (int i = 0; i < slotList.size(); i++) {
            Entry<K, V> currentEntry = slotList.get(i);
            if(currentEntry.key.equals(key)){
                V oldValue = currentEntry.value;
                currentEntry.value = value;
                return oldValue;
            }
        }

        // Add new entry - no matching key was found
        Entry<K, V> newEntry = new Entry<>(key, value);
        slotList.add(newEntry);
        count++;
        return null;
    }

    // todo: Write public V remove(K key)

    @SuppressWarnings("unchecked")
    public V get(K key){
        Objects.requireNonNull(key, "Key cannot be null");

        int slot = hashFunction(key);
        if(map[slot] == null){
            return null;
        }

        GenericLinkedList<Entry<K, V>> slotList = (GenericLinkedList<Entry<K,V>>) map[slot];
        if(slotList.isEmpty()){
            return null;
        }

        for (int i = 0; i < slotList.size(); i++) {
            Entry<K, V> currentEntry = slotList.get(i);
            if(currentEntry.key.equals(key)){
                return currentEntry.value;
            }
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    public V remove(K key){
        Objects.requireNonNull(key, "Key cannot be null");

        int slot = hashFunction(key);
        if(map[slot] == null){
            return null;
        }

        Entry<K, V> entry = (Entry<K, V>) map[slot];
        map[slot] = null;
        return entry.value;
    }

    public int count(){
        return count;
    }

    @SuppressWarnings("unchecked")
    public GenericDynamicArray<K> getKeys(){
        GenericDynamicArray<K> keys = new GenericDynamicArray<>(count);
        int keyCount = 0;

        int slotIndex = 0;
        while(keyCount != count && slotIndex < map.length){
            if(map[slotIndex] != null) {
                Entry<K, V> currentEntry = (Entry<K, V>) map[slotIndex];
                K currentKey = currentEntry.key;
                keys.add(currentKey);
                keyCount++;
            }
            slotIndex++;
        }

        return keys;
    }

    private int hashFunction(K key){
        Objects.requireNonNull(key, "Key cannot be null");

        int hash = key.hashCode();
        hash = Math.abs(hash);
        hash = hash % map.length;

        return hash;
    }
}
