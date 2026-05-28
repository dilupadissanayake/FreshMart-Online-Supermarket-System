package com.app.usermanagement.controller;

import com.app.usermanagement.dto.MonthlyRevenueDTO;
import com.app.usermanagement.service.RevenueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/revenue")
public class RevenueRestController {


    private final RevenueService revenueService;


    public RevenueRestController(RevenueService revenueService) {
        this.revenueService = revenueService;
    }


    @GetMapping("/monthly")
    public ResponseEntity<List<MonthlyRevenueDTO>> monthlyRevenue(@RequestParam(defaultValue = "12") int months) {
        List<MonthlyRevenueDTO> list = revenueService.getLastNMonthsRevenue(months);
        return ResponseEntity.ok(list);
    }
}
