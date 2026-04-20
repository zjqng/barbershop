<template>
  <div class="page-container">
    <h2 class="page-title">会员管理</h2>

    <!-- 搜索 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="姓名/手机号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-container">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="性别" width="80">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column label="会员等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.memberLevel === 3" type="warning">金卡</el-tag>
            <el-tag v-else-if="row.memberLevel === 2" type="info">银卡</el-tag>
            <el-tag v-else type="info">普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="会员卡" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.cardNo" type="success" size="small">{{ row.cardNo }}</el-tag>
            <el-tag v-else type="info" size="small">无卡</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="100">
          <template #default="{ row }">
            <span style="color: #409EFF; font-weight: bold;" v-if="row.cardBalance">
              ¥{{ row.cardBalance }}
            </span>
            <span style="color: #999;" v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalRecharge" label="累计充值" width="120">
          <template #default="{ row }">¥{{ row.totalRecharge }}</template>
        </el-table-column>
        <el-table-column prop="totalConsume" label="累计消费" width="120">
          <template #default="{ row }">¥{{ row.totalConsume }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" @click="openRecharge(row)">充值</el-button>
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.limit"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="showDetail" title="会员详情" width="600px">
      <el-descriptions :column="2" border v-if="detailData">
        <el-descriptions-item label="昵称">{{ detailData.nickname }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detailData.phone || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="会员等级">
          {{ detailData.memberLevel === 3 ? '金卡' : detailData.memberLevel === 2 ? '银卡' : '普通' }}
        </el-descriptions-item>
        <el-descriptions-item label="会员卡号">
          {{ detailData.cardNo || '无卡' }}
        </el-descriptions-item>
        <el-descriptions-item label="卡余额">
          {{ detailData.cardBalance ? '¥' + detailData.cardBalance : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="累计充值">¥{{ detailData.totalRecharge || 0 }}</el-descriptions-item>
        <el-descriptions-item label="累计消费">¥{{ detailData.totalConsume || 0 }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ detailData.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
        <el-descriptions-item label="注册时间" :span="2">{{ detailData.createTime }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>账户流水</el-divider>
      <el-table :data="flowList" size="small" max-height="300">
        <el-table-column prop="flowType" label="类型" width="100">
          <template #default="{ row }">
            {{ row.flowType === 'RECHARGE' ? '充值' : row.flowType === 'CONSUME' ? '消费' : row.flowType === 'REFUND' ? '退款' : row.flowType }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            <span :class="row.amount > 0 ? 'money-text' : ''">
              {{ row.amount > 0 ? '+' : '' }}{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="余额" width="120" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="时间" width="160" />
      </el-table>
    </el-dialog>

    <!-- 充值弹窗 -->
    <el-dialog v-model="showRecharge" title="会员充值" width="500px">
      <div v-if="rechargeMember" style="margin-bottom: 20px; padding: 15px; background: #f5f7fa; border-radius: 8px;">
        <p><strong>会员：</strong>{{ rechargeMember.nickname }}</p>
        <p><strong>手机：</strong>{{ rechargeMember.phone || '未绑定' }}</p>
        <p v-if="memberCards.length > 0">
          <strong>卡号：</strong>{{ memberCards[0].cardNo }}&nbsp;&nbsp;
          <strong>余额：</strong><span style="color: #409EFF; font-weight: bold;">¥{{ memberCards[0].balance }}</span>
        </p>
      </div>

      <!-- 无会员卡提示 -->
      <el-alert
        v-if="memberCards.length === 0"
        title="该会员尚未办理会员卡"
        type="warning"
        description="请让会员在小程序中先办理会员卡后再进行充值。"
        :closable="false"
        style="margin-bottom: 20px;"
      />

      <el-form label-width="100px" :disabled="memberCards.length === 0">
        <el-form-item label="选择充值规则">
          <el-radio-group v-model="selectedRuleId" @change="useCustom = false">
            <el-radio
              v-for="rule in rechargeRules"
              :key="rule.id"
              :label="rule.id"
              border
              style="margin-bottom: 10px; margin-right: 10px;"
            >
              <span style="font-size: 18px; font-weight: bold;">¥{{ rule.rechargeAmount }}</span>
              <span style="font-size: 12px; color: #f56c6c;" v-if="rule.giveAmount > 0">（赠¥{{ rule.giveAmount }}）</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="自定义金额">
          <el-input
            v-model="customAmount"
            placeholder="输入充值金额"
            style="width: 200px;"
            @focus="selectedRuleId = null; useCustom = true"
          >
            <template #prepend>¥</template>
          </el-input>
        </el-form-item>

        <el-form-item label="实到金额">
          <div style="font-size: 24px; color: #409EFF; font-weight: bold; line-height: 1;">
            ¥{{ actualAmount.toFixed(2) }}
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button
          v-if="memberCards.length > 0"
          type="primary"
          :loading="rechargeLoading"
          @click="handleRecharge"
        >
          确认充值
        </el-button>
        <el-button v-else type="info" disabled>
          暂无可用会员卡
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getMemberList, changeMemberStatus, getMemberCards, getMemberFlows } from '@/api/member'
import { getRechargeRules, memberRecharge, memberRechargeCustom } from '@/api/recharge'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ keyword: '' })
const pagination = reactive({ page: 1, limit: 10, total: 0 })

// 详情
const showDetail = ref(false)
const detailData = ref(null)
const flowList = ref([])

// 充值
const showRecharge = ref(false)
const rechargeMember = ref(null)
const memberCards = ref([])
const rechargeRules = ref([])
const selectedRuleId = ref(null)
const rechargeLoading = ref(false)
const selectedCardId = ref(null)
const customAmount = ref('')
const useCustom = ref(false)

const selectedRule = computed(() => {
  return rechargeRules.value.find(r => r.id === selectedRuleId.value)
})

const actualAmount = computed(() => {
  if (useCustom.value && customAmount.value) {
    return Number(customAmount.value)
  }
  if (selectedRule.value) {
    return Number(selectedRule.value.rechargeAmount) + Number(selectedRule.value.giveAmount)
  }
  return 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMemberList({
      page: pagination.page,
      limit: pagination.limit,
      keyword: searchForm.keyword || undefined
    })
    tableData.value = res.records
    pagination.total = res.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

const openDetail = async (row) => {
  detailData.value = row
  showDetail.value = true
  try {
    const flows = await getMemberFlows(row.id)
    flowList.value = flows || []
  } catch (e) {
    console.error(e)
    flowList.value = []
  }
}

const openRecharge = async (row) => {
  rechargeMember.value = row
  showRecharge.value = true
  selectedRuleId.value = null
  selectedCardId.value = null
  customAmount.value = ''
  useCustom.value = false

  // 先查该用户的会员卡
  try {
    const cards = await getMemberCards(row.id)
    memberCards.value = cards || []
    if (cards && cards.length > 0) {
      selectedCardId.value = cards[0].id
    }
  } catch (e) {
    console.error(e)
    memberCards.value = []
  }

  // 加载充值规则
  try {
    const rules = await getRechargeRules()
    rechargeRules.value = rules
    if (rules.length > 0) {
      selectedRuleId.value = rules[0].id
    }
  } catch (e) {
    console.error(e)
  }
}

const handleRecharge = async () => {
  if (!selectedCardId.value) {
    ElMessage.warning('该会员尚未办理会员卡，无法充值')
    return
  }
  if (!selectedRuleId.value && !useCustom.value) {
    ElMessage.warning('请选择充值规则或输入自定义金额')
    return
  }
  if (useCustom.value && (!customAmount.value || Number(customAmount.value) <= 0)) {
    ElMessage.warning('请输入有效的充值金额')
    return
  }

  const amountText = `¥${actualAmount.value.toFixed(2)}`
  try {
    await ElMessageBox.confirm(
      `确认给 ${rechargeMember.value.nickname} 充值 ${amountText} 吗？`,
      '确认充值'
    )
  } catch {
    return
  }

  rechargeLoading.value = true
  try {
    if (useCustom.value) {
      await memberRechargeCustom({
        userId: rechargeMember.value.id,
        cardId: selectedCardId.value,
        amount: Number(customAmount.value)
      })
    } else {
      await memberRecharge({
        userId: rechargeMember.value.id,
        cardId: selectedCardId.value,
        ruleId: selectedRuleId.value
      })
    }
    ElMessage.success('充值成功')
    showRecharge.value = false
    fetchData()
  } catch (e) {
    console.error(e)
  } finally {
    rechargeLoading.value = false
  }
}

const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}该会员吗?`, '提示')
    await changeMemberStatus(row.id, row.status === 1 ? 0 : 1)
    ElMessage.success('操作成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(fetchData)
</script>

<style scoped>
.money-text {
  color: #f56c6c;
  font-weight: bold;
}
</style>
