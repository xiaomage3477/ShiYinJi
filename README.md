# 拾音记

智能语音转文字、AI摘要分析系统。基于 Vue2 + Spring Boot + MySQL 开发。

## 功能特性

- 用户登录/注册
- 控制台概览（统计卡片 + 近期录音）
- 录音文件管理（上传、标记重要、移动文件夹、删除/恢复）
- 网页实时录音
- 语音转文字（支持说话人识别、时间戳）
- AI智能分析（全文摘要、发言总结、问答回顾、思维导图）
- 自定义文件夹分类管理
- 大模型配置（支持在线模型和本地离线模型）
- 语音转文字模型和文本提取模型分别配置

## 技术栈

| 层 | 技术 |
|---|------|
| 前端 | Vue2 + Vue Router + Vuex + Element UI + ECharts |
| 后端 | Spring Boot 2.7 + Spring Security + JWT + MyBatis-Plus |
| 数据库 | MySQL 8.0 |

## 项目结构

```
语音转文字/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml                       # Maven 配置
│   ├── sql/init.sql                  # 数据库初始化脚本
│   └── src/main/java/com/voiceassistant/
│       ├── VoiceAssistantApplication.java
│       ├── config/                   # 配置类（安全、JWT、跨域、MyBatis）
│       ├── controller/               # REST 接口
│       ├── dto/                      # 数据传输对象
│       ├── entity/                   # 数据库实体
│       ├── mapper/                   # MyBatis Mapper
│       ├── service/                  # 业务逻辑
│       │   └── impl/                 # 服务实现
│       └── util/                     # 工具类
├── frontend/                         # Vue2 前端
│   ├── package.json
│   ├── vue.config.js
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/index.js
│       ├── store/index.js
│       ├── api/                      # 接口请求
│       ├── views/                    # 页面组件
│       ├── components/               # 公共组件
│       ├── utils/                    # 工具函数
│       └── assets/css/main.css
└── README.md
```

## 快速开始

### 1. 数据库初始化

```sql
-- 执行 backend/sql/init.sql 创建数据库和表
mysql -u root -p < backend/sql/init.sql
```

默认管理员账号: `admin` / `admin123`

### 2. 启动后端

```bash
cd backend
# 修改 application.yml 中的数据库连接信息
mvn spring-boot:run
```

后端运行在 http://localhost:8080/api

### 3. 启动前端

```bash
cd frontend
npm install
npm run serve
```

前端运行在 http://localhost:3000

### 4. 配置大模型

登录后进入「模型配置」页面，配置以下两类模型:

- **语音转文字模型 (STT)**: 如 OpenAI Whisper，用于将录音转为文字
- **文本提取模型 (LLM)**: 如 GPT-4，用于生成摘要、总结、思维导图

支持的提供商:
- OpenAI (在线)
- Azure OpenAI (在线)
- 阿里云 (在线)
- 本地离线模型
- 自定义 API

配置好并设为默认后，上传录音时会自动调用对应模型进行处理。未配置模型时，系统使用内置的演示数据。

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/auth/login | POST | 用户登录 |
| /api/auth/register | POST | 用户注册 |
| /api/auth/info | GET | 获取当前用户信息 |
| /api/recording/upload | POST | 上传录音 |
| /api/recording/list | GET | 录音列表 |
| /api/recording/{id} | GET | 录音详情 |
| /api/recording/{id} | DELETE | 删除录音 |
| /api/recording/{id}/restore | PUT | 恢复录音 |
| /api/recording/{id}/important | PUT | 切换重要标记 |
| /api/recording/{id}/move | PUT | 移动到文件夹 |
| /api/folder/list | GET | 文件夹列表 |
| /api/folder | POST | 创建文件夹 |
| /api/folder/{id} | PUT | 更新文件夹 |
| /api/folder/{id} | DELETE | 删除文件夹 |
| /api/model-config/list | GET | 模型配置列表 |
| /api/model-config | POST | 创建模型配置 |
| /api/model-config/{id} | PUT | 更新模型配置 |
| /api/model-config/{id} | DELETE | 删除模型配置 |

## 备注

- 录音文件存储在 backend/uploads/ 目录下
- 未配置大模型时，系统会使用内置演示数据展示功能效果
- 前端开发服务器已配置代理，自动将 /api 请求转发到后端
