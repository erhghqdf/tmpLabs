package org.example;

import java.util.ArrayList;
import java.util.List;

public class ObjectManager {
    private static ObjectManager instance;
    private List<BaseObject> objects;

    private ObjectManager() {
        objects = new ArrayList<>();
    }

    public static ObjectManager getInstance() {
        if (instance == null) {
            instance = new ObjectManager();
        }
        return instance;
    }

    public List<BaseObject> getObjects() {
        return objects;
    }

    public void addObject(BaseObject obj) {
        objects.add(obj);
    }

    public void clearObjects() {
        objects.clear();
    }

    public long getOrdinaryCount() {
        return objects.stream().filter(obj -> obj instanceof OrdinaryRabbit).count();
    }

    public long getAlbinoCount() {
        return objects.stream().filter(obj -> obj instanceof AlbinoRabbit).count();
    }

    public int getTotalCount() {
        return objects.size();
    }
}