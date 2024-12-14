import { LoaderCircle } from "lucide-react";
import { useEffect, useState } from "react";

function PlayerTitle(props: any) {
    const [playerName, setPlayerName] = useState<string | null>(null);

    useEffect(() => {
        (async () => {
            let res = await fetch("/3chess/api/user/" + props.userId)
            let json = await res.json();
            console.log("Fetch user: " + json);
            setPlayerName(json.userName);
        })();
    }, []);

    return <>
        {playerName ?
            <div className="w-full border m-2 p-2 bg-neutral-50 rounded drop-shadow-sm"> {playerName} </div>
            : <LoaderCircle className="animate-spin mr-3" />}
    </>
}

export default PlayerTitle;
