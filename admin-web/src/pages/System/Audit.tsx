import { api } from '@/services/api';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { Tag } from 'antd';
import { useEffect, useState } from 'react';

export default function Audit() {
  const [data, setData] = useState<any[]>([]);
  useEffect(() => { api<any>('/api/system/audit-logs').then((page) => setData(page.content || page)); }, []);
  return (
    <PageContainer title="Audit Logs">
      <ProTable
        className="hms-panel"
        search={false}
        dataSource={data}
        rowKey="id"
        columns={[
          { title: 'Type', dataIndex: 'type' },
          { title: 'Actor', dataIndex: 'actorUsername' },
          { title: 'Target', dataIndex: 'target' },
          { title: 'Result', dataIndex: 'success', render: (_, record) => <Tag color={record.success ? 'green' : 'red'}>{record.success ? 'Success' : 'Failed'}</Tag> },
          { title: 'Detail', dataIndex: 'detail' }
        ]}
      />
    </PageContainer>
  );
}
