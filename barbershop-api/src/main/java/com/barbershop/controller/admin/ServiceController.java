package com.barbershop.controller.admin;

import com.barbershop.common.result.Result;
import com.barbershop.entity.ServiceItem;
import com.barbershop.mapper.ServiceItemMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "服务项目管理")
@RestController
@RequestMapping("/admin/service")
public class ServiceController {

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    @ApiOperation("服务列表")
    @GetMapping("/list")
    public Result<IPage<ServiceItem>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String keyword) {

        Page<ServiceItem> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(ServiceItem::getName, keyword);
        }
        wrapper.orderByAsc(ServiceItem::getCategoryId)
               .orderByAsc(ServiceItem::getSortOrder)
               .orderByDesc(ServiceItem::getCreateTime);

        IPage<ServiceItem> result = serviceItemMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @ApiOperation("保存服务")
    @PostMapping("/save")
    public Result<?> save(@RequestBody ServiceItem service) {
        if (service.getId() != null) {
            // 判断是否只传了 id 和 sortOrder（拖拽排序）
            if (service.getName() == null && service.getPrice() == null && service.getSortOrder() != null) {
                // 只更新排序
                com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ServiceItem> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<>();
                wrapper.eq(ServiceItem::getId, service.getId());
                wrapper.set(ServiceItem::getSortOrder, service.getSortOrder());
                serviceItemMapper.update(null, wrapper);
            } else {
                // 完整更新（编辑表单）
                if (service.getSortOrder() == null) {
                    ServiceItem existing = serviceItemMapper.selectById(service.getId());
                    if (existing != null) {
                        service.setSortOrder(existing.getSortOrder());
                    }
                }
                serviceItemMapper.updateById(service);
            }
        } else {
            if (service.getCategoryId() == null) {
                service.setCategoryId(1L);
            }
            service.setStatus(1);
            // 新增时排序加到最大
            Integer maxOrder = serviceItemMapper.selectList(null)
                    .stream()
                    .map(ServiceItem::getSortOrder)
                    .filter(o -> o != null)
                    .max(Integer::compareTo)
                    .orElse(0);
            service.setSortOrder(maxOrder + 1);
            serviceItemMapper.insert(service);
        }
        return Result.success();
    }

    @ApiOperation("删除服务")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        serviceItemMapper.deleteById(id);
        return Result.success();
    }

    @ApiOperation("上下架服务")
    @PutMapping("/{id}/status")
    public Result<?> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        ServiceItem service = new ServiceItem();
        service.setId(id);
        service.setStatus(status);
        serviceItemMapper.updateById(service);
        return Result.success();
    }
}
