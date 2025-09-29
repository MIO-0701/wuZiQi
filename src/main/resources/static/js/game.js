// 游戏模块 - 负责游戏逻辑

// DOM元素
const matchBtn = document.getElementById('match-btn');
const matchingInfo = document.getElementById('matching-info');
const cancelMatchBtn = document.getElementById('cancel-match-btn');
const board = document.getElementById('board');
const currentPlayerName = document.getElementById('current-player-name');
const currentPlayerScore = document.getElementById('current-player-score');
const opponentPlayerName = document.getElementById('opponent-player-name');
const opponentPlayerScore = document.getElementById('opponent-player-score');
const surrenderBtn = document.getElementById('surrender-btn');
const gameMessages = document.getElementById('game-messages');

// console.log('获取DOM元素:', {
//     matchBtn: !!matchBtn,
//     matchingInfo: !!matchingInfo,
//     cancelMatchBtn: !!cancelMatchBtn,
//     board: !!board,
//     currentPlayerName: !!currentPlayerName,
//     currentPlayerScore: !!currentPlayerScore,
//     opponentPlayerName: !!opponentPlayerName,
//     opponentPlayerScore: !!opponentPlayerScore,
//     surrenderBtn: !!surrenderBtn,
//     gameMessages: !!gameMessages
// });

// 游戏状态变量
let matchWebSocket = null;
let gameWebSocket = null;
let currentPlayerId = 0;
let whiteUserId = 0;
let isMyTurn = false;
let gameStarted = false;
const boardSize = 15; // 15x15的棋盘
let boardState = Array(boardSize).fill().map(() => Array(boardSize).fill(0)); // 0:空, 1:黑, 2:白

// 添加防止重复点击的标志
let isProcessingMove = false;

// 添加窗口大小变化监听器，用于响应式调整棋盘
window.addEventListener('resize', handleResize);

// console.log('初始化游戏状态变量');

// 页面加载完成后检查是否有对手信息
document.addEventListener('DOMContentLoaded', function() {
    // console.log('游戏页面加载完成');
    
    // 页面加载后检查是否有对手信息
    const opponentInfoStr = sessionStorage.getItem('opponentInfo');
    // console.log('从sessionStorage获取对手信息:', opponentInfoStr);
    
    if (opponentInfoStr) {
        try {
            const opponentInfo = JSON.parse(opponentInfoStr);
            // console.log('解析对手信息:', opponentInfo);
            
            // 延迟一点执行，确保game.js已加载完成
            setTimeout(() => {
                // console.log('调用initializeGame函数');
                if (typeof initializeGame === 'function') {
                    initializeGame(opponentInfo);
                } else {
                    // console.error('initializeGame函数不存在');
                }
            }, 100);
        } catch (e) {
            // console.error('解析对手信息失败:', e);
        }
    } else {
        // console.log('未找到对手信息');
    }
});

// 匹配功能
if (matchBtn && matchingInfo) {
    // console.log('绑定匹配按钮点击事件');
    matchBtn.addEventListener('click', () => {
        // console.log('点击了开始匹配按钮');
        
        // 显示匹配中界面
        matchingInfo.style.display = 'block';
        matchBtn.style.display = 'none';

        // 建立WebSocket连接
        // 根据接口文档，需要向/match开启WebSocket请求模式
        // 使用相对路径确保在不同网络环境下都能连接
        const protocol = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
        const wsUrl = protocol + window.location.host + '/match';
        // console.log('尝试连接到匹配服务:', wsUrl);
        matchWebSocket = new WebSocket(wsUrl);

        matchWebSocket.onopen = () => {
            // console.log('匹配WebSocket连接成功');

            // 发送开始匹配消息
            // 根据接口文档，连接成功后发送startMatch消息
            const startMatchMsg = JSON.stringify({
                code: 200,
                message: "",
                data: "startMatch"
            });
            // console.log('发送开始匹配消息:', startMatchMsg);
            matchWebSocket.send(startMatchMsg);
        };

        matchWebSocket.onmessage = (event) => {
            // console.log('收到匹配消息:', event.data);
            const data = JSON.parse(event.data);

            if (data.code === 200) {
                if (data.data === true) {
                    // 连接成功，已经在onopen中发送了开始匹配消息
                    // console.log('匹配连接确认');
                } else if (typeof data.data === 'object') {
                    // 匹配到对手，保存对手信息并跳转到游戏界面
                    const opponentInfo = data.data;
                    // console.log('匹配到对手:', opponentInfo);

                    // 关闭匹配WebSocket
                    matchWebSocket.close();

                    // 保存对手信息到 sessionStorage
                    sessionStorage.setItem('opponentInfo', JSON.stringify(opponentInfo));
                    
                    // 跳转到游戏界面
                    window.location.href = 'game.html';
                }
            } else {
                // console.error('匹配错误:', data.message);
            }
        };

        matchWebSocket.onerror = (error) => {
            // console.error('匹配WebSocket错误:', error);
            matchingInfo.style.display = 'none';
            matchBtn.style.display = 'block';
        };

        matchWebSocket.onclose = () => {
            // console.log('匹配WebSocket连接关闭');
        };
    });
}

