package com.barbershop.controller.mini;

import com.barbershop.common.result.Result;
import com.barbershop.entity.MemberCard;
import com.barbershop.entity.RechargeRule;
import com.barbershop.entity.SysUser;
import com.barbershop.entity.AccountFlow;
import com.barbershop.dto.req.OpenCardReq;
import com.barbershop.dto.req.RechargeReq;
import com.barbershop.mapper.MemberCardMapper;
import com.barbershop.mapper.SysUserMapper;
import com.barbershop.mapper.RechargeRuleMapper;
import com.barbershop.mapper.AccountFlowMapper;
import com.barbershop.service.MemberLevelService;
import com.barbershop.common.constants.FlowType;
import com.barbershop.common.exception.BusinessException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "小程序-会员")
@RestController
@RequestMapping("/mini/member")
public class MiniMemberController {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private MemberCardMapper memberCardMapper;

    @Autowired
    private RechargeRuleMapper rechargeRuleMapper;

    @Autowired
    private AccountFlowMapper accountFlowMapper;

    @Autowired
    private MemberLevelService memberLevelService;

    @ApiOperation("获取用户信息")
    @GetMapping("/info")
    public Result<SysUser> getUserInfo(@RequestParam Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        user.setOpenid(null); // 不返回 openid
        return Result.success(user);
    }

    @ApiOperation("获取会员卡列表")
    @GetMapping("/cards")
    public Result<List<MemberCard>> getCards(@RequestParam Long userId) {
        List<MemberCard> cards = memberCardMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MemberCard>()
                .eq(MemberCard::getUserId, userId)
                .eq(MemberCard::getStatus, 1)
        );
        return Result.success(cards);
    }

    @ApiOperation("办理会员卡")
    @PostMapping("/openCard")
    @Transactional
    public Result<MemberCard> openCard(@RequestBody OpenCardReq req) {
        // 生成卡号
        String cardNo = "CARD" + System.currentTimeMillis();

        // 根据卡类型设置折扣
        BigDecimal discountRate = BigDecimal.ONE;
        if ("GOLDEN".equals(req.getCardType())) {
            discountRate = new BigDecimal("0.80");
        } else if ("SILVER".equals(req.getCardType())) {
            discountRate = new BigDecimal("0.88");
        }

        MemberCard card = new MemberCard();
        card.setUserId(req.getUserId());
        card.setCardNo(cardNo);
        card.setCardType(req.getCardType());
        card.setCardName(req.getCardName());
        card.setBalance(BigDecimal.ZERO);
        card.setGiveBalance(BigDecimal.ZERO);
        card.setDiscountRate(discountRate);
        card.setTotalRecharge(BigDecimal.ZERO);
        card.setStatus(1);
        memberCardMapper.insert(card);

        // 更新用户等级（办卡默认普卡，充值够门槛后会自动升级）
        SysUser user = sysUserMapper.selectById(req.getUserId());
        if (user.getMemberLevel() == null || user.getMemberLevel() < 1) {
            user.setMemberLevel(1);
            user.setAnnualConsume(BigDecimal.ZERO);
            user.setLastLevelEvalDate(java.time.LocalDate.now());
            sysUserMapper.updateById(user);
        }

        return Result.success(card);
    }

    @ApiOperation("获取充值规则")
    @GetMapping("/rechargeRules")
    public Result<List<RechargeRule>> getRechargeRules() {
        List<RechargeRule> rules = rechargeRuleMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RechargeRule>()
                .eq(RechargeRule::getStatus, 1)
                .orderByAsc(RechargeRule::getSortOrder)
        );
        return Result.success(rules);
    }

    @ApiOperation("会员充值")
    @PostMapping("/recharge")
    @Transactional
    public Result<?> recharge(@RequestBody RechargeReq req) {
        RechargeRule rule = rechargeRuleMapper.selectById(req.getRuleId());
        if (rule == null || rule.getStatus() != 1) {
            throw new BusinessException("充值规则不存在");
        }

        MemberCard card = memberCardMapper.selectById(req.getCardId());
        if (card == null || !card.getUserId().equals(req.getUserId())) {
            throw new BusinessException("会员卡不存在");
        }

        BigDecimal totalAmount = rule.getRechargeAmount().add(rule.getGiveAmount());

        // 更新卡余额
        BigDecimal oldBalance = card.getBalance();
        card.setBalance(card.getBalance().add(totalAmount));
        card.setGiveBalance(card.getGiveBalance().add(rule.getGiveAmount()));
        card.setTotalRecharge(card.getTotalRecharge().add(rule.getRechargeAmount()));
        memberCardMapper.updateById(card);

        // 记录流水
        AccountFlow flow = new AccountFlow();
        flow.setUserId(req.getUserId());
        flow.setCardId(req.getCardId());
        flow.setFlowType(FlowType.RECHARGE);
        flow.setAmount(totalAmount);
        flow.setBalanceBefore(oldBalance);
        flow.setBalanceAfter(card.getBalance());
        flow.setRemark("充值: " + rule.getName());
        accountFlowMapper.insert(flow);

        // 更新用户累计充值
        SysUser user = sysUserMapper.selectById(req.getUserId());
        user.setTotalRecharge(user.getTotalRecharge().add(rule.getRechargeAmount()));
        sysUserMapper.updateById(user);

        // 检查是否需要升级
        memberLevelService.checkUpgrade(req.getUserId());
        // 重新查询最新用户信息
        user = sysUserMapper.selectById(req.getUserId());

        Map<String, Object> result = new HashMap<>();
        result.put("card", card);
        result.put("rechargeAmount", rule.getRechargeAmount());
        result.put("giveAmount", rule.getGiveAmount());
        result.put("totalAmount", totalAmount);
        result.put("memberLevel", user.getMemberLevel());

        return Result.success(result);
    }

    @ApiOperation("获取账户流水")
    @GetMapping("/flows")
    public Result<List<AccountFlow>> getFlows(@RequestParam Long userId,
                                              @RequestParam(required = false) Long cardId) {
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AccountFlow> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AccountFlow>();
        wrapper.eq(AccountFlow::getUserId, userId);
        wrapper.orderByDesc(AccountFlow::getCreateTime);
        wrapper.last("LIMIT 50");

        if (cardId != null) {
            wrapper.eq(AccountFlow::getCardId, cardId);
        }

        List<AccountFlow> flows = accountFlowMapper.selectList(wrapper);
        return Result.success(flows);
    }
}
