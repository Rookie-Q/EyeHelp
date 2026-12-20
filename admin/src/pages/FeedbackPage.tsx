import { useState } from 'react'
import {
  Alert,
  Button,
  Card,
  Input,
  Modal,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message,
  type TableColumnsType,
} from 'antd'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { apiFetch } from '../api/client'
import type { AdminFeedbackRow, FeedbackStatus, PageResult } from '../api/types'
import { formatDateTime } from '../utils/format'

const typeMeta: Record<AdminFeedbackRow['type'], { color: string; label: string }> = {
  SUGGESTION: { color: 'blue', label: '建议' },
  COMPLAINT: { color: 'red', label: '投诉' },
}

const statusMeta: Record<FeedbackStatus, { color: string; label: string }> = {
  OPEN: { color: 'gold', label: '待处理' },
  REPLIED: { color: 'green', label: '已回复' },
}

export function FeedbackPage() {
  const queryClient = useQueryClient()
  const [messageApi, contextHolder] = message.useMessage()
  const [status, setStatus] = useState<'ALL' | FeedbackStatus>('ALL')
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(20)
  const [replyTarget, setReplyTarget] = useState<AdminFeedbackRow | null>(null)
  const [replyText, setReplyText] = useState('')

  const feedbackQuery = useQuery({
    queryKey: ['admin', 'feedback', status, page, size],
    queryFn: () =>
      apiFetch<PageResult<AdminFeedbackRow>>(
        `/admin/feedback?page=${page}&size=${size}${status === 'ALL' ? '' : `&status=${status}`}`,
      ),
  })

  const replyMutation = useMutation({
    mutationFn: (payload: { id: number; reply: string }) =>
      apiFetch<AdminFeedbackRow>(`/admin/feedback/${payload.id}/reply`, {
        method: 'POST',
        body: JSON.stringify({ reply: payload.reply }),
      }),
    onSuccess: (row) => {
      setReplyTarget(null)
      setReplyText('')
      void queryClient.invalidateQueries({ queryKey: ['admin', 'feedback'] })
      messageApi.success(`反馈 #${row.id} 已回复`)
    },
    onError: (error: Error) => messageApi.error(error.message),
  })

  function openReply(row: AdminFeedbackRow) {
    setReplyTarget(row)
    setReplyText(row.reply ?? '')
  }

  const columns: TableColumnsType<AdminFeedbackRow> = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 70 },
    {
      title: '用户',
      key: 'user',
      width: 150,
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
      title: '类型',
      dataIndex: 'type',
      key: 'type',
      width: 90,
      render: (type: AdminFeedbackRow['type']) => (
        <Tag color={typeMeta[type]?.color}>{typeMeta[type]?.label ?? type}</Tag>
      ),
    },
    {
      title: '内容',
      dataIndex: 'content',
      key: 'content',
      render: (content: string) => <Typography.Paragraph style={{ marginBottom: 0 }}>{content}</Typography.Paragraph>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 100,
      render: (value: FeedbackStatus) => (
        <Tag color={statusMeta[value]?.color}>{statusMeta[value]?.label ?? value}</Tag>
      ),
    },
    {
      title: '回复',
      key: 'reply',
      width: 240,
      render: (_, record) =>
        record.reply ? (
          <Space direction="vertical" size={0}>
            <span>{record.reply}</span>
            <Typography.Text type="secondary" style={{ fontSize: 12 }}>
              {record.handledAt ? formatDateTime(record.handledAt) : ''}
            </Typography.Text>
          </Space>
        ) : (
          <Typography.Text type="secondary">尚未回复</Typography.Text>
        ),
    },
    {
      title: '提交时间',
      dataIndex: 'createdAt',
      key: 'createdAt',
      width: 170,
      render: (createdAt: string) => formatDateTime(createdAt),
    },
    {
      title: '操作',
      key: 'actions',
      width: 110,
      render: (_, record) => (
        <Button size="small" type={record.status === 'OPEN' ? 'primary' : 'default'} onClick={() => openReply(record)}>
          {record.status === 'OPEN' ? '回复' : '修改回复'}
        </Button>
      ),
    },
  ]

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      {contextHolder}
      <div>
        <Typography.Title level={4} style={{ margin: 0 }}>
          反馈管理
        </Typography.Title>
        <Typography.Text type="secondary">查看用户提交的建议与投诉，回复后状态变为已回复。</Typography.Text>
      </div>

      <Card>
        <Space style={{ marginBottom: 16 }}>
          <Select
            value={status}
            style={{ width: 160 }}
            onChange={(value) => {
              setStatus(value as 'ALL' | FeedbackStatus)
              setPage(0)
            }}
            options={[
              { value: 'ALL', label: '全部状态' },
              { value: 'OPEN', label: '待处理' },
              { value: 'REPLIED', label: '已回复' },
            ]}
          />
        </Space>

        {feedbackQuery.isError ? (
          <Alert
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            message="反馈列表加载失败"
            description={(feedbackQuery.error as Error).message}
          />
        ) : null}

        <Table
          rowKey="id"
          size="middle"
          loading={feedbackQuery.isLoading}
          columns={columns}
          dataSource={feedbackQuery.data?.items ?? []}
          pagination={{
            current: page + 1,
            pageSize: size,
            total: feedbackQuery.data?.total ?? 0,
            showSizeChanger: true,
            showTotal: (total) => `共 ${total} 条`,
            onChange: (nextPage, nextSize) => {
              setPage(nextPage - 1)
              setSize(nextSize)
            },
          }}
        />
      </Card>

      <Modal
        title={replyTarget ? `回复反馈 #${replyTarget.id}` : '回复反馈'}
        open={replyTarget !== null}
        okText="提交回复"
        cancelText="取消"
        confirmLoading={replyMutation.isPending}
        onCancel={() => {
          setReplyTarget(null)
          setReplyText('')
        }}
        onOk={() => {
          if (!replyTarget) return
          const trimmed = replyText.trim()
          if (!trimmed) {
            messageApi.warning('请填写回复内容')
            return
          }
          replyMutation.mutate({ id: replyTarget.id, reply: trimmed })
        }}
      >
        <Space direction="vertical" size="middle" style={{ width: '100%' }}>
          <Typography.Text type="secondary">{replyTarget?.content}</Typography.Text>
          <Input.TextArea
            rows={4}
            maxLength={1000}
            showCount
            value={replyText}
            placeholder="填写处理结果或说明"
            onChange={(event) => setReplyText(event.target.value)}
          />
        </Space>
      </Modal>
    </Space>
  )
}
