import { createContext, Dispatch, SetStateAction, useContext } from 'react';
import { LobbyType } from './types.d';

type LobbyContextType = [LobbyType | null, Dispatch<SetStateAction<LobbyType | null>>];

const LobbyContext = createContext<LobbyContextType | null>(null);
export default LobbyContext;

export const useLobby = (): LobbyContextType => {
  const context = useContext(LobbyContext);
  if (!context) {
    throw new Error('useLobby must be used within a UserProvider');
  }
  return context;
};
