import React from 'react';
import ReactDOM from 'react-dom/client';
import { Brush, CheckCircle2, DoorOpen, LogOut, ShieldAlert, Sparkles, Wrench } from 'lucide-react';
import { api, has, Room, RoomStatus, websocketUrl } from './api';
import { useStore } from './store';
import './styles.css';

const statusMeta: Record<RoomStatus, { label: string; icon: React.ReactNode }> = {
  VACANT_CLEAN: { label: 'Vacant clean', icon: <Sparkles /> },
  VACANT_DIRTY: { label: 'Vacant dirty', icon: <Brush /> },
  OCCUPIED: { label: 'Occupied', icon: <DoorOpen /> },
  OCCUPIED_DIRTY: { label: 'Occupied dirty', icon: <DoorOpen /> },
  CLEANING: { label: 'Cleaning', icon: <Brush /> },
  MAINTENANCE: { label: 'Maintenance', icon: <Wrench /> },
  OUT_OF_SERVICE: { label: 'Out of service', icon: <ShieldAlert /> },
  RESERVED: { label: 'Reserved', icon: <CheckCircle2 /> }
};

function Login() {
  const setUser = useStore((s) => s.setUser);
  const [error, setError] = React.useState('');
  const submit = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      const data = await api<{ token: string; user: any }>('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username: form.get('username'), password: form.get('password') })
      });
      localStorage.setItem('hms_staff_token', data.token);
      setUser(data.user);
    } catch (err: any) {
      setError(err.message);
    }
  };
  return (
    <main className="login">
      <section>
        <p className="eyebrow">HMS STAFF</p>
        <h1>Floor workbench</h1>
        <p className="lead">Fast room status operations for desktop, tablet, and phone shifts.</p>
      </section>
      <form className="login-form" onSubmit={submit}>
        <input name="username" defaultValue="staff" aria-label="Username" />
        <input name="password" defaultValue="Staff@123" type="password" aria-label="Password" />
        {error && <p className="error">{error}</p>}
        <button>Sign in</button>
      </form>
    </main>
  );
}

function useBootstrap() {
  const { user, setUser, setRooms, upsertRoom } = useStore();
  const [floorId, setFloorId] = React.useState(1);
  const [floors, setFloors] = React.useState<any[]>([]);

  React.useEffect(() => {
    if (!localStorage.getItem('hms_staff_token') || user) return;
    api<any>('/api/system/me').then(setUser).catch(() => localStorage.removeItem('hms_staff_token'));
  }, [setUser, user]);

  React.useEffect(() => {
    if (!user) return;
    api<any[]>('/api/hotel/floors').then((items) => {
      setFloors(items);
      if (items[0]) setFloorId(items[0].id);
    });
  }, [user]);

  React.useEffect(() => {
    if (!user || !floorId) return;
    api<Room[]>(`/api/hotel/rooms?floorId=${floorId}`).then(setRooms);
  }, [floorId, setRooms, user]);

  React.useEffect(() => {
    if (!user) return;
    let socket: WebSocket | undefined;
    let retry: number | undefined;
    const connect = () => {
      socket = new WebSocket(websocketUrl(`/room?token=${localStorage.getItem('hms_staff_token')}`));
      socket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        if (message.type === 'room-status') upsertRoom({ id: message.data.roomId, status: message.data.newStatus });
      };
      socket.onclose = () => { retry = window.setTimeout(connect, 1800); };
      const heartbeat = window.setInterval(() => socket?.readyState === WebSocket.OPEN && socket.send('ping'), 25000);
      socket.addEventListener('close', () => window.clearInterval(heartbeat));
    };
    connect();
    return () => { if (retry) window.clearTimeout(retry); socket?.close(); };
  }, [upsertRoom, user]);

  return { floors, floorId, setFloorId };
}

function Workbench() {
  const { floors, floorId, setFloorId } = useBootstrap();
  const { user, rooms, selected, setSelected, setUser } = useStore();

  const action = async (status: RoomStatus) => {
    if (!selected) return;
    const updated = await api<Room>(`/api/hotel/rooms/${selected.id}/status`, { method: 'PUT', body: JSON.stringify({ status, sourceClient: 'staff' }) });
    setSelected(updated);
  };
  const checkout = async () => selected && action('VACANT_DIRTY');

  if (!user) return <Login />;

  const actions = [
    ['Mark dirty', 'VACANT_DIRTY', 'hotel:room:update-status'],
    ['Start cleaning', 'CLEANING', 'hotel:room:update-status'],
    ['Finish clean', 'VACANT_CLEAN', 'hotel:room:update-status'],
    ['Maintenance', 'MAINTENANCE', 'hotel:room:update-status'],
    ['Out of service', 'OUT_OF_SERVICE', 'hotel:room:update-status']
  ] as const;

  return (
    <main className="app">
      <header className="topbar">
        <div><p className="eyebrow">ACTIVE FLOOR</p><h1>{floors.find((f) => f.id === floorId)?.name || 'Floor'}</h1></div>
        <button className="icon-button" onClick={() => { localStorage.removeItem('hms_staff_token'); setUser(undefined); }} aria-label="Logout"><LogOut /></button>
      </header>
      <nav className="floor-tabs">{floors.map((floor) => <button className={floor.id === floorId ? 'active' : ''} key={floor.id} onClick={() => setFloorId(floor.id)}>{floor.name}</button>)}</nav>
      <section className="legend">{Object.entries(statusMeta).map(([status, meta]) => <span key={status} className={`legend-item ${status.toLowerCase()}`}>{meta.icon}{meta.label}</span>)}</section>
      <section className="workspace">
        <div className="room-grid">
          {rooms.map((room) => (
            <button key={room.id} className={`room-tile ${room.status.toLowerCase()} ${selected?.id === room.id ? 'selected' : ''}`} onClick={() => setSelected(room)}>
              <strong>{room.roomNo}</strong>
              <span>{statusMeta[room.status].label}</span>
            </button>
          ))}
        </div>
        <aside className="detail">
          {selected ? (
            <>
              <p className="eyebrow">ROOM DETAIL</p>
              <h2>{selected.roomNo}</h2>
              <div className={`status-card ${selected.status.toLowerCase()}`}>{statusMeta[selected.status].icon}<span>{statusMeta[selected.status].label}</span></div>
              <dl>
                <div><dt>Floor</dt><dd>{selected.floorId}</dd></div>
                <div><dt>Type</dt><dd>{selected.roomTypeId}</dd></div>
                <div><dt>Remark</dt><dd>{selected.remark || 'None'}</dd></div>
              </dl>
              <div className="actions">
                {actions.filter(([, , permission]) => has(user, permission)).map(([label, status]) => <button key={label} onClick={() => action(status)}>{label}</button>)}
                {has(user, 'hotel:room:checkout') && <button onClick={checkout}>Checkout</button>}
              </div>
            </>
          ) : <p>Select a room</p>}
        </aside>
      </section>
    </main>
  );
}

ReactDOM.createRoot(document.getElementById('root')!).render(<Workbench />);
