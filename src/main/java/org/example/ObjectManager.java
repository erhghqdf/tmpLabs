package org.example;

import java.util.*;

public class ObjectManager {
    private static ObjectManager instance;
    private final Vector<BaseObject> objects;
    private final TreeSet<Integer> uniqueIds;
    private final HashMap<Long, List<BaseObject>> birthMap;
    private final Random random = new Random();

    private ObjectManager() {
        objects = new Vector<>();
        uniqueIds = new TreeSet<>();
        birthMap = new HashMap<>();
    }

    public static synchronized ObjectManager getInstance() {
        if (instance == null) {
            instance = new ObjectManager();
        }
        return instance;
    }

    public Vector<BaseObject> getObjects() { return objects; }
    public HashMap<Long, List<BaseObject>> getBirthMap() { return birthMap; }

    public void addObject(BaseObject obj, long currentElapsedSeconds, long lifeTime) {
        int newId;
        do {
            newId = random.nextInt(900000) + 100000;
        } while (uniqueIds.contains(newId));

        obj.setId(newId);
        obj.setBirthTime(currentElapsedSeconds);
        obj.setLifeTime(lifeTime);

        objects.add(obj);
        uniqueIds.add(newId);
        birthMap.computeIfAbsent(currentElapsedSeconds, k -> new ArrayList<>()).add(obj);
    }

    public void setLoadedObjects(Vector<BaseObject> loadedObjects) {
        clearObjects();
        if (loadedObjects != null) {
            for (BaseObject obj : loadedObjects) {
                objects.add(obj);
                uniqueIds.add(obj.getId());
                birthMap.computeIfAbsent(obj.getBirthTime(), k -> new ArrayList<>()).add(obj);
            }
        }
    }

    public void removeExpiredObjects(long currentElapsedSeconds) {
        List<BaseObject> toRemove = new ArrayList<>();
        for (BaseObject obj : objects) {
            if (currentElapsedSeconds - obj.getBirthTime() >= obj.getLifeTime()) {
                toRemove.add(obj);
            }
        }
        if (!toRemove.isEmpty()) {
            objects.removeAll(toRemove);
            for (BaseObject obj : toRemove) {
                if (obj.getAiThread() != null) {
                    obj.getAiThread().terminate();
                }
                uniqueIds.remove(obj.getId());
                List<BaseObject> list = birthMap.get(obj.getBirthTime());
                if (list != null) {
                    list.remove(obj);
                    if (list.isEmpty()) {
                        birthMap.remove(obj.getBirthTime());
                    }
                }
            }
        }
    }

    public void clearObjects() {
        for (BaseObject obj : objects) {
            if (obj.getAiThread() != null) {
                obj.getAiThread().terminate();
            }
        }
        objects.clear();
        uniqueIds.clear();
        birthMap.clear();
    }

    public long getOrdinaryCount() {
        return objects.stream().filter(obj -> obj instanceof OrdinaryRabbit).count();
    }

    public long getAlbinoCount() {
        return objects.stream().filter(obj -> obj instanceof AlbinoRabbit).count();
    }
}