// 取消匹配
if (cancelMatchBtn && matchingInfo && matchBtn) {
    // console.log('绑定取消匹配按钮点击事件');
    cancelMatchBtn.addEventListener('click', () => {
        // console.log('点击了取消匹配按钮');
        
        if (matchWebSocket && matchWebSocket.readyState === WebSocket.OPEN) {
            // 发送取消匹配消息
            // 根据接口文档，取消匹配需要发送stopMatch消息
            const stopMatchMsg = JSON.stringify({
                code: 200,
                message: "",
                data: "stopMatch"
            });
            // console.log('发送取消匹配消息:', stopMatchMsg);
            matchWebSocket.send(stopMatchMsg);

            // 关闭WebSocket连接
            matchWebSocket.close();
        }

        // 隐藏匹配中界面
        matchingInfo.style.display = 'none';
        matchBtn.style.display = 'block';
    });
}

// 返回主界面的通用函数
function returnToMain() {
    // 清除对手信息，避免下次游戏时出现旧数据
    sessionStorage.removeItem('opponentInfo');
    
    // 关闭游戏WebSocket连接，释放资源
    // 检查连接是否存在且处于开启状态
    if (gameWebSocket && gameWebSocket.readyState === WebSocket.OPEN) {
        gameWebSocket.close();
    }
    
    // 跳转到主界面
    window.location.href = 'main.html';
}

