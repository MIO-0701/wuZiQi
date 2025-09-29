// UI模块 - 负责处理通用的UI功能

// 显示错误消息
function showError(errorElement, message) {
    if (errorElement) {
        errorElement.textContent = message;
        errorElement.style.display = 'block';
    }
}

// 隐藏错误消息
function hideError(errorElement) {
    if (errorElement) {
        errorElement.style.display = 'none';
    }
}

// 导出UI函数
window.UI = {
    showError,
    hideError
};