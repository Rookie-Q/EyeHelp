import { Card, Space, Table, Tabs, Typography, type TableColumnsType } from 'antd'

interface ArticleRow {
  id: number
  title: string
  publishedAt: string
}

interface PrescriptionRow {
  id: number
  name: string
  function: string
}

interface StandardRow {
  id: number
  type: string
  title: string
}

const articleColumns: TableColumnsType<ArticleRow> = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '发布时间', dataIndex: 'publishedAt', key: 'publishedAt' },
]

const prescriptionColumns: TableColumnsType<PrescriptionRow> = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '处方名', dataIndex: 'name', key: 'name' },
  { title: '主治功能', dataIndex: 'function', key: 'function' },
]

const standardColumns: TableColumnsType<StandardRow> = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
  { title: '类型', dataIndex: 'type', key: 'type' },
  { title: '标题', dataIndex: 'title', key: 'title' },
]

export function ContentPage() {
  const items = [
    {
      key: 'articles',
      label: '文章',
      children: (
        <Table
          rowKey="id"
          size="middle"
          columns={articleColumns}
          pagination={false}
          dataSource={[
            { id: 1, title: '青少年近视防控要点', publishedAt: '2026-12-01' },
            { id: 2, title: '户外活动与视力健康', publishedAt: '2026-12-05' },
          ]}
        />
      ),
    },
    {
      key: 'prescriptions',
      label: '中药配伍',
      children: (
        <Table
          rowKey="id"
          size="middle"
          columns={prescriptionColumns}
          pagination={false}
          dataSource={[
            { id: 1, name: '加味定志丸', function: '过虑多思，能近怯远症' },
            { id: 2, name: '益气增视丸', function: '促进细胞免疫功能' },
          ]}
        />
      ),
    },
    {
      key: 'standards',
      label: '视力标准',
      children: (
        <Table
          rowKey="id"
          size="middle"
          columns={standardColumns}
          pagination={false}
          dataSource={[
            { id: 1, type: '儿童', title: '学龄前儿童视力标准' },
            { id: 2, type: '青少年', title: '青少年视力发育标准' },
          ]}
        />
      ),
    },
  ]

  return (
    <Space direction="vertical" size="large" style={{ width: '100%' }}>
      <div>
        <Typography.Title level={4} style={{ margin: 0 }}>
          内容管理
        </Typography.Title>
        <Typography.Text type="secondary">
          阶段 0 占位内容，阶段 4 接入内容 CRUD 与发布。
        </Typography.Text>
      </div>

      <Card>
        <Tabs items={items} />
      </Card>
    </Space>
  )
}
