// 设备状态管理
class DeviceMonitor {
    constructor() {
        this.autoRefresh = true;
        this.refreshInterval = 30000; // 30秒
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.startAutoRefresh();
        this.updateTime();
        setInterval(() => this.updateTime(), 1000);
    }

    setupEventListeners() {
        // 刷新按钮
        document.getElementById('refreshBtn')?.addEventListener('click', () => this.refresh());

        // 测试心跳按钮
        document.getElementById('testHeartbeatBtn')?.addEventListener('click', () => this.sendTestHeartbeat());

        // 自动刷新开关
        document.getElementById('autoRefreshToggle')?.addEventListener('change', (e) => {
            this.autoRefresh = e.target.checked;
            if (this.autoRefresh) {
                this.startAutoRefresh();
            } else {
                this.stopAutoRefresh();
            }
        });
    }

    startAutoRefresh() {
        this.refreshTimer = setInterval(() => {
            if (this.autoRefresh) {
                this.refresh();
            }
        }, this.refreshInterval);
    }

    stopAutoRefresh() {
        if (this.refreshTimer) {
            clearInterval(this.refreshTimer);
        }
    }

    async refresh() {
        try {
            const response = await fetch('/api/devices');
            const devices = await response.json();
            this.updateDeviceList(devices);
            this.showNotification('数据已更新', 'success');
        } catch (error) {
            console.error('刷新失败:', error);
            this.showNotification('刷新失败', 'error');
        }
    }

    updateDeviceList(devices) {
        // 这里可以实现设备列表的动态更新
        console.log('设备列表更新:', devices);
    }

    async sendTestHeartbeat() {
        const deviceId = `test-${Date.now()}`;
        try {
            const response = await fetch(`/api/heartbeat/test?deviceId=${deviceId}`);
            const result = await response.json();
            this.showNotification('测试心跳发送成功', 'success');
            setTimeout(() => this.refresh(), 1000);
        } catch (error) {
            console.error('发送失败:', error);
            this.showNotification('发送失败', 'error');
        }
    }

    updateTime() {
        const now = new Date();
        const timeStr = now.toLocaleTimeString('zh-CN');
        const dateStr = now.toLocaleDateString('zh-CN');

        const timeElement = document.getElementById('currentTime');
        if (timeElement) {
            timeElement.textContent = `${dateStr} ${timeStr}`;
        }
    }

    showNotification(message, type = 'info') {
        // 使用Toast或自定义通知
        console.log(`${type.toUpperCase()}: ${message}`);
    }
}

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', () => {
    window.deviceMonitor = new DeviceMonitor();
});