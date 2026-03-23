# 博客CMS系统API测试脚本
# 服务地址
$baseUrl = "http://localhost:10013"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "   博客文章管理系统 - API功能测试" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 测试用户注册
Write-Host "[1/8] 测试用户注册..." -ForegroundColor Yellow
$registerBody = @{
    username = "testuser_$(Get-Random)"
    password = "testpass123"
    nickname = "测试用户"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/user/register" -Method POST -ContentType "application/json" -Body $registerBody -SessionVariable session
    Write-Host "      注册成功: $($response.data.username)" -ForegroundColor Green
    $testUsername = $response.data.username
} catch {
    Write-Host "      注册失败: $_" -ForegroundColor Red
    exit 1
}

# 2. 测试用户登录
Write-Host "[2/8] 测试用户登录..." -ForegroundColor Yellow
$loginBody = @{
    username = $testUsername
    password = "testpass123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/user/login" -Method POST -ContentType "application/json" -Body $loginBody -WebSession $session
    Write-Host "      登录成功: $($response.data.nickname)" -ForegroundColor Green
} catch {
    Write-Host "      登录失败: $_" -ForegroundColor Red
}

# 3. 测试获取当前用户
Write-Host "[3/8] 测试获取当前用户..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/user/current" -Method GET -WebSession $session
    Write-Host "      获取成功: $($response.data.username)" -ForegroundColor Green
} catch {
    Write-Host "      获取失败: $_" -ForegroundColor Red
}

# 4. 测试发布文章
Write-Host "[4/8] 测试发布文章..." -ForegroundColor Yellow
$articleBody = @{
    title = "测试文章标题 $(Get-Random)"
    content = "这是测试文章的内容。`n`n这是一篇用于测试的博客文章，包含了多行内容。`n`n感谢阅读！"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/article" -Method POST -ContentType "application/json" -Body $articleBody -WebSession $session
    Write-Host "      发布成功: ID=$($response.data.id)" -ForegroundColor Green
    $articleId = $response.data.id
} catch {
    Write-Host "      发布失败: $_" -ForegroundColor Red
}

# 5. 测试获取文章列表（分页）
Write-Host "[5/8] 测试获取文章列表（分页）..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/article/list?pageNum=1&pageSize=10" -Method GET -WebSession $session
    Write-Host "      获取成功: 共 $($response.data.total) 篇文章" -ForegroundColor Green
} catch {
    Write-Host "      获取失败: $_" -ForegroundColor Red
}

# 6. 测试搜索文章
Write-Host "[6/8] 测试搜索文章..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/article/search?title=测试&pageNum=1&pageSize=10" -Method GET -WebSession $session
    Write-Host "      搜索成功: 找到 $($response.data.total) 篇文章" -ForegroundColor Green
} catch {
    Write-Host "      搜索失败: $_" -ForegroundColor Red
}

# 7. 测试点赞功能
Write-Host "[7/8] 测试点赞功能..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/like/article/$articleId" -Method POST -WebSession $session
    Write-Host "      点赞成功" -ForegroundColor Green
} catch {
    Write-Host "      点赞失败: $_" -ForegroundColor Red
}

# 8. 测试获取文章详情（带浏览量）
Write-Host "[8/8] 测试获取文章详情..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/article/$articleId/detail" -Method GET -WebSession $session
    Write-Host "      获取成功: 标题=$($response.data.title), 阅读=$($response.data.viewCount), 点赞=$($response.data.likeCount)" -ForegroundColor Green
} catch {
    Write-Host "      获取失败: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "   所有API测试完成！" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "访问 http://localhost:10013 查看前端页面" -ForegroundColor Green
