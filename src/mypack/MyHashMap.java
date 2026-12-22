package mypack;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class MyHashMap<K, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    // 2. Các trường
    private static final double LOAD_FACTOR = 0.75;
    private Node<K, V>[] table;
    private int size;

    // 3. Constructor
    public MyHashMap() { 
        this.table= new Node[16];
    }
    
    // 4. Các hàm
    public V put(K k, V v) { 
        if(k==null|| v==null){
            throw new IllegalArgumentException("key va value rong");
        }
        int idx = hash(k);                 
        Node<K, V> cur = table[idx];       
        //Ghi de
        while (cur != null) {              
            if (cur.key.equals(k)) {
                V value_=cur.value;
                cur.value=v; 
                return value_;          
            }
            cur = cur.next;                
        }
        //them moi
        table[idx]= new Node<>(k,v,table[idx]);
        size++;

        if (size > LOAD_FACTOR * table.length) {
            resize();
        }  
        return null;   
    }

    public V get(K k) {
        if (k == null) {
            throw new IllegalArgumentException("Key rong!");
        }
        int idx = hash(k);                 
        Node<K, V> cur = table[idx];       

        while (cur != null) {              
            if (cur.key.equals(k)) {
                return cur.value;            
            }
            cur = cur.next;                
        }
        return null;                       
    }

    public V remove(K k) {
        if (k == null) {
            throw new IllegalArgumentException("Key rong!");
        }
        int idx = hash(k);
        Node<K, V> cur = table[idx];

        // ngan rong
        if (cur == null) {
            return null;
        }

        //nut dau
        if (Objects.equals(cur.key, k)) {
            table[idx] = cur.next;
            size--;
            return cur.value;
        }

        //nut giua va nut duoi
        Node<K, V> prev = cur;
        Node<K, V> curr = cur.next;

        while (curr != null && !Objects.equals(curr.key, k)) {
            prev = curr;
            curr = curr.next;
        }
        //khong thay key
        if (curr == null) {
            return null;               
        }

        prev.next = curr.next;      
        size--;
        return curr.value;
    }

    
    public boolean containsKey(K k) { 
        if (k == null) {
            throw new IllegalArgumentException("Key rong!");
        }
        int idx = hash(k);                 
        Node<K, V> cur = table[idx];       

        while (cur != null) {              
            if (cur.key.equals(k)) {
                return true;            
            }
            cur = cur.next;                
        }
        return false; 
    }
    public int size() {
        return this.size;
    }
    public boolean isEmpty() { 
        return this.size==0;
    }
    public List<V> values() { 
        List<V> valueList = new ArrayList<>(size);
        for (int i = 0; i < table.length; i++) {
            Node<K, V> curr = table[i];
            while (curr != null) {
                Node<K, V> next = curr.next; 
                valueList.add(curr.value);
                curr = next;
            }
        }
        return valueList;
        
    }

    private int hash(K k) { 
        return (k.hashCode() & 0x7fffffff) % table.length;
    }

    private void resize() {
        int old_size= table.length;
        int new_size= old_size*2;
        Node<K, V>[] new_table = (Node<K, V>[]) new Node[new_size];

        for (int i = 0; i < old_size; i++) {
            Node<K, V> curr = table[i];
            while (curr != null) {
                Node<K, V> next = curr.next; 
                int newIndex = (curr.key.hashCode() & 0x7fffffff) % new_size;
                curr.next = new_table[newIndex];
                new_table[newIndex] = curr;
                curr = next;
            }
        }

        table = new_table;
    }
}
