package com.ecommerce.esmsproject1.controller;

import com.ecommerce.esmsproject1.entity.Bill;
import com.ecommerce.esmsproject1.entity.BillItem;
import com.ecommerce.esmsproject1.entity.Product;
import com.ecommerce.esmsproject1.entity.User;
import com.ecommerce.esmsproject1.repository.BillItemRepository;
import com.ecommerce.esmsproject1.repository.BillRepository;
import com.ecommerce.esmsproject1.repository.ProductsRepository;
import com.ecommerce.esmsproject1.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Controller
@RequestMapping("/admin/billing")
public class BillingController {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private BillItemRepository billItemRepository;

    @Autowired
    private ProductsRepository productsRepository;

    @Autowired
    private UserRepository userRepository;

    //All Bills List
    @GetMapping
    public String allBills(Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        model.addAttribute("bills", billRepository.findAll());
        return "admin/bills-list";
    }

    //create bill form
    @GetMapping("/create")
    public String createBillForm(Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        model.addAttribute("products", productsRepository.findAll());
        return "admin/create-bill";
    }

    //save bill
    @PostMapping("/save")
    @Transactional
    public String saveBill(@RequestParam String customerName,
                           @RequestParam List<Long> productIds,
                           @RequestParam List<Integer> quantities,
                           @RequestParam String paymentMethod,
                           @RequestParam(required = false) String customerEmail,
                           RedirectAttributes ra) {
        String error = null;
        boolean anySelected = false;

        if (customerName.isBlank()) {
            error = "Customer name is required";
        } else if (productIds.size() != quantities.size()
                || productIds.stream().distinct().count() != productIds.size()) {
            error = "Invalid product data";
        } else {
            for (int i = 0; i < productIds.size(); i++) {
                Integer qty = quantities.get(i);
                if (qty == null || qty < 0) {
                    error = "Enter a valid quantity";
                    break;
                }
                if (qty == 0) continue;

                anySelected = true;
                Product product = productsRepository.findById(productIds.get(i)).orElseThrow();
                if (qty > product.getStockQty()) {
                    error = "Not enough stock for " + product.getName();
                    break;
                }
            }
            if (error == null && !anySelected) {
                error = "Select at least one product";
            }
        }

        if (!List.of("CASH", "UPI", "NETBANKING").contains(paymentMethod)) {
            error = "Select a valid payment method";
        }

        User customer = null;
        if (customerEmail != null && !customerEmail.isBlank()) {
            customer = userRepository.findByEmail(customerEmail.trim());
            if (customer == null) error = "No account found with this email";
        }

        if (error != null) {
            ra.addFlashAttribute("error", error);
            return "redirect:/admin/billing/create";
        }

        //step 2: save

        Bill bill = new Bill();
        bill.setCustomerName(customerName.trim());
        bill.setPaymentMethod(paymentMethod);

        bill.setUser(customer);
        billRepository.save(bill);
        double total = 0;

        for (int i = 0; i < productIds.size(); i++) {
            int qty = quantities.get(i);
            if (qty == 0) continue;

            Product product = productsRepository.findById(productIds.get(i)).orElseThrow();
            double lineTotal = product.getPrice() * qty;

            BillItem item = new BillItem();
            item.setBill(bill);
            item.setProduct(product);
            item.setQuantity(qty);
            item.setPrice(lineTotal);
            billItemRepository.save(item);

            product.setStockQty(product.getStockQty() - qty);
            productsRepository.save(product);

            total += lineTotal;
        }

        bill.setTotalAmount(total);
        billRepository.save(bill);

        ra.addFlashAttribute("success", "Bill created successfully");
        return "redirect:/admin/billing";
    }

    @PostMapping("/cancel/{id}")
    @Transactional
    public String cancelBill(@PathVariable Long id, RedirectAttributes ra) {
        Bill bill = billRepository.findById(id).orElseThrow();

        if ("CANCELLED".equals(bill.getStatus())) {
            ra.addFlashAttribute("message", "Bill is already cancelled");
        } else {
            for (BillItem item : bill.getItems()) {
                Product product = item.getProduct();
                product.setStockQty(product.getStockQty() + item.getQuantity());
                productsRepository.save(product);
            }
            bill.setStatus("CANCELLED");
            billRepository.save(bill);
            ra.addFlashAttribute("message", "Bill cancelled and stock restored");
        }
        return "redirect:/admin/billing/view/" + id;
    }

    //view single bill
    @GetMapping("/view/{id}")
    public String viewBill(@PathVariable Long id, Model model, HttpSession session) {
        if (session.getAttribute("loggedInUser") == null)
            return "redirect:/login";

        Bill bill = billRepository.findById(id).orElseThrow();
        model.addAttribute("bill", bill);
        return "admin/view-bill";
    }
}
