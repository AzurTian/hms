import { api } from '@/services/api';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { Button, Form, Input, Modal, Select, Space, Switch, message } from 'antd';
import { useEffect, useState } from 'react';

export default function Users() {
  const [users, setUsers] = useState<any[]>([]);
  const [roles, setRoles] = useState<any[]>([]);
  const [open, setOpen] = useState(false);
  const [form] = Form.useForm();

  const load = async () => {
    setUsers(await api('/api/system/users'));
    setRoles(await api('/api/system/roles'));
  };

  useEffect(() => { load(); }, []);

  const create = async () => {
    const values = await form.validateFields();
    await api('/api/system/users', { method: 'POST', data: { user: values.user, roleIds: values.roleIds } });
    message.success('Account created');
    setOpen(false);
    form.resetFields();
    load();
  };

  return (
    <PageContainer title="Staff Accounts" extra={<Button type="primary" onClick={() => setOpen(true)}>New account</Button>}>
      <ProTable
        className="hms-panel"
        search={false}
        dataSource={users}
        rowKey="id"
        columns={[
          { title: 'Username', dataIndex: 'username' },
          { title: 'Name', dataIndex: 'displayName' },
          { title: 'Phone', dataIndex: 'phone' },
          { title: 'Enabled', dataIndex: 'enabled', render: (_, record) => <Switch checked={record.enabled} disabled /> },
          { title: 'Actions', valueType: 'option', render: (_, record) => (
            <Space>
              <Button size="small" onClick={async () => { await api(`/api/system/users/${record.id}/reset-password`, { method: 'POST', data: { password: 'Change@123' } }); message.success('Password reset'); }}>Reset</Button>
            </Space>
          ) }
        ]}
      />
      <Modal title="Create staff account" open={open} onCancel={() => setOpen(false)} onOk={create}>
        <Form form={form} layout="vertical">
          <Form.Item name={['user', 'username']} label="Username" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name={['user', 'displayName']} label="Display name" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name={['user', 'phone']} label="Phone"><Input /></Form.Item>
          <Form.Item name={['user', 'password']} label="Initial password" rules={[{ required: true }]}><Input.Password /></Form.Item>
          <Form.Item name={['user', 'enabled']} label="Enabled" initialValue valuePropName="checked"><Switch /></Form.Item>
          <Form.Item name="roleIds" label="Roles" rules={[{ required: true }]}><Select mode="multiple" options={roles.map((role) => ({ label: role.name, value: role.id }))} /></Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
}
