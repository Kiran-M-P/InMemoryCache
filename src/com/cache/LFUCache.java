package com.cache;

import java.util.HashMap;
import java.util.Map;

class LFUCache
{

    private final Map<Integer, Node> keyValueMap;
    private final Map<Integer, DLList> frequencyMap;
    private final int capacity;
    private int minFrequency;
    private int size;

    public LFUCache(int capacity)
    {
        if (capacity <= 0)
        {
            throw new IllegalArgumentException("Capacity can't be less than 1");
        }

        this.capacity = capacity;
        this.minFrequency = 0;
        this.size = 0;
        this.keyValueMap = new HashMap<>();
        this.frequencyMap = new HashMap<>();
    }

    public synchronized int get(int key)
    {
        Node node = keyValueMap.get(key);
        if (node == null)
        {
            return -1;
        }

        incrementFrequency(node);
        return node.value;
    }

    public synchronized void put(int key, int value)
    {
        if (keyValueMap.containsKey(key))
        {
            Node node = keyValueMap.get(key);
            node.value = value;
            incrementFrequency(node);
            return;
        }

        // Need to insert a new key
        if (size == capacity)
        {
            // Evict LFU (and LRU within that freq)
            DLList list = frequencyMap.get(minFrequency);
            Node toRemove = list.tail.prev;

            list.removeNode(toRemove);
            keyValueMap.remove(toRemove.key);
            size--;

            if (list.size == 0)
            {
                frequencyMap.remove(minFrequency);
                // minFrequency will be reset to 1 below for new node
            }
        }

        Node newNode = new Node(key, value);
        size++;
        minFrequency = 1;

        DLList freqList = frequencyMap.computeIfAbsent(minFrequency, f -> new DLList());
        freqList.addFront(newNode);
        keyValueMap.put(key, newNode);
    }

    private void incrementFrequency(Node node)
    {
        int oldFreq = node.frequency;
        DLList oldList = frequencyMap.get(oldFreq);

        oldList.removeNode(node);

        // Clean up empty list
        if (oldList.size == 0)
        {
            frequencyMap.remove(oldFreq);
            if (minFrequency == oldFreq)
            {
                minFrequency++;
            }
        }

        node.frequency++;

        DLList newList = frequencyMap.computeIfAbsent(node.frequency, f -> new DLList());
        newList.addFront(node);
    }

    private static class Node
    {
        private final int key;
        private int value;
        private int frequency;
        private Node prev;
        private Node next;

        private Node(int key, int value)
        {
            this.key = key;
            this.value = value;
            this.frequency = 1;
        }
    }

    private static class DLList
    {
        private int size;
        private final Node head;
        private final Node tail;

        private DLList()
        {
            this.head = new Node(-1, -1);
            this.tail = new Node(-1, -1);
            this.head.next = this.tail;
            this.tail.prev = this.head;
            this.size = 0;
        }

        private void addFront(Node node)
        {
            Node nextNode = head.next;

            head.next = node;
            node.prev = head;

            node.next = nextNode;
            nextNode.prev = node;

            size++;
        }

        private void removeNode(Node node)
        {
            Node prev = node.prev;
            Node next = node.next;

            prev.next = next;
            next.prev = prev;

            size--;
        }
    }
}


