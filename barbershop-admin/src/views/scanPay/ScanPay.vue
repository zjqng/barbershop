<template>
  <div class="page-container">
    <h2 class="page-title">扫码收款</h2>

    <el-row :gutter="20">
      <!-- 收款面板 -->
      <el-col :span="12">
        <div class="pay-panel">
          <h3>收款信息</h3>

          <el-form :model="form" label-width="100px" class="pay-form">
            <el-form-item label="收款金额">
              <el-input-number
                v-model="form.amount"
                :precision="2"
                :min="0.01"
                :controls="false"
                size="large"
                style="width: 100%"
                placeholder="请输入金额"
              />
            </el-form-item>

            <el-form-item label="支付方式">
              <el-radio-group v-model="form.payWay">
                <el-radio label="WECHAT">微信支付</el-radio>
                <el-radio label="ZHIFUBAO">支付宝</el-radio>
                <el-radio label="CASH">现金</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="可选" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" size="large" style="width: 100%" @click="handlePay" :loading="loading">
                确认收款 ¥{{ form.amount || 0 }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="pay-tips">
            <p>1. 输入应收金额，选择支付方式</p>
            <p>2. 用扫码枪扫描顾客付款码</p>
            <p>3. 确认收款完成交易</p>
          </div>
        </div>
      </el-col>

      <!-- 收款记录 -->
      <el-col :span="12">
        <div class="records-panel">
          <h3>收款记录</h3>

          <el-table :data="records" max-height="500" size="small">
            <el-table-column prop="tradeNo" label="流水号" width="180" />
            <el-table-column label="金额" width="100">
              <template #default="{ row }">
                <span class="money">¥{{ row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="方式" width="80">
              <template #default="{ row }">
                {{ getPayWayText(row.payWay) }}
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="160" />
          </el-table>

          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.limit"
            :total="pagination.total"
            :page-sizes="[10, 20]"
            layout="total, prev, pager, next"
            style="margin-top: 15px; justify-content: flex-end"
            @change="fetchRecords"
          />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { scanPay, getPayRecords } from '@/api/scanPay'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const records = ref([])
const pagination = reactive({ page: 1, limit: 10, total: 0 })
const form = reactive({ amount: null, payWay: 'WECHAT', remark: '' })

const payWayMap = { WECHAT: '微信', ZHIFUBAO: '支付宝', CASH: '现金' }
const getPayWayText = (way) => payWayMap[way] || way

const fetchRecords = async () => {
  try {
    const res = await getPayRecords({ page: pagination.page, limit: pagination.limit })
    records.value = res.records
    pagination.total = res.total
  } catch (e) { console.error(e) }
}

const handlePay = async () => {
  if (!form.amount || form.amount <= 0) {
    ElMessage.warning('请输入正确的金额')
    return
  }

  loading.value = true
  try {
    await scanPay(form)
    ElMessage.success('收款成功')
    form.amount = null
    form.remark = ''
    fetchRecords()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 监听扫码枪输入 (扫码枪会快速输入一串数字)
let scanCode = ''
let scanTimer = null

document.addEventListener('keypress', (e) => {
  if (e.key === 'Enter') {
    if (scanCode.length >= 10) {
      form.payWay = 'WECHAT' // 假设扫码枪扫的是微信
      ElMessage.success(`扫码成功: ${scanCode}`)
    }
    scanCode = ''
  } else {
    scanCode += e.key
    clearTimeout(scanTimer)
    scanTimer = setTimeout(() => { scanCode = '' }, 100)
  }
})

onMounted(fetchRecords)
</script>

<style scoped lang="scss">
.pay-panel, .records-panel {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

  h3 {
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
  }
}

.pay-form {
  .money-input {
    font-size: 28px;
    font-weight: bold;
  }
}

.pay-tips {
  margin-top: 30px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 13px;
  color: #666;
  line-height: 2;
}

.money {
  color: #f56c6c;
  font-weight: bold;
}
</style>
