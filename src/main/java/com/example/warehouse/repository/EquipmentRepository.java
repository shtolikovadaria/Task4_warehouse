package com.example.warehouse.repository;

import com.example.warehouse.entity.Equipment;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    // Поиск по виду, группе, ФИО водителя и ID.
    // Записи с пустым видом техники игнорируются (требование варианта У-Я).
    @Query("""
            SELECT e FROM Equipment e
            WHERE e.techCategory IS NOT NULL
              AND TRIM(e.techCategory) <> ''
              AND (LOWER(e.techCategory) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(e.techGroup) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(e.driverName) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR CAST(e.id AS string) LIKE CONCAT('%', :q, '%'))
            """)
    List<Equipment> search(@Param("q") String q, Sort sort);

    // Количество вывезенной техники по дням (по дате вывоза) за период.
    // Берём только записи с заполненной датой вывоза и непустым видом.
    @Query("""
            SELECT e.exportDate, COUNT(e)
            FROM Equipment e
            WHERE e.exportDate IS NOT NULL
              AND e.exportDate >= :from AND e.exportDate <= :to
              AND e.techCategory IS NOT NULL
              AND TRIM(e.techCategory) <> ''
            GROUP BY e.exportDate
            """)
    List<Object[]> countByExportDay(@Param("from") LocalDate from, @Param("to") LocalDate to);
}