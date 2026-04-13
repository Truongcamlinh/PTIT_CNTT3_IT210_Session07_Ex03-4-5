package com.session05.ex03.controller;

import com.session05.ex03.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/foods")
public class FoodController {
    private static final List<Food> FOODS = new ArrayList<>();
    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("categories", List.of("Khai vị", "Món chính", "Đồ uống", "Tráng miệng"));
        return "food-form";
    }

    @PostMapping
    public String createFood(@RequestParam("name") String name,
                             @RequestParam("category") String category,
                             @RequestParam("price") double price,
                             @RequestParam("image") MultipartFile file,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        model.addAttribute("categories", List.of("Khai vị", "Món chính", "Đồ uống", "Tráng miệng"));
        model.addAttribute("name", name);
        model.addAttribute("category", category);
        model.addAttribute("price", price);

        if (file.isEmpty()) {
            model.addAttribute("error", "Vui lòng đính kèm ảnh");
            return "food-form";
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!(originalName.endsWith(".jpg") || originalName.endsWith(".jpeg") || originalName.endsWith(".png"))) {
            model.addAttribute("error", "Định dạng ảnh không hợp lệ");
            return "food-form";
        }

        if (price < 0) {
            model.addAttribute("error", "Giá phải lớn hơn hoặc bằng 0");
            return "food-form";
        }

        File uploadDirectory = new File(UPLOAD_DIR);
        if (!uploadDirectory.exists() && !uploadDirectory.mkdirs()) {
            model.addAttribute("error", "Không tạo được thư mục upload");
            return "food-form";
        }

        String savedName = UUID.randomUUID() + "_" + originalName;
        File destination = new File(uploadDirectory, savedName);

        try {
            file.transferTo(destination);
        } catch (IOException e) {
            model.addAttribute("error", "Lưu ảnh thất bại");
            return "food-form";
        }

        Food food = new Food(name, category, price, destination.getAbsolutePath());
        FOODS.add(food);
        int index = FOODS.size() - 1;

        System.out.println("Món vừa thêm: " + food);
        System.out.println("Tổng số món: " + FOODS.size());

        redirectAttributes.addFlashAttribute("success", "Thêm món ăn thành công");
        return "redirect:/foods/detail?index=" + index;
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("index") int index, Model model) {
        if (index < 0 || index >= FOODS.size()) {
            model.addAttribute("error", "Không tìm thấy món ăn");
            model.addAttribute("categories", List.of("Khai vị", "Món chính", "Đồ uống", "Tráng miệng"));
            return "food-form";
        }

        model.addAttribute("food", FOODS.get(index));
        model.addAttribute("index", index);
        return "food-detail";
    }
}

