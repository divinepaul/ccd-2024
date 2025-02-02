/**
 * Home component for Three Player Chess application.
 * Displays a form for users to enter a username and join the game.
 * Uses react-hook-form and Zod schema validation.
 */
import { zodResolver } from '@hookform/resolvers/zod';
import { Button } from '@/components/ui/button';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { Form, FormControl, FormDescription, FormField, FormItem, FormLabel, FormMessage } from '@/components/ui/form';
import { Input } from '@/components/ui/input';
import { useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import { User } from '@/lib/types';
import { useUser } from '@/lib/userContext';

/**
 * Schema for form validation using Zod.
 * Ensures that the username has at least 3 characters.
 */
const FormSchema = z.object({
  username: z.string().min(3, {
    message: 'Username must be at least 3 characters.',
  }),
});

/**
 * Home component that renders the form and handles form submission.
 */
const Home: React.FC = () => {
  const [_user, setUser] = useUser();
  const navigate = useNavigate();

  /**
   * Initializes the form with validation and default values.
   */
  const form = useForm<z.infer<typeof FormSchema>>({
    resolver: zodResolver(FormSchema),
    defaultValues: {
      username: '',
    },
  });

  /**
   * Handles form submission.
   * @param data - The form data containing the username.
   */
  const onSubmit = async (data: z.infer<typeof FormSchema>) => {
    console.log(data);
    const res = await fetch('/3chess/api/user/create', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ userName: data.username }),
    });

    type UserAddResponse = User & { reason: string };
    const json = (await res.json()) as UserAddResponse;

    if (res.status !== 200) {
      form.setError('username', {
        type: 'manual',
        message: json.reason,
      });
      return;
    }

    console.log(json);
    toast(`Welcome ${json.userName}`);
    setUser({ auth: json.auth, id: json.id, userName: json.userName });
    navigate('/lobby');
  };

  return (
    <div className="w-full h-full flex items-center justify-center flex-col">
      <h1 className="scroll-m-20 text-4xl font-extrabold tracking-tight lg:text-5xl">Three Player Chess!</h1>
      <h4 className="scroll-m-20 text-xl font-semibold tracking-tight mb-5">Enter your username to play</h4>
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
                  <FormDescription>This is your public display name.</FormDescription>
                  <FormMessage />
                </FormItem>
              )}
            />
            <Button className="w-full" type="submit">
              Play
            </Button>
          </form>
        </Form>
      </div>
    </div>
  );
};

export default Home;
