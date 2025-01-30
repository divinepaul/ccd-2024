import { Color } from "@/lib/types";
import { LoaderCircle, Swords } from "lucide-react";
import { useEffect, useState } from "react";

type PlayerTitleProps = {
    userId: number
    isActivePlayer ?: boolean
    color?: Color
}

function PlayerTitle(props: PlayerTitleProps) {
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
            <div className="flex items-center w-full border m-2 p-2 bg-neutral-50 rounded drop-shadow-sm"> 
                {props.isActivePlayer ? 
                    <Swords width={40}/>
                    : null
                }
                {props.color ? 
                    <img src={`/${props.color.toString().toLowerCase()}/Pawn.png`} className="w-[25px]"/>
                    : null
                }
                 {playerName} 
            </div>
            : <LoaderCircle className="animate-spin mr-3" />}
    </>
}

export default PlayerTitle;
