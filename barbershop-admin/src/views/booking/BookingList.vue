<template>
  <div class="page-container">
    <h2 class="page-title">预约管理</h2>

    <!-- 搜索 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="searchForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" />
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
        <el-table-column prop="orderNo" label="预约单号" width="180" />
        <el-table-column label="用户" width="150">
          <template #default="{ row }">
            <div>{{ row.userNickname || '-' }}</div>
            <div style="color: #999; font-size: 12px;">{{ row.userPhone || '无手机号' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="服务" min-width="140">
          <template #default="{ row }">{{ row.serviceName || '-' }}</template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ row.servicePrice || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bookDate" label="预约日期" width="120" />
        <el-table-column prop="bookTime" label="预约时间" width="100">
          <template #default="{ row }">{{ row.bookTime }} - {{ row.bookEndTime }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-button link type="primary" @click="handleConfirm(row)">确认</el-button>
              <el-button link type="danger" @click="handleCancel(row)">取消</el-button>
            </template>
            <template v-else-if="row.status === 2">
              <el-button link type="success" @click="handleComplete(row)">完成</el-button>
              <el-button link type="danger" @click="handleCancel(row)">取消</el-button>
            </template>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getBookingList, confirmBooking, completeBooking, cancelBooking } from '@/api/booking'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ status: null, dateRange: null })
const pagination = reactive({ page: 1, limit: 10, total: 0 })

const statusMap = {
  1: { text: '待确认', type: 'warning' },
  2: { text: '已确认', type: 'primary' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' },
  5: { text: '已过期', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      limit: pagination.limit,
      status: searchForm.status || undefined
    }
    if (searchForm.dateRange?.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    const res = await getBookingList(params)
    tableData.value = res.records
    pagination.total = res.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; fetchData() }
const handleReset = () => { searchForm.status = null; searchForm.dateRange = null; handleSearch() }

const handleConfirm = async (row) => {
  await confirmBooking(row.id)
  ElMessage.success('已确认')
  fetchData()
}

const handleComplete = async (row) => {
  await completeBooking(row.id)
  ElMessage.success('已完成')
  fetchData()
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗?', '提示')
    await cancelBooking(row.id, '管理员取消')
    ElMessage.success('已取消')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

onMounted(fetchData)
</script>
