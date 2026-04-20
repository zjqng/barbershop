package com.barbershop.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 订单号生成工具
 */
public class OrderNoUtil {

    private static final AtomicInteger COUNTER = new AtomicInteger(1000);
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 生成订单号
     * 格式: 前缀 + 年月日时分秒 + 4位序号
     * 例如: ORD202603311430250001
     */
    public static String generate(String prefix) {
        String date = LocalDateTime.now().format(DF);
        int count = COUNTER.incrementAndGet();
        if (count > 9999) {
            COUNTER.set(1001);
        }
        return prefix + date + String.format("%04d", count);
    }

    /**
     * 生成预约单号
     */
    public static String generateBookingNo() {
        return generate("BK");
    }

    /**
     * 生成订单号
     */
    public static String generateOrderNo() {
        return generate("OR");
    }

    /**
     * 生成充值单号
     */
    public static String generateRechargeNo() {
        return generate("RC");
    }

    /**
     * 生成支付流水号
     */
    public static String generateTradeNo() {
        return generate("TR");
    }
}
