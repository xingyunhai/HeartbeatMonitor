# 心跳监控系统 Docker 部署指南

## 环境要求

- Docker 20.10+
- Docker Compose 2.0+
- 至少 2GB 可用内存
- 至少 5GB 可用磁盘空间

## 快速开始

### 1. 克隆项目

git clone <repository-url>
cd heartbeat-monitor

### 2. 使用部署脚本（推荐）

# 赋予执行权限
chmod +x deploy.sh

# 构建并启动服务
./deploy.sh build
./deploy.sh start

# 或者一键部署
./deploy.sh update