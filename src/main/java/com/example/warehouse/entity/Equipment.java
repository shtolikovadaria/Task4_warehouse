package com.example.warehouse.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Вид техники. Может быть пустым: такие записи игнорируются в поиске и гистограмме
    @Size(max = 100, message = "Вид техники не длиннее 100 символов")
    private String techCategory;

    @NotBlank(message = "Группа техники не может быть пустой")
    @Size(max = 100, message = "Группа техники не длиннее 100 символов")
    private String techGroup;

    @NotNull(message = "Укажите дату ввоза")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate importDate;

    // Может быть пустой, если техника ещё на складе
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate exportDate;

    @NotBlank(message = "ФИО водителя не может быть пустым")
    @Size(max = 150, message = "ФИО водителя не длиннее 150 символов")
    private String driverName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTechCategory() { return techCategory; }
    public void setTechCategory(String techCategory) { this.techCategory = techCategory; }

    public String getTechGroup() { return techGroup; }
    public void setTechGroup(String techGroup) { this.techGroup = techGroup; }

    public LocalDate getImportDate() { return importDate; }
    public void setImportDate(LocalDate importDate) { this.importDate = importDate; }

    public LocalDate getExportDate() { return exportDate; }
    public void setExportDate(LocalDate exportDate) { this.exportDate = exportDate; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
}