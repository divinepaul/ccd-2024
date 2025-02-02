/**
 * Lobby component for Three Player Chess application.
 * Allows users to create or join a game lobby and displays lobby details.
 */
import { zodResolver } from '@hookform/resolvers/zod';
import { Button } from '@/components/ui/button';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { Form, FormControl, FormDescription, FormField, FormItem, FormLabel, FormMessage } from '@/components/ui/form';
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { useUser } from '@/lib/userContext';
import { useNavigate } from 'react-router-dom';
import { useLobby } from '@/lib/lobbyContext';
import { LoaderCircle } from 'lucide-react';
import PlayerTitle from '@/components/PlayerTitle';
import { LobbyType } from '@/lib/types';

/**
 * Schema for form validation using Zod.
 * Ensures that the lobby name has at least 3 characters.
 */
const FormSchema = z.object({
  lobbyname: z.string().min(3, {
    message: 'Lobby Name must be at least 3 characters.',
  }),
});

/**
 * Type for API error responses.
 */
type ErrorResponse = {
  reason: string;
};

/**
 * Lobby component that renders a lobby creation/join form and handles lobby state.
 */
const Lobby: React.FC = () => {
  const [user, _setUser] = useUser();
  const [lobby, setLobby] = useLobby();
  let gameId = 0;
  const navigate = useNavigate();

  /**
   * Initializes the form with validation and default values.
   */
  const form = useForm<z.infer<typeof FormSchema>>({
    resolver: zodResolver(FormSchema),
    defaultValues: {
      lobbyname: '',
    },
  });

  /**
   * Creates a new game lobby.
   * @param data - Form data containing the lobby name.
   */
  const createLobby = async (data: z.infer<typeof FormSchema>) => {
    const res = await fetch('/3chess/api/lobby/create', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        auth: user!.auth,
        lobbyName: data.lobbyname,
        userId: user!.id,
      }),
    });

    if (res.status != 200) {
      const json = (await res.json()) as ErrorResponse;
      console.log(json);
      form.setError('lobbyname', {
        type: 'manual',
        message: json.reason,
      });
      return;
    }

    const json = (await res.json()) as LobbyType;
    newLocalLobby(json);
  };

  /**
   * Initializes a new local lobby and WebSocket connection.
   * @param lobby - The lobby information.
   */
  const newLocalLobby = async (lobby: LobbyType) => {
    const socket = new WebSocket('/3chess/socket/lobby/' + lobby.id);
    setLobby(lobby);

    socket.onopen = () => console.log('Lobby socket opened');
    socket.onclose = () => {
      console.log(`/game/${gameId}`);
      navigate(`/game/${gameId}`);
    };

    socket.onmessage = (ev) => {
      type SocketMessage = {
        type: string;
      };
      console.log('message: ' + ev.data);
      const message: SocketMessage = JSON.parse(ev.data);
      if (message.type == 'LOBBY_UPDATE') {
        type SocketMessageWithUpdatePayload = SocketMessage & { payload: { userIds: number[] } };
        const message: SocketMessageWithUpdatePayload = JSON.parse(ev.data);
        setLobby({
          ...lobby,
          userIds: message.payload.userIds,
        });
      } else if (message.type == 'GAME_START') {
        type SocketMessageWithStartPayload = SocketMessage & { payload: { gameId: number } };
        const message: SocketMessageWithStartPayload = JSON.parse(ev.data);
        gameId = message.payload.gameId;
      }
    };
  };

  /**
   * Handles form submission for creating or joining a lobby.
   * @param data - The form data containing the lobby name.
   */
  const onSubmit = async (data: z.infer<typeof FormSchema>) => {
    console.log(data);
    console.log(user);

    const res = await fetch('/3chess/api/lobby/join', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        auth: user!.auth,
        lobbyName: data.lobbyname,
        userId: user!.id,
      }),
    });

    if (res.status !== 200) {
      const json = (await res.json()) as ErrorResponse;
      form.setError('lobbyname', {
        type: 'manual',
        message: json.reason,
      });
      if (res.status !== 400) {
        createLobby(data);
        return;
      }
      return;
    }

    const json = (await res.json()) as LobbyType;
    newLocalLobby(json);
  };

  /**
   * Starts the game for the current lobby.
   */
  const startGame = async () => {
    await fetch('/3chess/api/lobby/start', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        auth: user!.auth,
        lobbyId: lobby!.id,
        userId: user!.id,
      }),
    });
  };

  return (
    <div className="w-full h-full flex items-center justify-center flex-col">
      <h1 className="scroll-m-20 text-4xl font-extrabold tracking-tight lg:text-4xl">Three Player Chess - Lobby</h1>
      <h4 className="scroll-m-20 text-xl font-semibold tracking-tight mb-5">
        Create or join a lobby to play with your friends! :3
      </h4>

      {!lobby ? (
        <div className="w-1/3 flex justify-center">
          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-2">
              <FormField
                control={form.control}
                name="lobbyname"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Lobby Name</FormLabel>
                    <FormControl>
                      <Input placeholder="lobby_name" {...field} />
                    </FormControl>
                    <FormDescription>Your friends can use this lobby name to join!</FormDescription>
                    <FormMessage />
                  </FormItem>
                )}
              />
              <Button className="w-full" type="submit">
                Create/Join Lobby
              </Button>
            </form>
          </Form>
        </div>
      ) : (
        <Card className="w-1/3">
          <CardHeader>
            <CardTitle>Players in Lobby</CardTitle>
            <CardDescription></CardDescription>
          </CardHeader>
          <CardContent>
            {lobby.userIds.map((member: number, _i: number) => (
              <PlayerTitle userId={member} />
            ))}
          </CardContent>
          <CardFooter className="flex justify-between">
            {lobby.userIds.length > 2 && lobby.ownerId == user!.id ? (
              <Button onClick={() => startGame()}>Start Game</Button>
            ) : (
              <div className="flex">
                <LoaderCircle className="animate-spin mr-3" />
                {lobby.ownerId != user!.id ? <p>Waiting for host to start..</p> : <p>Waiting for enough players..</p>}
              </div>
            )}
          </CardFooter>
        </Card>
      )}
    </div>
  );
};

export default Lobby;
