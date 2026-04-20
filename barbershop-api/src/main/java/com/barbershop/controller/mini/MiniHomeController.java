package com.barbershop.controller.mini;

import com.barbershop.common.result.Result;
import com.barbershop.entity.ServiceCategory;
import com.barbershop.entity.ServiceItem;
import com.barbershop.entity.Staff;
import com.barbershop.mapper.ServiceCategoryMapper;
import com.barbershop.mapper.ServiceItemMapper;
import com.barbershop.mapper.StaffMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "小程序-首页")
@RestController
@RequestMapping("/mini/home")
public class MiniHomeController {

    @Autowired
    private ServiceCategoryMapper serviceCategoryMapper;

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    @Autowired
    private StaffMapper staffMapper;

    @ApiOperation("首页数据")
    @GetMapping("/index")
    public Result<Map<String, Object>> getIndexData() {
        Map<String, Object> data = new HashMap<>();

        // 服务分类
        List<ServiceCategory> categories = serviceCategoryMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ServiceCategory>()
                .eq(ServiceCategory::getStatus, 1)
                .orderByAsc(ServiceCategory::getSortOrder)
        );

        // 热门服务(前6个，按排序字段)
        List<ServiceItem> hotServices = serviceItemMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ServiceItem>()
                .eq(ServiceItem::getStatus, 1)
                .orderByAsc(ServiceItem::getSortOrder)
                .orderByDesc(ServiceItem::getCreateTime)
                .last("LIMIT 6")
        );

        // 理发师列表
        List<Staff> staffs = staffMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Staff>()
                .eq(Staff::getStatus, 1)
                .orderByDesc(Staff::getSkillLevel)
                .last("LIMIT 4")
        );

        data.put("categories", categories);
        data.put("hotServices", hotServices);
        data.put("staffs", staffs);

        return Result.success(data);
    }
}
