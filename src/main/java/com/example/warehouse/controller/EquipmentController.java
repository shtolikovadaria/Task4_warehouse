package com.example.warehouse.controller;

import com.example.warehouse.entity.Equipment;
import com.example.warehouse.repository.EquipmentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class EquipmentController {

    private static final int CHART_DAYS = 60; // вариант У-Я

    private final EquipmentRepository repository;

    public EquipmentController(EquipmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/equipment";
    }

    // Список техники + форма добавления
    @GetMapping("/equipment")
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(required = false) String sort,
                       Model model) {
        fillModel(model, q, sort);
        model.addAttribute("equipment", new Equipment());
        return "index";
    }

    // Добавление
    @PostMapping("/equipment/add")
    public String add(@Valid @ModelAttribute("equipment") Equipment equipment,
                      BindingResult result, Model model) {
        checkDates(equipment, result);
        if (result.hasErrors()) {
            fillModel(model, "", null);
            return "index";
        }
        repository.save(equipment);
        return "redirect:/equipment";
    }

    // Страница редактирования
    @GetMapping("/equipment/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Equipment equipment = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Техника не найдена: " + id));
        model.addAttribute("equipment", equipment);
        return "edit";
    }

    // Сохранение изменений
    @PostMapping("/equipment/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("equipment") Equipment equipment,
                         BindingResult result) {
        equipment.setId(id);
        checkDates(equipment, result);
        if (result.hasErrors()) {
            return "edit";
        }
        repository.save(equipment);
        return "redirect:/equipment";
    }

    // Удаление
    @PostMapping("/equipment/delete/{id}")
    public String delete(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/equipment";
    }

    // Дата вывоза не может быть раньше даты ввоза
    private void checkDates(Equipment e, BindingResult result) {
        if (e.getImportDate() != null && e.getExportDate() != null
                && e.getExportDate().isBefore(e.getImportDate())) {
            result.rejectValue("exportDate", "dates.order",
                    "Дата вывоза не может быть раньше даты ввоза");
        }
    }

    private void fillModel(Model model, String q, String sort) {
        // Сортировка по дате ввоза на склад, по возрастанию
        Sort order = "date".equals(sort)
                ? Sort.by("importDate").ascending()
                : Sort.by("id").ascending();
        List<Equipment> list = repository.search(q.trim(), order);
        model.addAttribute("equipmentList", list);
        model.addAttribute("count", list.size()); // счётчик записей в таблице
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        fillChart(model);
    }

    // Данные гистограммы: сколько техники вывезено по дням за последние 60 дней
    private void fillChart(Model model) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(CHART_DAYS - 1);

        List<Object[]> rows = repository.countByExportDay(start, today);

        Map<LocalDate, Long> counts = new HashMap<>();
        for (Object[] row : rows) {
            counts.put(LocalDate.parse(String.valueOf(row[0])), ((Number) row[1]).longValue());
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM");
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(today); d = d.plusDays(1)) {
            labels.add(d.format(fmt));
            values.add(counts.getOrDefault(d, 0L)); // дни без отгрузок = 0
        }
        model.addAttribute("chartLabels", labels);
        model.addAttribute("chartValues", values);
    }
}