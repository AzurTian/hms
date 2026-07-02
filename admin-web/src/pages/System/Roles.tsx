import { api } from '@/services/api';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { Button, Form, Input, Modal, Select, Switch, message } from 'antd';
import { useEffect, useState } from 'react';

export default function Roles() {
  const [roles, setRoles] = useState<any[]>([]);
  const [menus, setMenus] = useState<any[]>([]);
  const [editing, setEditing] = useState<any>();
  const [form] = Form.useForm();

  const load = async () => {
    setRoles(await api('/api/system/roles'));
    setMenus(await api('/api/system/menus'));
  };
  useEffect(() => { load(); }, []);

  return (
    <PageContainer title="Roles and Permissions" extra={<Button type="primary" onClick={() => setEditing({ enabled: true })}>New role</Button>}>
      <ProTable
        className="hms-panel"
        search={false}
        dataSource={roles}
        rowKey="id"
        columns={[
          { title: 'Code', dataIndex: 'code' },
          { title: 'Name', dataIndex: 'name' },
          { title: 'Enabled', dataIndex: 'enabled', render: (_, record) => <Switch checked={record.enabled} disabled /> },
          { title: 'Actions', valueType: 'option', render: (_, record) => <Button size="small" onClick={() => { setEditing(record); form.setFieldsValue(record); }}>Edit</Button> }
        ]}
      />
      <Modal title="Role" open={!!editing} onCancel={() => setEditing(undefined)} onOk={async () => {
        const values = await form.validateFields();
        await api('/api/system/roles', { method: 'POST', data: { ...editing, ...values } });
        if (editing?.id && values.menuIds) {
          await api(`/api/system/roles/${editing.id}/menus`, { method: 'POST', data: { ids: values.menuIds } });
        }
        message.success('Role saved');
        setEditing(undefined);
        load();
      }}>
        <Form form={form} layout="vertical">
          <Form.Item name="code" label="Code" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="name" label="Name" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="enabled" label="Enabled" valuePropName="checked"><Switch /></Form.Item>
          <Form.Item name="menuIds" label="Permission menus"><Select mode="multiple" options={menus.map((menu) => ({ label: menu.permission || menu.title, value: menu.id }))} /></Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
}
