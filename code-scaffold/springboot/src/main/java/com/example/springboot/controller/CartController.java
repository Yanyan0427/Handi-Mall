package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Cart;
import com.example.springboot.service.ICartService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ICartService cartService;

    @PostMapping("/add")
    public Result add(@RequestBody Cart cart) {
        cartService.save(cart);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Cart cart) {
        cartService.update(cart);
        return Result.success();
    }

    @DeleteMapping("/delete")
    public Result delete(@RequestParam Integer id) {
        cartService.remove(id);
        return Result.success();
    }

    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id) {
        return Result.success(cartService.selectById(id));
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam Integer pageNum,
                             @RequestParam Integer pageSize) {
        IPage<Cart> cartPage = cartService.selectPage(pageNum, pageSize);
        return Result.success(cartPage);
    }

    @PutMapping("/updateSelected")
    public Result updateSelected(@RequestParam Integer id, @RequestParam Boolean selected) {
        cartService.updateSelected(id, selected);
        return Result.success();
    }

    @PostMapping("/settleSelected")
    public Result settleSelected(@RequestBody List<Integer> cartIds) {
        cartService.settleSelected(cartIds);
        return Result.success();
    }
}
