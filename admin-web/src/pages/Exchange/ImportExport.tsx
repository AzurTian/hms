import { api } from '@/services/api';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { Button, InputNumber, Space, Upload, message } from 'antd';
import { Download, UploadCloud } from 'lucide-react';
import { useEffect, useState } from 'react';

const token = () => localStorage.getItem('hms_token') || '';

export default function ImportExport() {
  const [jobs, setJobs] = useState<any[]>([]);
  const [floorId, setFloorId] = useState<number>(1);
  const load = () => api<any[]>('/api/files/jobs').then(setJobs);
  useEffect(() => { load(); }, []);

  return (
    <PageContainer title="Import / Export">
      <Space wrap style={{ marginBottom: 16 }}>
        <Button icon={<Download size={16} />} href="/api/files/templates/rooms">Room template</Button>
        <Button icon={<Download size={16} />} href="/api/files/templates/staff">Staff template</Button>
        <Upload name="file" action="/api/files/imports/rooms" headers={{ Authorization: `Bearer ${token()}` }} showUploadList={false} onChange={({ file }) => { if (file.status === 'done') { message.success('Room import complete'); load(); } }}>
          <Button icon={<UploadCloud size={16} />}>Import rooms</Button>
        </Upload>
        <Upload name="file" action="/api/files/imports/staff" headers={{ Authorization: `Bearer ${token()}` }} showUploadList={false} onChange={({ file }) => { if (file.status === 'done') { message.success('Staff import complete'); load(); } }}>
          <Button icon={<UploadCloud size={16} />}>Import staff</Button>
        </Upload>
        <InputNumber min={1} value={floorId} onChange={(value) => setFloorId(Number(value || 1))} />
        <Button icon={<Download size={16} />} href={`/api/files/exports/rooms?floorId=${floorId}`}>Export rooms</Button>
        <Button icon={<Download size={16} />} href="/api/files/exports/staff">Export staff</Button>
        <Button icon={<Download size={16} />} href={`/api/files/exports/check-ins?floorId=${floorId}`}>Export check-ins</Button>
        <Button icon={<Download size={16} />} href={`/api/files/exports/operation-logs?floorId=${floorId}`}>Export logs</Button>
      </Space>
      <ProTable
        className="hms-panel"
        search={false}
        dataSource={jobs}
        rowKey="id"
        columns={[
          { title: 'Type', dataIndex: 'jobType' },
          { title: 'File', dataIndex: 'fileName' },
          { title: 'Status', dataIndex: 'status' },
          { title: 'Success', dataIndex: 'successCount' },
          { title: 'Failed', dataIndex: 'failureCount' },
          { title: 'Errors', dataIndex: 'errorDetails', ellipsis: true }
        ]}
      />
    </PageContainer>
  );
}
