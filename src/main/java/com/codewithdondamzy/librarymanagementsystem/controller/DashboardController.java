package com.codewithdondamzy.librarymanagementsystem.controller;

import com.codewithdondamzy.librarymanagementsystem.service.DashBoardManagementServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/LibraryMgtSysTest")
@AllArgsConstructor
public class DashboardController {
    private final DashBoardManagementServiceImpl dashBoardManagementService;


    @GetMapping("/dashboardStat")
    public ResponseEntity<?> getDashboardStats() {
        System.out.println("Dashboard endpoint working");
        return ResponseEntity.ok(dashBoardManagementService.getDashboardStats());
    }
//}
//@RestController
//@RequestMapping("/LibraryMgtSysTest")
//public class DashboardController {
//
//    @GetMapping("/dashboardStat")
//    public String test() {
//        return "Dashboard is working";
//    }
}
