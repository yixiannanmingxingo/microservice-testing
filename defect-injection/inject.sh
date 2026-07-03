#!/bin/bash
# ============================================
# defect-injection/inject.sh
# 注入 API 破坏性变更 → 切换 Git 分支
# ============================================

SERVICE_DIR="../services/user-service"

case "$1" in
  list)
    echo "===== 实验一：API 破坏性变更（B1-B10）====="
    echo "  B1   字段删除          — 删除 User.address 字段"
    echo "  B2   字段重命名        — address → shippingAddr"
    echo "  B3   类型变更          — zipCode String → Integer"
    echo "  B4   必填字段新增      — 新增 email 字段 @NotNull"
    echo "  B5   响应结构重构      — 外层增加 {user: {...}} 包装"
    echo "  B6   枚举值变更        — UserStatus 删除 PENDING"
    echo "  B7   状态码变更        — 200 → 201 Created"
    echo "  B8   Content-Type 变更 — application/json → vnd.api+json"
    echo "  B9   URL 路径变更      — /api/users → /api/v2/users"
    echo "  B10  响应格式包裹      — 单对象 → {data: {...}}"
    echo ""
    echo "===== 实验二：种子缺陷（D1-D50）====="
    echo "  30 个业务逻辑/并发/边界/异常处理缺陷分布在 Git 分支 defect-D01 至 defect-D50"
    echo "  详见 defects.json"
    ;;
  apply)
    BRANCH="defect-$2"
    cd "$SERVICE_DIR"
    if git rev-parse --verify "$BRANCH" >/dev/null 2>&1; then
        git checkout "$BRANCH"
        echo "已注入 $2 — 当前分支: $BRANCH"
    else
        echo "错误：分支 $BRANCH 不存在。可用 git branch -a 查看所有分支。"
        exit 1
    fi
    ;;
  apply-patch)
    PATCH_FILE="branches/$2.patch"
    if [ -f "$PATCH_FILE" ]; then
        cd "$SERVICE_DIR"
        git apply "../$PATCH_FILE"
        echo "已应用补丁: $PATCH_FILE"
    else
        echo "错误: $PATCH_FILE 不存在"
        exit 1
    fi
    ;;
  restore)
    cd "$SERVICE_DIR"
    git checkout main
    echo "已恢复到基线版本 (main)"
    ;;
  *)
    echo "用法:"
    echo "  $0 list                  列出所有可用缺陷"
    echo "  $0 apply <B1-B10|D01-D50> 通过 Git 分支切换注入缺陷"
    echo "  $0 restore               恢复到基线版本"
    ;;
esac
