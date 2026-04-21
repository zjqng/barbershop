package com.barbershop.controller.admin;

import com.barbershop.common.result.Result;
import com.barbershop.entity.AccountFlow;
import com.barbershop.entity.MemberCard;
import com.barbershop.entity.RechargeRule;
import com.barbershop.entity.SysUser;
import com.barbershop.mapper.AccountFlowMapper;
import com.barbershop.service.MemberLevelService;
import com.barbershop.mapper.MemberCardMapper;
import com.barbershop.mapper.RechargeRuleMapper;
import com.barbershop.mapper.SysUserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Api(tags = "会员管理")
@RestController
@RequestMapping("/admin/member")
public class MemberController {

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

    @ApiOperation("会员列表")
    @GetMapping("/list")
    public Result<IPage<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String keyword) {

        Page<SysUser> pageParam = new Page<>(page, limit);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysUser::getNickname, keyword)
                   .or()
                   .like(SysUser::getPhone, keyword);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        IPage<SysUser> result = sysUserMapper.selectPage(pageParam, wrapper);

        // 查询每个用户对应的会员卡信息，填充 cardNo 和 cardBalance
        List<SysUser> records = result.getRecords();
        for (SysUser user : records) {
            MemberCard card = memberCardMapper.selectOne(
                new LambdaQueryWrapper<MemberCard>()
                    .eq(MemberCard::getUserId, user.getId())
                    .eq(MemberCard::getStatus, 1)
                    .last("LIMIT 1")
            );
            if (card != null) {
                user.setCardNo(card.getCardNo());
                user.setCardBalance(card.getBalance());
            }
        }

        return Result.success(result);
    }

    @ApiOperation("会员详情")
    @GetMapping("/{id}")
    public Result<SysUser> detail(@PathVariable Long id) {
        SysUser user = sysUserMapper.selectById(id);
        // 补充卡信息
        MemberCard card = memberCardMapper.selectOne(
            new LambdaQueryWrapper<MemberCard>()
                .eq(MemberCard::getUserId, id)
                .eq(MemberCard::getStatus, 1)
                .last("LIMIT 1")
        );
        if (card != null) {
            user.setCardNo(card.getCardNo());
            user.setCardBalance(card.getBalance());
        }
        return Result.success(user);
    }

    @ApiOperation("禁用/启用会员")
    @PutMapping("/{id}/status")
    public Result<?> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        sysUserMapper.updateById(user);
        return Result.success();
    }

    @ApiOperation("获取充值规则")
    @GetMapping("/rechargeRules")
    public Result<List<RechargeRule>> getRechargeRules() {
        List<RechargeRule> rules = rechargeRuleMapper.selectList(
            new LambdaQueryWrapper<RechargeRule>()
                .eq(RechargeRule::getStatus, 1)
                .orderByAsc(RechargeRule::getSortOrder)
        );
        return Result.success(rules);
    }

    @ApiOperation("获取会员的会员卡")
    @GetMapping("/cards")
    public Result<List<MemberCard>> getCards(@RequestParam Long userId) {
        List<MemberCard> cards = memberCardMapper.selectList(
            new LambdaQueryWrapper<MemberCard>()
                .eq(MemberCard::getUserId, userId)
                .eq(MemberCard::getStatus, 1)
        );
        return Result.success(cards);
    }

    @ApiOperation("会员充值（按规则）")
    @PostMapping("/recharge")
    @Transactional
    public Result<?> recharge(@RequestParam Long userId,
                            @RequestParam Long cardId,
                            @RequestParam Long ruleId) {
        RechargeRule rule = rechargeRuleMapper.selectById(ruleId);
        if (rule == null || rule.getStatus() != 1) {
            return Result.error(400, "充值规则不存在");
        }

        MemberCard card = memberCardMapper.selectById(cardId);
        if (card == null || !card.getUserId().equals(userId)) {
            return Result.error(400, "会员卡不存在");
        }

        BigDecimal totalAmount = rule.getRechargeAmount().add(rule.getGiveAmount());
        BigDecimal oldBalance = card.getBalance();

        card.setBalance(card.getBalance().add(totalAmount));
        card.setGiveBalance(card.getGiveBalance().add(rule.getGiveAmount()));
        card.setTotalRecharge(card.getTotalRecharge().add(rule.getRechargeAmount()));
        memberCardMapper.updateById(card);

        AccountFlow flow = new AccountFlow();
        flow.setUserId(userId);
        flow.setCardId(cardId);
        flow.setFlowType("RECHARGE");
        flow.setAmount(totalAmount);
        flow.setBalanceBefore(oldBalance);
        flow.setBalanceAfter(card.getBalance());
        flow.setRemark("充值: " + rule.getName());
        accountFlowMapper.insert(flow);

        SysUser user = sysUserMapper.selectById(userId);
        user.setTotalRecharge(user.getTotalRecharge().add(rule.getRechargeAmount()));
        sysUserMapper.updateById(user);

        // 检查是否需要升级
        memberLevelService.checkUpgrade(userId);

        return Result.success("充值成功，实到 ¥" + totalAmount);
    }

    @ApiOperation("会员充值（自定义金额）")
    @PostMapping("/recharge/custom")
    @Transactional
    public Result<?> rechargeCustom(@RequestParam Long userId,
                                    @RequestParam Long cardId,
                                    @RequestParam BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error(400, "充值金额必须大于0");
        }

        MemberCard card = memberCardMapper.selectById(cardId);
        if (card == null || !card.getUserId().equals(userId)) {
            return Result.error(400, "会员卡不存在");
        }

        BigDecimal oldBalance = card.getBalance();

        card.setBalance(card.getBalance().add(amount));
        card.setTotalRecharge(card.getTotalRecharge().add(amount));
        memberCardMapper.updateById(card);

        AccountFlow flow = new AccountFlow();
        flow.setUserId(userId);
        flow.setCardId(cardId);
        flow.setFlowType("RECHARGE");
        flow.setAmount(amount);
        flow.setBalanceBefore(oldBalance);
        flow.setBalanceAfter(card.getBalance());
        flow.setRemark("自定义充值: ¥" + amount);
        accountFlowMapper.insert(flow);

        SysUser user = sysUserMapper.selectById(userId);
        user.setTotalRecharge(user.getTotalRecharge().add(amount));
        sysUserMapper.updateById(user);

        // 检查是否需要升级
        memberLevelService.checkUpgrade(userId);

        return Result.success("充值成功");
    }

    @ApiOperation("账户流水记录")
    @GetMapping("/flows")
    public Result<List<AccountFlow>> getFlows(@RequestParam Long userId) {
        List<AccountFlow> flows = accountFlowMapper.selectList(
            new LambdaQueryWrapper<AccountFlow>()
                .eq(AccountFlow::getUserId, userId)
                .orderByDesc(AccountFlow::getCreateTime)
                .last("LIMIT 50")
        );
        return Result.success(flows);
    }
}
