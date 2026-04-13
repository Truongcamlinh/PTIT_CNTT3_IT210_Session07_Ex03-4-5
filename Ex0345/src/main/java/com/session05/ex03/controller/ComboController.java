package com.session05.ex03.controller;

import com.session05.ex03.model.Combo;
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
@RequestMapping("/combos")
public class ComboController {
    private static final List<Combo> COMBOS = new ArrayList<>();
    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final List<String> AVAILABLE_ITEMS = List.of(
            "Gỏi cuốn", "Súp bí đỏ", "Bò lúc lắc", "Cơm chiên hải sản", "Trà đào", "Nước ép cam"
    );

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("items", AVAILABLE_ITEMS);
        return "combo-form";
    }

    @PostMapping
    public String createCombo(@RequestParam("name") String name,
                              @RequestParam(value = "itemList", required = false) List<String> itemList,
                              @RequestParam("banner") MultipartFile banner,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        model.addAttribute("items", AVAILABLE_ITEMS);
        model.addAttribute("name", name);
        model.addAttribute("selectedItems", itemList == null ? List.of() : itemList);

        if (itemList == null || itemList.size() < 2) {
            model.addAttribute("error", "Combo phải có ít nhất 2 món");
            return "combo-form";
        }

        File uploadDirectory = new File(UPLOAD_DIR);
        if (!uploadDirectory.exists() && !uploadDirectory.mkdirs()) {
            model.addAttribute("error", "Không tạo được thư mục upload");
            return "combo-form";
        }

        String bannerPath = "";
        if (!banner.isEmpty()) {
            String originalName = banner.getOriginalFilename() == null ? "banner" : banner.getOriginalFilename();
            String savedName = UUID.randomUUID() + "_" + originalName;
            File destination = new File(uploadDirectory, savedName);
            try {
                banner.transferTo(destination);
                bannerPath = destination.getAbsolutePath();
            } catch (IOException e) {
                model.addAttribute("error", "Lưu banner thất bại");
                return "combo-form";
            }
        }

        Combo combo = new Combo(name, itemList, bannerPath);
        COMBOS.add(combo);
        int index = COMBOS.size() - 1;

        String json = "{\"name\":\"" + escapeJson(combo.getName()) + "\","
                + "\"itemList\":" + toJsonArray(combo.getItemList()) + ","
                + "\"bannerPath\":\"" + escapeJson(combo.getBannerPath()) + "\"}";
        System.out.println(json);

        redirectAttributes.addFlashAttribute("success", "Tạo siêu combo thành công");
        return "redirect:/combos/detail?index=" + index;
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("index") int index, Model model) {
        if (index < 0 || index >= COMBOS.size()) {
            model.addAttribute("items", AVAILABLE_ITEMS);
            model.addAttribute("error", "Không tìm thấy combo");
            return "combo-form";
        }
        model.addAttribute("combo", COMBOS.get(index));
        return "combo-detail";
    }

    private String toJsonArray(List<String> values) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            builder.append("\"").append(escapeJson(values.get(i))).append("\"");
            if (i < values.size() - 1) {
                builder.append(",");
            }
        }
        builder.append("]");
        return builder.toString();
    }

    private String escapeJson(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

