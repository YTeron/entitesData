package com.example.ItogEntity.server;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.UUID;

@Repository
public interface EntitiesRepository extends JpaRepository<Entities, UUID> {
    Page<Entities> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("""
           SELECT e FROM Entities e
           WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :q, '%'))
              OR LOWER(e.description) LIKE LOWER(CONCAT('%', :q, '%'))
           """)
    Page<Entities> search(@Param("q") String query, Pageable pageable);

    Page<Entities> findByName(String name, Pageable pageable);
}
