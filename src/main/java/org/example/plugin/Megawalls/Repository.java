package org.example.plugin.Megawalls;

import java.util.UUID;

import jakarta.persistence.EntityManager;

/// Class for interacting with underlying data saving mechanism
/// Through this class you can read and write to the data layer
public class Repository {

    private EntityManager entityManager;

    public Repository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public void savePlayerData(PlayerData data) {
        this.entityManager.getTransaction().begin();
        this.entityManager.merge(data);
        this.entityManager.getTransaction().commit();
    }

    public PlayerData getPlayerData(UUID uuid) {
        return this.entityManager.find(PlayerData.class, uuid);
    }
}
