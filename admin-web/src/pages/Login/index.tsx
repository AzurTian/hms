import { LockOutlined, UserOutlined } from '@ant-design/icons';
import { history, useModel } from '@umijs/max';
import { Button, Form, Input, message } from 'antd';
import { ShieldCheck } from 'lucide-react';
import { api } from '@/services/api';
import './style.less';

type CurrentUser = {
  admin?: boolean;
  displayName?: string;
  permissions?: string[];
};

export default function Login() {
  const [form] = Form.useForm();
  const { setInitialState } = useModel('@@initialState');

  const onFinish = async (values: any) => {
    try {
      const data = await api<{ token: string; user: CurrentUser }>('/api/auth/login', { method: 'POST', data: values });
      localStorage.setItem('hms_token', data.token);
      await setInitialState({ currentUser: data.user });
      history.replace('/dashboard');
    } catch (error: any) {
      message.error(error.message);
    }
  };

  return (
    <main className="login-shell">
      <section className="login-copy">
        <div className="login-mark"><ShieldCheck size={22} /> HMS</div>
        <h1>Hotel command console</h1>
        <p>Rooms, staff, permissions, imports, exports, and audit trails in one operational workspace.</p>
      </section>
      <Form form={form} className="login-card" layout="vertical" initialValues={{ username: 'manager', password: 'Manager@123' }} onFinish={onFinish}>
        <Form.Item name="username" label="Username" rules={[{ required: true }]}>
          <Input prefix={<UserOutlined />} autoComplete="username" />
        </Form.Item>
        <Form.Item name="password" label="Password" rules={[{ required: true }]}>
          <Input.Password prefix={<LockOutlined />} autoComplete="current-password" />
        </Form.Item>
        <Button block type="primary" htmlType="submit">Sign in</Button>
      </Form>
    </main>
  );
}
