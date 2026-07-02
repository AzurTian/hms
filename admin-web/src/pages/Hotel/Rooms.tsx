import { api } from '@/services/api';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { Button, Form, Input, Modal, Select, Space, Tag, message } from 'antd';
import { useEffect, useState } from 'react';

const statuses = ['VACANT_CLEAN', 'VACANT_DIRTY', 'OCCUPIED', 'OCCUPIED_DIRTY', 'CLEANING', 'MAINTENANCE', 'OUT_OF_SERVICE', 'RESERVED'];

export default function Rooms() {
  const [floors, setFloors] = useState<any[]>([]);
  const [rooms, setRooms] = useState<any[]>([]);
  const [floorId, setFloorId] = useState<number>();
  const [editing, setEditing] = useState<any>();
  const [form] = Form.useForm();

  const loadFloors = async () => {
    const allFloors = await api<any[]>('/api/hotel/floors');
    setFloors(allFloors);
    if (allFloors[0]) setFloorId(allFloors[0].id);
  };
  const loadRooms = async (id?: number) => {
    if (id) setRooms(await api(`/api/hotel/rooms?floorId=${id}`));
  };
  useEffect(() => { loadFloors(); }, []);
  useEffect(() => { loadRooms(floorId); }, [floorId]);

  return (
    <PageContainer title="Rooms" extra={<Space><Select style={{ width: 180 }} value={floorId} onChange={setFloorId} options={floors.map((f) => ({ label: f.name, value: f.id }))} /><Button type="primary" onClick={() => setEditing({ floorId })}>New room</Button></Space>}>
      <ProTable
        className="hms-panel"
        search={false}
        dataSource={rooms}
        rowKey="id"
        columns={[
          { title: 'Room', dataIndex: 'roomNo' },
          { title: 'Status', dataIndex: 'status', render: (_, record) => <Tag>{record.status}</Tag> },
          { title: 'Remark', dataIndex: 'remark' },
          { title: 'Actions', valueType: 'option', render: (_, record) => (
            <Space>
              <Button size="small" onClick={() => { setEditing(record); form.setFieldsValue(record); }}>Edit</Button>
              <Select size="small" placeholder="Set status" style={{ width: 170 }} options={statuses.map((s) => ({ label: s, value: s }))} onChange={async (status) => { await api(`/api/hotel/rooms/${record.id}/status`, { method: 'PUT', data: { status, sourceClient: 'admin' } }); message.success('Updated'); loadRooms(floorId); }} />
            </Space>
          ) }
        ]}
      />
      <Modal title="Room" open={!!editing} onCancel={() => setEditing(undefined)} onOk={async () => {
        const values = await form.validateFields();
        await api('/api/hotel/rooms', { method: 'POST', data: { ...editing, ...values } });
        message.success('Room saved');
        setEditing(undefined);
        loadRooms(floorId);
      }}>
        <Form form={form} layout="vertical">
          <Form.Item name="hotelId" label="Hotel ID" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="buildingId" label="Building ID" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="floorId" label="Floor ID" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="roomTypeId" label="Room type ID" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="roomNo" label="Room number" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="status" label="Status" initialValue="VACANT_CLEAN"><Select options={statuses.map((s) => ({ label: s, value: s }))} /></Form.Item>
          <Form.Item name="remark" label="Remark"><Input.TextArea /></Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
}