// 初始化游戏
function initializeGame(opponentInfo) {
    // console.log('开始初始化游戏，对手信息:', opponentInfo);
    
    // 重置游戏状态
    gameStarted = false;
    boardState = Array(boardSize).fill().map(() => Array(boardSize).fill(0));
    currentPlayerId = 0;
    whiteUserId = 0;
    isMyTurn = false;
    isProcessingMove = false; // 重置防止重复点击的标志

    // console.log('重置游戏状态完成');

    // 清空棋盘
    if (board) {
        board.innerHTML = '';
        // console.log('清空棋盘完成');
    }

    // 清空消息
    if (gameMessages) {
        gameMessages.innerHTML = '';
        // console.log('清空消息完成');
    }

    // 绘制棋盘
    drawBoard();
    // console.log('绘制棋盘完成');

    // 建立游戏WebSocket连接
    // 根据接口文档，需要对后端/game建立WebSocket请求
    // 使用相对路径确保在不同网络环境下都能连接
    const protocol = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
    const wsGameUrl = protocol + window.location.host + '/game';
    // console.log('尝试连接到游戏服务:', wsGameUrl);
    gameWebSocket = new WebSocket(wsGameUrl);

    gameWebSocket.onopen = () => {
        // console.log('游戏WebSocket连接成功');
        addGameMessage('游戏连接成功，等待游戏开始...');
    };

    gameWebSocket.onmessage = (event) => {
        // console.log('【接收】收到游戏消息:', event.data);
        const data = JSON.parse(event.data);

        if (data.code === 200) {
            if (data.data.roomId) {
                // 收到房间信息，初始化游戏状态
                // 根据接口文档，data中包含roomId为房间id，thisUserId为当前用户id，
                // thatUserId为对方id，whiteUserId为白棋id
                // console.log('收到房间信息:', data.data);
                currentPlayerId = data.data.thisUserId;
                whiteUserId = data.data.whiteUserId;

                // 判断当前玩家是黑棋还是白棋
                // 根据接口文档，白棋先手，所以白棋用户ID对应的是先手
                const isWhite = currentPlayerId === whiteUserId;
                isMyTurn = isWhite; // 白棋先手

                // console.log('游戏状态初始化:', {
                //     currentPlayerId,
                //     whiteUserId,
                //     isWhite,
                //     isMyTurn
                // });

                // 更新玩家信息显示
                // 注意：这里我们从localStorage获取当前用户信息，而不是从主界面元素中获取
                const username = localStorage.getItem('username') || '未知';
                const score = localStorage.getItem('score') || '0';
                
                if (currentPlayerName) currentPlayerName.textContent = username;
                if (currentPlayerScore) currentPlayerScore.textContent = `分数: ${score}`;
                if (opponentPlayerName) opponentPlayerName.textContent = opponentInfo.username;
                if (opponentPlayerScore) opponentPlayerScore.textContent = `分数: ${opponentInfo.score}`;

                // 高亮当前玩家
                const currentPlayerEl = document.getElementById('current-player');
                const opponentPlayerEl = document.getElementById('opponent-player');
                if (isMyTurn) {
                    if (currentPlayerEl) currentPlayerEl.classList.add('current-player');
                    if (opponentPlayerEl) opponentPlayerEl.classList.remove('current-player');
                } else {
                    if (currentPlayerEl) currentPlayerEl.classList.remove('current-player');
                    if (opponentPlayerEl) opponentPlayerEl.classList.add('current-player');
                }

                // 添加游戏开始消息
                addGameMessage(`游戏开始！您是${isWhite ? '白棋' : '黑棋'}，${isWhite ? '先手' : '后手'}`);

                gameStarted = true;
                // console.log('游戏初始化完成，游戏已开始');
            } else if (data.data.userId !== undefined) {
                // 收到落子信息
                // 根据接口文档，data中包含userId为用户id，row为行，col为列
                const move = data.data;
                // console.log('收到落子信息:', move);

                // 检查是否是认输消息 (row和col都为-1)
                if (move.row === -1 && move.col === -1) {
                    // console.log('收到认输消息');
                    // 确定认输玩家名称
                    // 如果认输者ID等于当前玩家ID，则显示"您"，否则显示对手名称
                    const playerName = move.userId === currentPlayerId ? '您' : (opponentPlayerName ? opponentPlayerName.textContent : '对手');
                    // 显示认输消息
                    addGameMessage(`${playerName}认输了！`);
                    
                    // 游戏结束，禁用棋盘点击
                    gameStarted = false;
                    isProcessingMove = false; // 重置防止重复点击的标志
                    
                    // 显示胜利消息 (认输方失败，对方胜利)
                    // 如果认输者是当前玩家，则对手胜利，否则当前玩家胜利
                    const winnerName = move.userId === currentPlayerId ? 
                        (opponentPlayerName ? opponentPlayerName.textContent : '对手') : '您';
                    addGameMessage(`游戏结束！${winnerName}获胜！`);
                    
                    // 确保在显示胜利消息后返回主界面
                    // 使用setTimeout确保消息显示后再弹出确认框
                    setTimeout(() => {
                        // 弹出确认框询问用户是否返回主界面
                        if (confirm(`${winnerName}获胜！是否返回主界面？`)) {
                            // 调用统一的返回主界面函数
                            returnToMain();
                        }
                    }, 1000);
                    
                    return;
                }

                // 更新棋盘状态
                const pieceType = move.userId === whiteUserId ? 2 : 1;
                boardState[move.row][move.col] = pieceType;
                // console.log('更新棋盘状态:', {row: move.row, col: move.col, pieceType});

                // 在棋盘上绘制棋子
                drawPiece(move.row, move.col, pieceType);
                // console.log('绘制棋子完成');

                // 添加落子消息
                const playerName = move.userId === currentPlayerId ? '您' : (opponentPlayerName ? opponentPlayerName.textContent : '对手');
                addGameMessage(`${playerName}在(${move.row+1}, ${move.col+1})落子`);

                // 检查是否有胜利者
                // 根据接口文档，winId为胜利者id，如果为0则没有胜利者
                if (move.winId !== undefined && move.winId !== 0) {
                    // 确定胜利者名称
                    // 如果胜利者ID等于当前玩家ID，则显示"您"，否则显示对手名称
                    const winnerName = move.winId === currentPlayerId ? '您' : (opponentPlayerName ? opponentPlayerName.textContent : '对手');
                    
                    // 在游戏消息区域显示胜利信息
                    addGameMessage(`游戏结束！${winnerName}获胜！`);
                    // console.log('游戏结束，获胜者ID:', move.winId);

                    // 确保在显示胜利消息前棋盘已经同步更新
                    // (棋子已经在上面的步骤中绘制了)

                    // 禁用棋盘点击，防止游戏结束后继续落子
                    gameStarted = false;
                    isProcessingMove = false; // 重置防止重复点击的标志

                    // 显示重新开始或返回主界面的选项
                    // 使用setTimeout确保消息显示后再弹出确认框
                    setTimeout(() => {
                        // 弹出确认框询问用户是否返回主界面
                        if (confirm(`${winnerName}获胜！是否返回主界面？`)) {
                            // 调用统一的返回主界面函数
                            returnToMain();
                        }
                    }, 1000);
                } else {
                    // 切换回合
                    isMyTurn = !isMyTurn;
                    // console.log('切换回合，现在轮到:', isMyTurn ? '我方' : '对方');

                    // 更新当前玩家高亮
                    const currentPlayerEl = document.getElementById('current-player');
                    const opponentPlayerEl = document.getElementById('opponent-player');
                    if (isMyTurn) {
                        if (currentPlayerEl) currentPlayerEl.classList.add('current-player');
                        if (opponentPlayerEl) opponentPlayerEl.classList.remove('current-player');
                        addGameMessage('轮到您落子');
                    } else {
                        if (currentPlayerEl) currentPlayerEl.classList.remove('current-player');
                        if (opponentPlayerEl) opponentPlayerEl.classList.add('current-player');
                        const opponentName = opponentPlayerName ? opponentPlayerName.textContent : '对手';
                        addGameMessage(`轮到${opponentName}落子`);
                    }
                }
            }
        } else {
            // console.log('收到错误消息:', data.message);
            addGameMessage(`错误: ${data.message}`);
        }
    };

    gameWebSocket.onerror = (error) => {
        // 记录WebSocket错误日志
        // console.error('游戏WebSocket错误:', error);
        // 在游戏消息区域显示错误信息
        addGameMessage('游戏连接错误，请返回主界面重试');
        
        // 出错时也返回主界面
        // 使用setTimeout确保消息显示后再弹出确认框
        setTimeout(() => {
            // 弹出确认框询问用户是否返回主界面
            if (confirm('游戏连接出错，是否返回主界面？')) {
                // 调用统一的返回主界面函数
                returnToMain();
            }
        }, 1000);
    };

    gameWebSocket.onclose = () => {
        // 记录WebSocket连接关闭日志
        // console.log('游戏WebSocket连接关闭');
        // 在游戏消息区域显示连接关闭信息
        addGameMessage('游戏连接已关闭');
        
        // 连接关闭时也返回主界面
        // 使用setTimeout确保消息显示后再弹出确认框
        setTimeout(() => {
            // 弹出确认框询问用户是否返回主界面
            if (confirm('游戏连接已关闭，是否返回主界面？')) {
                // 调用统一的返回主界面函数
                returnToMain();
            }
        }, 1000);
    };
}

