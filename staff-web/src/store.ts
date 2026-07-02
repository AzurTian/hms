import { create } from 'zustand';
import type { CurrentUser, Room } from './api';

type State = {
  user?: CurrentUser;
  rooms: Room[];
  selected?: Room;
  setUser: (user?: CurrentUser) => void;
  setRooms: (rooms: Room[]) => void;
  upsertRoom: (room: Partial<Room> & { id: number }) => void;
  setSelected: (room?: Room) => void;
};

export const useStore = create<State>((set) => ({
  rooms: [],
  setUser: (user) => set({ user }),
  setRooms: (rooms) => set({ rooms, selected: rooms[0] }),
  upsertRoom: (patch) => set((state) => {
    const rooms = state.rooms.map((room) => room.id === patch.id ? { ...room, ...patch } : room);
    const selected = state.selected?.id === patch.id ? rooms.find((room) => room.id === patch.id) : state.selected;
    return { rooms, selected };
  }),
  setSelected: (selected) => set({ selected })
}));
