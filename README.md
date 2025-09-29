# 五子棋在线对战游戏

一个基于Web的五子棋在线对战游戏，采用前后端分离架构。

## 项目结构

```
src/
├── main/
│   ├── java/              # 后端Java代码
│   └── resources/
│       └── static/        # 前端静态资源
│           ├── css/       # 样式文件
│           ├── js/        # JavaScript脚本
│           ├── index.html # 首页
│           ├── login.html # 登录页面
│           ├── register.html # 注册页面
│           ├── main.html  # 主界面（游戏大厅）
│           └── game.html  # 游戏界面
└── test/                  # 测试代码
```

## 功能特性

1. 用户注册和登录
2. 用户信息展示（积分、胜场等）
3. 实时在线匹配对手
4. 在线五子棋对战
5. WebSocket实时通信

## 前端技术栈

- HTML5
- CSS3
- JavaScript (ES6+)
- WebSocket API

## 后端接口

所有接口均遵循统一的响应格式：

```json
{
  "code": 200,
  "message": "",
  "data": {}
}
```

其中：
- `code`: 状态码，200表示成功
- `message`: 错误信息
- `data`: 返回数据

### 接口列表

1. **用户登录**
   - URL: `/user/login`
   - Method: POST
   - Request:
     ```json
     {
       "username": "用户名",
       "password": "密码"
     }
     ```
   - Response:
     ```json
     {
       "id": 1,
       "token": "用户令牌"
     }
     ```

2. **用户注册**
   - URL: `/user/register`
   - Method: POST
   - Request:
     ```json
     {
       "username": "用户名",
       "password": "密码"
     }
     ```
   - Response:
     ```json
     true // 注册成功
     ```

3. **获取用户信息**
   - URL: `/user/getUser?id=用户ID`
   - Method: GET
   - Headers:
     ```
     userSession: token
     ```
   - Response:
     ```json
     {
       "id": 1,
       "username": "用户名",
       "score": 1000,
       "totalCount": 10,
       "winCount": 5
     }
     ```

4. **匹配对手**
   - URL: `/match`
   - Method: WebSocket
   - Connection:
     ```
     ws://服务器地址/match
     ```
   - 开始匹配:
     ```json
     {
       "code": 200,
       "message": "",
       "data": "startMatch"
     }
     ```
   - 取消匹配:
     ```json
     {
       "code": 200,
       "message": "",
       "data": "stopMatch"
     }
     ```

5. **游戏对战**
   - URL: `/game`
   - Method: WebSocket
   - Connection:
     ```
     ws://服务器地址/game
     ```
   - 落子:
     ```json
     {
       "message": "",
       "userId": 1,
       "row": 7,
       "col": 7
     }
     ```
   - 认输:
     ```json
     {
       "message": "",
       "userId": 1,
       "row": -1,
       "col": -1
     }
     ```

## 使用说明

1. 启动后端服务
2. 将前端静态文件部署到Web服务器
3. 访问首页开始游戏

## 开发规范

- 前后端通过JSON格式进行数据交互
- 所有请求都需要携带认证信息（token）
- WebSocket连接需要在查询参数中传递token
- 响应状态码200表示成功，401表示未认证

## 注意事项

- 游戏棋盘为15×15标准规格
- 黑棋先行
- 首个连成五子的玩家获胜