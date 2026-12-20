import { Alert, Card, Col, Row, Space, Statistic, Table, Tag, Typography, type TableColumnsType } from 'antd'
import { useQuery } from '@tanstack/react-query'
import { apiFetch } from '../api/client'
import type { AdminDashboardRecent, AdminDashboardSummary, AppointmentStatus } from '../api/types'
import { formatDateTime } from '../utils/format'

const statusMeta: Record<AppointmentStatus, { color: string; label: string }> = {
  PENDING: { color: 'gold', label: '待处理' },
  CONFIRMED: { color: 'blue', label: '已确认' },
  COMPLETED: { color: 'green', label: '已完成' },
  CANCELLED: { color: 'red', label: '已取消' },
}

const columns: TableColumnsType<AdminDashboardRecent> = [
  { title: '用户', dataIndex: 'userName', key: 'userName', render: (value: string | null) => value ?? '未填写' },
  { title: '医院', dataIndex: 'hospital', key: 'hospital' },
  {
    title: '预约时间',
    dataIndex: 'scheduledAt',
    key: 'scheduledAt',
    render: (value: string) => formatDateTime(value),
  },
  {
    title: '状态',
    dataIndex: 'status',
    key: 'status',
    render: (status: AppointmentStatus) => (
      <Tag color={statusMeta[status]?.color}>{statusMeta[status]?.label ?? status}</Tag>
    ),
  },
]

export function DashboardPage() {
  const dashboardQuery = useQuery({
    queryKey: ['admin', 'dashboard'],
    queryFn: () => apiFetch<AdminDashboardSummary>('/admin/dashboard'),
  })

  const data = dashboardQuery.data

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      <div>
        <Typography.Title level={4} style={{ margin: 0 }}>
          仪表盘
        </Typography.Title>
        <Typography.Text type="secondary">用户、预约、视力记录与反馈的实时统计。</Typography.Text>
      </div>

      {dashboardQuery.isError ? (
        <Alert
          type="error"
          showIcon
          message="仪表盘数据加载失败"
          description={(dashboardQuery.error as Error).message}
        />
      ) : null}

      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={dashboardQuery.isLoading}>
            <Statistic title="用户总数" value={data?.userCount ?? 0} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={dashboardQuery.isLoading}>
            <Statistic title="待处理预约" value={data?.pendingAppointments ?? 0} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={dashboardQuery.isLoading}>
            <Statistic title="今日视力记录" value={data?.todayVisionRecords ?? 0} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={dashboardQuery.isLoading}>
            <Statistic title="待处理反馈" value={data?.openFeedback ?? 0} />
          </Card>
        </Col>
      </Row>

      <Card title="最近预约">
        <Table
          rowKey="id"
          size="middle"
          loading={dashboardQuery.isLoading}
          pagination={false}
          columns={columns}
          dataSource={data?.recentAppointments ?? []}
        />
      </Card>
    </Space>
  )
}