// 绘制棋盘
function drawBoard() {
    // console.log('开始绘制棋盘');
    if (!board) {
        // console.log('棋盘元素不存在');
        return;
    }
    
    // 清除现有的棋盘线
    board.innerHTML = '';
    
    const cellSize = getCellSize();
    // console.log('棋盘大小信息:', {
    //     offsetWidth: board.offsetWidth,
    //     boardSize,
    //     cellSize
    // });

    // 绘制棋盘网格线
    for (let i = 0; i < boardSize; i++) {
        // 横线
        const horizontalLine = document.createElement('div');
        horizontalLine.className = 'board-line horizontal-line';
        horizontalLine.style.top = `${(i + 0.5) * cellSize}px`;
        board.appendChild(horizontalLine);

        // 竖线
        const verticalLine = document.createElement('div');
        verticalLine.className = 'board-line vertical-line';
        verticalLine.style.left = `${(i + 0.5) * cellSize}px`;
        board.appendChild(verticalLine);
    }

    // 添加棋盘点击事件
    // console.log('添加棋盘点击事件监听器');
    // 同时监听移动端的touch事件和桌面端的click事件
    board.addEventListener('click', handleBoardClick);
    board.addEventListener('touchstart', handleBoardTouch, { passive: false });
}

// 处理窗口大小变化
function handleResize() {
    if (gameStarted) {
        // 重新绘制棋盘和棋子
        redrawBoard();
    }
}

