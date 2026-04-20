<template>
  <div class="page-container">
    <h2 class="page-title">员工管理</h2>

    <div class="search-form">
      <el-form :inline="true">
        <el-form-item>
          <el-button type="primary" @click="handleAdd">新增员工</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-container">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column label="头像" width="80">
          <template #default="{ row }">
            <el-avatar v-if="row.avatarUrl" :src="row.avatarUrl" :size="40" />
            <el-avatar v-else :size="40">{{ row.name?.charAt(0) || '?' }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="jobNo" label="工号" width="100" />
        <el-table-column prop="position" label="职位" width="100" />
        <el-table-column label="技术等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.skillLevel === 3" type="warning">高级</el-tag>
            <el-tag v-else-if="row.skillLevel === 2" type="info">中级</el-tag>
            <el-tag v-else type="success">初级</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="入职时间" width="180" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.limit"
        :total="pagination.total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
        @change="fetchData"
      />
    </div>

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑员工' : '新增员工'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="选择头像">
          <div class="avatar-section">
            <!-- 默认头像选择 -->
            <div class="avatar-label">默认头像</div>
            <div class="avatar-grid">
              <div
                v-for="(avatar, index) in defaultAvatars"
                :key="index"
                class="avatar-option"
                :class="{ active: form.avatarUrl === avatar }"
                @click="form.avatarUrl = avatar"
              >
                <img :src="avatar" />
                <div v-if="form.avatarUrl === avatar" class="avatar-check">
                  <el-icon><Check /></el-icon>
                </div>
              </div>
            </div>
            <!-- 自定义上传 -->
            <div class="avatar-label" style="margin-top: 16px;">自定义上传</div>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :before-upload="beforeImageUpload"
              :http-request="handleImageUpload"
            >
              <img v-if="form.avatarUrl && !isDefaultAvatar(form.avatarUrl)" :src="form.avatarUrl" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="工号"><el-input v-model="form.jobNo" /></el-form-item>
        <el-form-item label="职位">
          <el-select v-model="form.position">
            <el-option label="理发师" value="理发师" />
            <el-option label="店长" value="店长" />
            <el-option label="助理" value="助理" />
          </el-select>
        </el-form-item>
        <el-form-item label="技术等级">
          <el-select v-model="form.skillLevel">
            <el-option label="初级" :value="1" />
            <el-option label="中级" :value="2" />
            <el-option label="高级" :value="3" />
          </el-select>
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
import { getStaffList, saveStaff } from '@/api/staff'
import { uploadImage } from '@/api/upload'
import { ElMessage } from 'element-plus'
import { Check, Plus } from '@element-plus/icons-vue'

// 默认卡通头像
const defaultAvatars = [
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Felix',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Luna',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Max',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Mia',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Jack',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Sophie',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Charlie',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=Emma',
]

// 判断是否是默认头像
const isDefaultAvatar = (url) => {
  return url && url.includes('dicebear.com')
}

const loading = ref(false)
const tableData = ref([])
const pagination = reactive({ page: 1, limit: 10, total: 0 })
const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', phone: '', jobNo: '', position: '理发师', skillLevel: 1, status: 1, avatarUrl: '' })

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getStaffList({ page: pagination.page, limit: pagination.limit })
    tableData.value = res.records
    pagination.total = res.total
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const handleAdd = () => {
  Object.assign(form, { id: null, name: '', phone: '', jobNo: '', position: '理发师', skillLevel: 1, status: 1, avatarUrl: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleSave = async () => {
  await saveStaff(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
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
    form.avatarUrl = url
    ElMessage.success('上传成功')
  } catch (e) {
    console.error(e)
  }
}

onMounted(fetchData)
</script>

<style scoped>
.avatar-section {
  width: 100%;
}

.avatar-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.avatar-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.avatar-option {
  position: relative;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  border: 3px solid #e0e0e0;
  cursor: pointer;
  transition: all 0.2s;
  overflow: hidden;
}

.avatar-option:hover {
  border-color: #409EFF;
  transform: scale(1.05);
}

.avatar-option.active {
  border-color: #409EFF;
}

.avatar-option img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-check {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 20px;
  background: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
}

.avatar-uploader {
  width: 80px;
  height: 80px;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.2s;
}

.avatar-uploader:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 24px;
  color: #8c939d;
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
}
</style>
