import { useState } from 'react';
import './App.css';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import NotFound from './screens/NotFound';
import Home from './screens/Home';
import { Toaster } from 'sonner';
import UserContext from './lib/userContext';
import Lobby from './screens/Lobby';
import LobbyContext from './lib/lobbyContext';
import ProtectedRoute from './layouts/ProtectedRoute';
import Game from './screens/Game';
import { LobbyType, User } from '@/lib/types';

function App() {
  const [user, setUser] = useState<User | null>(null);
  const [lobby, setLobby] = useState<LobbyType | null>(null);

  return (
    <>
      <UserContext.Provider value={[user, setUser]}>
        <LobbyContext.Provider value={[lobby, setLobby]}>
          <BrowserRouter>
            <Routes>
              <Route path="/" element={<Home />} />
              <Route
                path="/lobby"
                element={
                  <ProtectedRoute>
                    <Lobby />
                  </ProtectedRoute>
                }
              />
              <Route path="/game/:gameId" element={<Game />} />
              <Route path="*" element={<NotFound />} />
            </Routes>
          </BrowserRouter>
          <Toaster richColors />
        </LobbyContext.Provider>
      </UserContext.Provider>
    </>
  );
}

export default App;
