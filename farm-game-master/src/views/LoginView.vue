<template>
  <div class="flex h-screen items-center justify-center" style="background: url('./start.png') center/cover no-repeat">
    <el-card class="w-96 shadow-2xl rounded-[2rem] overflow-hidden bg-white/30 backdrop-blur-lg border border-white/20">
      <h2 class="text-xl font-bold mb-4 text-center">欢迎来到Vue农场</h2>
      <div class="flex justify-center mb-4">
        <el-radio-group v-model="mode" size="small">
          <el-radio-button label="login">登录</el-radio-button>
          <el-radio-button label="register">注册</el-radio-button>
        </el-radio-group>
      </div>
      <el-form :model="form" ref="formRef" label-width="80px" status-icon>
        <el-form-item label="用户名" prop="username" :rules="[{ required: true, message: '请输入用户名', trigger: 'blur' }]">
          <el-input v-model="form.username" placeholder="请输入用户名"></el-input>
        </el-form-item>

        <el-form-item label="密码" prop="password" :rules="[{ required: true, message: '请输入密码', trigger: 'blur' }]">
          <el-input v-model="form.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>

      </el-form>
      <el-form-item>
        <el-checkbox v-model="rememberMe">记住用户名</el-checkbox>
      </el-form-item>
      <el-form-item>
        <el-button type="success" class="w-full items-center" @click="handleSubmit">
          {{ mode === 'login' ? '登录' : '注册' }}
        </el-button>
      </el-form-item>
      <el-form-item>
        <el-button type="warning" class="w-full items-center" @click="switchMode">
          切换到{{ mode === 'login' ? '注册' : '登录' }}
        </el-button>
      </el-form-item>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useGameStore } from "@/stores/game";
import { ElMessage } from "element-plus";
import { saveManager } from "@/stores/saveManager.js";
import config from "@/config/index.js";
import { initDebug } from '@/game/debug'

const router = useRouter();
const game = useGameStore();
const formRef = ref(null);

const form = ref({
  username: "",
  password: ""
});

const rememberMe = ref(false);
const mode = ref("login");

// 页面加载时，从 localStorage 读取
onMounted(() => {
  const rememberedUser = localStorage.getItem("farmRememberedUser");
  if (rememberedUser) {
    form.value.username = rememberedUser;
    rememberMe.value = true;
  }
});

const switchMode = () => {
  mode.value = mode.value === "login" ? "register" : "login";
};

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return;

    try {
      const endpoint = mode.value === "login" ? "auth/login" : "auth/register";
      const res = await fetch(config.apiUrl + endpoint, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(form.value),
      });

      const data = await res.json();

      if (data.success) {
        ElMessage.success(mode.value === "login" ? "登录成功" : "注册成功");

        if (rememberMe.value) {
          localStorage.setItem("farmRememberedUser", form.value.username);
        } else {
          localStorage.removeItem("farmRememberedUser");
        }

        if (data.token) {
          game.login(form.value.username, data.token);
          await saveManager.load();
          initDebug();
          router.push("/farm");
        }
      } else {
        ElMessage.error(data.message || (mode.value === "login" ? "登录失败" : "注册失败"));
      }
    } catch (e) {
      ElMessage.error("服务器错误");
    }
  });
};
</script>
