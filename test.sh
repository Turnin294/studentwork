#!/bin/bash

# 学生实习实践管理系统 - 快速测试脚本

echo "================================"
echo "学生实习实践管理系统 - 快速测试"
echo "================================"
echo ""

# 配置
BASE_URL="http://localhost:8080"
ADMIN_TOKEN=""
TEACHER_TOKEN=""
STUDENT_TOKEN=""
COMPANY_TOKEN=""

# 颜色输出
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试结果统计
PASS_COUNT=0
FAIL_COUNT=0

# 测试函数
test_api() {
    local name=$1
    local method=$2
    local url=$3
    local data=$4
    local token=$5

    echo -n "测试: $name ... "

    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL$url" \
            -H "Authorization: Bearer $token" \
            -H "Content-Type: application/json")
    else
        response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL$url" \
            -H "Authorization: Bearer $token" \
            -H "Content-Type: application/json" \
            -d "$data")
    fi

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    if [ "$http_code" = "200" ]; then
        echo -e "${GREEN}✓ 通过${NC}"
        PASS_COUNT=$((PASS_COUNT + 1))
        return 0
    else
        echo -e "${RED}✗ 失败 (HTTP $http_code)${NC}"
        echo "  响应: $body"
        FAIL_COUNT=$((FAIL_COUNT + 1))
        return 1
    fi
}

# 1. 测试登录
echo "========== 1. 测试登录 =========="
echo ""

# 管理员登录
echo "1.1 管理员登录"
response=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"123456"}')
ADMIN_TOKEN=$(echo $response | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -n "$ADMIN_TOKEN" ]; then
    echo -e "${GREEN}✓ 管理员登录成功${NC}"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo -e "${RED}✗ 管理员登录失败${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi

# 教师登录
echo "1.2 教师登录"
response=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"teacher01","password":"123456"}')
TEACHER_TOKEN=$(echo $response | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -n "$TEACHER_TOKEN" ]; then
    echo -e "${GREEN}✓ 教师登录成功${NC}"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo -e "${RED}✗ 教师登录失败${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi

# 学生登录
echo "1.3 学生登录"
response=$(curl -s -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"2021001","password":"123456"}')
STUDENT_TOKEN=$(echo $response | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -n "$STUDENT_TOKEN" ]; then
    echo -e "${GREEN}✓ 学生登录成功${NC}"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo -e "${RED}✗ 学生登录失败${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi

echo ""

# 2. 测试管理员功能
echo "========== 2. 测试管理员功能 =========="
echo ""

test_api "2.1 获取用户列表" "GET" "/admin/user/page?page=1&size=10" "" "$ADMIN_TOKEN"
test_api "2.2 获取权重配置" "GET" "/admin/config/score-weight" "" "$ADMIN_TOKEN"
test_api "2.3 获取操作日志" "GET" "/admin/log/page?page=1&size=10" "" "$ADMIN_TOKEN"
test_api "2.4 获取仪表盘统计" "GET" "/admin/dashboard/stats" "" "$ADMIN_TOKEN"

echo ""

# 3. 测试权重配置
echo "========== 3. 测试权重配置 =========="
echo ""

test_api "3.1 更新权重配置" "POST" "/admin/config/score-weight" \
    '{"teacherWeight":0.35,"companyWeight":0.35,"summaryWeight":0.30}' \
    "$ADMIN_TOKEN"

test_api "3.2 验证权重配置" "GET" "/admin/config/score-weight" "" "$ADMIN_TOKEN"

echo ""

# 4. 测试教师功能
echo "========== 4. 测试教师功能 =========="
echo ""

test_api "4.1 获取申请列表" "GET" "/teacher/apply/list" "" "$TEACHER_TOKEN"
test_api "4.2 获取周报列表" "GET" "/teacher/report/list?page=1&size=10" "" "$TEACHER_TOKEN"
test_api "4.3 获取仪表盘统计" "GET" "/teacher/apply/dashboard" "" "$TEACHER_TOKEN"

echo ""

# 5. 测试学生功能
echo "========== 5. 测试学生功能 =========="
echo ""

test_api "5.1 获取岗位列表" "GET" "/student/job/list?page=1&size=10" "" "$STUDENT_TOKEN"
test_api "5.2 获取我的申请" "GET" "/student/apply/my" "" "$STUDENT_TOKEN"
test_api "5.3 获取我的周报" "GET" "/student/report/my?page=1&size=10" "" "$STUDENT_TOKEN"
test_api "5.4 获取我的考勤" "GET" "/attendance/my?page=1&size=10" "" "$STUDENT_TOKEN"

echo ""

# 6. 测试高德地图API
echo "========== 6. 测试高德地图地理编码 =========="
echo ""

echo -n "6.1 测试地址转经纬度 ... "
# 这里需要在后端添加一个测试接口
# 或者直接测试企业更新地址功能
echo -e "${YELLOW}⊙ 跳过（需要手动测试）${NC}"

echo ""

# 7. 数据库检查
echo "========== 7. 数据库检查 =========="
echo ""

echo "7.1 检查系统配置表"
mysql -u root -p"Ww2225747913." studentwork -e "SELECT * FROM sys_config WHERE config_key LIKE 'score.weight%';" 2>/dev/null
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ 系统配置表正常${NC}"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo -e "${RED}✗ 系统配置表异常${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi

echo ""
echo "7.2 检查企业经纬度字段"
mysql -u root -p"Ww2225747913." studentwork -e "SELECT username, real_name, company_address, company_longitude, company_latitude FROM sys_user WHERE role_id=4 LIMIT 3;" 2>/dev/null
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ 企业经纬度字段正常${NC}"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo -e "${RED}✗ 企业经纬度字段异常${NC}"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi

echo ""

# 8. 测试总结
echo "================================"
echo "测试总结"
echo "================================"
echo -e "通过: ${GREEN}$PASS_COUNT${NC}"
echo -e "失败: ${RED}$FAIL_COUNT${NC}"
echo -e "总计: $((PASS_COUNT + FAIL_COUNT))"
echo ""

if [ $FAIL_COUNT -eq 0 ]; then
    echo -e "${GREEN}✓ 所有测试通过！${NC}"
    exit 0
else
    echo -e "${RED}✗ 有 $FAIL_COUNT 个测试失败${NC}"
    exit 1
fi
