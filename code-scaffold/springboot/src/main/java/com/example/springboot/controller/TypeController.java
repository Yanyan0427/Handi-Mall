package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.Type;
import com.example.springboot.service.ITypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * TypeController是一个RESTful控制器类，用于处理类型相关的HTTP请求
 * 使用@CrossOrigin注解解决跨域问题
 * 使用@RestController注解标识这是一个RESTful控制器
 * 使用@RequestMapping("/type")指定该控制器的基础请求路径为"/type"
 */
@CrossOrigin
@RestController
@RequestMapping("/type")
public class TypeController {

    /**
     * 自动注入ITypeService接口的实现类，用于处理类型相关的业务逻辑
     */
    @Autowired
    private ITypeService typeService;

    /**
     * 新增类型
     * 使用@PostMapping注解映射POST请求
     * @param type 请求体中的类型对象
     * @return 返回操作结果
     */
    @PostMapping("/add" )
    public Result add(@RequestBody Type type) {
        //typeService.save(type);
        return typeService.save(type); }



    /**
     * 修改类型
     * 使用@PutMapping注解映射PUT请求
     * @param type 请求体中的类型对象
     * @return 返回操作结果
     */
   @PutMapping("/update")
    public Result update(@RequestBody Type type) {
        typeService.save(type);
        return Result.success();
    }

    /**
     * 删除类型
     * 使用@DeleteMapping注解映射DELETE请求
     * @param id 要删除的类型的ID
     * @return 返回操作结果
     */
    @DeleteMapping("/delete")
    public Result delete(@RequestParam Integer id) {
        //typeService.remove(id);
        return typeService.remove(id);
    }

    /**
     * 查询全部数据
     */
    @GetMapping("/selectAll")
    public Result selectAll() {
        return Result.success(typeService.selectAll());
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id) {
        return Result.success(typeService.selectById(id));
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "") String name,
                             @RequestParam Integer pageNum,
                             @RequestParam Integer pageSize) {
        return Result.success(typeService.selectPage(pageNum, pageSize, name));
    }
}