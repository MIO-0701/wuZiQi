// 认证模块 - 负责处理登录、注册和用户信息获取

// 登录相关DOM元素
const loginBtn = document.getElementById('login-btn');
const loginError = document.getElementById('login-error');

// 注册相关DOM元素
const registerBtn = document.getElementById('register-btn');
const registerError = document.getElementById('register-error');

// 主界面用户信息DOM元素
const mainUsername = document.getElementById('main-username');
const mainScore = document.getElementById('main-score');
const mainTotalCount = document.getElementById('main-totalCount');
const mainWinCount = document.getElementById('main-winCount');

// 登录功能
if (loginBtn) {
    loginBtn.addEventListener('click', () => {
        // 获取用户名和密码
        const username = document.getElementById('login-username').value;
        const password = document.getElementById('login-password').value;

        // 简单验证
        if (!username || !password) {
            if (loginError) {
                loginError.textContent = '用户名和密码不能为空';
                loginError.style.display = 'block';
            }
            return;
        }

        // 发送登录请求
        fetch('/user/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        })
        .then(response => response.json())
        .then(data => {
            if (data.code === 200) {
                // 登录成功，保存用户信息到localStorage
                localStorage.setItem('userId', data.data.id);
                localStorage.setItem('userToken', data.data.token);
                localStorage.setItem('username', username);
                
                // 跳转到主界面
                window.location.href = 'main.html';
            } else {
                // 登录失败，显示错误信息
                if (loginError) {
                    loginError.textContent = data.message || '登录失败';
                    loginError.style.display = 'block';
                }
            }
        })
        .catch(error => {
            // 网络错误处理
            if (loginError) {
                loginError.textContent = '网络错误，请稍后重试';
                loginError.style.display = 'block';
            }
        });
    });
}

// 注册功能
if (registerBtn) {
    registerBtn.addEventListener('click', () => {
        // 获取用户名和密码
        const username = document.getElementById('register-username').value;
        const password = document.getElementById('register-password').value;

        // 简单验证
        if (!username || !password) {
            if (registerError) {
                registerError.textContent = '用户名和密码不能为空';
                registerError.style.display = 'block';
            }
            return;
        }

        // 发送注册请求
        fetch('/user/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        })
        .then(response => response.json())
        .then(data => {
            if (data === true) {
                // 注册成功，跳转到登录页面
                alert('注册成功，请登录');
                window.location.href = 'login.html';
            } else {
                // 注册失败，显示错误信息
                if (registerError) {
                    registerError.textContent = '注册失败，请稍后重试';
                    registerError.style.display = 'block';
                }
            }
        })
        .catch(error => {
            // 网络错误处理
            if (registerError) {
                registerError.textContent = '网络错误，请稍后重试';
                registerError.style.display = 'block';
            }
        });
    });
}

// 获取用户信息功能
function fetchUserInfo(userId) {
    // 从localStorage获取token
    const token = localStorage.getItem('userToken');
    
    if (!token) {
        // 没有token，跳转到登录页面
        window.location.href = 'login.html';
        return Promise.reject('未登录');
    }

    // 发送获取用户信息请求
    return fetch(`/user/getUser?id=${userId}`, {
        method: 'GET',
        headers: {
            'userSession': token
        }
    })
    .then(response => response.json())
    .then(data => {
        if (data.code === 200) {
            // 保存用户信息到localStorage
            localStorage.setItem('username', data.data.username);
            localStorage.setItem('score', data.data.score);
            localStorage.setItem('totalCount', data.data.totalCount);
            localStorage.setItem('winCount', data.data.winCount);
            
            // 更新主界面用户信息显示
            if (mainUsername) mainUsername.textContent = data.data.username;
            if (mainScore) mainScore.textContent = data.data.score;
            if (mainTotalCount) mainTotalCount.textContent = data.data.totalCount;
            if (mainWinCount) mainWinCount.textContent = data.data.winCount;
            
            return data.data;
        } else {
            // 获取用户信息失败，跳转到登录页面
            window.location.href = 'login.html';
            throw new Error(data.message || '获取用户信息失败');
        }
    });
}

// 页面加载完成后自动获取用户信息
document.addEventListener('DOMContentLoaded', () => {
    // 检查是否在主界面
    if (mainUsername || mainScore || mainTotalCount || mainWinCount) {
        // 从localStorage获取用户ID
        const userId = localStorage.getItem('userId');
        
        if (userId) {
            // 获取用户信息
            fetchUserInfo(userId)
                .catch(error => {
                    // console.error('获取用户信息失败:', error);
                });
        } else {
            // 没有用户ID，跳转到登录页面
            window.location.href = 'login.html';
        }
    }
});

// 导出认证相关变量和函数
window.Auth = {
    token,
    userId,
    loadUserInfo
};