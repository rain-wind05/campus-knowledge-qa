# 校园知识库问答系统

基于 Java Spring Boot 3 + Vue 3 的本地检索式校园问答系统。用户在页面输入问题，系统从预置知识库中检索最相关的条目并返回原文答案。**不依赖大模型、不联网、不产生调用费用。**

## 功能

- 自然语言提问，返回按相关度排序的答案卡片
- 5 个分类（选课 / 学籍 / 宿舍 / 图书馆 / 校园生活）共 30 条预置知识
- 分类快捷筛选、示例问题一键提问
- 空状态、加载态、错误提示完整

## 技术栈

| 层 | 技术 |
| --- | --- |
| 前端 | Vue 3 + Vite 6（Node 22） |
| 后端 | Spring Boot 3.3.5 + Spring Data JPA（Java 21） |
| 数据库 | MySQL 8.0（测试用 H2 内存库） |
| 检索 | 纯 Java 分词 + 多字段加权评分（无第三方分词依赖） |

## 目录结构

```
campus-kb/
├── backend/    Spring Boot 后端
├── frontend/   Vue 3 前端
└── db/         数据库初始化与回滚脚本
```

## 快速开始

### 前置条件

- JDK 21、Maven 3.10+、Node 22+、MySQL 8.0（已在本机 3306 端口运行）

### 用 IntelliJ IDEA 打开后端

把 `backend/` 作为 Maven 项目导入（File → Open → 选 `backend` 目录）。若出现 `Cannot compile module ... configured for JVM <no JDK>`：

1. `Ctrl+Shift+Alt+S` → **Project Settings → Project**：SDK 选 **21**（本机已注册，路径 `D:\jdk-21_windows-x64_bin\jdk-21.0.12.1`）；Language level 选 **21**。
2. 若 SDK 下拉为空：**Platform Settings → SDKs → + → Add JDK**，选上面的 JDK 21 路径。
3. 点 OK 后，在右侧 Maven 工具窗口点 **Reload All Maven Projects**（`Ctrl+Shift+A` 搜索该命令也可）。`pom.xml` 已显式声明 `maven.compiler.source/target/release=21`，重新导入后模块语言级别会自动变为 21。
4. 如模块仍报错：Project Structure → Modules → `campus-kb-backend` → Dependencies → Module SDK 设为 **Project SDK (21)**。

> 命令行 `mvn test` 始终以 JDK 21 编译，14/14 测试通过；此问题只影响 IDEA 内的模块配置。

### 1. 配置数据库密码（仅需一次）

```bash
cp backend/src/main/resources/application-local.yml.example \
   backend/src/main/resources/application-local.yml
```

编辑 `application-local.yml`，把 `password` 改成你的 MySQL 密码。该文件已被 `.gitignore` 排除，不会入库。

```bash
# 创建数据库（只需执行一次）
mysql -u root -p < db/init.sql
```

> 若不想用本地配置文件，也可通过环境变量注入：`CAMPUS_KB_DB_USER`、`CAMPUS_KB_DB_PASSWORD`、`CAMPUS_KB_DB_URL`。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端运行在 `http://localhost:8080`。首次启动 JPA 自动建表（`ddl-auto=update`）并写入 30 条预置知识（按标题幂等去重，已存在的条目不会重复插入），日志出现 `Started CampusKbApplication` 即成功。

验证：`curl http://localhost:8080/api/health` 应返回 `{"code":0,"data":"ok"}`。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`。Vite 已配置代理，`/api` 请求自动转发到后端 8080 端口。

### 4. 运行测试

```bash
cd backend && mvn test     # 后端单元测试 + 接口测试 + 端到端测试（H2，无需 MySQL）
cd frontend && npm run build  # 前端生产构建
```

> 国内网络从 Maven Central 拉依赖可能很慢。项目自带 `backend/.mvn-settings.xml`（阿里云镜像），可用 `mvn -s .mvn-settings.xml test` 加速首次依赖下载。依赖缓存完成后直接 `mvn test` 即可。

## API 接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/search?limit=5` | 检索知识。Body：`{"query":"宿舍几点关门","category":""}` |
| GET | `/api/categories` | 获取分类列表 |
| GET | `/api/health` | 健康检查 |

响应格式：`{"code":0,"message":"success","data":[...]}`。

## 检索原理

查询经分词（按非字母数字切分 + 中文双字切分 + 停用词过滤）后，对每个知识条目的 title / keywords / question / answer 四个字段做加权匹配：整句命中标题权重最高（+12），单 token 命中标题 +5、关键词 +4、问题 +3、答案 +1。按总分降序返回前 N 条。实现见 `KnowledgeServiceImpl.java`。

## 回滚

```bash
mysql -u root -p campus_kb < db/rollback.sql
```

删除 `knowledge` 表及其全部数据。**仅影响 campus_kb 库**，不动其他数据库。

## 已知限制

- 检索为字面匹配，不理解语义近义（如"就寝时间"无法命中"门禁时间为23:00"，但"关门"可以）
- 无用户认证与管理后台，知识条目由开发者预置，需改代码后重启更新
- 面向校园场景演示，数据为示例性质，非学校官方信息
