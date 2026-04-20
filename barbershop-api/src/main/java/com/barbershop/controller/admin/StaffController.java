package com.barbershop.controller.admin;

import com.barbershop.common.result.Result;
import com.barbershop.entity.Staff;
import com.barbershop.mapper.StaffMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "员工管理")
@RestController
@RequestMapping("/admin/staff")
public class StaffController {

    @Autowired
    private StaffMapper staffMapper;

    @ApiOperation("员工列表")
    @GetMapping("/list")
    public Result<IPage<Staff>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit) {

        Page<Staff> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<Staff> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Staff::getSkillLevel).orderByDesc(Staff::getCreateTime);

        IPage<Staff> result = staffMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @ApiOperation("所有在职员工(下拉选择用)")
    @GetMapping("/all")
    public Result<List<Staff>> getAllActive() {
        List<Staff> list = staffMapper.selectList(
            new LambdaQueryWrapper<Staff>()
                .eq(Staff::getStatus, 1)
                .orderByAsc(Staff::getName)
        );
        return Result.success(list);
    }

    @ApiOperation("新增/编辑员工")
    @PostMapping("/save")
    public Result<?> save(@RequestBody Staff staff) {
        if (staff.getId() != null) {
            staffMapper.updateById(staff);
        } else {
            staffMapper.insert(staff);
        }
        return Result.success();
    }

    @ApiOperation("删除员工")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        staffMapper.deleteById(id);
        return Result.success();
    }
}
