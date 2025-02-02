import { createContext, Dispatch, SetStateAction, useContext } from 'react';
import { User } from './types.d';

type UserContextType = [User | null, Dispatch<SetStateAction<User | null>>];
const UserContext = createContext<UserContextType | null>(null);
export default UserContext;

export const useUser = (): UserContextType => {
  const context = useContext(UserContext);
  if (!context) {
    throw new Error('useUser must be used within a UserProvider');
  }
  return context;
};
