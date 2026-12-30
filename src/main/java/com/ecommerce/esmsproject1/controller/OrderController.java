package com.ecommerce.esmsproject1.controller;

import com.ecommerce.esmsproject1.entity.Bill;
import com.ecommerce.esmsproject1.entity.User;
import com.ecommerce.esmsproject1.repository.BillRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/my-orders")
public class OrderController {

    private final BillRepository billRepository;

    public OrderController(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    @GetMapping
    public String myOrders(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("bills", billRepository.findByUserIdOrderByCreatedAtDesc(user.getId()));
        return "my-orders";
    }

    @GetMapping("/{id}")
    public String orders(@PathVariable Long id, HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        Bill bill = billRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("bill", bill);
        return "my-orders";
    }
}
