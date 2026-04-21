package com.barbershop.service;

import com.barbershop.entity.SysUser;
import com.barbershop.entity.MemberCard;
import com.barbershop.mapper.SysUserMapper;
import com.barbershop.mapper.MemberCardMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 会员等级自动升降服务
 * 升级条件：累计充值 1000 → 银卡，5000 → 金卡
 * 降级条件：每年1月1日结算，上年消费 < 1000 降一档
 */
@Service
public class MemberLevelService {

    private static final BigDecimal SILVER_THRESHOLD = new BigDecimal("1000");
    private static final BigDecimal GOLD_THRESHOLD = new BigDecimal("5000");
    private static final BigDecimal DOWNGRADE_CONSUME = new BigDecimal("1000");

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private MemberCardMapper memberCardMapper;

    /**
     * 充值后检查是否需要升级
     */
    @Transactional
    public void checkUpgrade(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return;

        int newLevel = calculateLevel(user.getTotalRecharge());
        int currentLevel = user.getMemberLevel() == null ? 1 : user.getMemberLevel();
        if (newLevel > currentLevel) {
            user.setMemberLevel(newLevel);
            user.setAnnualConsume(BigDecimal.ZERO);
            user.setLastLevelEvalDate(LocalDate.now());
            sysUserMapper.updateById(user);

            // 同步更新会员卡的卡名和折扣率
            MemberCard card = memberCardMapper.selectOne(
                new LambdaQueryWrapper<MemberCard>()
                    .eq(MemberCard::getUserId, userId)
                    .eq(MemberCard::getStatus, 1)
                    .last("LIMIT 1")
            );
            if (card != null) {
                if (newLevel == 3) {
                    card.setCardName("金卡");
                    card.setCardType("GOLDEN");
                    card.setDiscountRate(new BigDecimal("0.80"));
                } else if (newLevel == 2) {
                    card.setCardName("银卡");
                    card.setCardType("SILVER");
                    card.setDiscountRate(new BigDecimal("0.88"));
                }
                memberCardMapper.updateById(card);
            }
        }
    }

    /**
     * 消费后累计当年消费额
     */
    @Transactional
    public void recordConsume(Long userId, BigDecimal amount) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return;

        // 每年1月1日重置当年消费
        LocalDate today = LocalDate.now();
        if (user.getLastLevelEvalDate() == null ||
                user.getLastLevelEvalDate().getYear() != today.getYear()) {
            user.setAnnualConsume(BigDecimal.ZERO);
            user.setLastLevelEvalDate(today);
        }

        BigDecimal current = user.getAnnualConsume() == null ? BigDecimal.ZERO : user.getAnnualConsume();
        user.setAnnualConsume(current.add(amount));
        sysUserMapper.updateById(user);
    }

    /**
     * 每年1月1日凌晨自动降级结算
     */
    @Scheduled(cron = "0 0 0 1 1 ?")
    @Transactional
    public void annualDowngrade() {
        // 查询所有非普卡会员
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser> qw =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                .ne(SysUser::getMemberLevel, 1);
        java.util.List<SysUser> users = sysUserMapper.selectList(qw);

        for (SysUser user : users) {
            BigDecimal consume = user.getAnnualConsume() != null ? user.getAnnualConsume() : BigDecimal.ZERO;
            if (consume.compareTo(DOWNGRADE_CONSUME) < 0) {
                int current = user.getMemberLevel() != null ? user.getMemberLevel() : 1;
                user.setMemberLevel(Math.max(1, current - 1));
            }
            // 重置年度消费，开始新一年
            user.setAnnualConsume(BigDecimal.ZERO);
            user.setLastLevelEvalDate(LocalDate.now());
            sysUserMapper.updateById(user);
        }
    }

    /**
     * 根据累计充值金额计算等级
     * 1=普卡 2=银卡 3=金卡
     */
    private int calculateLevel(BigDecimal totalRecharge) {
        if (totalRecharge == null) return 1;
        if (totalRecharge.compareTo(GOLD_THRESHOLD) >= 0) return 3;
        if (totalRecharge.compareTo(SILVER_THRESHOLD) >= 0) return 2;
        return 1;
    }
}
