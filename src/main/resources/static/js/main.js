// 主模块 - 负责应用初始化和模块协调

// 初始化函数
function initializeApp() {
    // 设置导航事件（仅在登录/注册页面需要）
    const toRegister = document.getElementById('to-register');
    const toLogin = document.getElementById('to-login');
    
    if (toRegister) {
        toRegister.addEventListener('click', () => window.location.href = 'register.html');
    }
    
    if (toLogin) {
        toLogin.addEventListener('click', () => window.location.href = 'login.html');
    }

    // 检查是否已有token（例如从本地存储中）
    const savedToken = localStorage.getItem('userToken');
    const savedUserId = localStorage.getItem('userId');

    if (savedToken && savedUserId) {
        // 更新认证模块中的变量
        if (typeof Auth !== 'undefined') {
            Auth.token = savedToken;
            Auth.userId = parseInt(savedUserId);

            // 直接加载用户信息
            Auth.loadUserInfo();
        }
    }
    
    // 页面加载完成后，检查是否需要自动开始匹配
    // （这个功能可以在以后添加）
}

// 主界面模块 - 负责处理主界面的初始化

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    // 从localStorage获取用户信息
    const username = localStorage.getItem('username');
    const score = localStorage.getItem('score');
    const totalCount = localStorage.getItem('totalCount');
    const winCount = localStorage.getItem('winCount');
    const userId = localStorage.getItem('userId');

    // 更新主界面用户信息显示
    const mainUsername = document.getElementById('main-username');
    const mainScore = document.getElementById('main-score');
    const mainTotalCount = document.getElementById('main-totalCount');
    const mainWinCount = document.getElementById('main-winCount');

    if (mainUsername) mainUsername.textContent = username || '-';
    if (mainScore) mainScore.textContent = score || '0';
    if (mainTotalCount) mainTotalCount.textContent = totalCount || '0';
    if (mainWinCount) mainWinCount.textContent = winCount || '0';

    // 如果没有用户ID，跳转到登录页面
    if (!userId) {
        window.location.href = 'login.html';
    }
});