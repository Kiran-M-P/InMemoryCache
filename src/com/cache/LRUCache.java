package com.cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class LRUCache<K, V>
{

    private final int capacity;
    private final Map<K, Node<K, V>> map;
    private final Node<K, V> head; // dummy head
    private final Node<K, V> tail; // dummy tail

    private final ReentrantLock lock = new ReentrantLock();

    public LRUCache(int capacity)
    {
        if (capacity <= 0)
        {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }

        this.capacity = capacity;
        this.map = new HashMap<>(capacity);

        this.head = new Node<>();
        this.tail = new Node<>();

        this.head.next = this.tail;
        this.tail.prev = this.head;
    }

    public synchronized V get(K key)
    {
        Node<K, V> node = map.get(key);
        if (node == null)
        {
            return null; // key not present
        }

        // Move to front (most recently used)
        remove(node);
        addAfterHead(node);

        return node.value;
    }

    public synchronized void put(K key, V value)
    {
        Node<K, V> existing = map.get(key);

        if (existing != null)
        {
            // Update value and move to front
            existing.value = value;
            remove(existing);
            addAfterHead(existing);
            return;
        }

        // Need to insert a new node
        if (map.size() == capacity)
        {
            Node<K, V> lruNode = getLRUNode();
            // lruNode is the last real node before tail
            remove(lruNode);
            map.remove(lruNode.key);
        }

        Node<K, V> newNode = new Node<>(key, value);
        map.put(key, newNode);
        addAfterHead(newNode);
    }

    private Node<K, V> getLRUNode()
    {
        // Last real node before dummy tail
        return tail.prev;
    }

    private void remove(Node<K, V> node)
    {
        if (node == head || node == tail)
        {
            return; // or throw, but this keeps it safe
        }

        Node<K, V> prev = node.prev;
        Node<K, V> next = node.next;

        prev.next = next;
        next.prev = prev;
    }

    private void addAfterHead(Node<K, V> node)
    {
        Node<K, V> nextNode = head.next;

        head.next = node;
        node.prev = head;

        node.next = nextNode;
        nextNode.prev = node;
    }

    private static class Node<K, V>
    {
        private K key;
        private V value;
        private Node<K, V> prev;
        private Node<K, V> next;

        private Node()
        {
        }

        private Node(K key, V value)
        {
            this.key = key;
            this.value = value;
        }
    }
}
