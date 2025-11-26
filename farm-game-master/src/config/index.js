// src/config/index.js

// 开发环境配置
const devConfig = {
  // Spring Boot 默认端口 8080
  apiUrl: 'http://localhost:8080/api/',
  email:"xxxx@xxx.com"
};

// 生产环境配置
const prodConfig = {
  // 部署时可将后端反向代理到同域 /api/
  apiUrl: '/api/',
  email:"xxxx@xxx.com"
};

// 根据环境变量选择配置
const config = process.env.NODE_ENV === 'production' ? prodConfig : devConfig;

export default config;