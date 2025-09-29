// 匹配模块 - 负责处理主界面的匹配功能

// DOM元素
const matchBtn = document.getElementById('match-btn');
const matchingInfo = document.getElementById('matching-info');
const cancelMatchBtn = document.getElementById('cancel-match-btn');

// 匹配WebSocket连接
let matchWebSocket = null;

// 匹配功能
if (matchBtn && matchingInfo) {
    matchBtn.addEventListener('click', () => {
        // 显示匹配中界面
        matchingInfo.style.display = 'block';
        matchBtn.style.display = 'none';

        // 建立WebSocket连接
        // 根据接口文档，需要向/match开启WebSocket请求模式
        // 使用相对路径确保在不同网络环境下都能连接
        const protocol = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
        const wsUrl = protocol + window.location.host + '/match';
        matchWebSocket = new WebSocket(wsUrl);

        matchWebSocket.onopen = () => {
            // 发送开始匹配消息
            // 根据接口文档，连接成功后发送startMatch消息
            const startMatchMsg = JSON.stringify({
                code: 200,
                message: "",
                data: "startMatch"
            });
            matchWebSocket.send(startMatchMsg);
        };

        matchWebSocket.onmessage = (event) => {
            const data = JSON.parse(event.data);

            if (data.code === 200) {
                if (data.data === true) {
                    // 连接成功，已经在onopen中发送了开始匹配消息
                } else if (typeof data.data === 'object' && data.data !== null) {
                    // 匹配到对手，保存对手信息并跳转到游戏界面
                    const opponentInfo = data.data;

                    // 保存对手信息到 sessionStorage
                    sessionStorage.setItem('opponentInfo', JSON.stringify(opponentInfo));

                    // 关闭匹配WebSocket
                    if (matchWebSocket) {
                        matchWebSocket.close();
                    }

                    // 跳转到游戏界面
                    window.location.href = 'game.html';
                } else {
                    // console.log('收到其他匹配数据:', data.data);
                }
            } else {
                // console.error('匹配错误:', data.message);
                // 显示错误信息
                if (matchingInfo) {
                    matchingInfo.innerHTML = `<p>匹配错误: ${data.message}</p>
                                              <button id="cancel-match-btn" class="cancel-btn">返回</button>`;
                }
            }
        };

        matchWebSocket.onerror = (error) => {
            // 隐藏匹配中界面，显示按钮
            if (matchingInfo) matchingInfo.style.display = 'none';
            if (matchBtn) matchBtn.style.display = 'block';
            
            // 显示错误信息
            alert('连接匹配服务失败，请稍后重试');
        };

        matchWebSocket.onclose = () => {
            // console.log('匹配WebSocket连接关闭');
        };
    });
}

// 取消匹配
if (cancelMatchBtn) {
    cancelMatchBtn.addEventListener('click', () => {
        if (matchWebSocket && matchWebSocket.readyState === WebSocket.OPEN) {
            // 发送取消匹配消息
            // 根据接口文档，取消匹配需要发送stopMatch消息
            const stopMatchMsg = JSON.stringify({
                code: 200,
                message: "",
                data: "stopMatch"
            });
            matchWebSocket.send(stopMatchMsg);

            // 关闭WebSocket连接
            matchWebSocket.close();
        }

        // 隐藏匹配中界面
        if (matchingInfo) matchingInfo.style.display = 'none';
        if (matchBtn) matchBtn.style.display = 'block';
    });
}

// 也要允许通过matchingInfo内的取消按钮来取消匹配
document.addEventListener('click', function(e) {
    if (e.target && e.target.id === 'cancel-match-btn') {
        // 重新查找取消按钮，因为可能是动态生成的
        const cancelBtn = document.getElementById('cancel-match-btn');
        if (cancelBtn) {
            cancelBtn.click();
        }
    }
});