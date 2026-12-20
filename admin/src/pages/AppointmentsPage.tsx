import { useState } from 'react'
import {
  Alert,
  Button,
  Card,
  message,
  Popconfirm,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  type TableColumnsType,
} from 'antd'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { apiFetch } from '../api/client'
import type { AdminAppointmentRow, AppointmentStatus, PageResult } from '../api/types'
import { formatDateTime } from '../utils/format'

const statusMeta: Record<AppointmentStatus, { color: string; label: string }> = {
  PENDING: { color: 'gold', label: '待处理' },
  CONFIRMED: { color: 'blue', label: '已确认' },
  COMPLETED: { color: 'green', label: '已完成' },
  CANCELLED: { color: 'red', label: '已取消' },
}

const baseColumns: TableColumnsType<AdminAppointmentRow> = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  {
    title: '用户',
    key: 'user',
    render: (_, record) => (
      <Space direction="vertical" size={0}>
        <span>{record.userName ?? '未填写'}</span>
        <Typography.Text type="secondary" style={{ fontSize: 12 }}>
          {record.userPhone ?? `用户 #${record.userId}`}
        </Typography.Text>
      </Space>
    ),
  },
  {
    title: '医院 / 医师',
    key: 'hospital',
    render: (_, record) => (
      <Space direction="vertical" size={0}>
        <span>{record.hospital}</span>
        <Typography.Text type="secondary" style={{ fontSize: 12 }}>
          {record.physician} · {record.type}
        </Typography.Text>
      </Space>
    ),
  },
  { title: '就诊人', dataIndex: 'familyMember', key: 'familyMember', width: 110 },
  { title: '联系电话', dataIndex: 'contactNumber', key: 'contactNumber', width: 140 },
  {
    title: '预约时间',
    dataIndex: 'scheduledAt',
    key: 'scheduledAt',
    width: 180,
    render: (scheduledAt: string) => formatDateTime(scheduledAt),
  },
  {
    title: '状态',
    dataIndex: 'status',
    key: 'status',
    width: 110,
    render: (status: AppointmentStatus) => (
      <Tag color={statusMeta[status]?.color}>{statusMeta[status]?.label ?? status}</Tag>
    ),
  },
  {
    title: '提交时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
    width: 180,
    render: (createdAt: string) => formatDateTime(createdAt),
  },
]

export function AppointmentsPage() {
  const queryClient = useQueryClient()
  const [messageApi, contextHolder] = message.useMessage()
  const [status, setStatus] = useState<'ALL' | AppointmentStatus>('ALL')
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(20)

  const appointmentsQuery = useQuery({
    queryKey: ['admin', 'appointments', status, page, size],
    queryFn: () =>
      apiFetch<PageResult<AdminAppointmentRow>>(
        `/admin/appointments?page=${page}&size=${size}${status === 'ALL' ? '' : `&status=${status}`}`,
      ),
  })

  const statusMutation = useMutation({
    mutationFn: (payload: { id: number; status: AppointmentStatus; cancelReason?: string }) =>
      apiFetch<AdminAppointmentRow>(`/admin/appointments/${payload.id}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status: payload.status, cancelReason: payload.cancelReason }),
      }),
    onSuccess: (row) => {
      void queryClient.invalidateQueries({ queryKey: ['admin', 'appointments'] })
      messageApi.success(`预约 #${row.id} 已更新为${statusMeta[row.status]?.label ?? row.status}`)
    },
    onError: (error: Error) => messageApi.error(error.message),
  })

  const columns: TableColumnsType<AdminAppointmentRow> = [
    ...baseColumns,
    {
      title: '操作',
      key: 'actions',
      width: 210,
      render: (_, record) => {
        if (record.status === 'COMPLETED' || record.status === 'CANCELLED') {
          return <Typography.Text type="secondary">—</Typography.Text>
        }
        const loading = statusMutation.isPending && statusMutation.variables?.id === record.id
        return (
          <Space size={4} wrap>
            {record.status === 'PENDING' ? (
              <Button
                size="small"
                type="primary"
                loading={loading}
                onClick={() => statusMutation.mutate({ id: record.id, status: 'CONFIRMED' })}
              >
                确认
              </Button>
            ) : null}
            <Button
              size="small"
              loading={loading}
              onClick={() => statusMutation.mutate({ id: record.id, status: 'COMPLETED' })}
            >
              完成
            </Button>
            <Popconfirm
              title="确认取消该预约？"
              okText="取消预约"
              cancelText="返回"
              onConfirm={() =>
                statusMutation.mutate({
                  id: record.id,
                  status: 'CANCELLED',
                  cancelReason: '管理端取消',
                })
              }
            >
              <Button size="small" danger loading={loading}>
                取消
              </Button>
            </Popconfirm>
          </Space>
        )
      },
    },
  ]

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      {contextHolder}
      <div>
        <Typography.Title level={4} style={{ margin: 0 }}>
          预约管理
        </Typography.Title>
        <Typography.Text type="secondary">查看用户提交的预约，按状态筛选并推进处理进度。</Typography.Text>
      </div>

      <Card>
        <Space style={{ marginBottom: 16 }}>
          <Select
            value={status}
            style={{ width: 160 }}
            onChange={(value) => {
              setStatus(value as 'ALL' | AppointmentStatus)
              setPage(0)
            }}
            options={[
              { value: 'ALL', label: '全部状态' },
              { value: 'PENDING', label: '待处理' },
              { value: 'CONFIRMED', label: '已确认' },
              { value: 'COMPLETED', label: '已完成' },
              { value: 'CANCELLED', label: '已取消' },
            ]}
          />
        </Space>

        {appointmentsQuery.isError ? (
          <Alert
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            message="预约列表加载失败"
            description={(appointmentsQuery.error as Error).message}
          />
        ) : null}

        <Table
          rowKey="id"
          size="middle"
          loading={appointmentsQuery.isLoading}
          columns={columns}
          dataSource={appointmentsQuery.data?.items ?? []}
          pagination={{
            current: page + 1,
            pageSize: size,
            total: appointmentsQuery.data?.total ?? 0,
            showSizeChanger: true,
            showTotal: (total) => `共 ${total} 条`,
            onChange: (nextPage, nextSize) => {
              setPage(nextPage - 1)
              setSize(nextSize)
            },
          }}
        />
      </Card>
    </Space>
  )
}
