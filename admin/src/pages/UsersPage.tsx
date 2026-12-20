import { useState } from 'react'
import { Alert, Card, Input, Space, Table, Tag, Typography, type TableColumnsType } from 'antd'
import { useQuery } from '@tanstack/react-query'
import { apiFetch } from '../api/client'
import type { AdminUserRow, PageResult } from '../api/types'
import { formatDateTime } from '../utils/format'

const sexLabel: Record<string, string> = {
  MALE: '男',
  FEMALE: '女',
  UNKNOWN: '未知',
}

const columns: TableColumnsType<AdminUserRow> = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '手机号', dataIndex: 'phone', key: 'phone', width: 150 },
  {
    title: '姓名',
    dataIndex: 'name',
    key: 'name',
    render: (name: string | null) => name ?? '—',
  },
  {
    title: '年龄',
    dataIndex: 'age',
    key: 'age',
    width: 100,
    render: (age: number | null) => (age == null ? '—' : `${age} 岁`),
  },
  {
    title: '性别',
    dataIndex: 'sex',
    key: 'sex',
    width: 90,
    render: (sex: string | null) => (sex ? sexLabel[sex] ?? sex : '—'),
  },
  {
    title: '状态',
    dataIndex: 'status',
    key: 'status',
    width: 100,
    render: (status: string) =>
      status === 'ACTIVE' ? <Tag color="green">正常</Tag> : <Tag>已停用</Tag>,
  },
  {
    title: '注册时间',
    dataIndex: 'createdAt',
    key: 'createdAt',
    width: 190,
    render: (createdAt: string) => formatDateTime(createdAt),
  },
]

export function UsersPage() {
  const [keyword, setKeyword] = useState('')
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(20)

  const usersQuery = useQuery({
    queryKey: ['admin', 'users', keyword, page, size],
    queryFn: () =>
      apiFetch<PageResult<AdminUserRow>>(
        `/admin/users?page=${page}&size=${size}${keyword ? `&keyword=${encodeURIComponent(keyword)}` : ''}`,
      ),
  })

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      <div>
        <Typography.Title level={4} style={{ margin: 0 }}>
          用户与单位
        </Typography.Title>
        <Typography.Text type="secondary">按手机号或姓名检索注册用户。</Typography.Text>
      </div>

      <Card>
        <Space style={{ marginBottom: 16 }}>
          <Input.Search
            allowClear
            placeholder="姓名或手机号"
            style={{ width: 280 }}
            onSearch={(value) => {
              setKeyword(value.trim())
              setPage(0)
            }}
          />
        </Space>

        {usersQuery.isError ? (
          <Alert
            type="error"
            showIcon
            style={{ marginBottom: 16 }}
            message="用户列表加载失败"
            description={(usersQuery.error as Error).message}
          />
        ) : null}

        <Table
          rowKey="id"
          size="middle"
          loading={usersQuery.isLoading}
          columns={columns}
          dataSource={usersQuery.data?.items ?? []}
          pagination={{
            current: page + 1,
            pageSize: size,
            total: usersQuery.data?.total ?? 0,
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
