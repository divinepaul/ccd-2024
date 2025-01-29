import { zodResolver } from "@hookform/resolvers/zod"
import { Button } from "@/components/ui/button"
import { useForm } from "react-hook-form"
import { z } from "zod"
import {
    Form,
    FormControl,
    FormDescription,
    FormField,
    FormItem,
    FormLabel,
    FormMessage,
} from "@/components/ui/form"
import {
    Card,
    CardContent,
    CardDescription,
    CardFooter,
    CardHeader,
    CardTitle,
} from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { useContext } from "react"
import UserContext from "@/lib/userContext"
import { useNavigate } from "react-router-dom"
import LobbyContext from "@/lib/lobbyContext"
import { LoaderCircle } from "lucide-react"
import PlayerTitle from "@/components/PlayerTitle"

const FormSchema = z.object({
    lobbyname: z.string().min(3, {
        message: "Lobby Name must be at least 3 characters.",
    }),
})


function Lobby() {

    let [user, _setUser] = useContext(UserContext);
    let [lobby, setLobby] = useContext(LobbyContext);
    let gameId = 0;

    let navigate = useNavigate();

    const form = useForm<z.infer<typeof FormSchema>>({
        resolver: zodResolver(FormSchema),
        defaultValues: {
            lobbyname: "",
        },
    })

    async function createLobby(data: z.infer<typeof FormSchema>) {
        let res = await fetch("/3chess/api/lobby/create", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                auth: user.auth,
                lobbyName: data.lobbyname,
                userId: user.id
            })
        });
        let json = await res.json();
        if (res.status != 200) {
            console.log(json);
            form.setError("lobbyname", {
                type: "manual",
                message: json.reason,
            });
            return;
        }
        newLocalLobby(json);
    }

    async function newLocalLobby(data: any) {
        console.log(data);

        let socket = new WebSocket("/3chess/socket/lobby/" + data.id);
        let lobby = {
            lobbyName: data.lobbyName,
            lobbyId: data.id,
            members: data.userIds,
            owner: data.ownerId,
        }
        setLobby(lobby);

        socket.onopen = (_ev: any) => console.log("Lobby socket opened");
        socket.onclose = (_ev:any)=> {
            console.log(`/game/${gameId}`)
            navigate(`/game/${gameId}`);
            console.log("socket closed");
        }

        socket.onmessage = (ev: any) => {
            type SocketMessage = {
                type: string,
                payload: any
            }
            console.log("message: " + ev.data);
            const message: SocketMessage = JSON.parse(ev.data);
            if (message.type == "LOBBY_UPDATE") {
                setLobby({
                    ...lobby,
                    members: message.payload.userIds,
                });
            } else if (message.type == "GAME_START") {
                gameId = message.payload.gameId
            }
        }


    }

    async function onSubmit(data: z.infer<typeof FormSchema>) {
        console.log(data);
        console.log(user);
        let res = await fetch("/3chess/api/lobby/join", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                auth: user.auth,
                lobbyName: data.lobbyname,
                userId: user.id
            })
        });
        const json = await res.json();
        if (res.status !== 200) {
            form.setError("lobbyname", {
                type: "manual",
                message: json.reason,
            });
            if (res.status !== 400) {
                console.log(json);
                createLobby(data);
                return;
            }
            return;
        }

        newLocalLobby(json);

    }


    async function startGame() {
        let res = await fetch("/3chess/api/lobby/start", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                auth: user.auth,
                lobbyId: lobby.lobbyId,
                userId: user.id
            })
        });
        let json = await res.json();
        console.log(json);
        if (res.status == 200) {
            // navigate(`/game/${json.id}`);
        }

    }

    return <div className="w-full h-full flex items-center justify-center flex-col">
        <h1 className="scroll-m-20 text-4xl font-extrabold tracking-tight lg:text-4xl">
            Three Player Chess - Lobby
        </h1>
        <h4 className="scroll-m-20 text-xl font-semibold tracking-tight mb-5">
            Create or join a lobby to play with your friends! :3
        </h4>

        {!lobby ?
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
                                    <FormDescription>
                                        Your friends can use this lobby name to join!
                                    </FormDescription>
                                    <FormMessage />
                                </FormItem>
                            )}
                        />
                        <Button className="w-full" type="submit">Create/Join Lobby</Button>
                    </form>
                </Form>
            </div>
            :
            <Card className="w-1/3">
                <CardHeader>
                    <CardTitle>Players in Lobby</CardTitle>
                    <CardDescription></CardDescription>
                </CardHeader>
                <CardContent>
                    {lobby.members.map((member: any, _i: number) => {
                        return <PlayerTitle userId={member}/> 
                    })}
                </CardContent>
                <CardFooter className="flex justify-between">
                    <Button variant="destructive" onClick={() => { setLobby(null) }}>Leave Lobby</Button>
                    {lobby.members.length > 2 && lobby.owner == user.id ?
                        <Button onClick={() => startGame()}>Start Game</Button>
                        : <div className="flex"><LoaderCircle className="animate-spin mr-3" />
                            {lobby.owner != user.id ?
                                <p>Waiting for host to start..</p>
                                : <p>Waiting for enough players..</p>}
                        </div>
                    }
                </CardFooter>
            </Card>
        }
    </div>

}


export default Lobby;
