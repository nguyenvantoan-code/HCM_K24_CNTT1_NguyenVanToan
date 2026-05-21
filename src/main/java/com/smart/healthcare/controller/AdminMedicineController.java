package com.smart.healthcare.controller;

import com.smart.healthcare.entity.Medicine;
import com.smart.healthcare.service.MedicineService; // Hoặc MedicineRepository tùy bạn dùng loại nào
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/medicines")
public class AdminMedicineController {

    private final MedicineService medicineService;

    public AdminMedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping
    public String showMedicinePage(Model model) {
        List<Medicine> list = medicineService.getAllMedicines();

        model.addAttribute("medicines", list);

        model.addAttribute("newMedicine", new Medicine());

        return "admin-config";
    }
    @PostMapping("/save")
    public String saveMedicine(@ModelAttribute Medicine medicine) {
        if (medicine.getId() != null && medicine.getId() == 0) {
            medicine.setId(null);
        }
        medicineService.saveOrUpdateMedicine(medicine);

        return "redirect:/admin/medicines";
    }
    @GetMapping("/delete/{id}")
    public String deleteMedicine(@PathVariable("id") Long id) {
        medicineService.deleteMedicine(id);
        return "redirect:/admin/medicines?deleted=true";
    }
}