// 重新绘制棋盘
function redrawBoard() {
    if (!board) {
        // console.log('棋盘元素不存在');
        return;
    }
    
    // 保存当前棋盘状态
    const currentState = boardState;
    
    // 重新绘制棋盘
    drawBoard();
    
    // 重新绘制所有棋子
    for (let row = 0; row < boardSize; row++) {
        for (let col = 0; col < boardSize; col++) {
            if (currentState[row][col] !== 0) {
                drawPiece(row, col, currentState[row][col]);
            }
        }
    }
}

// 获取单元格大小
function getCellSize() {
    if (!board) return 0;
    return board.offsetWidth / boardSize;
}

// 处理移动端触摸事件
function handleBoardTouch(event) {
    // 阻止默认的滚动等行为
    event.preventDefault();
    
    // 使用第一个触摸点来模拟点击
    if (event.touches.length > 0) {
        // 创建一个模拟的点击事件对象
        const touch = event.touches[0];
        const simulatedEvent = {
            clientX: touch.clientX,
            clientY: touch.clientY,
            target: event.target
        };
        
        // 调用点击处理函数
        handleBoardClick(simulatedEvent);
    }
}

// 处理棋盘点击
function handleBoardClick(event) {
    // console.log('棋盘被点击，事件信息:', {
    //     gameStarted,
    //     isMyTurn,
    //     board: !!board,
    //     event
    // });
    
    if (!gameStarted) {
        // console.log('游戏未开始，忽略点击');
        return;
    }
    
    if (!isMyTurn) {
        // console.log('不是我方回合，忽略点击');
        return;
    }
    
    if (!board) {
        // console.log('棋盘元素不存在，忽略点击');
        return;
    }
    
    // 防止重复点击发送多个请求
    if (isProcessingMove) {
        // console.log('正在处理上一个移动，忽略点击');
        return;
    }

    const rect = board.getBoundingClientRect();
    const x = event.clientX - rect.left;
    const y = event.clientY - rect.top;
    
    // console.log('点击坐标信息:', {
    //     clientX: event.clientX,
    //     clientY: event.clientY,
    //     rectLeft: rect.left,
    //     rectTop: rect.top,
    //     x,
    //     y
    // });

    const cellSize = getCellSize();
    const col = Math.floor(x / cellSize);
    const row = Math.floor(y / cellSize);
    
    // console.log('计算出的行列:', {
    //     cellSize,
    //     col,
    //     row
    // });

    // 检查位置是否有效且为空
    if (row >= 0 && row < boardSize && col >= 0 && col < boardSize) {
        // console.log('行列在有效范围内');
        
        if (boardState[row][col] === 0) {
            // console.log('该位置为空，可以落子');
            
            // 设置标志防止重复点击
            isProcessingMove = true;
            
            // 发送落子信息到后端
            // 根据接口文档，需要发送userId为用户id，row为行，col为列
            // 从localStorage获取用户认证信息
            const userId = localStorage.getItem('userId');
            const token = localStorage.getItem('userToken');
            
            if (userId && token) {
                // console.log('发送落子信息到后端');
                const moveMsg = JSON.stringify({
                    message: "",
                    userId: parseInt(userId),
                    row: row,
                    col: col
                });
                // console.log('【发送】落子消息:', moveMsg);
                gameWebSocket.send(moveMsg);
            } else {
                // console.log('用户认证信息不存在');
                addGameMessage('用户认证信息丢失，请重新登录');
                isProcessingMove = false; // 重置标志
            }
        } else {
            // console.log('该位置已有棋子，不能落子');
        }
    } else {
        // console.log('点击位置超出棋盘范围');
    }
}

