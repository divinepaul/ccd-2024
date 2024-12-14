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
import { Input } from "@/components/ui/input"
import { useContext } from "react"
import UserContext from "@/lib/userContext"
import { useNavigate } from "react-router-dom"
import { toast } from "sonner"

const FormSchema = z.object({
    username: z.string().min(3, {
        message: "Username must be at least 3 characters.",
    }),
})


function Home() {

    let [_user, setUser] = useContext(UserContext);
    let navigate = useNavigate();

    const form = useForm<z.infer<typeof FormSchema>>({
        resolver: zodResolver(FormSchema),
        defaultValues: {
            username: "",
        },
    })

    async function onSubmit(data: z.infer<typeof FormSchema>) {
        console.log(data);
        let res = await fetch("/3chess/api/user/create", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ userName: data.username })
        });
        let json = await res.json();
        if (res.status !== 200) {
            form.setError("username", {
                type: "manual",
                message: json.reason,
            });
            return;
        }
        console.log(json);
        toast(`Welcome ${json.userName}`);
        setUser({ auth: json.auth, id: json.id, userName: json.userName })
        navigate("/lobby");



    }

    return <div className="w-full h-full flex items-center justify-center flex-col">
        <h1 className="scroll-m-20 text-4xl font-extrabold tracking-tight lg:text-5xl">
            Three Player Chess!
        </h1>
        <h4 className="scroll-m-20 text-xl font-semibold tracking-tight mb-5">
            Enter your username to play
        </h4>
        <img className="w-1/4" src="hexboard.png" />
        <div className="w-1/2 flex justify-center">
            <Form {...form}>
                <form onSubmit={form.handleSubmit(onSubmit)} className="w-2/3 space-y-6">
                    <FormField
                        control={form.control}
                        name="username"
                        render={({ field }) => (
                            <FormItem>
                                <FormLabel>Username</FormLabel>
                                <FormControl>
                                    <Input placeholder="username" {...field} />
                                </FormControl>
                                <FormDescription>
                                    This is your public display name.
                                </FormDescription>
                                <FormMessage />
                            </FormItem>
                        )}
                    />
                    <Button className="w-full" type="submit">Play</Button>
                </form>
            </Form>
        </div>

    </div>
}


export default Home;
