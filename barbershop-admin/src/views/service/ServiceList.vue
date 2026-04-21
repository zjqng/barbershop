<template>
  <div class="page-container">
    <h2 class="page-title">服务项目管理</h2>

    <div class="search-form">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleAdd">新增服务</el-button>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="服务名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <el-table :data="tableData" v-loading="loading" row-key="id">
        <el-table-column width="60" align="center">
          <template #default>
            <el-icon class="drag-handle" style="cursor: move; color: #999;"><Rank /></el-icon>
          </template>
        </el-table-column>
        <el-table-column label="序号" width="60" align="center">
          <template #default="{ $index }">{{ $index + 1 }}</template>
        </el-table-column>
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <div v-if="row.coverImg" class="cover-img">
              <el-image :src="row.coverImg" style="width: 50px; height: 50px" :preview-src-list="[row.coverImg]" fit="cover" />
            </div>
            <div v-else class="cover-default" :style="{ background: getAvatarColor(row.name) }">
              {{ row.name?.charAt(0) || '?' }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="服务名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="80">
          <template #default="{ row }">{{ row.duration }}分钟</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggle(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="drag-tip">
        <el-icon><InfoFilled /></el-icon>
        拖动左侧图标可调整服务显示顺序
      </div>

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

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑服务' : '新增服务'" width="550px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="服务封面">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :before-upload="beforeImageUpload"
            :http-request="handleImageUpload"
          >
            <img v-if="form.coverImg" :src="form.coverImg" class="avatar" />
            <div v-else class="avatar-placeholder" :style="{ background: getAvatarColor(form.name) }">
              {{ form.name?.charAt(0) || '?' }}
            </div>
          </el-upload>
          <div style="color: #999; font-size: 12px; margin-top: 5px;">建议尺寸 400x400，支持 JPG/PNG，最大 5MB</div>
        </el-form-item>
        <el-form-item label="服务名称">
          <el-input v-model="form.name" placeholder="请输入服务名称" />
        </el-form-item>
        <el-form-item label="服务描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入服务描述" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="服务时长">
          <el-input-number v-model="form.duration" :min="5" :step="5" />
          <span style="margin-left: 10px; color: #999;">分钟</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getServiceList, saveService, changeServiceStatus } from '@/api/service'
import { uploadImage } from '@/api/upload'
import { ElMessage } from 'element-plus'
import { Rank, InfoFilled } from '@element-plus/icons-vue'
import Sortable from 'sortablejs'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ keyword: '' })
const pagination = reactive({ page: 1, limit: 10, total: 0 })
const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', description: '', price: 0, duration: 30, coverImg: '', status: 1 })

const getAvatarColor = (name) => {
  if (!name) return 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  const colors = [
    ['#667eea', '#764ba2'],
    ['#f093fb', '#f5576c'],
    ['#4facfe', '#00f2fe'],
    ['#43e97b', '#38f9d7'],
    ['#fa709a', '#fee140'],
    ['#a8edea', '#fed6e3'],
  ]
  const index = name.charCodeAt(0) % colors.length
  return `linear-gradient(135deg, ${colors[index][0]} 0%, ${colors[index][1]} 100%)`
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getServiceList({ page: pagination.page, limit: pagination.limit, keyword: searchForm.keyword || undefined })
    tableData.value = res.records
    pagination.total = res.total
    // 延迟初始化拖拽
    setTimeout(initDrag, 100)
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

// 初始化拖拽
const initDrag = () => {
  const table = document.querySelector('.el-table__body-wrapper tbody')
  if (!table) return

  Sortable.create(table, {
    handle: '.drag-handle',
    animation: 150,
    ghostClass: 'sortable-ghost',
    onEnd: async ({ oldIndex, newIndex }) => {
      if (oldIndex === newIndex) return

      const list = [...tableData.value]
      const [removed] = list.splice(oldIndex, 1)
      list.splice(newIndex, 0, removed)
      tableData.value = list

      // 更新排序
      try {
        for (let i = 0; i < list.length; i++) {
          await saveService({ id: list[i].id, sortOrder: i + 1 })
        }
        ElMessage.success('排序已保存')
      } catch (e) {
        console.error(e)
        fetchData()
      }
    }
  })
}

const handleSearch = () => { pagination.page = 1; fetchData() }
const handleAdd = () => { Object.assign(form, { id: null, name: '', description: '', price: 0, duration: 30, coverImg: '', status: 1 }); dialogVisible.value = true }
const handleEdit = (row) => { Object.assign(form, { ...row }); dialogVisible.value = true }

const handleSave = async () => {
  await saveService(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  fetchData()
}

const handleToggle = async (row) => {
  await changeServiceStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('操作成功')
  fetchData()
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleImageUpload = async (options) => {
  try {
    const url = await uploadImage(options.file)
    form.coverImg = url
    ElMessage.success('上传成功')
  } catch (e) {
    console.error(e)
  }
}

onMounted(fetchData)
</script>

<style scoped>
.cover-img {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  overflow: hidden;
}

.cover-default {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  font-weight: bold;
}

.drag-handle {
  font-size: 18px;
  cursor: move;
}

.drag-tip {
  margin-top: 12px;
  font-size: 13px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 6px;
}

.avatar-uploader {
  width: 100px;
  height: 100px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.2s;
}

.avatar-uploader:hover {
  border-color: rgb(34, 137, 248);
}

.avatar {
  width: 100px;
  height: 100px;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 36px;
  font-weight: bold;
}

:deep(.sortable-ghost) {
  background: #e6f7ff !important;
  opacity: 0.8;
}
</style>
