package com.pr0xs1.campusfix.controller;

import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.Result;
import com.pr0xs1.campusfix.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/emps")
public class EmpController {
    @Autowired
    private EmpService empService;

    @GetMapping
    public Result page(EmpQueryParam param) {
        return Result.success(empService.pageQuery(param));
    }
}
