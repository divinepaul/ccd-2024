import { Color } from '@/lib/types';
import { LoaderCircle, Swords } from 'lucide-react';
import { useEffect, useState } from 'react';

type PlayerTitleProps = {
  userId: number;
  isActivePlayer?: boolean;
  color?: Color;
};

/**
 * Shows the name plate of the player from his id 
 * @param props - PlayerTItleProps 
 * @returns 
 */
function PlayerTitle(props: PlayerTitleProps) {
  const [playerName, setPlayerName] = useState<string | null>(null);

  useEffect(() => {
    (async () => {
      type UserResponse = {
        userName: string;
      };
      const res = await fetch('/3chess/api/user/' + props.userId);
      const json = (await res.json()) as UserResponse;
      console.log('Fetch user: ' + json);
      setPlayerName(json.userName);
    })();
  }, []);

  return (
    <>
      {playerName ? (
        <div className="flex items-center w-full border m-2 p-2 bg-neutral-50 rounded drop-shadow-sm">
          {props.isActivePlayer ? <Swords data-testid="swords-icon" width={40} /> : null}
          {props.color ? <img src={`/${props.color.toString().toLowerCase()}/Pawn.png`} className="w-[25px]" /> : null}
          {playerName}
        </div>
      ) : (
        <LoaderCircle data-testid="loader-icon" className="animate-spin mr-3" />
      )}
    </>
  );
}

export default PlayerTitle;
