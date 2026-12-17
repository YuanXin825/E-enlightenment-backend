## 家长账号配置

通过 `PARENT_EMAIL`、`PARENT_PASSWORD` 和可选的 `PARENT_DISPLAY_NAME` 环境变量初始化家长账号；请勿将真实密码写入代码或文档。

## 项目结构

```
src/main/java/com/zlw/eenlightenmentbackend/
├── EEnlightenmentBackendApplication.java
├── common/                      # 跨业务复用的公共能力
│   └── controller/
└── modules/
    ├── auth/                    # 家长账号认证与安全配置
    │   ├── config/
    │   ├── controller/
    │   ├── repository/
    │   ├── service/
    │   └── model/entity/
    └── course/                  # 课程、学科与视频资源
        ├── controller/
        ├── repository/           # Spring Data JPA 持久层
        ├── service/
        └── model/
            ├── dto/              # 写入请求
            ├── entity/           # JPA 实体
            ├── enums/
            └── vo/               # API 响应
```

### 添加新模块

按 `controller → service → repository → model(entity/dto/qo/vo)` 分层。项目使用 Spring Data JPA，持久层采用 `repository` 命名；若后续引入 MyBatis，可按实际技术选用 `mapper`。

## Git 提交规范

提交信息格式：`<type>(<scope>): <subject>`

| type | 说明 |
|------|------|
| feat | 新功能 |
| fix | 修复 Bug |
| docs | 文档变更 |
| style | 代码格式（不影响逻辑） |
| refactor | 重构（非新功能、非修复） |
| perf | 性能优化 |
| test | 测试相关 |
| chore | 构建/工具变更 |

示例：`feat(user): 新增用户头像上传接口`

详细开发规范请参阅 [开发规范](./开发规范.md)
