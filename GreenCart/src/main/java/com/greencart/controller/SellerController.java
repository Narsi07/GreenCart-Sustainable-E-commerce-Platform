package com.greencart.controller;

import com.greencart.model.Product;
import com.greencart.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/seller")
public class SellerController {
    private final ProductRepository productRepository;

    public SellerController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public String index() {
        return "redirect:/seller/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Long sellerId = 2L; // Mock seller ID
        List<Product> products = productRepository.findBySellerId(sellerId);
        model.addAttribute("products", products);
        return "seller/dashboard";
    }

    @GetMapping("/products/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "seller/product-form";
    }

    @GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id);
        if (product == null) {
            return "redirect:/seller/dashboard";
        }
        model.addAttribute("product", product);
        return "seller/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product) {
        Long sellerId = 2L; // Mock
        product.setSellerId(sellerId);
        
        if (product.getId() == null) {
            productRepository.save(product);
        } else {
            productRepository.update(product);
        }
        return "redirect:/seller/dashboard";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return "redirect:/seller/dashboard";
    }
}
