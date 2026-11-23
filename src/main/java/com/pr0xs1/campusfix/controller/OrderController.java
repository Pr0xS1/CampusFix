package com.pr0xs1.campusfix.controller;

import com.pr0xs1.campusfix.pojo.OrderFormParam;
import com.pr0xs1.campusfix.pojo.OrderQueryParam;
import com.pr0xs1.campusfix.pojo.Result;
import com.pr0xs1.campusfix.service.OrderService;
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

@RestController
@RequestMapping("/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping
    public Result page(OrderQueryParam param) {
        return Result.success(orderService.pageQuery(param));
    }

    /**
     * 重复报修检测
     * 参数用 required=false：缺失时由 Service 给出中文提示，比框架的英文报错好懂
     */
    @GetMapping("/check-duplicate")
    public Result checkDuplicate(@RequestParam(required = false) Integer buildingId,
                                 @RequestParam(required = false) String location,
                                 @RequestParam(required = false) Integer category) {
        return Result.success(orderService.checkDuplicate(buildingId, location, category));
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @GetMapping("/{id}/flows")
    public Result flows(@PathVariable Long id) {
        return Result.success(orderService.listFlows(id));
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        orderService.deleteById(id);
        return Result.success();
    }

    @PostMapping
    public Result submit(@RequestBody OrderFormParam param) {
        return Result.success(orderService.submit(param));
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody OrderFormParam param) {
        orderService.update(id, param);
        return Result.success();
    }

}
