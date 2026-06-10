<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="title">理发店管理系统</h2>
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            style="width: 100%"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="footer-links">
        <span class="tips">默认账号: admin / 123456</span>
        <el-button link type="primary" @click="showChangePwd = true">修改密码</el-button>
      </div>
    </div>

    <div class="icp-record">
      <a href="https://beian.miit.gov.cn/" target="_blank">黔ICP备2026008921号</a>
    </div>
    <el-dialog v-model="showChangePwd" title="修改密码" width="400px" append-to-body>
      <el-form ref="changePwdRef" :model="changePwdForm" :rules="changePwdRules" label-width="80px">
        <el-form-item label="旧密码" prop="oldPwd">
          <el-input v-model="changePwdForm.oldPwd" type="password" show-password placeholder="请输入旧密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPwd">
          <el-input v-model="changePwdForm.newPwd" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPwd">
          <el-input v-model="changePwdForm.confirmPwd" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showChangePwd = false">取消</el-button>
        <el-button type="primary" :loading="changeLoading" @click="handleChangePwd">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: '123456'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 修改密码
const showChangePwd = ref(false)
const changeLoading = ref(false)
const changePwdRef = ref()
const changePwdForm = reactive({
  oldPwd: '',
  newPwd: '',
  confirmPwd: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== changePwdForm.newPwd) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const changePwdRules = {
  oldPwd: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPwd: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPwd: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const handleChangePwd = async () => {
  const valid = await changePwdRef.value.validate().catch(() => false)
  if (!valid) return

  changeLoading.value = true
  try {
    await request({
      url: '/admin/password',
      method: 'put',
      params: {
        oldPwd: changePwdForm.oldPwd,
        newPwd: changePwdForm.newPwd
      }
    })
    ElMessage.success('密码修改成功')
    showChangePwd.value = false
    changePwdForm.oldPwd = ''
    changePwdForm.newPwd = ''
    changePwdForm.confirmPwd = ''
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    changeLoading.value = false
  }
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  /* 确保定位的子元素相对容器计算 */
  position: relative; 
}

.login-box {
  width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
}

.login-form {
  margin-top: 20px;
}

.footer-links {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.tips {
  color: #999;
  font-size: 12px;
}

/* === 新增：ICP备案号的 CSS 样式 === */
.icp-record {
  position: absolute;
  bottom: 2vh; /* 距离底部距离 */
  width: 100%;
  text-align: center;
  
  a {
    color: rgba(255, 255, 255, 0.6); /* 半透明白色，融合背景 */
    font-size: 14px;
    text-decoration: none; /* 去掉下划线 */
    transition: color 0.3s; /* 添加平滑过渡动画 */
    
    &:hover {
      color: rgba(255, 255, 255, 1); /* 鼠标放上去变纯白 */
    }
  }
}
</style>