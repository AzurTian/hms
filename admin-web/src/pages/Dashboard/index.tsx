import { api } from '@/services/api';
import { PageContainer, StatisticCard } from '@ant-design/pro-components';
import { useRequest } from '@umijs/max';
import { Col, Row, Table } from 'antd';

const statusLabels: Record<string, string> = {
  VACANT_CLEAN: 'Vacant clean',
  VACANT_DIRTY: 'Vacant dirty',
  OCCUPIED: 'Occupied',
  OCCUPIED_DIRTY: 'Occupied dirty',
  CLEANING: 'Cleaning',
  MAINTENANCE: 'Maintenance',
  OUT_OF_SERVICE: 'Out of service',
  RESERVED: 'Reserved'
};

export default function Dashboard() {
  const { data, loading } = useRequest(() => api<Record<string, number>>('/api/dashboard/room-status'));
  const counts = (data && typeof data === 'object' ? data : {}) as Record<string, number>;
  const rows = Object.entries(counts).map(([status, count]) => ({ status, count }));
  const occupied = (counts.OCCUPIED || 0) + (counts.OCCUPIED_DIRTY || 0);
  const total = Object.values(counts).reduce((sum, value) => sum + value, 0);

  return (
    <PageContainer title="Dashboard">
      <Row gutter={[16, 16]}>
        <Col xs={24} md={8}><StatisticCard statistic={{ title: 'Total rooms', value: total }} /></Col>
        <Col xs={24} md={8}><StatisticCard statistic={{ title: 'Occupied', value: occupied }} /></Col>
        <Col xs={24} md={8}><StatisticCard statistic={{ title: 'Needs attention', value: (counts.VACANT_DIRTY || 0) + (counts.MAINTENANCE || 0) }} /></Col>
      </Row>
      <Table
        className="hms-panel"
        style={{ marginTop: 16 }}
        loading={loading}
        dataSource={rows}
        rowKey="status"
        pagination={false}
        columns={[
          { title: 'Status', dataIndex: 'status', render: (value) => statusLabels[value as string] || value },
          { title: 'Rooms', dataIndex: 'count', width: 160 }
        ]}
      />
    </PageContainer>
  );
}
