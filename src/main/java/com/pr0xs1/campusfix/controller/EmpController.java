package com.pr0xs1.campusfix.controller;

import com.pr0xs1.campusfix.pojo.Emp;
import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.PasswordParam;
import com.pr0xs1.campusfix.pojo.Result;
import com.pr0xs1.campusfix.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/emps")
public class EmpController {
    @Autowired
    private EmpService empService;

    @GetMapping
    public Result page(EmpQueryParam param) {
        return Result.success(empService.pageQuery(param));
    }

    @GetMapping("/options")
    public Result options(@RequestParam(required = false) Integer job,
                          @RequestParam(required = false) Integer category) {
        return Result.success(empService.listOptions(job, category));
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(empService.getById(id));
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        empService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除：DELETE /emps?ids=5,6,7
     * Spring 会把逗号分隔的 ids 自动拆成 List<Integer>
     */
    @DeleteMapping
    public Result deleteBatch(@RequestParam List<Integer> ids) {
        return Result.success(empService.deleteBatch(ids));
    }

    @PostMapping
    public Result add(@RequestBody Emp emp) {
        empService.add(emp);
        return Result.success(emp.getId());
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Integer id, @RequestBody Emp emp) {
        emp.setId(id);
        empService.update(emp);
        return Result.success();
    }

    @PutMapping("/{id}/password")
    public Result updatePassword(@PathVariable Integer id, @RequestBody PasswordParam param) {
        empService.updatePassword(id, param);
        return Result.success();
    }

}
