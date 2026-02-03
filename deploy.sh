#!/bin/bash

# 心跳监控系统 Docker 部署脚本

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查Docker和Docker Compose
check_prerequisites() {
    log_info "检查系统依赖..."

    if ! command -v docker &> /dev/null; then
        log_error "Docker 未安装"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose 未安装"
        exit 1
    fi

    log_info "Docker 版本: $(docker --version)"
    log_info "Docker Compose 版本: $(docker-compose --version)"
}

# 构建镜像
build_images() {
    log_info "开始构建Docker镜像..."

    # 清理旧的容器和镜像
    log_info "清理旧的容器..."
    docker-compose down --remove-orphans

    # 构建应用镜像
    log_info "构建应用镜像..."
    docker-compose build --no-cache

    log_info "镜像构建完成！"
}

# 启动服务
start_services() {
    log_info "启动服务..."

    # 启动服务
    docker-compose up -d

    # 等待服务启动
    log_info "等待服务启动..."
    sleep 30

    # 检查服务状态
    check_services_status
}

# 检查服务状态
check_services_status() {
    log_info "检查服务状态..."

    # 检查应用服务
    if docker-compose ps | grep -q "Up"; then
        log_info "所有服务已启动"

        # 显示服务信息
        echo "========================================="
        echo "服务状态:"
        docker-compose ps
        echo ""
        echo "访问地址:"
        echo "  - 监控页面: http://localhost:8080"
        echo "  - H2控制台: http://localhost:8080/h2-console"
        echo "  - 健康检查: http://localhost:8080/actuator/health"
        echo "========================================="
    else
        log_error "服务启动失败"
        docker-compose logs
        exit 1
    fi
}

# 停止服务
stop_services() {
    log_info "停止服务..."
    docker-compose down
}

# 查看日志
view_logs() {
    log_info "查看应用日志..."
    docker-compose logs -f heartbeat-app
}

# 备份数据库
backup_database() {
    local backup_dir="backups"
    local timestamp=$(date +%Y%m%d_%H%M%S)
    local backup_file="${backup_dir}/heartbeat_backup_${timestamp}.sql"

    mkdir -p ${backup_dir}

    log_info "备份数据库到 ${backup_file}..."

    docker-compose exec mysql mysqldump -u root -p${MYSQL_ROOT_PASSWORD} heartbeat_db > ${backup_file}

    if [ $? -eq 0 ]; then
        log_info "数据库备份完成: ${backup_file}"
    else
        log_error "数据库备份失败"
    fi
}

# 恢复数据库
restore_database() {
    local backup_file=$1

    if [ -z "${backup_file}" ]; then
        log_error "请指定备份文件"
        exit 1
    fi

    if [ ! -f "${backup_file}" ]; then
        log_error "备份文件不存在: ${backup_file}"
        exit 1
    fi

    log_info "从 ${backup_file} 恢复数据库..."

    docker-compose exec -T mysql mysql -u root -p${MYSQL_ROOT_PASSWORD} heartbeat_db < ${backup_file}

    if [ $? -eq 0 ]; then
        log_info "数据库恢复完成"
    else
        log_error "数据库恢复失败"
    fi
}

# 更新服务
update_services() {
    log_info "更新服务..."

    # 拉取最新代码
    git pull

    # 停止服务
    stop_services

    # 重新构建和启动
    build_images
    start_services
}

# 显示帮助
show_help() {
    echo "心跳监控系统 Docker 部署管理脚本"
    echo ""
    echo "使用方法: $0 [命令]"
    echo ""
    echo "命令:"
    echo "  build       构建Docker镜像"
    echo "  start       启动服务"
    echo "  stop        停止服务"
    echo "  restart     重启服务"
    echo "  logs        查看日志"
    echo "  status      查看服务状态"
    echo "  backup      备份数据库"
    echo "  restore <file> 恢复数据库"
    echo "  update      更新服务"
    echo "  help        显示帮助信息"
    echo ""
}

# 主函数
main() {
    local command=$1

    case $command in
        "build")
            check_prerequisites
            build_images
            ;;
        "start")
            check_prerequisites
            start_services
            ;;
        "stop")
            stop_services
            ;;
        "restart")
            stop_services
            start_services
            ;;
        "logs")
            view_logs
            ;;
        "status")
            docker-compose ps
            ;;
        "backup")
            backup_database
            ;;
        "restore")
            restore_database $2
            ;;
        "update")
            update_services
            ;;
        "help"|"")
            show_help
            ;;
        *)
            log_error "未知命令: $command"
            show_help
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"