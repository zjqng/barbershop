package com.barbershop.controller.admin;

import com.barbershop.common.constants.FlowType;
import com.barbershop.common.constants.OrderStatus;
import com.barbershop.common.constants.OrderType;
import com.barbershop.common.constants.PayWay;
import com.barbershop.common.exception.BusinessException;
import com.barbershop.common.result.Result;
import com.barbershop.common.util.OrderNoUtil;
import com.barbershop.dto.req.ScanPayReq;
import com.barbershop.entity.AccountFlow;
import com.barbershop.entity.OrderMain;
import com.barbershop.entity.PaymentRecord;
import com.barbershop.mapper.AccountFlowMapper;
import com.barbershop.mapper.OrderMainMapper;
import com.barbershop.mapper.PaymentRecordMapper;
import com.barbershop.security.LoginUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Api(tags = "扫码收款")
@RestController
@RequestMapping("/admin/scanPay")
public class ScanPayController {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private OrderMainMapper orderMainMapper;

    @Autowired
    private AccountFlowMapper accountFlowMapper;

    @ApiOperation("扫码收款")
    @PostMapping("/pay")
    public Result<PaymentRecord> scanPay(@RequestBody ScanPayReq req) {
        if (req.getAmount() == null || req.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BusinessException("金额必须大于0");
        }

        // 获取操作员ID
        Long operatorId = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof LoginUser) {
            operatorId = ((LoginUser) auth.getPrincipal()).getUserId();
        }

        // 生成订单
        String orderNo = OrderNoUtil.generateOrderNo();
        OrderMain order = new OrderMain();
        order.setOrderNo(orderNo);
        order.setUserId(req.getUserId());
        order.setOrderType(OrderType.PRODUCT);
        order.setTotalAmount(req.getAmount());
        order.setPayAmount(req.getAmount());
        order.setPayWay(PayWay.SCAN);
        order.setStatus(OrderStatus.PAID);
        order.setPayTime(java.time.LocalDateTime.now());
        orderMainMapper.insert(order);

        // 生成支付记录
        String tradeNo = OrderNoUtil.generateTradeNo();
        PaymentRecord record = new PaymentRecord();
        record.setTradeNo(tradeNo);
        record.setOrderNo(orderNo);
        record.setUserId(req.getUserId());
        record.setAmount(req.getAmount());
        record.setPayWay(req.getPayWay() != null ? req.getPayWay() : "CASH");
        record.setOperatorId(operatorId);
        record.setRemark(req.getRemark());
        record.setStatus(1);
        paymentRecordMapper.insert(record);

        // 如果是会员，自动扣减余额并记录流水
        if (req.getUserId() != null) {
            AccountFlow flow = new AccountFlow();
            flow.setUserId(req.getUserId());
            flow.setCardId(0L);
            flow.setFlowType(FlowType.CONSUME);
            flow.setAmount(req.getAmount().negate());
            flow.setOrderId(order.getId());
            flow.setRemark("扫码收款");
            flow.setOperatorId(operatorId);
            accountFlowMapper.insert(flow);
        }

        return Result.success(record);
    }

    @ApiOperation("收款记录")
    @GetMapping("/records")
    public Result<?> getRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer limit) {

        com.baomidou.mybatisplus.core.metadata.IPage<PaymentRecord> result =
            paymentRecordMapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, limit),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PaymentRecord>()
                    .orderByDesc(PaymentRecord::getCreateTime)
            );

        return Result.success(result);
    }
}
