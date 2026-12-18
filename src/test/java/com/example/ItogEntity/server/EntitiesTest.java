package com.example.ItogEntity.server;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EntitiesTest {

    // ---------- onCreate / onUpdate ----------

    @Test
    void onCreate_setsCreatedAtAndUpdatedAt() {
        Entities e = new Entities();
        e.setName("Test");
        e.setDescription("desc");

        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        e.onCreate();
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertThat(e.getCreatedAt()).isNotNull().isBetween(before, after);
        assertThat(e.getUpdatedAt()).isNotNull().isBetween(before, after);
        assertThat(e.getCreatedAt()).isEqualTo(e.getUpdatedAt());
    }

    @Test
    void onUpdate_changesOnlyUpdatedAt() throws InterruptedException {
        Entities e = new Entities();
        e.onCreate();
        LocalDateTime created = e.getCreatedAt();
        LocalDateTime updatedBefore = e.getUpdatedAt();

        Thread.sleep(5);
        e.onUpdate();

        assertThat(e.getCreatedAt()).isEqualTo(created);
        assertThat(e.getUpdatedAt()).isAfter(updatedBefore);
    }

    // ---------- геттеры / сеттеры ----------

    @Test
    void gettersAndSetters_workForAllFields() {
        UUID id = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.now().minusDays(1);
        LocalDateTime updated = LocalDateTime.now();

        Entities e = new Entities();
        e.setId(id);
        e.setName("Name");
        e.setDescription("Description");
        e.setCreatedAt(created);
        e.setUpdatedAt(updated);

        assertThat(e.getId()).isEqualTo(id);
        assertThat(e.getName()).isEqualTo("Name");
        assertThat(e.getDescription()).isEqualTo("Description");
        assertThat(e.getCreatedAt()).isEqualTo(created);
        assertThat(e.getUpdatedAt()).isEqualTo(updated);
    }

    // ---------- equals / hashCode ----------

    @Test
    void equals_sameId_returnsTrue() {
        UUID id = UUID.randomUUID();
        Entities a = new Entities();
        a.setId(id);
        Entities b = new Entities();
        b.setId(id);
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void equals_differentId_returnsFalse() {
        Entities a = new Entities();
        a.setId(UUID.randomUUID());
        Entities b = new Entities();
        b.setId(UUID.randomUUID());

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        Entities a = new Entities();
        a.setId(UUID.randomUUID());
        assertThat(a).isEqualTo(a);
    }

    @Test
    void equals_nullId_returnsFalse() {
        Entities a = new Entities();
        Entities b = new Entities();
        assertThat(a).isNotEqualTo(b);   // оба id == null → разные
    }

    // ---------- toString ----------

    @Test
    void toString_containsFields() {
        Entities e = new Entities();
        e.setId(UUID.randomUUID());
        e.setName("Name");
        e.setDescription("Desc");
        e.onCreate();

        String s = e.toString();
        assertThat(s).contains("Name");
        assertThat(s).contains("Desc");
        assertThat(s).contains(e.getId().toString());
    }

}