// 绘制棋子
function drawPiece(row, col, pieceType) {
    // console.log('绘制棋子:', {row, col, pieceType});
    
    if (!board) {
        // console.log('棋盘元素不存在，无法绘制棋子');
        return;
    }
    
    const cellSize = getCellSize();
    const x = (col + 0.5) * cellSize;
    const y = (row + 0.5) * cellSize;
    
    // console.log('棋子位置:', {cellSize, x, y});

    const piece = document.createElement('div');
    piece.className = `piece ${pieceType === 1 ? 'black' : 'white'}`;
    piece.style.left = `${x}px`;
    piece.style.top = `${y}px`;
    
    // console.log('棋子样式:', {
    //     className: piece.className,
    //     left: piece.style.left,
    //     top: piece.style.top
    // });

    board.appendChild(piece);
    // console.log('棋子添加到棋盘');
}

// 认输功能
if (surrenderBtn) {
    // console.log('绑定认输按钮点击事件');
    surrenderBtn.addEventListener('click', () => {
        // console.log('点击了认输按钮');
        
        // 检查游戏是否正在进行中且WebSocket连接正常
        if (gameStarted && gameWebSocket && gameWebSocket.readyState === WebSocket.OPEN) {
            // 弹出确认框确认用户是否真的要认输
            if (confirm('确定要认输吗？')) {
                // 发送认输信息到后端
                // 根据接口文档，认输需要发送特殊坐标(-1,-1)
                // 从localStorage获取用户认证信息
                const userId = localStorage.getItem('userId');
                const token = localStorage.getItem('userToken');
                
                if (userId && token) {
                    // 构造认输消息
                    const surrenderMsg = JSON.stringify({
                        message: "",
                        userId: parseInt(userId),
                        row: -1,
                        col: -1
                    });
                    // console.log('【发送】认输消息:', surrenderMsg);
                    // 发送认输消息到后端
                    gameWebSocket.send(surrenderMsg);
                } else {
                    // console.log('用户认证信息不存在');
                    // 如果认证信息丢失，显示错误消息
                    addGameMessage('用户认证信息丢失，请重新登录');
                }

                // 在本地显示认输消息
                addGameMessage('您已认输，游戏结束');
                // 游戏结束，禁用棋盘点击
                gameStarted = false;

                // 使用setTimeout确保消息显示后再弹出确认框
                setTimeout(() => {
                    // 弹出确认框询问用户是否返回主界面
                    if (confirm('认输成功，是否返回主界面？')) {
                        // 调用统一的返回主界面函数
                        returnToMain();
                    }
                }, 1000);
            }
        }
    });
}

// 添加游戏消息
function addGameMessage(message) {
    // console.log('添加游戏消息:', message);
    
    if (!gameMessages) {
        // console.log('消息框元素不存在');
        return;
    }
    
    const messageElement = document.createElement('p');
    messageElement.textContent = message;
    gameMessages.appendChild(messageElement);
    gameMessages.scrollTop = gameMessages.scrollHeight;
}

// 导出游戏相关函数
window.Game = {
    addGameMessage,
    initializeGame
};