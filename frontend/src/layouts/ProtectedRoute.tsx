import UserContext from "@/lib/userContext";
import { ReactNode, useContext } from "react";
import { Navigate } from "react-router-dom";

function ProtectedRoute(props: { children: ReactNode}) {
    let [user, _setUser] = useContext(UserContext);

    return (
        user ? props.children : <Navigate to="/" />
    )

}

export default ProtectedRoute;
