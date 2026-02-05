package com.greencart.controller;

import com.greencart.repository.ProductRepository;
import com.greencart.service.CommunityGoalService;
import com.greencart.model.CommunityGoal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductController {
    private final ProductRepository productRepository;
    private final CommunityGoalService goalService;

    public ProductController(ProductRepository productRepository, CommunityGoalService goalService) {
        this.productRepository = productRepository;
        this.goalService = goalService;
    }

    @GetMapping({"/","/products"})
    public String listProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        
        // Story 2.1 - Add active community goal to homepage
        CommunityGoal activeGoal = goalService.getActiveGoal();
        model.addAttribute("activeGoal", activeGoal);
        
        return "catalog";
    }
}
