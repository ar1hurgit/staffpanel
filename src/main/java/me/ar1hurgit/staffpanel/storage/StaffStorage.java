package me.ar1hurgit.staffpanel.storage;

public interface StaffStorage {

    StorageSnapshot load();

    void save(StorageSnapshot snapshot);

    void close();
}
